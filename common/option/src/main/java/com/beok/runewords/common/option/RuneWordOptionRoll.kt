package com.beok.runewords.common.option

import kotlin.random.Random

/** 레벨 비례 수치는 게임에서 1/8 단위로 저장된다. 예: 1~1.5 -> 1, 1.125, 1.25, 1.375, 1.5 */
private const val PerLevelStep = 8

/** 범위 수치를 범위 안의 값 하나로 정한다. 룬워드 제작 시뮬레이션에서 쓴다. */
fun List<RuneWordOptionSection>.roll(random: Random = Random): List<RuneWordOptionSection> =
    map { section ->
        section.copy(
            options = section.options.map {
                it.copy(args = it.args.map { arg -> arg.roll(random) })
            }
        )
    }

private fun OptionArg.roll(random: Random): OptionArg = when (this) {
    is OptionArg.Range -> {
        val value = random.nextInt(min.toInt(), max.toInt() + 1)
        OptionArg.Rolled(OptionArg.Fixed(value), range = this)
    }
    is OptionArg.PerLevelRange -> {
        val step = random.nextInt(
            (minFactor.toDouble() * PerLevelStep).toInt(),
            (maxFactor.toDouble() * PerLevelStep).toInt() + 1
        )
        OptionArg.Rolled(OptionArg.PerLevel(step.toDouble() / PerLevelStep), range = this)
    }
    else -> this
}
