package com.beok.runewords.home.presentation

import android.content.Context
import android.os.Bundle
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.home.R
import com.beok.runewords.tracking.LocalTracker
import com.beok.runewords.tracking.Tracking
import com.beok.runewords.tracking.TrackingConstants
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val clickedRunes = mutableListOf<String>()
    private var rankingClickCount = 0
    private var notificationClickCount = 0
    private var privacyOptionsClickCount = 0
    private var isPrivacyOptionsVisible by mutableStateOf(false)
    private var isSuggestionVisible by mutableStateOf(false)
    private val events = mutableListOf<Pair<String, Bundle?>>()

    @Before
    fun setUp() {
        // 첫 실행 툴팁이 떠 있으면 첫 터치가 툴팁을 닫는 데 쓰이므로, 이미 본 상태로 시작한다.
        context.getSharedPreferences("home", Context.MODE_PRIVATE)
            .edit().putBoolean("ranking_tooltip_seen", true).commit()
        composeRule.setContent {
            CompositionLocalProvider(
                LocalTracker provides object : Tracking {
                    override fun logEvent(name: String, bundle: Bundle?) {
                        events += name to bundle
                    }
                }
            ) {
                HomeScreen(
                    onRuneClick = clickedRunes::add,
                    onRankingClick = { rankingClickCount++ },
                    onNotificationClick = { notificationClickCount++ },
                    onPrivacyOptionsClick = { privacyOptionsClickCount++ },
                    isPrivacyOptionsVisible = isPrivacyOptionsVisible,
                    isSuggestionVisible = isSuggestionVisible,
                    suggestionCard = { Text(text = SUGGESTION) }
                )
            }
        }
    }

    @Test
    fun `룬을 누르면_룬 이름을 전달하고 클릭 이벤트를 보낸다`() {
        composeRule.onNodeWithText(context.getString(Rune.EL.nameResourceID)).performClick()

        assertEquals(listOf(Rune.EL.name), clickedRunes)
        assertEquals(TrackingConstants.Rune.CLICK, events.single().first)
        assertEquals(
            Rune.EL.name,
            events.single().second?.getString(TrackingConstants.Params.RUNE_NAME)
        )
    }

    @Test
    fun `랭킹 아이콘을 누르면_랭킹 화면으로 이동한다`() {
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.home_ranking)
        ).performClick()

        assertEquals(1, rankingClickCount)
    }

    @Test
    fun `종 아이콘을 누르면_알림 설정 화면으로 이동한다`() {
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.home_notification)
        ).performClick()

        assertEquals(1, notificationClickCount)
    }

    @Test
    fun `개인정보 아이콘은_필요할 때만 나타나고 누르면 설정을 연다`() {
        val icon = composeRule.onNodeWithContentDescription(
            context.getString(R.string.home_privacy_options)
        )
        icon.assertDoesNotExist()

        isPrivacyOptionsVisible = true
        icon.performClick()

        assertEquals(1, privacyOptionsClickCount)
    }

    @Test
    fun `제안 카드는_보여줄 때만 나타난다`() {
        composeRule.onNodeWithText(SUGGESTION).assertDoesNotExist()

        isSuggestionVisible = true

        composeRule.onNodeWithText(SUGGESTION).assertExists()
    }

    private companion object {
        private const val SUGGESTION = "suggestion"
    }
}
