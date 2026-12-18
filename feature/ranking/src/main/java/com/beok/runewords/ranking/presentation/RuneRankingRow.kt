package com.beok.runewords.ranking.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.iconResourceID
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.common.resource.number
import com.beok.runewords.common.resource.tierColor
import com.beok.runewords.ranking.R
import kotlinx.collections.immutable.ImmutableList

/** 룬 순위를 가로 한 줄에 둔다. 칸 폭만 화면에 맞춰 나누고 아이콘 크기는 고정한다. */
@Composable
internal fun RuneRankingRow(runes: ImmutableList<Rune>, onRuneClick: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        runes.forEachIndexed { index, rune ->
            RuneRankingCell(
                rank = index + 1,
                rune = rune,
                onClick = { onRuneClick(rune.name) },
                modifier = Modifier.weight(1f)
            )
        }
        // 5개보다 적으면 빈 칸으로 채워 칸 폭을 유지한다.
        repeat(RuneSlotCount - runes.size) { Box(modifier = Modifier.weight(1f)) }
    }
}

/** 순위는 칸 밖 위에 둔다. 칸 안의 숫자는 홈 격자처럼 룬 번호만 뜻한다. */
@Composable
private fun RuneRankingCell(rank: Int, rune: Rune, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(8.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(id = R.string.ranking_rank, rank),
            modifier = Modifier.padding(bottom = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pressScale(interactionSource)
                .clip(shape)
                .background(rune.tierColor)
                .then(
                    if (rank == 1) {
                        Modifier.border(BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline), shape)
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick
                )
        ) {
            Text(
                text = rune.number.toString(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 4.dp),
                style = MaterialTheme.typography.labelSmall
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = rune.iconResourceID),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = stringResource(id = rune.nameResourceID),
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

private const val RuneSlotCount = 5
