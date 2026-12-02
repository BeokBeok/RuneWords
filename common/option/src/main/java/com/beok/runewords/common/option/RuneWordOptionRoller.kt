package com.beok.runewords.common.option

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random

/**
 * 룬워드를 만든 결과.
 *
 * [qualityPercent]는 굴린 수치가 범위 안에서 얼마나 높은지의 평균이다. 0이면 모두 최솟값, 100이면 모두 최댓값이다.
 * 범위 옵션이 없는 룬워드이면 null이다.
 */
data class RolledRuneWordOptions(
    val sections: List<RuneWordOptionSection>,
    val qualityPercent: Int?
)

/**
 * 룬워드의 가변 옵션 수치를 굴린다.
 *
 * - [OptionArg.Range]는 정수 범위이면 정수로, 소수 범위이면 [DECIMAL_STEP] 단위로 굴린다.
 * - [OptionArg.PerLevelRange]는 [DECIMAL_STEP] 단위로 굴린다. 게임은 캐릭터 레벨 비례 수치를 1/8 단위로 저장한다.
 * - 나머지 인자는 그대로 둔다.
 */
class RuneWordOptionRoller(private val random: Random) {

    fun roll(sections: List<RuneWordOptionSection>): RolledRuneWordOptions {
        val ratios = mutableListOf<BigDecimal>()
        val rolledSections = sections.map { section ->
            section.copy(
                options = section.options.map { option ->
                    option.copy(args = option.args.map { arg -> rollArg(arg, ratios) })
                }
            )
        }
        return RolledRuneWordOptions(
            sections = rolledSections,
            qualityPercent = ratios.takeIf { it.isNotEmpty() }?.let(::toPercent)
        )
    }

    private fun rollArg(arg: OptionArg, ratios: MutableList<BigDecimal>): OptionArg = when (arg) {
        is OptionArg.Range -> {
            val rolled = rollNumber(arg.min, arg.max)
            ratios += rolled.ratio
            OptionArg.RolledRange(value = rolled.value, min = arg.min, max = arg.max)
        }
        is OptionArg.PerLevelRange -> {
            val rolled = rollNumber(arg.minFactor, arg.maxFactor, forceDecimal = true)
            ratios += rolled.ratio
            OptionArg.RolledPerLevel(factor = rolled.value, minFactor = arg.minFactor, maxFactor = arg.maxFactor)
        }
        else -> arg
    }

    private fun rollNumber(min: Number, max: Number, forceDecimal: Boolean = false): RolledNumber {
        val low = min.toBigDecimal()
        val high = max.toBigDecimal()
        if (high <= low) return RolledNumber(value = low, ratio = BigDecimal.ONE)
        val step = if (!forceDecimal && low.isInteger() && high.isInteger()) BigDecimal.ONE else DECIMAL_STEP
        val stepCount = (high - low).divide(step, 0, RoundingMode.DOWN).toInt()
        val value = low + step * random.nextInt(from = 0, until = stepCount + 1).toBigDecimal()
        return RolledNumber(
            value = value.stripTrailingZeros(),
            ratio = (value - low).divide(high - low, RATIO_SCALE, RoundingMode.HALF_UP)
        )
    }

    private fun toPercent(ratios: List<BigDecimal>): Int = ratios
        .fold(BigDecimal.ZERO, BigDecimal::add)
        .multiply(HUNDRED)
        .divide(ratios.size.toBigDecimal(), 0, RoundingMode.HALF_UP)
        .toInt()

    private fun Number.toBigDecimal(): BigDecimal = BigDecimal(toString())

    private fun BigDecimal.isInteger(): Boolean = stripTrailingZeros().scale() <= 0

    private class RolledNumber(val value: BigDecimal, val ratio: BigDecimal)

    private companion object {
        val DECIMAL_STEP = BigDecimal("0.125")
        val HUNDRED = BigDecimal(100)
        const val RATIO_SCALE = 4
    }
}
