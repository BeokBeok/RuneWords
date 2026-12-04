package com.beok.runewords.detail.presentation.simulation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.option.RuneWordOptionSection
import com.beok.runewords.common.option.roll
import com.beok.runewords.common.resource.iconResourceID
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.detail.R
import com.beok.runewords.detail.presentation.model.RuneWordsItem
import com.beok.runewords.detail.presentation.option.rememberRuneWordsOptionText

private const val UsedRuneAlpha = 0.3f

/**
 * 룬워드 제작 시뮬레이션. 룬을 탭해서 아이템 홈에 순서대로 넣는다.
 * 마지막 룬을 넣었을 때 순서가 맞으면 룬워드를 만들고 범위 수치를 무작위로 정한다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RuneWordsSimulationSheet(info: RuneWordsItem, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        // 홈에 넣은 룬의 runes 인덱스. 같은 룬이 두 번 들어가는 룬워드가 있어 룬 대신 인덱스를 쓴다.
        val socketed = remember(info.name) { mutableStateListOf<Int>() }
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(id = R.string.title_simulation),
                modifier = Modifier.align(Alignment.Center),
                fontSize = 18.sp
            )
            // 버튼을 숨기지 않는다. 시트 크기가 바뀌면 룬 위치가 움직여 다음 탭이 빗나간다.
            IconButton(
                onClick = socketed::clear,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp),
                enabled = socketed.isNotEmpty()
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_refresh),
                    contentDescription = stringResource(id = R.string.simulation_reset)
                )
            }
        }
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            RuneWordsSimulation(info = info, socketed = socketed)
        }
    }
}

@Composable
private fun RuneWordsSimulation(info: RuneWordsItem, socketed: SnapshotStateList<Int>) {
    val runes = info.runeCombination
    val insert = { index: Int -> if (index !in socketed && socketed.size < runes.size) socketed.add(index) }
    val isComplete = runes.isNotEmpty() && socketed.size == runes.size
    val isRuneWord = isComplete && socketed.map(runes::get) == runes
    // 아이템 종류마다 옵션이 다른 룬워드(영혼 등)는 구역 하나를 골라 제작한다.
    val sections = info.optionSections
    var sectionIndex by rememberSaveable(info.name) { mutableIntStateOf(0) }
    // 고른 아이템 종류는 칩에 이미 보이므로 결과에서는 구역 제목을 뺀다.
    val craftSections = (if (sections.size > 1) listOf(sections[sectionIndex]) else sections)
        .map { it.copy(title = null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.simulation_guide),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        if (sections.size > 1) {
            // 아이템 종류를 바꾸면 "다시 하기"처럼 넣은 룬을 모두 뺀다.
            SectionSelector(sections = sections, selectedIndex = sectionIndex) {
                if (it != sectionIndex) socketed.clear()
                sectionIndex = it
            }
        }
        Row(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(64.dp)
        ) {
            RunePalette(runes = runes, socketed = socketed, onInsert = insert)
            ItemSockets(runes = runes, socketed = socketed)
        }
        SimulationResult(sections = craftSections, isComplete = isComplete, isRuneWord = isRuneWord)
    }
}

@Composable
private fun RunePalette(runes: List<Rune>, socketed: List<Int>, onInsert: (Int) -> Unit) {
    // 위아래 여백은 홈 영역의 테두리(2dp)와 안쪽 여백(16dp)을 더한 값이다. 룬과 홈의 줄을 맞춘다.
    Column(
        modifier = Modifier.padding(vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        runes.forEachIndexed { index, rune ->
            val isUsed = index in socketed
            Image(
                painter = painterResource(id = rune.iconResourceID),
                contentDescription = stringResource(id = rune.nameResourceID),
                modifier = Modifier
                    .size(48.dp)
                    .alpha(if (isUsed) UsedRuneAlpha else 1f)
                    .clickable(enabled = !isUsed, role = Role.Button) { onInsert(index) }
            )
        }
    }
}

@Composable
private fun ItemSockets(runes: List<Rune>, socketed: List<Int>) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        runes.indices.forEach { socketIndex ->
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                socketed.getOrNull(socketIndex)?.let { runeIndex ->
                    Image(
                        painter = painterResource(id = runes[runeIndex].iconResourceID),
                        contentDescription = stringResource(id = runes[runeIndex].nameResourceID),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SimulationResult(
    sections: List<RuneWordOptionSection>,
    isComplete: Boolean,
    isRuneWord: Boolean
) {
    if (isRuneWord) {
        // 룬워드가 새로 만들어지거나 아이템 종류가 바뀔 때마다 수치를 다시 정한다.
        val rolledSections = remember(sections) { sections.roll() }
        rememberRuneWordsOptionText(rolledSections)?.let {
            Text(
                text = it,
                modifier = Modifier.padding(top = 16.dp),
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )
        }
    } else if (isComplete) {
        Text(
            text = stringResource(id = R.string.simulation_failed),
            modifier = Modifier.padding(top = 16.dp),
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun SectionSelector(sections: List<RuneWordOptionSection>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .padding(top = 12.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        sections.forEachIndexed { index, section ->
            val title = section.title ?: return@forEachIndexed
            FilterChip(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                label = { Text(text = stringResource(id = title.titleResID)) },
                modifier = Modifier.semantics { role = Role.RadioButton }
            )
        }
    }
}
