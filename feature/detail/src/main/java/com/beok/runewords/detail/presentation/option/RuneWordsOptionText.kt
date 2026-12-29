package com.beok.runewords.detail.presentation.option

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beok.runewords.common.option.FormattedOptionLine
import com.beok.runewords.common.option.FormattedOptionSection
import com.beok.runewords.common.option.RuneWordOptionFormatter
import com.beok.runewords.common.option.RuneWordOptionSection
import com.beok.runewords.common.option.VariableOptionColor
import com.beok.runewords.common.option.VariableOptionDarkColor
import com.beok.runewords.common.option.R as OptionR

/**
 * 룬워드 옵션을 구역별 줄 목록으로 만든다. 언어가 바뀌면 다시 만든다.
 */
@Suppress("SpreadOperator")
@Composable
internal fun rememberFormattedOptionSections(
    sections: List<RuneWordOptionSection>
): List<FormattedOptionSection> {
    val configuration = LocalConfiguration.current
    val resources = LocalContext.current.resources
    return remember(sections, configuration) {
        RuneWordOptionFormatter { resID, args ->
            resources.getString(resID, *args)
        }.format(sections)
    }
}

/** 수치가 달라지는 값의 강조 색상. 다크 테마에서는 더 밝은 빨강을 쓴다. */
@Composable
internal fun variableOptionColor(): Color =
    if (isSystemInDarkTheme()) VariableOptionDarkColor else VariableOptionColor

/** 게임 툴팁처럼 가운데 정렬한다. 나눈 옵션은 이름 바로 뒤에 값을 굵게 붙인다. */
@Composable
internal fun OptionRow(line: FormattedOptionLine) {
    val label = line.label
    val value = line.value
    val perLevel = stringResource(id = OptionR.string.option_value_per_level_unit)
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val highlightColor = variableOptionColor()
    val valueStyle = { isVariable: Boolean ->
        SpanStyle(
            color = if (isVariable) highlightColor else Color.Unspecified,
            fontWeight = FontWeight.Bold
        )
    }
    val text = buildAnnotatedString {
        if (label == null || value == null) {
            append(line.text)
            line.valueSpans.forEach {
                addStyle(valueStyle(it.isVariable), it.range.first, it.range.last + 1)
            }
        } else {
            append(label)
            append(' ')
            withStyle(valueStyle(line.isVariable)) { append(value) }
            if (line.isPerLevel) {
                withStyle(SpanStyle(color = mutedColor, fontSize = 12.sp)) { append(" $perLevel") }
            }
        }
        // 굴린 값은 원래 범위를 흐리게 붙여 범위 안에서 어느 정도인지 보여 준다.
        line.range?.let { withStyle(SpanStyle(color = mutedColor)) { append(" ($it)") } }
    }
    Text(
        text = text,
        // 한국어가 글자 중간에서 끊기지 않게 어절 단위로 줄바꿈한다. API 33 미만은 무시된다.
        style = MaterialTheme.typography.bodyLarge.copy(lineBreak = LineBreak.Heading),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
}
