package com.beok.runewords.detail.presentation

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beok.runewords.common.ext.EMPTY
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.option.RuneWordOptionFormatter
import com.beok.runewords.common.option.RuneWordOptionSection
import com.beok.runewords.common.option.toAnnotatedString
import com.beok.runewords.common.resource.iconResourceID
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.common.view.ContentLoading
import com.beok.runewords.detail.R
import com.beok.runewords.detail.presentation.model.CraftResult
import com.beok.runewords.detail.presentation.model.SimulatorState

/** 게임에서 룬워드 이름을 표시하는 금색 */
private val RuneWordNameColor = Color(0xFFC7B377)
private val SocketSize = 48.dp

@Composable
internal fun SimulatorRoute(
    modifier: Modifier = Modifier,
    viewModel: SimulatorViewModel = hiltViewModel()
) {
    val state by viewModel.simulatorState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            val content = state as? SimulatorState.Content ?: return@Scaffold
            SimulatorTopBar(runeWordsNameResourceID = content.item.nameResourceID)
        }
    ) { contentPadding ->
        Box(modifier = Modifier.padding(contentPadding)) {
            when (val current = state) {
                is SimulatorState.Content -> SimulatorContent(
                    state = current,
                    onInsertRune = viewModel::insertRune,
                    onReroll = viewModel::reroll,
                    onClearSockets = viewModel::clearSockets
                )
                SimulatorState.Loading -> ContentLoading(isLoading = true)
                SimulatorState.Failed -> Unit
            }
        }
    }
}

@Composable
private fun SimulatorContent(
    state: SimulatorState.Content,
    onInsertRune: (Rune) -> Unit,
    onReroll: () -> Unit,
    onClearSockets: () -> Unit
) {
    val dragState = remember { RuneDragState() }
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { overlayOrigin = it.positionInRoot() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SocketedItem(
                state = state,
                isDropTarget = dragState.isOverDropTarget,
                modifier = Modifier.onGloballyPositioned { dragState.dropTargetBounds = it.boundsInRoot() }
            )
            RuneRecipe(recipe = state.item.runeCombination)
            CraftResultContent(
                state = state,
                onReroll = onReroll,
                onClearSockets = onClearSockets
            )
            Headline(title = stringResource(id = R.string.title_simulator_runes))
            Text(
                text = stringResource(id = R.string.simulator_guide),
                modifier = Modifier.padding(vertical = 8.dp),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            RunePalette(
                enabled = state.hasEmptySocket,
                dragState = dragState,
                onInsertRune = onInsertRune
            )
        }
        DraggingRune(dragState = dragState, overlayOrigin = overlayOrigin)
    }
}

@Composable
private fun SocketedItem(
    state: SimulatorState.Content,
    isDropTarget: Boolean,
    modifier: Modifier = Modifier
) {
    val isCrafted = state.result is CraftResult.Success
    val borderColor = when {
        isDropTarget -> MaterialTheme.colorScheme.primary
        isCrafted -> RuneWordNameColor
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(BorderStroke(2.dp, borderColor), RoundedCornerShape(16.dp))
            .padding(vertical = 20.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isCrafted && state.item.nameResourceID > 0) {
                stringResource(id = state.item.nameResourceID)
            } else {
                state.item.typeResourceIDs.map { stringResource(id = it) }.joinToString()
            },
            fontSize = if (isCrafted) 20.sp else 15.sp,
            fontWeight = if (isCrafted) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            color = if (isCrafted) RuneWordNameColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(state.socketCount) { index ->
                Socket(rune = state.socketedRunes.getOrNull(index))
            }
        }
    }
}

@Composable
private fun Socket(rune: Rune?) {
    val scale by animateFloatAsState(
        targetValue = if (rune == null) 0.6f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "socketScale"
    )
    Box(
        modifier = Modifier
            .size(SocketSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (rune == null) return@Box
        Image(
            painter = painterResource(id = rune.iconResourceID),
            contentDescription = stringResource(id = rune.nameResourceID),
            modifier = Modifier
                .size(SocketSize)
                .scale(scale)
        )
    }
}

@Composable
private fun RuneRecipe(recipe: List<Rune>) {
    Text(
        text = stringResource(
            id = R.string.simulator_recipe,
            recipe.map { stringResource(id = it.nameResourceID) }.joinToString(separator = " → ")
        ),
        modifier = Modifier.padding(vertical = 12.dp),
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun CraftResultContent(
    state: SimulatorState.Content,
    onReroll: () -> Unit,
    onClearSockets: () -> Unit
) {
    when (val result = state.result) {
        is CraftResult.Success -> {
            result.options.qualityPercent?.let { quality ->
                Text(
                    text = stringResource(id = R.string.simulator_quality, quality),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = RuneWordNameColor
                )
            }
            RolledOptions(sections = result.options.sections)
        }
        CraftResult.Failed -> Text(
            text = stringResource(id = R.string.simulator_failed),
            modifier = Modifier.padding(vertical = 12.dp),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.error
        )
        CraftResult.None -> Unit
    }
    AnimatedVisibility(
        visible = state.socketedRunes.isNotEmpty(),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Row(
            modifier = Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.result is CraftResult.Success && state.result.options.qualityPercent != null) {
                OutlinedButton(onClick = onReroll) {
                    Text(text = stringResource(id = R.string.simulator_reroll))
                }
            }
            OutlinedButton(onClick = onClearSockets) {
                Text(text = stringResource(id = R.string.simulator_clear_sockets))
            }
        }
    }
}

@Suppress("SpreadOperator")
@Composable
private fun RolledOptions(sections: List<RuneWordOptionSection>) {
    val configuration = LocalConfiguration.current
    val resources = LocalContext.current.resources
    val text: AnnotatedString? = remember(sections, configuration) {
        if (sections.isEmpty()) return@remember null
        RuneWordOptionFormatter { resID, args -> resources.getString(resID, *args) }
            .format(sections)
            .toAnnotatedString()
    }
    text ?: return
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        fontSize = 15.sp,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.primary
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimulatorTopBar(@StringRes runeWordsNameResourceID: Int) {
    val runeWordsName = if (runeWordsNameResourceID > 0) {
        stringResource(id = runeWordsNameResourceID)
    } else {
        String.EMPTY
    }
    TopAppBar(
        title = {
            Text(
                text = stringResource(id = R.string.title_simulator, runeWordsName),
                modifier = Modifier.padding(start = 12.dp),
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun Headline(title: String) {
    Text(
        text = title,
        modifier = Modifier
            .fillMaxWidth()
            .background(color = MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 4.dp),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
