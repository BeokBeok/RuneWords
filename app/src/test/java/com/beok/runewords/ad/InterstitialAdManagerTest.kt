package com.beok.runewords.ad

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class InterstitialAdManagerTest {

    private val store = mutableMapOf<String, Long>()
    private val context: Context = mockk {
        every { getString(any()) } returns "ad_unit_id"
        every { getSharedPreferences(any(), any()) } returns mockk<SharedPreferences> {
            every { getLong(any(), any()) } answers { store[firstArg()] ?: secondArg() }
            every { edit() } returns mockk<SharedPreferences.Editor>(relaxed = true) {
                every { putLong(any(), any()) } answers {
                    store[firstArg()] = secondArg()
                    self as SharedPreferences.Editor
                }
            }
        }
    }
    private val loadCallbacks = mutableListOf<InterstitialAdLoadCallback>()
    private val activity: Activity = mockk()
    private val canRequestAds = MutableStateFlow(true)
    private val consentManager: AdConsentManager = mockk {
        every { canRequestAds } returns this@InterstitialAdManagerTest.canRequestAds
    }
    private val manager = InterstitialAdManager(context, consentManager)
    private var nowMillis = 10_000L

    @BeforeEach
    fun setUp() {
        mockkConstructor(AdRequest.Builder::class)
        every { anyConstructed<AdRequest.Builder>().build() } returns mockk()
        mockkStatic(InterstitialAd::class)
        every { InterstitialAd.load(any(), any(), any(), capture(loadCallbacks)) } returns Unit
        mockkStatic(SystemClock::class)
        every { SystemClock.elapsedRealtime() } answers { nowMillis }
    }

    @AfterEach
    fun tearDown() = unmockkAll()

    @Test
    fun `광고 동의가 없으면_광고를 요청하지 않는다`() {
        canRequestAds.value = false

        manager.preload()

        assertEquals(expected = 0, actual = loadCallbacks.size)
    }

    @Test
    fun `광고를 불러오는 중이면_다시 요청하지 않는다`() {
        repeat(2) { manager.preload() }

        assertEquals(expected = 1, actual = loadCallbacks.size)
    }

    @Test
    fun `광고 불러오기에 실패하면_다음에 다시 요청한다`() {
        manager.preload()
        loadCallbacks.last().onAdFailedToLoad(mockk<LoadAdError>())

        manager.preload()

        assertEquals(expected = 2, actual = loadCallbacks.size)
    }

    @Test
    fun `불러온 광고가 만료 전이면_다시 요청하지 않고 보여준다`() {
        val ad = load()
        nowMillis += ONE_HOUR_MILLIS - 1

        manager.preload()
        manager.showIfAllowed(activity)

        assertEquals(expected = 1, actual = loadCallbacks.size)
        verify { ad.show(activity) }
    }

    @Test
    fun `불러온 광고가 만료되면_보여주지 않는다`() {
        val ad = load()
        nowMillis += ONE_HOUR_MILLIS

        manager.showIfAllowed(activity)

        verify(exactly = 0) { ad.show(any()) }
    }

    @Test
    fun `불러온 광고가 만료되면_새로 요청한다`() {
        load()
        nowMillis += ONE_HOUR_MILLIS

        manager.preload()

        assertEquals(expected = 2, actual = loadCallbacks.size)
    }

    @Test
    fun `오늘 광고를 보여줬으면_다시 보여주지 않고 새로 불러오지도 않는다`() {
        loadAndShow().onAdShowedFullScreenContent()

        manager.preload()
        manager.showIfAllowed(activity)

        assertEquals(expected = 1, actual = loadCallbacks.size)
    }

    @Test
    fun `광고를 보여주지 못하면_광고를 다시 불러온다`() {
        loadAndShow().onAdFailedToShowFullScreenContent(mockk<AdError>())

        assertEquals(expected = 2, actual = loadCallbacks.size)
    }

    private fun load(ad: InterstitialAd = mockk(relaxed = true)): InterstitialAd {
        manager.preload()
        loadCallbacks.last().onAdLoaded(ad)
        return ad
    }

    private fun loadAndShow(): FullScreenContentCallback {
        val fullScreenCallback = slot<FullScreenContentCallback>()
        val ad: InterstitialAd = mockk(relaxed = true) {
            every { fullScreenContentCallback = capture(fullScreenCallback) } returns Unit
        }
        load(ad)

        manager.showIfAllowed(activity)

        verify { ad.show(activity) }
        return fullScreenCallback.captured
    }

    private companion object {
        private const val ONE_HOUR_MILLIS = 3_600_000L
    }
}
