package com.beok.runewords.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.beok.runewords.common.resource.R as ResourceR
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class SeasonNotifier @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val channelId = context.getString(R.string.notification_channel_id)

    val isAppAllowed: Boolean get() = manager.areNotificationsEnabled()

    val isChannelBlocked: Boolean
        get() = manager.getNotificationChannel(channelId)?.importance ==
            NotificationManager.IMPORTANCE_NONE

    /** Android 12 이하에는 알림 권한이 없어서 요청할 수 없다. */
    val canRequestPermission: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED

    /** 화면 위 배너로 띄우려고 HIGH로 만든다. 이미 만든 채널의 중요도는 앱이 올릴 수 없다. */
    fun createChannel() {
        manager.createNotificationChannel(
            NotificationChannel(
                channelId,
                context.getString(R.string.notification_season),
                NotificationManager.IMPORTANCE_HIGH
            )
        )
    }

    /** 앱 사용 중에는 FCM이 알림을 띄우지 않으므로, FCM이 띄우는 것과 같은 모양으로 직접 띄운다. */
    fun show(title: String?, body: String?) {
        val openApp = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            ?.let { PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE) }
        manager.notify(
            NOTIFICATION_ID,
            Notification.Builder(context, channelId)
                .setSmallIcon(ResourceR.drawable.ic_notifications)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(Notification.BigTextStyle().bigText(body))
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .build()
        )
    }

    private companion object {
        private const val NOTIFICATION_ID = 1
    }
}
