package com.beok.runewords.ad

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import com.beok.runewords.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class InterstitialAdManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val consentManager: ConsentManager,
    private val frequencyCap: InterstitialFrequencyCap
) {
    private var ad: InterstitialAd? = null
    private var loadedAtMillis = 0L
    private var isLoading = false

    fun preload() {
        if (!consentManager.canRequestAds.value) return
        discardExpiredAd()
        if (ad != null || isLoading || !frequencyCap.canPreload()) return
        isLoading = true
        InterstitialAd.load(
            context,
            context.getString(
                if (BuildConfig.DEBUG) {
                    com.beok.runewords.common.resource.R.string.test_admob_screen_app_key
                } else {
                    com.beok.runewords.common.resource.R.string.admob_screen_app_key
                }
            ),
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(loaded: InterstitialAd) {
                    ad = loaded
                    loadedAtMillis = SystemClock.elapsedRealtime()
                    isLoading = false
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoading = false
                }
            }
        )
    }

    /** 준비된 광고가 있고 [InterstitialFrequencyCap]이 허용하면 보여준다. 아니면 아무것도 하지 않는다. */
    fun showIfAllowed(activity: Activity) {
        discardExpiredAd()
        val current = ad
        if (current == null || !frequencyCap.canShow()) return
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() = frequencyCap.recordShown()

            override fun onAdFailedToShowFullScreenContent(adError: AdError) = preload()
        }
        ad = null
        current.show(activity)
    }

    /** 전면 광고는 불러오고 1시간이 지나면 만료되어 보여줄 수 없다. */
    private fun discardExpiredAd() {
        if (SystemClock.elapsedRealtime() - loadedAtMillis >= AD_EXPIRY_MILLIS) ad = null
    }

    private companion object {
        private const val AD_EXPIRY_MILLIS = 3_600_000L
    }
}
