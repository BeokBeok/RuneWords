package com.beok.runewords.notification.data

import android.content.Context
import android.content.SharedPreferences
import com.beok.runewords.notification.R
import com.beok.runewords.notification.SeasonNotifier
import com.beok.runewords.notification.domain.SeasonNotificationRepository
import com.beok.runewords.notification.domain.SeasonNotificationSettings
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class SeasonNotificationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val messaging: FirebaseMessaging,
    private val notifier: SeasonNotifier
) : SeasonNotificationRepository {

    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    override val settings: StateFlow<SeasonNotificationSettings> = _settings.asStateFlow()

    override val hasDeniedPermission: Boolean
        get() = preferences.getBoolean(KEY_PERMISSION_DENIED, false)

    override fun enable() {
        edit { putBoolean(KEY_ENABLED, true) }
        syncTopic()
    }

    override fun disable() {
        preferences.getString(KEY_TOPIC, null)?.let(messaging::unsubscribeFromTopic)
        edit { putBoolean(KEY_ENABLED, false).remove(KEY_TOPIC) }
    }

    override fun dismissSuggestion() = edit { putBoolean(KEY_SUGGESTION_DISMISSED, true) }

    override fun recordDetailView() = edit {
        putInt(KEY_DETAIL_VIEW_COUNT, preferences.getInt(KEY_DETAIL_VIEW_COUNT, 0) + 1)
    }

    override fun recordPermissionDenial() = edit { putBoolean(KEY_PERMISSION_DENIED, true) }

    override fun syncTopic() {
        if (!settings.value.isEnabled) return
        // 이미 있는 채널이면 이름만 현재 언어로 바뀐다.
        notifier.createChannel()
        val topic = context.getString(R.string.notification_topic)
        val subscribedTopic = preferences.getString(KEY_TOPIC, null)
        if (topic == subscribedTopic) return
        // 인터넷이 끊겨 있으면 FCM SDK가 요청을 저장했다가 다시 시도하므로 결과를 기다리지 않는다.
        subscribedTopic?.let(messaging::unsubscribeFromTopic)
        messaging.subscribeToTopic(topic)
        edit { putString(KEY_TOPIC, topic) }
    }

    private fun edit(change: SharedPreferences.Editor.() -> Unit) {
        preferences.edit().apply(change).apply()
        _settings.value = readSettings()
    }

    private fun readSettings(): SeasonNotificationSettings {
        val isEnabled = preferences.getBoolean(KEY_ENABLED, false)
        return SeasonNotificationSettings(
            isEnabled = isEnabled,
            isSuggestionVisible = !isEnabled &&
                !preferences.getBoolean(KEY_SUGGESTION_DISMISSED, false) &&
                preferences.getInt(KEY_DETAIL_VIEW_COUNT, 0) >= SUGGESTION_DETAIL_VIEW_COUNT
        )
    }

    private companion object {
        private const val PREFERENCES_NAME = "season_notification"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_TOPIC = "topic"
        private const val KEY_PERMISSION_DENIED = "permission_denied"
        private const val KEY_SUGGESTION_DISMISSED = "suggestion_dismissed"
        private const val KEY_DETAIL_VIEW_COUNT = "detail_view_count"
        private const val SUGGESTION_DETAIL_VIEW_COUNT = 3
    }
}
