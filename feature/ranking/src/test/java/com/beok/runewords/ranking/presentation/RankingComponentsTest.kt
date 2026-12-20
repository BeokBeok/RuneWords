package com.beok.runewords.ranking.presentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.animation.AnimatedContent
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.ranking.R
import com.beok.runewords.ranking.presentation.model.RankChange
import com.beok.runewords.ranking.presentation.model.RankingRuneItem
import com.beok.runewords.ranking.presentation.model.RankingRuneWordItem
import com.beok.runewords.ranking.presentation.model.RankingState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

// 순위 아이콘은 Canvas로 그리므로 실제 그리기를 실행한다.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(RobolectricTestRunner::class)
internal class RankingComponentsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `룬 칸을 누르면_룬 이름을 넘기고 1위부터 3위까지 순위 아이콘을 표시한다`() {
        val runes = listOf(Rune.EL, Rune.ZOD, Rune.ELD, Rune.UM, Rune.IST)
            .map { RankingRuneItem(rune = it) }
            .toImmutableList()
        var clicked: String? = null
        composeRule.setContent { RuneRankingRow(runes = runes, onRuneClick = { clicked = it }) }

        (1..3).forEach { rank ->
            composeRule.onNodeWithContentDescription(rank(rank)).assertExists()
        }
        drawScreen()
        composeRule.onNodeWithText(context.getString(Rune.ZOD.nameResourceID)).performClick()

        assertEquals(Rune.ZOD.name, clicked)
    }

    @Test
    fun `룬이 5개보다 적으면_있는 룬만 표시한다`() {
        composeRule.setContent {
            RuneRankingRow(runes = persistentListOf(RankingRuneItem(Rune.EL)), onRuneClick = {})
        }

        composeRule.onNodeWithText(context.getString(Rune.EL.nameResourceID)).assertExists()
        composeRule.onNodeWithContentDescription(rank(2)).assertDoesNotExist()
    }

    @Test
    fun `룬워드 카드를 누르면_룬워드 이름을 넘긴다`() {
        val runeWords = persistentListOf(
            RankingRuneWordItem("Steel", R.string.ranking_title),
            RankingRuneWordItem("Spirit", R.string.ranking_runes),
            RankingRuneWordItem("Malice", R.string.ranking_rune_words),
            RankingRuneWordItem("Breath", R.string.ranking_empty),
            RankingRuneWordItem("Obsession", R.string.ranking_failed)
        )
        var clicked: String? = null
        composeRule.setContent { RuneWordRankingList(runeWords = runeWords, onRuneWordClick = { clicked = it }) }

        composeRule.onNodeWithContentDescription(rank(5)).assertExists()
        drawScreen()
        composeRule.onNodeWithText(context.getString(R.string.ranking_runes)).performClick()

        assertEquals("Spirit", clicked)
    }

    @Test
    fun `룬 순위 변동을_기호로 그리고 접근성 설명으로 읽는다`() {
        val runes = persistentListOf(
            RankingRuneItem(Rune.EL, RankChange.Up(3)),
            RankingRuneItem(Rune.ZOD, RankChange.Down(1)),
            RankingRuneItem(Rune.ELD, RankChange.Same),
            RankingRuneItem(Rune.UM, RankChange.New)
        )
        composeRule.setContent { RuneRankingRow(runes = runes, onRuneClick = {}) }

        listOf(
            context.getString(R.string.ranking_change_up_description, 3),
            context.getString(R.string.ranking_change_down_description, 1),
            context.getString(R.string.ranking_change_same_description),
            context.getString(R.string.ranking_change_new_description)
        ).forEach { composeRule.onNodeWithContentDescription(it).assertExists() }
    }

    @Test
    fun `룬워드 카드는_변동이 있는 항목에만 변동을 표시한다`() {
        val runeWords = persistentListOf(
            RankingRuneWordItem("Steel", R.string.ranking_title, RankChange.New),
            RankingRuneWordItem("Spirit", R.string.ranking_runes)
        )
        composeRule.setContent { RuneWordRankingList(runeWords = runeWords, onRuneWordClick = {}) }

        // 변동이 없는 카드까지 표시하면 노드가 2개가 되어 실패한다.
        val new = context.getString(R.string.ranking_change_new_description)
        composeRule.onNodeWithContentDescription(new).assertExists()
    }

    @Test
    fun `상태가 바뀌면_fade through로 새 내용을 표시한다`() {
        var state: RankingState by mutableStateOf(RankingState.Loading)
        composeRule.setContent {
            AnimatedContent(targetState = state, transitionSpec = { rankingFadeThrough() }, label = "test") {
                Text(it::class.simpleName.orEmpty())
            }
        }

        state = RankingState.Failed
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Failed").assertExists()
    }

    /** 왕관과 메달은 그리기 단계에서만 실행되므로 화면을 Bitmap에 직접 그린다. */
    private fun drawScreen() = composeRule.runOnUiThread {
        val view = composeRule.activity.window.decorView
        view.draw(Canvas(Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)))
    }

    private fun rank(rank: Int) = context.getString(R.string.ranking_rank, rank)
}
