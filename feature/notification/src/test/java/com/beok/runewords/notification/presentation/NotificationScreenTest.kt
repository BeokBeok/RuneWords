package com.beok.runewords.notification.presentation

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.notification.R
import com.beok.runewords.notification.presentation.NotificationContract.Notice
import com.beok.runewords.notification.presentation.NotificationContract.State
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class NotificationScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val switchChanges = mutableListOf<Boolean>()
    private val openedSettings = mutableListOf<Notice>()

    private fun setScreen(state: State) = composeRule.setContent {
        NotificationScreen(
            state = state,
            snackbarHostState = SnackbarHostState(),
            onBackClick = {},
            onSwitchChange = switchChanges::add,
            onOpenSettingsClick = openedSettings::add
        )
    }

    @Test
    fun `스위치를 누르면_켜기를 요청한다`() {
        setScreen(State(isEnabled = false))

        composeRule.onNode(isToggleable()).assertIsOff().performClick()

        assertEquals(listOf(true), switchChanges)
        composeRule.onNodeWithText(context.getString(R.string.notification_open_settings))
            .assertDoesNotExist()
    }

    @Test
    fun `채널만 꺼져 있으면_스위치는 켜져 있고 설정을 열 수 있다`() {
        setScreen(State(isEnabled = true, notice = Notice.ChannelBlocked))

        composeRule.onNode(isToggleable()).assertIsOn()
        composeRule.onNodeWithText(context.getString(R.string.notification_channel_blocked))
            .assertExists()
        composeRule.onNodeWithText(context.getString(R.string.notification_open_settings))
            .performClick()

        assertEquals(listOf(Notice.ChannelBlocked), openedSettings)
    }

    @Test
    fun `제안 카드의 버튼을 누르면_각 동작을 전달한다`() {
        val clicks = mutableListOf<String>()
        composeRule.setContent {
            SeasonSuggestionCard(
                onAcceptClick = { clicks += "accept" },
                onDismissClick = { clicks += "dismiss" }
            )
        }

        composeRule.onNodeWithText(context.getString(R.string.notification_suggestion_accept))
            .performClick()
        composeRule.onNodeWithText(context.getString(R.string.notification_suggestion_dismiss))
            .performClick()

        assertEquals(listOf("accept", "dismiss"), clicks)
    }
}
