package com.beok.runewords.combination.data.model

import com.beok.runewords.common.model.GameMode
import com.beok.runewords.combination.domain.model.RuneWords
import com.beok.runewords.common.util.DataToDomainMapper
import kotlinx.serialization.Serializable

@Serializable
internal data class RuneWordsCache(
    val name: String,
    val mode: GameMode = GameMode.ALL,
    val runeCombination: List<String> = emptyList(),
    val type: List<String> = emptyList(),
    val levelLimit: Int = 1
) : DataToDomainMapper<RuneWords> {

    override fun toDomain(): RuneWords = RuneWords(
        name = name,
        mode = mode,
        runeCombination = runeCombination,
        type = type,
        levelLimit = levelLimit
    )

    companion object {
        fun from(runeWords: RuneWords): RuneWordsCache = RuneWordsCache(
            name = runeWords.name,
            mode = runeWords.mode,
            runeCombination = runeWords.runeCombination,
            type = runeWords.type,
            levelLimit = runeWords.levelLimit
        )
    }
}
