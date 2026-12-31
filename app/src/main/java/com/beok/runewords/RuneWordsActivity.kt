package com.beok.runewords

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.beok.runewords.ad.ConsentManager
import com.beok.runewords.ad.InterstitialAdManager
import com.beok.runewords.ad.InterstitialFrequencyCap
import com.beok.runewords.inapp.presentation.InAppUpdateContract
import com.beok.runewords.inapp.presentation.InAppUpdateViewModel
import com.beok.runewords.inapp.presentation.UpdateRequiredScreen
import com.beok.runewords.navigation.RuneWordsNavHost
import com.beok.runewords.notification.domain.SeasonNotificationRepository
import com.beok.runewords.tracking.LocalTracker
import com.beok.runewords.tracking.Tracking
import com.beok.runewords.tracking.logScreenView
import com.beok.runewords.ui.RuneWordsTheme
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.common.IntentSenderForResultStarter
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.review.ReviewManagerFactory
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch
import timber.log.Timber

@AndroidEntryPoint
internal class RuneWordsActivity : ComponentActivity() {

    @Inject
    lateinit var tracking: Tracking

    @Inject
    lateinit var inAppUpdateManager: AppUpdateManager

    @Inject
    lateinit var consentManager: ConsentManager

    @Inject
    lateinit var interstitialAdManager: InterstitialAdManager

    @Inject
    lateinit var interstitialFrequencyCap: InterstitialFrequencyCap

    @Inject
    lateinit var seasonNotificationRepository: SeasonNotificationRepository

    private val inAppUpdateViewModel by viewModels<InAppUpdateViewModel>()

    private val inAppUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        // RESULT_OK: IMMEDIATE는 Play가 설치 후 앱을 다시 시작한다.
        // RESULT_CANCELED: UpdateRequiredScreen이 업데이트 버튼을 보여준다.
        if (result.resultCode == ActivityResult.RESULT_IN_APP_UPDATE_FAILED) {
            Toast.makeText(this, R.string.downloading_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private val updateResultStarter =
        IntentSenderForResultStarter { intent, _, fillInIntent, flagsMask, flagsValues, _, _ ->
            val request = IntentSenderRequest.Builder(intent)
                .setFillInIntent(fillInIntent)
                .setFlags(flagsValues, flagsMask)
                .build()
            inAppUpdateLauncher.launch(request)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            inAppUpdateViewModel.state.value == InAppUpdateContract.State.Checking
        }
        seasonNotificationRepository.syncTopic()
        refreshAppUpdateType()
        handleEffect()
        showContent()
    }

    override fun onResume() {
        super.onResume()
        resumeUpdateIfInProgress()
    }

    private fun showContent() {
        setContent {
            val state by inAppUpdateViewModel.state.collectAsStateWithLifecycle()
            RuneWordsTheme {
                if (state == InAppUpdateContract.State.UpdateRequired) {
                    LifecycleResumeEffect(Unit) {
                        tracking.logScreenView("UpdateRequired")
                        onPauseOrDispose { }
                    }
                    UpdateRequiredScreen(onUpdateClick = ::forceUpdate)
                    return@RuneWordsTheme
                }
                if (state != InAppUpdateContract.State.Ready) return@RuneWordsTheme
                // 동의 창이 강제 업데이트 화면을 가리지 않도록 업데이트 확인이 끝난 뒤에 요청한다.
                LaunchedEffect(Unit) { consentManager.gather(this@RuneWordsActivity) }
                CompositionLocalProvider(LocalTracker provides tracking) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        RuneWordsNavHost(
                            seasonNotificationRepository = seasonNotificationRepository,
                            canRequestAds = consentManager.canRequestAds,
                            isPrivacyOptionsRequired = consentManager.isPrivacyOptionsRequired,
                            onPrivacyOptionsClick = {
                                consentManager.showPrivacyOptions(this@RuneWordsActivity)
                            },
                            showReviewWriteForm = ::showReviewWriteForm,
                            onDetailEnter = interstitialAdManager::preload,
                            onDetailLeave = ::onDetailLeave
                        )
                    }
                }
            }
        }
    }

    private fun onDetailLeave(isReturned: Boolean) {
        interstitialFrequencyCap.recordDetailView()
        if (isReturned) interstitialAdManager.showIfAllowed(activity = this)
    }

    private fun refreshAppUpdateType() {
        val packageManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
        } else {
            packageManager.getPackageInfo(packageName, 0)
        }
        inAppUpdateViewModel.handleEvent(
            event = InAppUpdateContract.Event.CheckInAppUpdateType(
                version = packageManager.versionName.orEmpty()
            )
        )
    }

    private fun handleEffect() {
        lifecycleScope.launch {
            repeatOnLifecycle(state = Lifecycle.State.CREATED) {
                inAppUpdateViewModel.effect.collect { effect ->
                    when (effect) {
                        InAppUpdateContract.Effect.ForceUpdate -> {
                            forceUpdate()
                        }
                    }
                }
            }
        }
    }

    private fun forceUpdate() {
        inAppUpdateManager.appUpdateInfo
            .addOnSuccessListener { appUpdateInfo ->
                when (appUpdateInfo.updateAvailability()) {
                    UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS,
                    UpdateAvailability.UPDATE_AVAILABLE -> {
                        val isAllowed = appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                        val isStarted = isAllowed &&
                            inAppUpdateManager.startUpdateFlowForResult(
                                appUpdateInfo,
                                updateResultStarter,
                                AppUpdateOptions.defaultOptions(AppUpdateType.IMMEDIATE),
                                REQ_IN_APP_UPDATE
                            )
                        if (!isStarted) openPlayStore()
                    }

                    else -> {
                        inAppUpdateViewModel.handleEvent(
                            event = InAppUpdateContract.Event.UpdateUnavailable
                        )
                    }
                }
            }
            .addOnFailureListener {
                inAppUpdateViewModel.handleEvent(
                    event = InAppUpdateContract.Event.UpdateUnavailable
                )
            }
    }

    private fun openPlayStore() {
        val intent = Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri())
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Timber.w(e)
            Toast.makeText(this, R.string.downloading_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun resumeUpdateIfInProgress() {
        if (inAppUpdateViewModel.state.value != InAppUpdateContract.State.UpdateRequired) return
        inAppUpdateManager.appUpdateInfo
            .addOnSuccessListener { appUpdateInfo ->
                if (appUpdateInfo.updateAvailability() !=
                    UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                ) {
                    return@addOnSuccessListener
                }
                inAppUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    updateResultStarter,
                    AppUpdateOptions.defaultOptions(AppUpdateType.IMMEDIATE),
                    REQ_IN_APP_UPDATE
                )
            }
    }

    private fun showReviewWriteForm() {
        val reviewManager = ReviewManagerFactory.create(this)
        reviewManager
            .requestReviewFlow()
            .addOnCompleteListener {
                if (!it.isSuccessful) return@addOnCompleteListener
                reviewManager
                    .launchReviewFlow(this, it.result)
                    .addOnCompleteListener { }
            }
    }

    companion object {
        private const val REQ_IN_APP_UPDATE = 755
    }
}
