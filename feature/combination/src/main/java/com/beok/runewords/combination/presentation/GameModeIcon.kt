package com.beok.runewords.combination.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.beok.runewords.combination.R
import com.beok.runewords.common.model.GameMode

/** 한 모드에서만 제작할 수 있는 룬워드의 표시. */
private enum class ExclusiveMode(@DrawableRes val icon: Int, @StringRes val label: Int) {
    LADDER(icon = R.drawable.ic_mode_ladder, label = R.string.ladder_only),
    STANDARD(icon = R.drawable.ic_mode_standard, label = R.string.standard_only)
}

/** 두 모드에서 모두 제작할 수 있으면 아무것도 그리지 않는다. */
@Composable
internal fun GameModeIcon(mode: GameMode) {
    val exclusiveMode = when (mode) {
        GameMode.LADDER -> ExclusiveMode.LADDER
        GameMode.STANDARD -> ExclusiveMode.STANDARD
        GameMode.ALL -> return
    }
    Image(
        painter = painterResource(id = exclusiveMode.icon),
        contentDescription = stringResource(id = exclusiveMode.label),
        modifier = Modifier.size(24.dp)
    )
}

@Composable
internal fun GameModeLegend() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
    ) {
        ExclusiveMode.entries.forEach { mode ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = mode.icon),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(id = mode.label),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
