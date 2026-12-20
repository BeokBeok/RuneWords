package com.beok.runewords.ranking.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.beok.runewords.ranking.R
import com.beok.runewords.ranking.presentation.model.RankChange

/** 전주 대비 순위 변동. 상승은 빨강, 하락은 파랑이다. 색을 구분하지 못해도 기호와 숫자로 읽을 수 있다. */
@Composable
internal fun RankChangeText(change: RankChange, modifier: Modifier = Modifier) {
    val text: String
    val description: String
    when (change) {
        is RankChange.Up -> {
            text = stringResource(id = R.string.ranking_change_up, change.steps)
            description = stringResource(id = R.string.ranking_change_up_description, change.steps)
        }

        is RankChange.Down -> {
            text = stringResource(id = R.string.ranking_change_down, change.steps)
            description = stringResource(
                id = R.string.ranking_change_down_description,
                change.steps
            )
        }

        RankChange.Same -> {
            text = stringResource(id = R.string.ranking_change_same)
            description = stringResource(id = R.string.ranking_change_same_description)
        }

        RankChange.New -> {
            text = stringResource(id = R.string.ranking_change_new)
            description = stringResource(id = R.string.ranking_change_new_description)
        }
    }
    // ▲▼는 대체 글꼴로 그려져 줄이 더 높다. 높이를 고정해야 룬 칸들이 같은 높이에 놓인다.
    val height = with(LocalDensity.current) { ChangeHeight.toDp() }
    Text(
        text = text,
        modifier = modifier
            .clearAndSetSemantics { contentDescription = description }
            .height(height)
            .wrapContentHeight(unbounded = true),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = change.color(),
        maxLines = 1
    )
}

/** 작은 글씨라 배경과 4.5:1 이상 대비되도록 테마마다 다른 색을 쓴다. */
@Composable
private fun RankChange.color(): Color {
    val isDark = isSystemInDarkTheme()
    return when (this) {
        is RankChange.Up -> if (isDark) Color(0xFFFF8A80) else Color(0xFFC62828)
        is RankChange.Down -> if (isDark) Color(0xFF82B1FF) else Color(0xFF1565C0)
        RankChange.Same, RankChange.New -> Color.Unspecified
    }
}

private val ChangeHeight = 20.sp
