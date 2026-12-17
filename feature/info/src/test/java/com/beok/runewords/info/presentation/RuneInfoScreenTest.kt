package com.beok.runewords.info.presentation

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.armorResourceID
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.common.resource.shieldResourceID
import com.beok.runewords.common.resource.weaponResourceID
import com.beok.runewords.info.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RuneInfoScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `룬을 소켓에 넣었을 때의 효과를_무기 투구·갑옷 방패 세 줄로 표시한다`() {
        composeRule.setContent { RuneInfoScreen(rune = Rune.EL) }

        // 갑옷과 방패처럼 문구가 같은 효과가 있으므로 문구마다 표시된 개수를 비교한다.
        listOf(Rune.EL.weaponResourceID, Rune.EL.armorResourceID, Rune.EL.shieldResourceID)
            .map(context::getString)
            .groupingBy { it }
            .eachCount()
            .forEach { (text, count) ->
                assertEquals(
                    text,
                    count,
                    composeRule.onAllNodesWithText(text).fetchSemanticsNodes().size
                )
            }
    }

    @Test
    fun `첫 룬은 만들기 줄이 없고_마지막 룬은 다음 룬 줄이 없다`() {
        composeRule.setContent { RuneInfoScreen(rune = Rune.EL) }
        assertEquals(0, countOf(R.string.info_make))
        assertEquals(1, countOf(R.string.info_next_rune))
    }

    @Test
    fun `조드는 다음 룬 줄을 숨긴다`() {
        composeRule.setContent { RuneInfoScreen(rune = Rune.ZOD) }
        assertEquals(0, countOf(R.string.info_next_rune))
        assertEquals(1, countOf(R.string.info_make))
    }

    @Test
    fun `합성식의 다음 룬을 누르면_그 룬을 전달한다`() {
        var clicked: Rune? = null
        composeRule.setContent { RuneInfoScreen(rune = Rune.EL, onRuneClick = { clicked = it }) }

        composeRule.onNodeWithText(
            context.getString(Rune.ELD.nameResourceID)
        ).performScrollTo().performClick()

        assertEquals(Rune.ELD, clicked)
    }

    @Test
    fun `뒤로 버튼을 누르면_onBackClick을 부른다`() {
        var backClicked = false
        composeRule.setContent {
            RuneInfoScreen(rune = Rune.EL, onBackClick = { backClicked = true })
        }

        composeRule.onNodeWithContentDescription(
            context.getString(R.string.info_back)
        ).performClick()

        assertEquals(true, backClicked)
    }

    @Test
    fun `알 수 없는 룬이면_아무것도 그리지 않는다`() {
        composeRule.setContent { RuneInfoScreen(rune = null) }

        assertEquals(0, composeRule.onRoot().fetchSemanticsNode().children.size)
    }

    private fun countOf(textResourceID: Int): Int =
        composeRule.onAllNodesWithText(context.getString(textResourceID)).fetchSemanticsNodes().size
}
