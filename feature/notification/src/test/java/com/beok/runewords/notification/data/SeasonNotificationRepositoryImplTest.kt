package com.beok.runewords.notification.data

import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.notification.SeasonNotifier
import com.google.firebase.messaging.FirebaseMessaging
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
internal class SeasonNotificationRepositoryImplTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val messaging: FirebaseMessaging = mockk(relaxed = true)

    private fun repository() =
        SeasonNotificationRepositoryImpl(context, messaging, SeasonNotifier(context))

    @Test
    fun `켜면_화면 언어의 토픽을 구독하고 채널을 만든다`() {
        RuntimeEnvironment.setQualifiers("ko")
        val repository = repository()

        repository.enable()

        assertTrue(repository.settings.value.isEnabled)
        verify(exactly = 1) { messaging.subscribeToTopic("ladder_season_ko") }
        val channel = context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel("ladder_season")
        assertEquals("래더 시즌", channel.name)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, channel.importance)
    }

    @Test
    fun `한국어가 아니면_영어 토픽을 구독한다`() {
        RuntimeEnvironment.setQualifiers("de")

        repository().enable()

        verify(exactly = 1) { messaging.subscribeToTopic("ladder_season_en") }
    }

    @Test
    fun `끄면_구독한 토픽을 끊는다`() {
        val repository = repository()
        repository.enable()

        repository.disable()

        assertFalse(repository.settings.value.isEnabled)
        verify(exactly = 1) { messaging.unsubscribeFromTopic("ladder_season_en") }
    }

    @Test
    fun `앱을 다시 시작했을 때 언어가 바뀌었으면_토픽을 바꾼다`() {
        RuntimeEnvironment.setQualifiers("ko")
        repository().enable()
        RuntimeEnvironment.setQualifiers("en")

        repository().syncTopic()

        verifyOrder {
            messaging.subscribeToTopic("ladder_season_ko")
            messaging.unsubscribeFromTopic("ladder_season_ko")
            messaging.subscribeToTopic("ladder_season_en")
        }
    }

    @Test
    fun `언어가 그대로이거나 꺼져 있으면_동기화할 때 요청하지 않는다`() {
        repository().syncTopic()
        repository().enable()
        repository().syncTopic()

        verify(exactly = 1) { messaging.subscribeToTopic(any()) }
        confirmVerified(messaging)
    }

    @Test
    fun `상세를 3번 보면_제안 카드를 보여주고 닫으면 다시 보여주지 않는다`() {
        val repository = repository()
        repeat(2) { repository.recordDetailView() }
        assertFalse(repository.settings.value.isSuggestionVisible)

        repository.recordDetailView()
        assertTrue(repository.settings.value.isSuggestionVisible)

        repository.dismissSuggestion()
        repository.recordDetailView()
        assertFalse(repository().settings.value.isSuggestionVisible)
    }

    @Test
    fun `알림이 켜져 있으면_제안 카드를 보여주지 않는다`() {
        val repository = repository()
        repeat(3) { repository.recordDetailView() }

        repository.enable()

        assertFalse(repository.settings.value.isSuggestionVisible)
    }

    @Test
    fun `권한을 거부한 기록을 저장한다`() {
        assertFalse(repository().hasDeniedPermission)

        repository().recordPermissionDenial()

        assertTrue(repository().hasDeniedPermission)
    }
}
