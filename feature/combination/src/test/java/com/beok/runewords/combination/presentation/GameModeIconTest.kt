package com.beok.runewords.combination.presentation

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.combination.R
import com.beok.runewords.common.model.GameMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class GameModeIconTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val ladderOnly = context.getString(R.string.ladder_only)
    private val standardOnly = context.getString(R.string.standard_only)

    @Test
    fun `래더 전용이면_래더 아이콘을 표시한다`() {
        composeRule.setContent { GameModeIcon(mode = GameMode.LADDER) }

        composeRule.onNodeWithContentDescription(ladderOnly).assertIsDisplayed()
    }

    @Test
    fun `스탠 전용이면_스탠 아이콘을 표시한다`() {
        composeRule.setContent { GameModeIcon(mode = GameMode.STANDARD) }

        composeRule.onNodeWithContentDescription(standardOnly).assertIsDisplayed()
    }

    @Test
    fun `모두 제작 가능하면_아이콘이 없다`() {
        composeRule.setContent { GameModeIcon(mode = GameMode.ALL) }

        composeRule.onAllNodesWithContentDescription(ladderOnly).assertCountEquals(0)
        composeRule.onAllNodesWithContentDescription(standardOnly).assertCountEquals(0)
    }

    @Test
    fun `범례는_두 아이콘의 뜻을 글자로 표시한다`() {
        composeRule.setContent { GameModeLegend() }

        composeRule.onNodeWithText(ladderOnly).assertIsDisplayed()
        composeRule.onNodeWithText(standardOnly).assertIsDisplayed()
    }
}
