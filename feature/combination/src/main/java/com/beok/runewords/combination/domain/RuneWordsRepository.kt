package com.beok.runewords.combination.domain

import com.beok.runewords.combination.domain.model.RuneWords
import kotlinx.coroutines.flow.Flow

internal interface RuneWordsRepository {

    fun searchByRune(rune: String): Flow<List<RuneWords>>

    class Fake(private val runeWords: (rune: String) -> Flow<List<RuneWords>>) :
        RuneWordsRepository {

        override fun searchByRune(rune: String): Flow<List<RuneWords>> = runeWords(rune)
    }
}
