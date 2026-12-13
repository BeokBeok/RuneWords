package com.beok.runewords.ranking.domain

import com.beok.runewords.ranking.domain.model.RuneRanking
import kotlinx.coroutines.flow.Flow

internal interface RankingRepository {

    fun fetchRanking(): Flow<RuneRanking>

    class Fake(private val ranking: Flow<RuneRanking>) : RankingRepository {

        override fun fetchRanking(): Flow<RuneRanking> = ranking
    }
}
