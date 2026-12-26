package com.beok.runewords.combination.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.beok.runewords.combination.R
import com.beok.runewords.combination.presentation.model.RuneWordsItem
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.iconResourceID
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.common.resource.tierColor

/** 룬워드를 만드는 데 필요한 룬, 소켓 수, 아이템 종류, 레벨을 카드 하나에 모은다. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RuneWordCard(
    item: RuneWordsItem,
    selectedRune: Rune,
    tags: List<String>,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            RuneWordTitle(item = item)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item.runeCombination.forEach { RuneCell(rune = it, isSelected = it == selectedRune) }
            }
            RuneWordBase(item = item)
            RuneWordTags(tags = tags)
        }
    }
}

@Composable
private fun RuneWordTitle(item: RuneWordsItem) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GameModeIcon(mode = item.mode)
        Text(
            text = stringResource(id = item.nameResourceID),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(id = R.string.rune_word_level, item.levelLimit),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

/** 룬 칸은 홈, 상세와 같은 등급 색을 쓴다. 목록을 연 룬은 테두리로 구분한다. */
@Composable
private fun RuneCell(rune: Rune, isSelected: Boolean) {
    val shape = RoundedCornerShape(6.dp)
    val border = if (isSelected) {
        Modifier.border(width = 1.5.dp, color = MaterialTheme.colorScheme.primary, shape = shape)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .size(32.dp)
            .background(color = rune.tierColor, shape = shape)
            .then(border),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = rune.iconResourceID),
            contentDescription = stringResource(id = rune.nameResourceID),
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun RuneWordBase(item: RuneWordsItem) {
    val sockets = stringResource(id = R.string.rune_word_sockets, item.runeCombination.size)
    val types = item.typeResourceIDs.map { stringResource(id = it) }
    Text(
        text = (listOf(sockets) + types).joinToString(separator = " · "),
        style = MaterialTheme.typography.labelMedium
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RuneWordTags(tags: List<String>) {
    if (tags.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tags.forEach { tag ->
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}
