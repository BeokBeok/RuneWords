package com.beok.runewords.ranking.data.model

import com.beok.runewords.ranking.domain.model.RuneRanking
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

internal class RankingResponseTest {

    @Test
    fun `Remote Config JSON을 랭킹으로 바꿉니다`() {
        // given
        val value = """
            {"periodDays":7,"startDate":"2026-11-14","endDate":"2026-11-20",
            "runes":["ber","jah"],"runeWords":["enigma"],"unknown":1}
        """.trimIndent()

        // when
        val actual = RankingResponse.parse(value).toDomain()

        // then
        assertEquals(
            expected = RuneRanking(
                periodDays = 7,
                startDate = "2026-11-14",
                endDate = "2026-11-20",
                runes = listOf("ber", "jah"),
                runeWords = listOf("enigma")
            ),
            actual = actual
        )
    }

    @Test
    fun `전주 순위가 있으면 함께 바꿉니다`() {
        val value = """
            {"runes":["ber"],
            "previousRunes":["jah","ber"],"previousRuneWords":["spirit"]}
        """.trimIndent()

        val actual = RankingResponse.parse(value).toDomain()

        assertEquals(expected = listOf("jah", "ber"), actual = actual.previousRunes)
        assertEquals(expected = listOf("spirit"), actual = actual.previousRuneWords)
    }

    @Test
    fun `기본값이나 잘못된 JSON이면 빈 랭킹을 돌려줍니다`() {
        val empty = RuneRanking(
            periodDays = 0,
            startDate = "",
            endDate = "",
            runes = emptyList(),
            runeWords = emptyList()
        )

        assertEquals(expected = empty, actual = RankingResponse.parse("{}").toDomain())
        assertEquals(expected = empty, actual = RankingResponse.parse("").toDomain())
        assertEquals(expected = empty, actual = RankingResponse.parse("not json").toDomain())
    }
}
