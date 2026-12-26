package com.beok.runewords.notification

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
internal class SeasonNotifierTest {

    private val application: Application = ApplicationProvider.getApplicationContext()
    private val manager = application.getSystemService(NotificationManager::class.java)
    private val notifier = SeasonNotifier(application)

    @Test
    fun `Android 13 이상에서 권한이 없을 때만_권한을 요청할 수 있다`() {
        assertTrue(notifier.canRequestPermission)

        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        assertFalse(notifier.canRequestPermission)
    }

    @Test
    @Config(sdk = [32])
    fun `Android 12 이하면_권한을 요청할 수 없다`() {
        assertFalse(notifier.canRequestPermission)
    }

    @Test
    fun `기기 설정에서 앱 알림을 끄면_허용되지 않은 상태다`() {
        shadowOf(manager).setNotificationsEnabled(true)
        assertTrue(notifier.isAppAllowed)

        shadowOf(manager).setNotificationsEnabled(false)

        assertFalse(notifier.isAppAllowed)
    }

    @Test
    fun `채널의 중요도가 없음이면_채널이 막힌 상태다`() {
        assertFalse(notifier.isChannelBlocked)

        manager.createNotificationChannel(
            NotificationChannel("ladder_season", "season", NotificationManager.IMPORTANCE_NONE)
        )

        assertTrue(notifier.isChannelBlocked)
    }

    @Test
    fun `알림을 띄우면_누를 때 앱을 연다`() {
        val launcher = ComponentName(application, "Launcher")
        shadowOf(application.packageManager).run {
            addActivityIfNotPresent(launcher)
            addIntentFilterForActivity(
                launcher,
                IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
            )
        }
        notifier.createChannel()

        notifier.show(title = "제목", body = "본문")

        val notification = shadowOf(manager).allNotifications.single()
        assertEquals("ladder_season", notification.channelId)
        assertEquals("제목", notification.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("본문", notification.extras.getString(Notification.EXTRA_TEXT))
        val intent = shadowOf(notification.contentIntent).savedIntent
        assertEquals(launcher, intent.component)
    }
}
