package com.beok.runewords.ad

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentForm.OnConsentFormDismissedListener
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.OnConsentInfoUpdateFailureListener
import com.google.android.ump.ConsentInformation.OnConsentInfoUpdateSuccessListener
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class ConsentManagerTest {

    private val context: Context = mockk()
    private val activity: Activity = mockk()
    private val onUpdated = slot<OnConsentInfoUpdateSuccessListener>()
    private val onUpdateFailed = slot<OnConsentInfoUpdateFailureListener>()
    private val onDismissed = slot<OnConsentFormDismissedListener>()
    private val consentInformation: ConsentInformation = mockk {
        every { canRequestAds() } returns false
        every { privacyOptionsRequirementStatus } returns PrivacyOptionsRequirementStatus.UNKNOWN
        every {
            requestConsentInfoUpdate(any(), any(), capture(onUpdated), capture(onUpdateFailed))
        } returns Unit
    }
    private val manager = ConsentManager(context)

    @BeforeEach
    fun setUp() {
        mockkConstructor(ConsentRequestParameters.Builder::class)
        every { anyConstructed<ConsentRequestParameters.Builder>().build() } returns mockk()
        mockkStatic(UserMessagingPlatform::class, MobileAds::class)
        every { UserMessagingPlatform.getConsentInformation(any()) } returns consentInformation
        every {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(any(), capture(onDismissed))
        } returns Unit
        every { MobileAds.initialize(any()) } returns Unit
    }

    @AfterEach
    fun tearDown() = unmockkAll()

    @Test
    fun `동의 창을 닫기 전에는_광고 SDK를 초기화하지 않는다`() {
        manager.gather(activity)
        onUpdated.captured.onConsentInfoUpdateSuccess()

        assertFalse(manager.canRequestAds.value)
        verify(exactly = 0) { MobileAds.initialize(any()) }
    }

    @Test
    fun `동의 창을 닫으면_광고를 허용하고 개인정보 설정을 보여준다`() {
        manager.gather(activity)
        onUpdated.captured.onConsentInfoUpdateSuccess()
        every { consentInformation.canRequestAds() } returns true
        every { consentInformation.privacyOptionsRequirementStatus } returns
            PrivacyOptionsRequirementStatus.REQUIRED

        onDismissed.captured.onConsentFormDismissed(null)

        assertTrue(manager.canRequestAds.value)
        assertTrue(manager.isPrivacyOptionsRequired.value)
        verify(exactly = 1) { MobileAds.initialize(context) }
    }

    @Test
    fun `지난 실행의 동의가 있으면_응답이 실패해도 광고를 허용하고 한 번만 초기화한다`() {
        every { consentInformation.canRequestAds() } returns true

        manager.gather(activity)
        onUpdateFailed.captured.onConsentInfoUpdateFailure(mockk(relaxed = true))

        assertTrue(manager.canRequestAds.value)
        verify(exactly = 1) { MobileAds.initialize(context) }
    }
}
