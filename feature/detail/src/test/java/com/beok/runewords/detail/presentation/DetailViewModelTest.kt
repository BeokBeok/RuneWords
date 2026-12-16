package com.beok.runewords.detail.presentation

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.beok.runewords.common.test.MainCoroutineTestExtension
import com.beok.runewords.detail.domain.RuneWordsDetailRepository
import com.beok.runewords.detail.domain.model.RuneWordsDetail
import com.beok.runewords.detail.presentation.mapper.RuneWordsItemMapper
import com.beok.runewords.detail.presentation.model.DetailState
import io.mockk.every
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainCoroutineTestExtension::class)
internal class DetailViewModelTest {

    private val context: Context = mockk {
        every { packageName } returns "com.beok.runewords"
        every { resources } returns mockk {
            every { getIdentifier(any(), "string", any()) } returns 1
        }
    }

    @Test
    fun `상세 정보를 불러오면_화면 모델로 바꿔 표시합니다`() = runTest {
        // given
        val viewModel = viewModel(runeWordName = "call_to_arms") {
            flowOf(
                RuneWordsDetail(
                    name = "call_to_arms",
                    runeCombination = listOf("amn", "ral", "mal", "ist", "ohm"),
                    type = listOf("all_weapons"),
                    option = "rune_word_call_to_arms_option",
                    levelLimit = 57
                )
            )
        }

        // when
        val states = collectStates(viewModel)

        // then
        val content = states.last() as DetailState.Content
        assertEquals(expected = "call_to_arms", actual = content.value.name)
        assertEquals(expected = 57, actual = content.value.levelLimit)
    }

    @Test
    fun `상세 정보를 불러오지 못하면_실패 상태입니다`() = runTest {
        // given
        val viewModel =
            viewModel(runeWordName = "enigma") { flow { throw IllegalStateException() } }

        // when
        val states = collectStates(viewModel)

        // then
        assertEquals(expected = DetailState.Failed, actual = states.last())
    }

    @Test
    fun `상세 정보를 기다리는 동안_로딩 상태입니다`() = runTest {
        // given
        val viewModel = viewModel(runeWordName = "enigma") { flow { awaitCancellation() } }

        // when
        val states = collectStates(viewModel)

        // then
        assertEquals(expected = DetailState.Loading, actual = states.last())
    }

    private fun viewModel(runeWordName: String, detail: (String) -> Flow<RuneWordsDetail>) =
        DetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf("runeWordName" to runeWordName)),
            runeWordsDetailRepository = RuneWordsDetailRepository.Fake(detail),
            runeWordsItemMapper = RuneWordsItemMapper(context)
        )

    private fun TestScope.collectStates(viewModel: DetailViewModel): List<DetailState> {
        val states = mutableListOf<DetailState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.detailState.collect(states::add)
        }
        return states
    }
}
