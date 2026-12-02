package com.beok.runewords.detail.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.iconResourceID
import com.beok.runewords.common.resource.nameResourceID
import kotlin.math.roundToInt

private val PaletteRuneSize = 40.dp
private val DraggingRuneSize = 52.dp

/**
 * 끌고 있는 룬과 손가락 위치. 위치는 루트 좌표다.
 * 아이템 영역의 경계도 루트 좌표로 보관한다. 손가락을 떼면 두 값을 비교해서 룬을 넣는다.
 */
@Stable
internal class RuneDragState {
    var draggingRune: Rune? by mutableStateOf(null)
    var pointer: Offset by mutableStateOf(Offset.Zero)
    var dropTargetBounds: Rect by mutableStateOf(Rect.Zero)

    val isOverDropTarget: Boolean get() = draggingRune != null && dropTargetBounds.contains(pointer)

    fun start(rune: Rune, position: Offset) {
        draggingRune = rune
        pointer = position
    }

    fun end(): Rune? = draggingRune
        .takeIf { isOverDropTarget }
        .also { draggingRune = null }

    fun cancel() {
        draggingRune = null
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RunePalette(
    enabled: Boolean,
    dragState: RuneDragState,
    onInsertRune: (Rune) -> Unit
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.4f),
        horizontalArrangement = Arrangement.Center
    ) {
        Rune.all().forEach { rune ->
            PaletteRune(
                rune = rune,
                enabled = enabled,
                dragState = dragState,
                onInsertRune = onInsertRune
            )
        }
    }
}

@Composable
private fun PaletteRune(
    rune: Rune,
    enabled: Boolean,
    dragState: RuneDragState,
    onInsertRune: (Rune) -> Unit
) {
    val currentOnInsertRune by rememberUpdatedState(onInsertRune)
    var origin by remember { mutableStateOf(Offset.Zero) }
    Column(
        modifier = Modifier
            .width(56.dp)
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(rune, enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { dragState.start(rune, origin + it) },
                    onDrag = { change, _ ->
                        change.consume()
                        dragState.pointer = origin + change.position
                    },
                    onDragEnd = { dragState.end()?.let(currentOnInsertRune) },
                    onDragCancel = dragState::cancel
                )
            }
            .clickable(enabled = enabled) { onInsertRune(rune) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = rune.iconResourceID),
            contentDescription = null,
            modifier = Modifier.size(PaletteRuneSize)
        )
        Text(
            text = stringResource(id = rune.nameResourceID),
            fontSize = 11.sp,
            maxLines = 1,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
internal fun DraggingRune(dragState: RuneDragState, overlayOrigin: Offset) {
    val rune = dragState.draggingRune ?: return
    val halfSizePx = with(LocalDensity.current) { DraggingRuneSize.toPx() / 2 }
    Image(
        painter = painterResource(id = rune.iconResourceID),
        contentDescription = null,
        modifier = Modifier
            .offset {
                val position = dragState.pointer - overlayOrigin
                IntOffset(
                    x = (position.x - halfSizePx).roundToInt(),
                    y = (position.y - halfSizePx).roundToInt()
                )
            }
            .size(DraggingRuneSize)
            .alpha(0.85f)
    )
}
