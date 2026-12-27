package com.beok.runewords.detail.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.os.bundleOf
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beok.runewords.common.model.GameMode
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.option.FormattedOptionSection
import com.beok.runewords.common.resource.iconResourceID
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.common.resource.number
import com.beok.runewords.common.resource.tierColor
import com.beok.runewords.common.view.ContentLoading
import com.beok.runewords.detail.BuildConfig
import com.beok.runewords.detail.R
import com.beok.runewords.detail.presentation.model.DetailState
import com.beok.runewords.detail.presentation.model.RuneWordsItem
import com.beok.runewords.detail.presentation.option.rememberFormattedOptionSections
import com.beok.runewords.detail.presentation.option.OptionRow
import com.beok.runewords.detail.presentation.simulation.RuneWordsSimulationSheet
import com.beok.runewords.tracking.LocalTracker
import com.beok.runewords.tracking.TrackingConstants
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
internal fun DetailRoute(
    canRequestAds: Boolean,
    showReviewWriteForm: () -> Unit,
    onBackClick: () -> Unit,
    onRuneClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel()
) {
    LaunchedEffect(key1 = Unit) {
        showReviewWriteForm()
    }

    val state by viewModel.detailState.collectAsStateWithLifecycle()
    var isSimulationOpen by rememberSaveable { mutableStateOf(false) }
    val runeWords = (state as? DetailState.Content)?.value?.takeUnless(RuneWordsItem::isEmpty)
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            DetailTopBar(
                onBackClick = onBackClick,
                onSimulationClick = { isSimulationOpen = true }.takeIf { runeWords != null }
            )
        }
    ) { contentPadding ->
        Box(modifier = Modifier.padding(contentPadding)) {
            when {
                runeWords != null -> DetailContent(
                    info = runeWords,
                    canRequestAds = canRequestAds,
                    onRuneClick = onRuneClick
                )

                state == DetailState.Loading -> ContentLoading(isLoading = true)
            }
        }
    }
    if (isSimulationOpen && runeWords != null) {
        RuneWordsSimulationSheet(info = runeWords, onDismiss = { isSimulationOpen = false })
    }
}

@Composable
private fun DetailContent(
    info: RuneWordsItem,
    canRequestAds: Boolean,
    onRuneClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            RuneWordsHeader(info = info, onRuneClick = onRuneClick)
            RuneWordsOptions(sections = rememberFormattedOptionSections(info.optionSections))
        }
        if (canRequestAds) BannerAd(modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun BannerAd(modifier: Modifier = Modifier) {
    val deviceCurrentWidth = LocalConfiguration.current.screenWidthDp
    val applicationContext = LocalContext.current.applicationContext
    val adView = remember {
        AdView(applicationContext).apply {
            setAdSize(
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                    applicationContext,
                    deviceCurrentWidth
                )
            )
            adUnitId = applicationContext.getString(
                if (BuildConfig.DEBUG) {
                    com.beok.runewords.common.resource.R.string.test_admob_banner_app_key
                } else {
                    com.beok.runewords.common.resource.R.string.admob_banner_app_key
                }
            )
            @SuppressLint("MissingPermission")
            loadAd(AdRequest.Builder().build())
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { adView },
        onRelease = AdView::destroy
    )
    LifecycleResumeEffect(adView) {
        adView.resume()
        onPauseOrDispose { adView.pause() }
    }
}

/** 이름, 종류와 레벨과 제작 가능 모드 태그, 룬 조합을 한 카드에 모은다. 룬 칸은 홈과 같은 등급 색을 쓴다. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RuneWordsHeader(info: RuneWordsItem, onRuneClick: (String) -> Unit) {
    if (info.nameResourceID > 0) {
        Text(
            text = stringResource(id = info.nameResourceID),
            style = MaterialTheme.typography.headlineSmall
        )
    }
    FlowRow(
        modifier = Modifier.padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        info.typeResourceIDs.forEach { Tag(text = stringResource(id = it)) }
        Tag(text = stringResource(id = R.string.detail_level, info.levelLimit))
        if (info.mode != GameMode.LADDER) {
            Tag(text = stringResource(id = R.string.detail_craftable_standard))
        }
        if (info.mode != GameMode.STANDARD) {
            Tag(text = stringResource(id = R.string.detail_craftable_ladder))
        }
    }
    Row(
        modifier = Modifier
            .padding(vertical = 16.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        info.runeCombination.forEach { RuneCell(rune = it, onRuneClick = onRuneClick) }
    }
}

@Composable
private fun Tag(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun RuneCell(rune: Rune, onRuneClick: (String) -> Unit) {
    val tracking = LocalTracker.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable {
                onRuneClick(rune.name)
                tracking.logEvent(
                    name = TrackingConstants.Rune.CLICK,
                    bundle = bundleOf(TrackingConstants.Params.RUNE_NAME to rune.name)
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(rune.tierColor)
        ) {
            Image(
                painter = painterResource(id = rune.iconResourceID),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
            )
            Text(
                text = rune.number.toString(),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 4.dp)
            )
        }
        Text(
            text = stringResource(id = rune.nameResourceID),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/** 아이템 종류별 구역이 있으면 세그먼트 버튼으로 한 구역만 보여준다. */
@Composable
private fun RuneWordsOptions(sections: List<FormattedOptionSection>) {
    if (sections.isEmpty()) return
    var selectedIndex by rememberSaveable(sections.size) { mutableIntStateOf(0) }
    if (sections.size > 1) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            sections.forEachIndexed { index, section ->
                SegmentedButton(
                    selected = index == selectedIndex,
                    onClick = { selectedIndex = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = sections.size),
                    label = { Text(text = section.title.orEmpty()) }
                )
            }
        }
    }
    // 줄마다 구분선을 긋지 않고 카드 하나 안에서 여백으로 줄을 나눈다.
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            val section = sections.getOrElse(selectedIndex) { sections.first() }
            section.lines.forEach { OptionRow(line = it) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTopBar(onBackClick: () -> Unit, onSimulationClick: (() -> Unit)?) {
    // 룬워드 이름은 머리 카드에 있으므로 상단 바에는 버튼만 둔다.
    TopAppBar(
        title = {},
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = stringResource(id = R.string.detail_back)
                )
            }
        },
        actions = {
            if (onSimulationClick != null) {
                IconButton(onClick = onSimulationClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_casino),
                        contentDescription = stringResource(id = R.string.title_simulation)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}
