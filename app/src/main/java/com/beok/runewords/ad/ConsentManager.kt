package com.beok.runewords.ad

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

/** AdMob의 유럽 규정(GDPR) 메시지로 동의를 받는다. 광고 SDK는 광고 요청이 허용된 뒤에만 초기화한다. */
@Singleton
internal class ConsentManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val consentInformation by lazy { UserMessagingPlatform.getConsentInformation(context) }

    private val _canRequestAds = MutableStateFlow(false)

    /** true이면 광고 SDK 초기화까지 호출한 상태다. */
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isPrivacyOptionsRequired = MutableStateFlow(false)
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    fun gather(activity: Activity) {
        consentInformation.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity, ::onFormFinished)
            },
            ::onFormFinished
        )
        // 지난 실행에서 받은 동의가 있으면 응답을 기다리지 않고 광고를 요청한다.
        refresh()
    }

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity, ::onFormFinished)
    }

    private fun onFormFinished(error: FormError?) {
        if (error != null) Timber.w("UMP ${error.errorCode}: ${error.message}")
        refresh()
    }

    private fun refresh() {
        _isPrivacyOptionsRequired.value =
            consentInformation.privacyOptionsRequirementStatus ==
            PrivacyOptionsRequirementStatus.REQUIRED
        val isAllowed = consentInformation.canRequestAds()
        if (isAllowed && !_canRequestAds.value) MobileAds.initialize(context)
        _canRequestAds.value = isAllowed
    }
}
