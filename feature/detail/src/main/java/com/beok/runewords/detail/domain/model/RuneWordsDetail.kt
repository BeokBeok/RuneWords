package com.beok.runewords.detail.domain.model

import com.beok.runewords.common.model.GameMode

internal data class RuneWordsDetail(
    val name: String,
    val runeCombination: List<String>,
    val type: List<String>,
    val option: String,
    val levelLimit: Int,
    val mode: GameMode = GameMode.ALL
)
