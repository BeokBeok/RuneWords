package com.beok.runewords.combination.presentation.filter

import android.content.Context
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.combination.R
import com.beok.runewords.common.option.OptionType
import com.beok.runewords.common.option.RuneWordOption
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class OptionFilterSheetTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val applied = mutableListOf<Pair<Set<String>, Int>>()

    @Before
    fun setUp() {
        val filter = OptionFilter(
            optionsByRuneWord = mapOf(
                "spirit" to
                    listOf(
                        RuneWordOption(OptionType.LIFE),
                        RuneWordOption(OptionType.ENHANCED_DAMAGE)
                    ),
                "insight" to listOf(RuneWordOption(OptionType.LIFE)),
                "enigma" to listOf(RuneWordOption(OptionType.FASTER_RUN_WALK))
            ),
            labelOf = OptionType::name
        )
        composeRule.setContent {
            OptionFilterSheet(
                filter = filter,
                initialKeys = emptySet(),
                onApply = { keys, count -> applied += keys to count },
                onDismiss = {}
            )
        }
    }

    @Test
    fun `칩을 고르고 적용하면_고른 key와 결과 수를 전달한다`() {
        chip(OptionType.LIFE, count = 2).performClick()

        composeRule.onNodeWithText(
            context.getString(R.string.option_filter_apply, 2)
        ).performClick()

        assertEquals(listOf(setOf(OptionType.LIFE.name) to 2), applied)
    }

    @Test
    fun `함께 고르면 결과가 없는 칩은_누를 수 없다`() {
        chip(OptionType.ENHANCED_DAMAGE, count = 1).performClick()

        chip(OptionType.FASTER_RUN_WALK, count = 1).assertIsNotEnabled()
        chip(OptionType.LIFE, count = 2).assertIsEnabled()
    }

    @Test
    fun `초기화를 누르면_고른 칩을 모두 해제한다`() {
        chip(OptionType.LIFE, count = 2).performClick()

        composeRule.onNodeWithText(context.getString(R.string.option_filter_reset)).performClick()

        composeRule.onNodeWithText(
            context.getString(R.string.option_filter_hint_empty)
        ).assertExists()
        composeRule.onNodeWithText(
            context.getString(R.string.option_filter_apply, 3)
        ).assertExists()
    }

    private fun chip(type: OptionType, count: Int) =
        composeRule.onNodeWithText(context.getString(R.string.option_filter_chip, type.name, count))
}
