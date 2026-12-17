package com.beok.runewords.common.option

import androidx.compose.ui.text.font.FontWeight
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class OptionAnnotatedStringTest {

    private val sections = listOf(
        FormattedOptionSection(
            title = "Shield",
            lines = listOf(line("+2 all skills"), line("+25-35% FCR", true))
        ),
        FormattedOptionSection(title = null, lines = listOf(line("+22 vitality")))
    )

    @Test
    fun `구역 제목은 굵게 쓰고_구역 사이에 빈 줄을 둔다`() {
        val text = sections.toAnnotatedString()

        assertEquals("Shield\n+2 all skills\n+25-35% FCR\n\n+22 vitality", text.text)
        val bold = text.spanStyles.single { it.item.fontWeight == FontWeight.Bold }
        assertEquals("Shield", text.text.substring(bold.start, bold.end))
    }

    @Test
    fun `변하는 값만_넘긴 색으로 강조한다`() {
        listOf(VariableOptionColor, VariableOptionDarkColor).forEach { color ->
            val text = sections.toAnnotatedString(color)

            val colored = text.spanStyles.single { it.item.color == color }
            assertEquals("+25-35% FCR", text.text.substring(colored.start, colored.end))
        }
    }

    private fun line(text: String, isVariable: Boolean = false) =
        FormattedOptionLine(text, isVariable)
}
