package com.beok.runewords.notification

import com.beok.runewords.notification.domain.SeasonNotificationRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
internal class SeasonMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var repository: SeasonNotificationRepository

    @Inject
    lateinit var notifier: SeasonNotifier

    override fun onMessageReceived(message: RemoteMessage) {
        val notification = message.notification ?: return
        // 구독을 끊는 요청이 서버에 닿기 전에 온 알림은 띄우지 않는다.
        if (!repository.settings.value.isEnabled) return
        notifier.show(title = notification.title, body = notification.body)
    }
}
