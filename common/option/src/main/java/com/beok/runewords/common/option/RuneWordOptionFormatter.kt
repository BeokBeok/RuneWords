package com.beok.runewords.common.option

import com.beok.runewords.common.option.R
import java.math.BigDecimal

data class FormattedOptionLine(val text: String, val isVariable: Boolean)

data class FormattedOptionSection(val title: String?, val lines: List<FormattedOptionLine>)

/**
 * 옵션 형식과 인자를 표시 문자열로 바꾼다.
 *
 * [getString]은 문자열 리소스 ID와 format 인자를 받아 현재 언어의 문자열을 돌려준다.
 * 화면에서는 `Resources.getString`을 넘긴다.
 */
class RuneWordOptionFormatter(private val getString: (resID: Int, args: Array<out Any>) -> String) {

    fun format(sections: List<RuneWordOptionSection>): List<FormattedOptionSection> =
        sections.map { section ->
            FormattedOptionSection(
                title = section.title?.let { getString(it.titleResID, emptyArray()) },
                lines = section.options.map(::formatOption)
            )
        }

    private fun formatOption(option: RuneWordOption): FormattedOptionLine {
        val text = getString(option.type.templateResID, option.args.map(::formatArg).toTypedArray())
        // 굴린 수치는 원래 범위를 뒤에 붙여 범위 안에서 어느 정도인지 보여 준다.
        val ranges = option.args.filterIsInstance<OptionArg.Rolled>().map {
            formatRolledRange(it.range)
        }
        return FormattedOptionLine(
            text = if (ranges.isEmpty()) {
                text
            } else {
                getString(R.string.option_rolled_range, arrayOf(text, ranges.joinToString()))
            },
            isVariable = option.args.any(OptionArg::isVariable)
        )
    }

    private fun formatRolledRange(range: OptionArg): String = when (range) {
        is OptionArg.Range -> formatRange(range.min, range.max)
        is OptionArg.PerLevelRange -> formatRange(range.minFactor, range.maxFactor)
        else -> formatArg(range)
    }

    private fun formatArg(arg: OptionArg): String = when (arg) {
        is OptionArg.Fixed -> arg.value.toPlainString()
        is OptionArg.Range -> formatRange(arg.min, arg.max)
        is OptionArg.DamageRange -> formatRange(arg.min, arg.max)
        is OptionArg.PerLevel -> getString(
            R.string.option_value_per_level,
            arrayOf(arg.factor.toPlainString())
        )
        is OptionArg.PerLevelRange -> getString(
            R.string.option_value_per_level_range,
            arrayOf(arg.minFactor.toPlainString(), arg.maxFactor.toPlainString())
        )
        is OptionArg.Rolled -> formatArg(arg.value)
        is OptionArg.SkillName -> getString(arg.skill.nameResID, emptyArray())
        is OptionArg.ClassName -> getString(arg.characterClass.nameResID, emptyArray())
    }

    private fun formatRange(min: Number, max: Number): String = getString(
        R.string.option_value_range,
        arrayOf(min.toPlainString(), max.toPlainString())
    )

    /** 소수점 뒤의 불필요한 0을 지운다. 예: 1.50 -> 1.5, 300.0 -> 300 */
    private fun Number.toPlainString(): String =
        BigDecimal(toString()).stripTrailingZeros().toPlainString()
}
