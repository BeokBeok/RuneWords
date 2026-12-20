package com.beok.runewords.ranking.presentation

import android.content.Context
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.test.MainCoroutineTestExtension
import com.beok.runewords.ranking.domain.RankingRepository
import com.beok.runewords.ranking.domain.model.RuneRanking
import com.beok.runewords.ranking.presentation.model.RankChange
import com.beok.runewords.ranking.presentation.model.RankingState
import io.mockk.every
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainCoroutineTestExtension::class)
internal class RankingViewModelTest {

    private val context: Context = mockk {
        every { packageName } returns "com.beok.runewords"
        every { resources } returns mockk {
            every { getIdentifier("enigma", "string", any()) } returns 1
            every { getIdentifier("spirit", "string", any()) } returns 2
            every { getIdentifier("unknown_rune_word", "string", any()) } returns 0
        }
    }

    @Test
    fun `앱이 아는 룬과 룬워드만 순위대로 표시합니다`() = runTest {
        // given
        val viewModel = RankingViewModel(
            rankingRepository = RankingRepository.Fake(
                flowOf(
                    RuneRanking(
                        periodDays = 7,
                        startDate = "2026-11-14",
                        endDate = "2026-11-20",
                        runes = listOf("ber", "unknown_rune", "JAH"),
                        runeWords = listOf("unknown_rune_word", "enigma")
                    )
                )
            ),
            context = context
        )

        // when
        val state = viewModel.rankingState.first {
            it is RankingState.Content
        } as RankingState.Content

        // then
        assertEquals(expected = 7, actual = state.periodDays)
        assertEquals(expected = "11.14", actual = state.startDate)
        assertEquals(expected = listOf(Rune.BER, Rune.JAH), actual = state.runes.map { it.rune })
        assertEquals(expected = listOf("enigma"), actual = state.runeWords.map { it.name })
    }

    @Test
    fun `전주 순위와 비교해_상승 하락 유지를 구분합니다`() = runTest {
        // when
        val state = contentOf(
            runes = listOf("ber", "jah", "ist", "um", "el"),
            previousRunes = listOf("JAH", "unknown_rune", "lo", "IST", "ber", "el", "um"),
            runeWords = listOf("spirit", "enigma"),
            previousRuneWords = listOf("unknown_rune_word", "enigma")
        )

        // then: 앱이 모르는 이름을 뺀 전주 순위는 jah, lo, ist, ber, el, um 입니다.
        assertEquals(
            expected = listOf(
                RankChange.Up(3),
                RankChange.Down(1),
                RankChange.Same,
                RankChange.Up(2),
                RankChange.Same
            ),
            actual = state.runes.map { it.change }
        )
        // 전주에 없던 spirit은 마지막 순위 다음인 2위로 봅니다.
        assertEquals(
            expected = listOf(RankChange.Up(1), RankChange.Down(1)),
            actual = state.runeWords.map { it.change }
        )
    }

    @Test
    fun `전주 데이터가 없는 구역은_변동 없이 표시합니다`() = runTest {
        // when
        val state = contentOf(
            runes = listOf("ber", "jah"),
            previousRunes = emptyList(),
            runeWords = listOf("enigma"),
            previousRuneWords = listOf("spirit")
        )

        // then
        assertEquals(expected = listOf(null, null), actual = state.runes.map { it.change })
        assertEquals(
            expected = listOf(RankChange.Up(1)),
            actual = state.runeWords.map { it.change }
        )
    }

    @Test
    fun `표시할 항목이 없으면 빈 상태입니다`() = runTest {
        // given
        val viewModel = RankingViewModel(
            rankingRepository = RankingRepository.Fake(
                flowOf(
                    RuneRanking(
                        periodDays = 0,
                        startDate = "",
                        endDate = "",
                        runes = emptyList(),
                        runeWords = emptyList()
                    )
                )
            ),
            context = context
        )

        // when
        val state = viewModel.rankingState.first { it == RankingState.Empty }

        // then
        assertEquals(expected = RankingState.Empty, actual = state)
    }

    @Test
    fun `같은 룬이 여러 번 오면_한 번만 표시합니다`() = runTest {
        // given
        val viewModel = RankingViewModel(
            rankingRepository = RankingRepository.Fake(
                flowOf(
                    RuneRanking(
                        periodDays = 7,
                        startDate = "2026-11-14",
                        endDate = "2026-11-20",
                        runes = listOf("ber", "BER", "jah"),
                        runeWords = emptyList()
                    )
                )
            ),
            context = context
        )

        // when
        val state = viewModel.rankingState.first {
            it is RankingState.Content
        } as RankingState.Content

        // then
        assertEquals(expected = listOf(Rune.BER, Rune.JAH), actual = state.runes.map { it.rune })
        assertEquals(expected = "11.20", actual = state.endDate)
    }

    @Test
    fun `랭킹을 불러오지 못하면_실패 상태입니다`() = runTest {
        // given
        val viewModel = RankingViewModel(
            rankingRepository = RankingRepository.Fake(flow { throw IllegalStateException() }),
            context = context
        )
        val states = mutableListOf<RankingState>()

        // when
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.rankingState.collect(states::add)
        }

        // then
        assertEquals(expected = RankingState.Failed, actual = states.last())
    }

    @Test
    fun `랭킹을 기다리는 동안_로딩 상태입니다`() = runTest {
        // given
        val viewModel = RankingViewModel(
            rankingRepository = RankingRepository.Fake(flow { awaitCancellation() }),
            context = context
        )

        // when
        val state = viewModel.rankingState.first { it != RankingState.None }

        // then
        assertEquals(expected = RankingState.Loading, actual = state)
    }

    private suspend fun contentOf(
        runes: List<String>,
        previousRunes: List<String>,
        runeWords: List<String>,
        previousRuneWords: List<String>
    ): RankingState.Content = RankingViewModel(
        rankingRepository = RankingRepository.Fake(
            flowOf(
                RuneRanking(
                    periodDays = 7,
                    startDate = "2026-12-07",
                    endDate = "2026-12-13",
                    runes = runes,
                    runeWords = runeWords,
                    previousRunes = previousRunes,
                    previousRuneWords = previousRuneWords
                )
            )
        ),
        context = context
    ).rankingState.first { it is RankingState.Content } as RankingState.Content
}
