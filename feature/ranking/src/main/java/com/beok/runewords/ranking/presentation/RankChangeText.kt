package com.beok.runewords.ranking.presentation

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.beok.runewords.ranking.R
import com.beok.runewords.ranking.presentation.model.RankChange

/** 전주 대비 순위 변동. 앱 테마가 흑백이라 색 대신 기호와 숫자로 구분한다. */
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
        maxLines = 1
    )
}

private val ChangeHeight = 20.sp
