package com.beok.runewords.ranking.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beok.runewords.common.view.ContentLoading
import com.beok.runewords.ranking.R
import com.beok.runewords.ranking.presentation.model.RankingState

// 태블릿과 폴드 펼친 화면에서 룬 칸이 지나치게 넓어지지 않게 한다.
private val MaxContentWidth = 480.dp

@Composable
internal fun RankingScreen(
    bannerAd: @Composable () -> Unit,
    onBackClick: () -> Unit,
    onRuneClick: (String) -> Unit,
    onRuneWordClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RankingViewModel = hiltViewModel()
) {
    val state: RankingState by viewModel.rankingState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { RankingTopBar(onBackClick = onBackClick) }
    ) { contentPadding ->
        Box(modifier = Modifier.padding(contentPadding)) {
            RankingBody(
                state = state,
                bannerAd = bannerAd,
                onRuneClick = onRuneClick,
                onRuneWordClick = onRuneWordClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RankingTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = { Text(text = stringResource(id = R.string.ranking_title)) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = stringResource(id = R.string.ranking_back)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun RankingBody(
    state: RankingState,
    bannerAd: @Composable () -> Unit,
    onRuneClick: (String) -> Unit,
    onRuneWordClick: (String) -> Unit
) {
    AnimatedContent(
        targetState = state,
        transitionSpec = { rankingFadeThrough() },
        contentKey = { it::class },
        label = "rankingBody"
    ) { target ->
        when (target) {
            is RankingState.Content -> Column {
                RankingContent(
                    state = target,
                    onRuneClick = onRuneClick,
                    onRuneWordClick = onRuneWordClick,
                    modifier = Modifier.weight(1f)
                )
                bannerAd()
            }

            RankingState.Loading -> ContentLoading(isLoading = true)
            RankingState.Empty -> RankingMessage(textResID = R.string.ranking_empty)
            RankingState.Failed -> RankingMessage(textResID = R.string.ranking_failed)
            RankingState.None -> Box(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun RankingContent(
    state: RankingState.Content,
    onRuneClick: (String) -> Unit,
    onRuneWordClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = MaxContentWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)
        ) {
            if (state.periodDays > 0) {
                item(key = "period") { PeriodText(state = state) }
            }
            if (state.runes.isNotEmpty()) {
                sectionHeader(titleResID = R.string.ranking_runes)
                item(key = "runes") {
                    RuneRankingRow(runes = state.runes, onRuneClick = onRuneClick)
                }
            }
            if (state.runeWords.isNotEmpty()) {
                sectionHeader(titleResID = R.string.ranking_rune_words)
                item(key = "rune_words") {
                    RuneWordRankingList(
                        runeWords = state.runeWords,
                        onRuneWordClick = onRuneWordClick
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodText(state: RankingState.Content) {
    Text(
        text = if (state.startDate.isNotEmpty() && state.endDate.isNotEmpty()) {
            stringResource(
                id = R.string.ranking_period_with_dates,
                state.startDate,
                state.endDate
            )
        } else {
            stringResource(id = R.string.ranking_period)
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun LazyListScope.sectionHeader(@StringRes titleResID: Int) {
    item(key = titleResID) {
        Text(
            text = stringResource(id = titleResID),
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RankingMessage(@StringRes textResID: Int) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(id = textResID),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
