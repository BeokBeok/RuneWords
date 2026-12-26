package com.beok.runewords.combination.presentation.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.beok.runewords.common.model.GameMode
import com.beok.runewords.common.model.Rune

@Immutable
internal data class RuneWordsItem(
    val name: String,
    @StringRes val nameResourceID: Int,
    val mode: GameMode,
    val runeCombination: List<Rune> = emptyList(),
    val typeResourceIDs: List<Int> = emptyList(),
    val levelLimit: Int = 1
)
