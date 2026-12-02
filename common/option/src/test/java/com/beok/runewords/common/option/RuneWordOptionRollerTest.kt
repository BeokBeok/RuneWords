package com.beok.runewords.common.option

import com.beok.runewords.common.option.OptionArg.Fixed
import com.beok.runewords.common.option.OptionArg.PerLevelRange
import com.beok.runewords.common.option.OptionArg.Range
import com.beok.runewords.common.option.OptionArg.RolledPerLevel
import com.beok.runewords.common.option.OptionArg.RolledRange
import com.beok.runewords.common.option.OptionArg.SkillName
import com.beok.runewords.common.option.XmlStringResources.Companion.KO
import java.math.BigDecimal
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class RuneWordOptionRollerTest {

    @Test
    fun `모든 룬워드의 범위 옵션을_범위 안의 수치로 굴린다`() {
        val roller = RuneWordOptionRoller(Random(seed = 0))
        repeat(times = 20) {
            RuneWordOptionCatalog.runeWordNames.forEach { name ->
                val sections = RuneWordOptionCatalog.find(name).orEmpty()

                val rolledArgs = roller.roll(sections).sections
                    .flatMap(RuneWordOptionSection::options)
                    .flatMap(RuneWordOption::args)

                assertTrue(rolledArgs.none { it is Range || it is PerLevelRange }, "$name 에 굴리지 않은 범위가 남았습니다.")
                rolledArgs.filterIsInstance<RolledRange>().forEach {
                    assertTrue(it.value.toBig() in it.min.toBig()..it.max.toBig(), "$name: $it")
                }
                rolledArgs.filterIsInstance<RolledPerLevel>().forEach {
                    assertTrue(it.factor.toBig() in it.minFactor.toBig()..it.maxFactor.toBig(), "$name: $it")
                }
            }
        }
    }

    @Test
    fun `범위가 아닌 인자는_그대로 둔다`() {
        // given
        val sections = listOf(
            RuneWordOptionSection(
                options = listOf(
                    option(OptionType.INCREASED_ATTACK_SPEED, Fixed(30)),
                    option(OptionType.AURA_WHEN_EQUIPPED, Fixed(9), SkillName(Skill.FANATICISM))
                )
            )
        )

        // when
        val actual = RuneWordOptionRoller(Random(seed = 0)).roll(sections)

        // then
        assertEquals(expected = sections, actual = actual.sections)
        assertNull(actual.qualityPercent)
    }

    @Test
    fun `정수 범위는_정수로 굴린다`() {
        // given
        val sections = listOf(RuneWordOptionSection(options = listOf(option(OptionType.ENHANCED_DAMAGE, Range(300, 390)))))

        // when
        val values = (0 until 200).map { seed ->
            val arg = RuneWordOptionRoller(Random(seed)).roll(sections).sections.single().options.single().args.single()
            (arg as RolledRange).value.toBig()
        }

        // then
        assertTrue(values.all { it.stripTrailingZeros().scale() <= 0 })
        assertTrue(values.distinct().size > 1)
    }

    @Test
    fun `캐릭터 레벨 비례 범위는_8분의 1 단위로 굴린다`() {
        // given
        val sections = listOf(RuneWordOptionSection(options = listOf(option(OptionType.LIFE, PerLevelRange(1, 1.5)))))
        val expected = listOf("1", "1.125", "1.25", "1.375", "1.5").map(::BigDecimal)

        // when
        val values = (0 until 200).map { seed ->
            val arg = RuneWordOptionRoller(Random(seed)).roll(sections).sections.single().options.single().args.single()
            (arg as RolledPerLevel).factor.toBig()
        }

        // then
        assertTrue(values.all { value -> expected.any { it.compareTo(value) == 0 } })
    }

    @Test
    fun `최솟값과 최댓값이 같으면_품질은 100이다`() {
        // given
        val sections = listOf(RuneWordOptionSection(options = listOf(option(OptionType.ENHANCED_DAMAGE, Range(40, 40)))))

        // when
        val actual = RuneWordOptionRoller(Random(seed = 0)).roll(sections)

        // then
        assertEquals(expected = 100, actual = actual.qualityPercent)
    }

    @Test
    fun `굴린 수치는_범위 대신 수치 하나로 표시하고 강조한다`() {
        // given
        val sections = listOf(
            RuneWordOptionSection(
                options = listOf(
                    option(OptionType.ENHANCED_DAMAGE, RolledRange(value = 352, min = 300, max = 390)),
                    option(OptionType.LIFE, RolledPerLevel(factor = 1.25, minFactor = 1, maxFactor = 1.5))
                )
            )
        )

        // when
        val actual = RuneWordOptionFormatter(KO::getString).format(sections).single().lines

        // then
        assertEquals(expected = "피해 +352% 증가", actual = actual[0].text)
        assertTrue(actual[1].text.contains("1.25"))
        assertTrue(actual.all(FormattedOptionLine::isVariable))
    }

    private fun Number.toBig(): BigDecimal = BigDecimal(toString())
}
