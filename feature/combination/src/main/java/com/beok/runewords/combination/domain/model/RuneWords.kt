package com.beok.runewords.combination.domain.model

import com.beok.runewords.common.model.GameMode

internal data class RuneWords(val name: String, val mode: GameMode = GameMode.ALL)
