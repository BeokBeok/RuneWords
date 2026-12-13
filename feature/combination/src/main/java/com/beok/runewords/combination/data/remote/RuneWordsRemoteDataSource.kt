package com.beok.runewords.combination.data.remote

import com.beok.runewords.combination.data.model.RuneWordsResponse

internal interface RuneWordsRemoteDataSource {

    suspend fun searchByRune(rune: String): List<RuneWordsResponse>
}
