package com.beok.runewords.detail.presentation

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.common.model.GameMode
import com.beok.runewords.detail.R
import com.beok.runewords.detail.presentation.model.RuneWordsItem
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RuneWordsHeaderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `모두 제작 가능하면_라벨을 둘 다 표시한다`() {
        setHeader(mode = GameMode.ALL)

        assertLabelCount(R.string.detail_craftable_standard, count = 1)
        assertLabelCount(R.string.detail_craftable_ladder, count = 1)
    }

    @Test
    fun `스탠다드 전용이면_스탠다드 라벨만 표시한다`() {
        setHeader(mode = GameMode.STANDARD)

        assertLabelCount(R.string.detail_craftable_standard, count = 1)
        assertLabelCount(R.string.detail_craftable_ladder, count = 0)
    }

    @Test
    fun `래더 전용이면_래더 라벨만 표시한다`() {
        setHeader(mode = GameMode.LADDER)

        assertLabelCount(R.string.detail_craftable_standard, count = 0)
        assertLabelCount(R.string.detail_craftable_ladder, count = 1)
    }

    private fun setHeader(mode: GameMode) = composeRule.setContent {
        RuneWordsHeader(info = RuneWordsItem(name = "mosaic", mode = mode), onRuneClick = {})
    }

    private fun assertLabelCount(@StringRes label: Int, count: Int) {
        composeRule.onAllNodesWithText(context.getString(label)).assertCountEquals(count)
    }
}
