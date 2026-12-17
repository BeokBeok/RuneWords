package com.beok.runewords.detail.presentation.option

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import com.beok.runewords.common.option.FormattedOptionSection
import com.beok.runewords.common.option.RuneWordOptionFormatter
import com.beok.runewords.common.option.RuneWordOptionSection
import com.beok.runewords.common.option.VariableOptionColor
import com.beok.runewords.common.option.VariableOptionDarkColor
import com.beok.runewords.common.option.toAnnotatedString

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

/**
 * 룬워드 옵션 문구를 만든다. 옵션 정의가 없으면 null을 돌려준다.
 */
@Composable
internal fun rememberRuneWordsOptionText(sections: List<RuneWordOptionSection>): AnnotatedString? {
    val formatted = rememberFormattedOptionSections(sections)
    val variableColor = variableOptionColor()
    return remember(formatted, variableColor) {
        formatted.takeIf { it.isNotEmpty() }?.toAnnotatedString(variableColor)
    }
}

/** 수치가 달라지는 값의 강조 색상. 다크 테마에서는 더 밝은 빨강을 쓴다. */
@Composable
internal fun variableOptionColor(): Color =
    if (isSystemInDarkTheme()) VariableOptionDarkColor else VariableOptionColor
