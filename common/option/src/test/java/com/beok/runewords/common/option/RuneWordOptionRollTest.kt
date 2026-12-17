package com.beok.runewords.common.option

import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class RuneWordOptionRollTest {

    @Test
    fun `모든 룬워드의 범위 수치를_범위 안의 값으로 정한다`() {
        val random = Random(seed = 0)
        repeat(50) {
            RuneWordOptionCatalog.runeWordNames.forEach { name ->
                val sections = RuneWordOptionCatalog.find(name).orEmpty()
                val original = sections.flatMap { it.options }.flatMap { it.args }
                val rolled = sections.roll(random).flatMap { it.options }.flatMap { it.args }
                original.zip(rolled).forEach { (before, after) ->
                    when (before) {
                        is OptionArg.Range -> {
                            val rolledValue = (after as OptionArg.Rolled).value
                            val value = (rolledValue as OptionArg.Fixed).value.toInt()
                            assertTrue(
                                value in before.min.toInt()..before.max.toInt(),
                                "$name: $value"
                            )
                        }
                        is OptionArg.PerLevelRange -> {
                            val rolledValue = (after as OptionArg.Rolled).value
                            val factor = (rolledValue as OptionArg.PerLevel).factor.toDouble()
                            val range = before.minFactor.toDouble()..before.maxFactor.toDouble()
                            assertTrue(factor in range, "$name: $factor")
                        }
                        else -> assertEquals(before, after)
                    }
                }
            }
        }
    }

    @Test
    fun `굴린 수치는_강조하고 원래 범위를 뒤에 붙인다`() {
        val sections = listOf(
            RuneWordOptionSection(
                options = listOf(option(OptionType.ENHANCED_DAMAGE, OptionArg.Range(300, 300)))
            )
        )

        val formatter = RuneWordOptionFormatter(XmlStringResources.KO::getString)
        val actual = formatter.format(sections.roll()).single().lines.single()

        assertEquals(
            expected = FormattedOptionLine(
                text = "피해 +300% 증가 (300~300)",
                isVariable = true,
                label = "피해 증가",
                value = "+300%",
                range = "300~300"
            ),
            actual = actual
        )
    }

    @Test
    fun `굴린 레벨 비례 수치는_계수만 값으로 쓴다`() {
        val sections = listOf(
            RuneWordOptionSection(
                options = listOf(option(OptionType.VITALITY, OptionArg.PerLevelRange(0.5, 0.5)))
            )
        )

        val formatter = RuneWordOptionFormatter(XmlStringResources.KO::getString)
        val actual = formatter.format(sections.roll()).single().lines.single()

        assertEquals(expected = "+0.5", actual = actual.value)
        assertEquals(expected = true, actual = actual.isPerLevel)
        assertEquals(expected = "0.5~0.5", actual = actual.range)
    }
}
