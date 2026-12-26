package com.beok.runewords.combination.data.model

import com.beok.runewords.common.model.GameMode
import com.beok.runewords.combination.domain.model.RuneWords
import com.beok.runewords.common.ext.EMPTY
import com.beok.runewords.common.util.DataToDomainMapper

internal data class RuneWordsResponse(
    val name: String = String.EMPTY,
    val mode: String? = null,
    val rune_combination: List<String> = emptyList(),
    val type: List<String> = emptyList(),
    val level_limit: Int = 1
) : DataToDomainMapper<RuneWords> {

    override fun toDomain(): RuneWords = RuneWords(
        name = name,
        mode = GameMode.from(mode),
        runeCombination = rune_combination,
        type = type,
        levelLimit = level_limit
    )
}
