package com.beok.runewords.combination.presentation

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.combination.R
import com.beok.runewords.combination.presentation.model.RuneWordsItem
import com.beok.runewords.common.model.GameMode
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.nameResourceID
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RuneWordCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val runes = listOf(Rune.MAL, Rune.GUL, Rune.AMN)
    private var clickCount = 0

    @Before
    fun setUp() = composeRule.setContent {
        RuneWordCard(
            item = RuneWordsItem(
                name = "mosaic",
                // 룬워드 이름 리소스는 app 모듈에 있어 이 모듈의 문자열로 대신한다.
                nameResourceID = R.string.option_filter_title,
                mode = GameMode.STANDARD,
                runeCombination = runes,
                typeResourceIDs = listOf(R.string.option_filter_reset),
                levelLimit = 53
            ),
            selectedRune = Rune.AMN,
            tags = listOf("tag"),
            onClick = { clickCount++ }
        )
    }

    @Test
    fun `레벨과 소켓 수와 아이템 종류와 태그를 표시한다`() {
        val sockets = context.getString(R.string.rune_word_sockets, 3)
        val type = context.getString(R.string.option_filter_reset)

        listOf(context.getString(R.string.rune_word_level, 53), "$sockets · $type", "tag")
            .forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun `필요한 룬의 이름을_접근성 설명으로 전달한다`() {
        runes.forEach { rune ->
            composeRule
                .onNode(hasContentDescription(context.getString(rune.nameResourceID)))
                .assertExists()
        }
    }

    @Test
    fun `카드를 누르면_클릭을 전달한다`() {
        composeRule.onNodeWithText("tag").performClick()

        assertEquals(1, clickCount)
    }
}
