package com.beok.runewords.detail.data.remote

import com.beok.runewords.detail.data.model.RuneWordsDetailResponse

internal interface RuneWordsDetailRemoteDataSource {

    suspend fun fetchInfo(name: String): RuneWordsDetailResponse
}
