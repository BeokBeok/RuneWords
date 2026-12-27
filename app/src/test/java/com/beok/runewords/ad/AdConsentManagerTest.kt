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
import com.google.android.ump.FormError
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

internal class AdConsentManagerTest {

    private val context: Context = mockk()
    private val activity: Activity = mockk()
    private val onUpdated = slot<OnConsentInfoUpdateSuccessListener>()
    private val onUpdateFailed = slot<OnConsentInfoUpdateFailureListener>()
    private val onFormDismissed = slot<OnConsentFormDismissedListener>()
    private val consentInformation: ConsentInformation = mockk {
        every { canRequestAds() } returns false
        every { privacyOptionsRequirementStatus } returns PrivacyOptionsRequirementStatus.UNKNOWN
        every {
            requestConsentInfoUpdate(any(), any(), capture(onUpdated), capture(onUpdateFailed))
        } returns Unit
    }
    private val manager = AdConsentManager(context)

    @BeforeEach
    fun setUp() {
        mockkConstructor(ConsentRequestParameters.Builder::class)
        every { anyConstructed<ConsentRequestParameters.Builder>().build() } returns mockk()
        mockkStatic(UserMessagingPlatform::class, MobileAds::class)
        every { UserMessagingPlatform.getConsentInformation(any()) } returns consentInformation
        every {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(any(), capture(onFormDismissed))
        } returns Unit
        every {
            UserMessagingPlatform.showPrivacyOptionsForm(any(), capture(onFormDismissed))
        } returns Unit
        every { MobileAds.initialize(any()) } returns Unit
    }

    @AfterEach
    fun tearDown() = unmockkAll()

    @Test
    fun `동의를 받기 전에는_광고 SDK를 초기화하지 않는다`() {
        manager.gatherConsent(activity)

        assertFalse(manager.canRequestAds.value)
        verify(exactly = 0) { MobileAds.initialize(any()) }
    }

    @Test
    fun `동의 창이 닫히고 광고를 요청할 수 있으면_광고 SDK를 한 번만 초기화한다`() {
        manager.gatherConsent(activity)
        onUpdated.captured.onConsentInfoUpdateSuccess()
        every { consentInformation.canRequestAds() } returns true

        repeat(2) { onFormDismissed.captured.onConsentFormDismissed(null) }

        assertTrue(manager.canRequestAds.value)
        verify(exactly = 1) { MobileAds.initialize(context) }
    }

    @Test
    fun `지난 실행에서 동의했으면_갱신을 기다리지 않고 광고를 허용한다`() {
        every { consentInformation.canRequestAds() } returns true

        manager.gatherConsent(activity)

        assertTrue(manager.canRequestAds.value)
    }

    @Test
    fun `동의 정보 갱신에 실패하고 지난 동의도 없으면_광고를 허용하지 않는다`() {
        manager.gatherConsent(activity)

        onUpdateFailed.captured.onConsentInfoUpdateFailure(FormError(1, "failed"))

        assertFalse(manager.canRequestAds.value)
    }

    @Test
    fun `동의 변경 버튼이 필요한 지역이면_버튼을 보여주고 창을 연다`() {
        every { consentInformation.privacyOptionsRequirementStatus } returns
            PrivacyOptionsRequirementStatus.REQUIRED

        manager.gatherConsent(activity)
        manager.showPrivacyOptions(activity)

        assertTrue(manager.isPrivacyOptionsRequired.value)
        verify { UserMessagingPlatform.showPrivacyOptionsForm(activity, any()) }
    }
}
