package com.beok.runewords.info.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.armorResourceID
import com.beok.runewords.common.resource.gemResourceID
import com.beok.runewords.common.resource.iconResourceID
import com.beok.runewords.common.resource.nameResourceID
import com.beok.runewords.common.resource.number
import com.beok.runewords.common.resource.shieldResourceID
import com.beok.runewords.common.resource.tierColor
import com.beok.runewords.common.resource.weaponResourceID
import com.beok.runewords.info.R
import com.beok.runewords.common.resource.R as ResourceR

@Composable
internal fun RuneInfoScreen(
    rune: Rune?,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onRuneClick: (Rune) -> Unit = {},
    bannerAd: @Composable () -> Unit = {}
) {
    if (rune == null) return

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { RuneInfoTopBar(onBackClick = onBackClick) }
    ) { contentPadding ->
        Column(modifier = Modifier.padding(contentPadding)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                RuneHeader(rune = rune)
                SectionTitle(textResourceID = R.string.info_effect)
                RuneEffects(rune = rune)
                SectionTitle(textResourceID = R.string.info_transmute)
                RuneTransmute(rune = rune, onRuneClick = onRuneClick)
            }
            bannerAd()
        }
    }
}

@Composable
private fun RuneHeader(rune: Rune) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(rune.tierColor)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = rune.iconResourceID),
            contentDescription = null,
            modifier = Modifier.size(56.dp)
        )
        Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(
                text = stringResource(id = rune.nameResourceID),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "#${rune.number}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionTitle(@StringRes textResourceID: Int) {
    Text(
        text = stringResource(id = textResourceID),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 24.dp, bottom = 4.dp)
    )
}

@Composable
private fun RuneEffects(rune: Rune) {
    // 투구와 갑옷은 모든 룬에서 효과가 같아서 한 줄로 합친다.
    RuneEffectRow(ResourceR.drawable.ic_weapon, R.string.title_weapon, rune.weaponResourceID)
    HorizontalDivider()
    RuneEffectRow(ResourceR.drawable.ic_armor, R.string.title_helm_armor, rune.armorResourceID)
    HorizontalDivider()
    RuneEffectRow(ResourceR.drawable.ic_shield, R.string.title_shield, rune.shieldResourceID)
}

@Composable
private fun RuneEffectRow(
    @DrawableRes imageResourceID: Int,
    @StringRes titleResourceID: Int,
    @StringRes messageResourceID: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = imageResourceID),
            contentDescription = null,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = stringResource(id = titleResourceID),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(start = 12.dp)
                .width(88.dp)
        )
        Text(
            text = stringResource(id = messageResourceID),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun RuneTransmute(rune: Rune, onRuneClick: (Rune) -> Unit) {
    val previous = Rune.previous(rune)
    val next = Rune.entries.getOrNull(rune.ordinal + 1)
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (previous != null) {
                RecipeRow(
                    R.string.info_make,
                    from = previous,
                    to = rune,
                    current = rune,
                    onRuneClick
                )
            }
            if (next != null) {
                RecipeRow(
                    R.string.info_next_rune,
                    from = rune,
                    to = next,
                    current = rune,
                    onRuneClick
                )
            }
        }
    }
}

/** [from] 룬 여러 개와 보석을 큐브에 넣으면 [to] 룬이 된다. */
@Composable
private fun RecipeRow(
    @StringRes titleResourceID: Int,
    from: Rune,
    to: Rune,
    current: Rune,
    onRuneClick: (Rune) -> Unit
) {
    Column {
        Text(
            text = stringResource(id = titleResourceID),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            RecipeRune(rune = from, current = current, onRuneClick = onRuneClick)
            Text(text = "×${from.compoundCount}", modifier = Modifier.padding(horizontal = 6.dp))
            from.gemResourceID?.let { gem ->
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Image(
                    painter = painterResource(id = gem),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .size(36.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .size(20.dp)
            )
            RecipeRune(rune = to, current = current, onRuneClick = onRuneClick)
        }
    }
}

/** 홈처럼 등급 색을 깔고, 지금 보는 룬은 테두리로 표시한다. 다른 룬은 눌러서 그 룬 정보로 간다. */
@Composable
private fun RecipeRune(rune: Rune, current: Rune, onRuneClick: (Rune) -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    val modifier = if (rune == current) {
        Modifier.border(width = 1.5.dp, color = MaterialTheme.colorScheme.outline, shape = shape)
    } else {
        Modifier.clickable { onRuneClick(rune) }
    }
    Column(
        modifier = Modifier
            .clip(shape)
            .background(rune.tierColor)
            .then(modifier)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = rune.iconResourceID),
            contentDescription = null,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = stringResource(id = rune.nameResourceID),
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RuneInfoTopBar(onBackClick: () -> Unit) {
    // 룬 이름은 머리 카드에 있으므로 상단 바에는 뒤로 버튼만 둔다.
    TopAppBar(
        title = {},
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(id = R.string.info_back)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}
