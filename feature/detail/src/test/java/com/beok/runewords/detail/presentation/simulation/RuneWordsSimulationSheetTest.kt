package com.beok.runewords.detail.presentation.simulation

import android.content.Context
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.option.OptionArg
import com.beok.runewords.common.option.OptionSectionTitle
import com.beok.runewords.common.option.OptionType
import com.beok.runewords.common.option.RuneWordOption
import com.beok.runewords.common.option.RuneWordOptionSection
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.detail.R
import com.beok.runewords.detail.presentation.model.RuneWordsItem
import org.junit.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RuneWordsSimulationSheetTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val runes = listOf(Rune.JAH, Rune.ITH, Rune.BER)

    @Test
    fun `룬을 순서대로 넣으면_룬워드 옵션을 표시한다`() {
        show(sections = listOf(section(OptionType.LIFE, 300)))

        runes.forEach(::tapRune)

        composeRule.onNodeWithText("+300", substring = true).assertExists()
    }

    @Test
    fun `룬을 다른 순서로 모두 넣으면_실패 문구를 표시한다`() {
        show(sections = listOf(section(OptionType.LIFE, 300)))

        listOf(Rune.ITH, Rune.JAH, Rune.BER).forEach(::tapRune)

        composeRule.onNodeWithText(context.getString(R.string.simulation_failed)).assertExists()
    }

    @Test
    fun `다시 하기를 누르면_넣은 룬을 모두 뺀다`() {
        show(sections = listOf(section(OptionType.LIFE, 300)))
        listOf(Rune.ITH, Rune.JAH, Rune.BER).forEach(::tapRune)

        composeRule.onNodeWithContentDescription(
            context.getString(R.string.simulation_reset)
        ).performClick()

        composeRule.onNodeWithText(
            context.getString(R.string.simulation_failed)
        ).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.simulation_reset)
        ).assertIsNotEnabled()
    }

    @Test
    fun `아이템 종류를 고르면_그 종류의 옵션으로 만든다`() {
        show(
            sections = listOf(
                section(OptionType.LIFE, 300, OptionSectionTitle.BODY_ARMOR),
                section(OptionType.LIFE, 100, OptionSectionTitle.WEAPON)
            )
        )

        composeRule.onNodeWithText(
            context.getString(OptionSectionTitle.WEAPON.titleResID)
        ).performClick()
        runes.forEach(::tapRune)

        composeRule.onNodeWithText("+100", substring = true).assertExists()
        composeRule.onNodeWithText("+300", substring = true).assertDoesNotExist()
    }

    private fun show(sections: List<RuneWordOptionSection>) {
        composeRule.setContent {
            RuneWordsSimulationSheet(
                info = RuneWordsItem(
                    name = "enigma",
                    runeCombination = runes,
                    optionSections = sections
                ),
                onDismiss = {}
            )
        }
    }

    // 넣은 룬은 홈에도 같은 설명으로 그려지므로, 왼쪽 목록에 있는 첫 번째 노드를 누른다.
    private fun tapRune(rune: Rune) {
        composeRule.onAllNodesWithContentDescription(
            context.getString(rune.nameResourceID)
        ).onFirst().performClick()
    }

    private fun section(type: OptionType, value: Int, title: OptionSectionTitle? = null) =
        RuneWordOptionSection(
            options = listOf(RuneWordOption(type, listOf(OptionArg.Fixed(value)))),
            title = title
        )
}
