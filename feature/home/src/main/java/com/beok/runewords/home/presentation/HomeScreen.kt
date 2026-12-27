package com.beok.runewords.home.presentation

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.bundleOf
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.R as ResourceR
import com.beok.runewords.common.resource.iconResourceID
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.common.resource.number
import com.beok.runewords.common.resource.tierColor
import com.beok.runewords.common.view.BelowAnchorTooltip
import com.beok.runewords.common.view.rememberBelowAnchorPositionProvider
import com.beok.runewords.common.view.rememberFirstTimeTooltipState
import com.beok.runewords.home.R
import com.beok.runewords.tracking.LocalTracker
import com.beok.runewords.tracking.TrackingConstants

@Composable
internal fun HomeScreen(
    onRuneClick: (String) -> Unit,
    onRankingClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onPrivacyOptionsClick: () -> Unit,
    isPrivacyOptionsVisible: Boolean,
    isSuggestionVisible: Boolean,
    suggestionCard: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            HomeTopBar(
                onRankingClick = onRankingClick,
                onNotificationClick = onNotificationClick,
                onPrivacyOptionsClick = onPrivacyOptionsClick,
                isPrivacyOptionsVisible = isPrivacyOptionsVisible
            )
        }
    ) { contentPadding ->
        HomeContent(
            modifier = Modifier.padding(contentPadding),
            onRuneClick = onRuneClick,
            isSuggestionVisible = isSuggestionVisible,
            suggestionCard = suggestionCard
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    onRankingClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onPrivacyOptionsClick: () -> Unit,
    isPrivacyOptionsVisible: Boolean
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(id = R.string.home_title),
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        },
        actions = {
            // GDPR 적용 지역에서는 동의를 언제든 바꾸거나 철회할 수 있어야 한다.
            if (isPrivacyOptionsVisible) {
                IconButton(onClick = onPrivacyOptionsClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_privacy),
                        contentDescription = stringResource(id = R.string.home_privacy_options),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = onNotificationClick) {
                Icon(
                    painter = painterResource(id = ResourceR.drawable.ic_notifications),
                    contentDescription = stringResource(id = R.string.home_notification),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            RankingAction(onRankingClick = onRankingClick)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

/** 랭킹 아이콘. 처음 한 번은 툴팁을 자동으로 보여준다. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RankingAction(onRankingClick: () -> Unit) {
    TooltipBox(
        positionProvider = rememberBelowAnchorPositionProvider(),
        tooltip = {
            BelowAnchorTooltip(text = stringResource(id = R.string.home_ranking))
        },
        state = rememberFirstTimeTooltipState(
            preferencesName = PreferencesName,
            seenKey = KeyRankingTooltipSeen
        )
    ) {
        IconButton(
            onClick = {
                onRankingClick()
            }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_ranking),
                contentDescription = stringResource(id = R.string.home_ranking),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private const val PreferencesName = "home"
private const val KeyRankingTooltipSeen = "ranking_tooltip_seen"

private const val KeyRecentRunes = "recent_runes"
private const val RecentRuneCount = 3

@Composable
private fun HomeContent(
    modifier: Modifier,
    onRuneClick: (String) -> Unit,
    isSuggestionVisible: Boolean,
    suggestionCard: @Composable () -> Unit
) {
    val tracking = LocalTracker.current
    val context = LocalContext.current
    val preferences =
        remember { context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE) }
    var recentRunes by remember {
        mutableStateOf(
            preferences.getString(KeyRecentRunes, null).orEmpty()
                .split(",")
                .mapNotNull { Rune.findByName(it) }
        )
    }
    val onClick: (Rune) -> Unit = { rune ->
        recentRunes = (listOf(rune) + recentRunes).distinct().take(RecentRuneCount)
        val names = recentRunes.joinToString(",") { it.name }
        preferences.edit().putString(KeyRecentRunes, names).apply()
        onRuneClick(rune.name)
        tracking.logEvent(
            name = TrackingConstants.Rune.CLICK,
            bundle = bundleOf(TrackingConstants.Params.RUNE_NAME to rune.name)
        )
    }
    // 폴드 커버 화면처럼 좁은 화면에서도 5열이 되도록 최소 너비를 작게 둔다.
    LazyVerticalGrid(
        modifier = modifier.fillMaxSize(),
        columns = GridCells.Adaptive(minSize = 64.dp),
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isSuggestionVisible) {
            item(span = { GridItemSpan(maxLineSpan) }) { suggestionCard() }
        }
        if (recentRunes.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                RecentRunes(runes = recentRunes, onClick = onClick)
            }
        }
        items(Rune.all()) { item ->
            RuneItem(
                item = item,
                modifier = Modifier
                    .clip(shape = RoundedCornerShape(size = 12.dp))
                    .clickable { onClick(item) }
            )
        }
    }
}

@Composable
private fun RecentRunes(runes: List<Rune>, onClick: (Rune) -> Unit) {
    Column {
        Text(
            text = stringResource(id = R.string.home_recent_runes),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            runes.forEach { rune ->
                AssistChip(
                    onClick = { onClick(rune) },
                    label = {
                        Text(text = "${rune.number} ${stringResource(id = rune.nameResourceID)}")
                    },
                    leadingIcon = {
                        Image(
                            painter = painterResource(id = rune.iconResourceID),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = rune.tierColor),
                    border = null
                )
            }
        }
    }
}

@Composable
private fun RuneItem(item: Rune, modifier: Modifier) {
    Box(modifier = modifier.background(color = item.tierColor)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = item.iconResourceID),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                contentScale = ContentScale.Crop
            )
            Text(
                text = stringResource(id = item.nameResourceID),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
        Text(
            text = item.number.toString(),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 3.dp, end = 5.dp)
        )
    }
}
