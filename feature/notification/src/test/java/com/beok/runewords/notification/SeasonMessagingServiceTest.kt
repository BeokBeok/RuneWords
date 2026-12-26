package com.beok.runewords.notification

import com.beok.runewords.notification.domain.SeasonNotificationRepository
import com.beok.runewords.notification.domain.SeasonNotificationSettings
import com.google.firebase.messaging.RemoteMessage
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Test

internal class SeasonMessagingServiceTest {

    private val seasonNotifier: SeasonNotifier = mockk(relaxed = true)
    private val message: RemoteMessage = mockk {
        every { notification } returns mockk {
            every { title } returns "제목"
            every { body } returns "본문"
        }
    }

    private fun service(isEnabled: Boolean) = SeasonMessagingService().apply {
        notifier = seasonNotifier
        repository = mockk<SeasonNotificationRepository> {
            every { settings } returns MutableStateFlow(
                SeasonNotificationSettings(isEnabled = isEnabled, isSuggestionVisible = false)
            )
        }
    }

    @Test
    fun `앱 사용 중에 알림이 오면_직접 띄운다`() {
        service(isEnabled = true).onMessageReceived(message)

        verify(exactly = 1) { seasonNotifier.show(title = "제목", body = "본문") }
    }

    @Test
    fun `스위치가 꺼져 있거나 알림 내용이 없으면_띄우지 않는다`() {
        service(isEnabled = false).onMessageReceived(message)
        service(isEnabled = true).onMessageReceived(mockk { every { notification } returns null })

        verify(exactly = 0) { seasonNotifier.show(any(), any()) }
    }
}
