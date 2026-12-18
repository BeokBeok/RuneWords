package com.beok.runewords.ranking.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.beok.runewords.ranking.presentation.model.RankingRuneWordItem
import kotlinx.collections.immutable.ImmutableList

/** 룬워드 순위는 세로 목록이다. 룬 칸처럼 항목마다 카드를 따로 두어 누를 수 있음을 보인다. */
@Composable
internal fun RuneWordRankingList(
    runeWords: ImmutableList<RankingRuneWordItem>,
    onRuneWordClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        runeWords.forEachIndexed { index, runeWord ->
            RuneWordRankingCard(
                rank = index + 1,
                runeWord = runeWord,
                onClick = { onRuneWordClick(runeWord.name) }
            )
        }
    }
}

@Composable
private fun RuneWordRankingCard(rank: Int, runeWord: RankingRuneWordItem, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = if (rank == 1) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = rank.toString(),
                modifier = Modifier.width(24.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(id = runeWord.nameResourceID),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (rank == 1) FontWeight.Bold else null
            )
        }
    }
}
