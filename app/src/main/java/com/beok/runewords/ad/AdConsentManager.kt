package com.beok.runewords.ad

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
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

/** 광고 동의를 받고, 광고를 요청해도 되는 상태가 된 뒤에 Mobile Ads SDK를 초기화한다. */
@Singleton
internal class AdConsentManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val consentInformation: ConsentInformation by lazy {
        UserMessagingPlatform.getConsentInformation(context)
    }
    private var isAdsInitialized = false

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isPrivacyOptionsRequired = MutableStateFlow(false)
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    /** 동의가 필요한 지역이면 동의 창을 띄운다. 앱을 켤 때마다 호출해야 동의 상태가 갱신된다. */
    fun gatherConsent(activity: Activity) {
        consentInformation.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity, ::onFormFinished)
            },
            ::onFormFinished
        )
        // 지난 실행에서 받은 동의가 있으면 갱신을 기다리지 않고 광고를 요청한다.
        refresh()
    }

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity, ::onFormFinished)
    }

    private fun onFormFinished(error: FormError?) {
        if (error != null) Timber.w("광고 동의 오류 %d: %s", error.errorCode, error.message)
        refresh()
    }

    private fun refresh() {
        val canRequest = consentInformation.canRequestAds()
        if (canRequest && !isAdsInitialized) {
            isAdsInitialized = true
            MobileAds.initialize(context)
        }
        _canRequestAds.value = canRequest
        _isPrivacyOptionsRequired.value =
            consentInformation.privacyOptionsRequirementStatus ==
            PrivacyOptionsRequirementStatus.REQUIRED
    }
}
