package com.beok.runewords.ad

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import androidx.core.content.edit
import com.beok.runewords.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class InterstitialAdManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val consentManager: AdConsentManager
) {
    private val preferences by lazy {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }
    private var ad: InterstitialAd? = null
    private var loadedAtMillis = 0L
    private var isLoading = false

    fun preload() {
        if (!consentManager.canRequestAds.value) return
        discardExpiredAd()
        if (ad != null || isLoading || isShownToday()) return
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

    /** 준비된 광고가 있고 오늘 보여주지 않았으면 보여준다. 없으면 아무것도 하지 않는다. */
    fun showIfAllowed(activity: Activity) {
        discardExpiredAd()
        val current = ad
        if (current == null || isShownToday()) return
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                preferences.edit { putLong(KEY_LAST_SHOWN_EPOCH_DAY, today()) }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) = preload()
        }
        ad = null
        current.show(activity)
    }

    /** 전면 광고는 불러오고 1시간이 지나면 만료되어 보여줄 수 없다. */
    private fun discardExpiredAd() {
        if (SystemClock.elapsedRealtime() - loadedAtMillis >= AD_EXPIRY_MILLIS) ad = null
    }

    private fun isShownToday(): Boolean =
        preferences.getLong(KEY_LAST_SHOWN_EPOCH_DAY, NEVER_SHOWN) == today()

    private fun today(): Long = LocalDate.now().toEpochDay()

    private companion object {
        private const val PREFERENCES_NAME = "interstitial_ad"
        private const val KEY_LAST_SHOWN_EPOCH_DAY = "last_shown_epoch_day"
        private const val NEVER_SHOWN = -1L
        private const val AD_EXPIRY_MILLIS = 3_600_000L
    }
}
