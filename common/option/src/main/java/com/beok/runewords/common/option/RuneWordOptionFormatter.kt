package com.beok.runewords.common.option

import com.beok.runewords.common.option.R
import java.math.BigDecimal

/**
 * 옵션 한 줄. [label]과 [value]가 있으면 화면은 이름을 왼쪽, 값을 오른쪽에 둔다.
 * 값이 2개 이상이거나 없는 옵션, 값에 단위 글자가 붙은 옵션은 둘 다 null이고 [text]를 한 줄로 쓴다.
 * [isPerLevel]이면 [value]는 캐릭터 레벨당 계수다.
 * [range]는 굴린 값의 원래 범위다.
 * [valueSpans]는 [text] 안의 수치 위치다.
 */
data class FormattedOptionLine(
    val text: String,
    val isVariable: Boolean,
    val label: String? = null,
    val value: String? = null,
    val isPerLevel: Boolean = false,
    val range: String? = null,
    val valueSpans: List<OptionValueSpan> = emptyList()
)

/** 옵션 문장 안의 수치 위치. 부호와 %를 포함한다. [isVariable]이면 아이템마다 달라지는 수치다. */
data class OptionValueSpan(val range: IntRange, val isVariable: Boolean)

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
        val (text, valueSpans) = formatText(option)
        // 굴린 수치는 원래 범위를 뒤에 붙여 범위 안에서 어느 정도인지 보여 준다.
        val ranges = option.args.filterIsInstance<OptionArg.Rolled>()
            .map { formatRolledRange(it.range) }
        val line = FormattedOptionLine(
            text = text,
            isVariable = option.args.any(OptionArg::isVariable),
            range = ranges.joinToString().ifEmpty { null },
            valueSpans = valueSpans
        )
        return splitLabelValue(option)?.let { (label, value) ->
            line.copy(
                label = label,
                value = value,
                isPerLevel = option.args.single().isPerLevel
            )
        } ?: line
    }

    /** 수치를 표시 문자로 감싸 문장 안의 위치를 찾고, 표시 문자를 지운 문장과 함께 돌려준다. */
    private fun formatText(option: RuneWordOption): Pair<String, List<OptionValueSpan>> {
        val args = option.args.map {
            val mark = when {
                it is OptionArg.SkillName || it is OptionArg.ClassName -> ""
                it.isVariable -> VARIABLE_MARK
                else -> VALUE_MARK
            }
            mark + formatArg(it) + mark
        }
        var text = getString(option.type.templateResID, args.toTypedArray())
        val spans = generateSequence { MARKED_VALUE.find(text) }.map { match ->
            val (sign, mark, number, percent) = match.destructured
            val value = sign + number + percent
            text = text.replaceRange(match.range, value)
            OptionValueSpan(
                range = match.range.first until match.range.first + value.length,
                isVariable = mark == VARIABLE_MARK
            )
        }.toList()
        return text to spans
    }

    /**
     * 값이 하나인 옵션을 이름과 값으로 나눈다. 나눌 수 없으면 null을 돌려준다.
     * 형식 문자열에 표시 문자를 넣어 값 자리를 찾는다. 이름은 필터 칩과 같은 규칙으로 만든다.
     */
    private fun splitLabelValue(option: RuneWordOption): Pair<String, String>? {
        val argText = option.args.singleOrNull()?.let(::formatSplitValue) ?: return null
        val marked = getString(option.type.templateResID, arrayOf(VALUE_MARK))
        // 값에 단위 글자가 붙으면(예: 5초, 15%만큼) 이름만으로는 뜻이 안 통한다.
        val match = VALUE_SLOT.find(marked)?.takeIf { marked.isBoundaryAround(it.range) }
        val label = match?.let { OptionFilterLabel.stripValues(marked.removeRange(it.range)) }
        val value = match?.value?.replace(VALUE_MARK, argText)
        return if (label.isNullOrBlank() || value == null) null else label to value
    }

    /** 레벨 비례 값은 계수만 쓴다. "레벨당"은 화면이 따로 붙인다. */
    private fun formatSplitValue(arg: OptionArg): String? = when (arg) {
        is OptionArg.PerLevel -> arg.factor.toPlainString()
        is OptionArg.PerLevelRange -> formatRange(arg.minFactor, arg.maxFactor)
        is OptionArg.Fixed, is OptionArg.Range, is OptionArg.DamageRange -> formatArg(arg)
        is OptionArg.Rolled -> formatSplitValue(arg.value)
        else -> null
    }

    private fun String.isBoundaryAround(range: IntRange): Boolean =
        isBoundaryAt(range.first - 1) && isBoundaryAt(range.last + 1)

    private fun String.isBoundaryAt(index: Int): Boolean =
        getOrNull(index)?.let { it.isWhitespace() || it in "()" } ?: true

    private val OptionArg.isPerLevel: Boolean
        get() = this is OptionArg.PerLevel ||
            this is OptionArg.PerLevelRange ||
            (this is OptionArg.Rolled && value.isPerLevel)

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

    private companion object {
        const val VALUE_MARK = "\u0000"
        const val VARIABLE_MARK = "\u0001"
        val VALUE_SLOT = Regex("""[+-]?$VALUE_MARK%?""")
        val MARKED_VALUE = Regex("""([+-]?)([$VALUE_MARK$VARIABLE_MARK])(.*?)\2(%?)""")
    }
}

/** 소수점 뒤의 불필요한 0을 지운다. 예: 1.50 -> 1.5, 300.0 -> 300 */
private fun Number.toPlainString(): String =
    BigDecimal(toString()).stripTrailingZeros().toPlainString()
