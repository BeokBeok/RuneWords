package com.beok.runewords.detail.domain

import com.beok.runewords.detail.domain.model.RuneWordsDetail
import kotlinx.coroutines.flow.Flow

internal interface RuneWordsDetailRepository {

    fun fetchInfo(name: String): Flow<RuneWordsDetail>

    class Fake(private val detail: (name: String) -> Flow<RuneWordsDetail>) :
        RuneWordsDetailRepository {

        override fun fetchInfo(name: String): Flow<RuneWordsDetail> = detail(name)
    }
}
