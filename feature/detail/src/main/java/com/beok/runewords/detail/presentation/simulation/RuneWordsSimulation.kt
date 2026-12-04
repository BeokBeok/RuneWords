package com.beok.runewords.detail.presentation.simulation

import android.content.ClipData
import android.content.ClipDescription
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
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
 * 룬워드 제작 시뮬레이션. 룬을 아이템 홈에 순서대로 넣는다.
 * 마지막 룬을 넣었을 때 순서가 맞으면 룬워드를 만들고 범위 수치를 무작위로 정한다.
 * 화면 읽기 사용자는 룬을 두 번 탭해서 넣는다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RuneWordsSimulationSheet(info: RuneWordsItem, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Text(
            text = stringResource(id = R.string.title_simulation),
            modifier = Modifier.fillMaxWidth(),
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            RuneWordsSimulation(info = info)
        }
    }
}

@Composable
private fun RuneWordsSimulation(info: RuneWordsItem) {
    val runes = info.runeCombination
    // 홈에 넣은 룬의 runes 인덱스. 같은 룬이 두 번 들어가는 룬워드가 있어 룬 대신 인덱스를 쓴다.
    val socketed = remember(info.name) { mutableStateListOf<Int>() }
    val insert = { index: Int -> if (index !in socketed && socketed.size < runes.size) socketed.add(index) }
    val dropTarget = remember(info.name) {
        object : DragAndDropTarget {
            override fun onDrop(event: DragAndDropEvent): Boolean {
                val index = event.toAndroidDragEvent().clipData?.getItemAt(0)?.text?.toString()?.toIntOrNull()
                    ?: return false
                insert(index)
                return true
            }
        }
    }
    val isComplete = runes.isNotEmpty() && socketed.size == runes.size
    val isRuneWord = isComplete && socketed.map(runes::get) == runes
    // 아이템 종류마다 옵션이 다른 룬워드(영혼 등)는 구역 하나를 골라 제작한다.
    val sections = info.optionSections
    var sectionIndex by rememberSaveable(info.name) { mutableIntStateOf(0) }
    val craftSections = if (sections.size > 1) listOf(sections[sectionIndex]) else sections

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
            SectionSelector(sections = sections, selectedIndex = sectionIndex, onSelect = { sectionIndex = it })
        }
        RunePalette(runes = runes, socketed = socketed, onInsert = insert)
        ItemSockets(runes = runes, socketed = socketed, dropTarget = dropTarget)
        SimulationResult(info = info, sections = craftSections, isComplete = isComplete, isRuneWord = isRuneWord)
        if (socketed.isNotEmpty()) {
            OutlinedButton(onClick = socketed::clear, modifier = Modifier.padding(top = 16.dp)) {
                Text(text = stringResource(id = R.string.simulation_reset))
            }
        }
    }
}

@Composable
private fun RunePalette(runes: List<Rune>, socketed: List<Int>, onInsert: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.Center
    ) {
        runes.forEachIndexed { index, rune ->
            val isUsed = index in socketed
            Image(
                painter = painterResource(id = rune.iconResourceID),
                contentDescription = stringResource(id = rune.nameResourceID),
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .size(48.dp)
                    .alpha(if (isUsed) UsedRuneAlpha else 1f)
                    .then(
                        if (isUsed) {
                            Modifier
                        } else {
                            // clickable을 같이 쓰면 한쪽이 터치를 가져가서 탭이나 끌기 중 하나가 동작하지 않는다.
                            // 그래서 터치는 끌기만 받고, 화면 읽기 사용자는 semantics 클릭으로 룬을 넣는다.
                            Modifier
                                .dragAndDropSource { _ ->
                                    DragAndDropTransferData(ClipData.newPlainText("rune", index.toString()))
                                }
                                .semantics {
                                    onClick {
                                        onInsert(index)
                                        true
                                    }
                                }
                        }
                    )
            )
        }
    }
}

@Composable
private fun ItemSockets(runes: List<Rune>, socketed: List<Int>, dropTarget: DragAndDropTarget) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .dragAndDropTarget(
                shouldStartDragAndDrop = { it.mimeTypes().contains(ClipDescription.MIMETYPE_TEXT_PLAIN) },
                target = dropTarget
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
    info: RuneWordsItem,
    sections: List<RuneWordOptionSection>,
    isComplete: Boolean,
    isRuneWord: Boolean
) {
    if (isRuneWord) {
        Text(
            text = stringResource(id = info.nameResourceID),
            modifier = Modifier.padding(top = 16.dp),
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.primary
        )
        // 룬워드가 새로 만들어지거나 아이템 종류가 바뀔 때마다 수치를 다시 정한다.
        val rolledSections = remember(sections) { sections.roll() }
        rememberRuneWordsOptionText(rolledSections)?.let {
            Text(
                text = it,
                modifier = Modifier.padding(top = 8.dp),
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
