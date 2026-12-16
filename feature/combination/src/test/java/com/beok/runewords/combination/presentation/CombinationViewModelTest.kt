package com.beok.runewords.combination.presentation

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.beok.runewords.combination.domain.RuneWordsRepository
import com.beok.runewords.combination.domain.model.RuneWords
import com.beok.runewords.combination.presentation.mapper.RuneWordsItemMapper
import com.beok.runewords.combination.presentation.model.CombinationState
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.test.MainCoroutineTestExtension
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
internal class CombinationViewModelTest {

    private val context: Context = mockk {
        every { packageName } returns "com.beok.runewords"
        every { resources } returns mockk {
            every { getIdentifier(any(), "string", any()) } returns 1
            every { getStringArray(any()) } returns emptyArray()
        }
    }

    @Test
    fun `룬워드를 불러오면_결과를 표시합니다`() = runTest {
        // given
        val viewModel = viewModel(rune = Rune.ZOD) {
            flowOf(listOf(RuneWords(name = "breath_of_the_dying"), RuneWords(name = "obsession")))
        }

        // when
        val states = collectStates(viewModel)

        // then
        assertEquals(
            expected = listOf("breath_of_the_dying", "obsession"),
            actual = (states.last() as CombinationState.Content).value.map { it.name }
        )
    }

    @Test
    fun `룬워드를 불러오지 못하면_실패 상태입니다`() = runTest {
        // given
        val viewModel = viewModel(rune = Rune.EL) { flow { throw IllegalStateException() } }

        // when
        val states = collectStates(viewModel)

        // then
        assertEquals(
            expected = CombinationState.Failed,
            actual = states.last()
        )
    }

    @Test
    fun `룬워드를 기다리는 동안_로딩 상태입니다`() = runTest {
        // given
        val viewModel = viewModel(rune = Rune.EL) { flow { awaitCancellation() } }

        // when
        val states = collectStates(viewModel)

        // then
        assertEquals(expected = CombinationState.Loading, actual = states.last())
    }

    private fun viewModel(rune: Rune, runeWords: (String) -> Flow<List<RuneWords>>) =
        CombinationViewModel(
            savedStateHandle = SavedStateHandle(mapOf("rune" to rune.name)),
            runeWordsRepository = RuneWordsRepository.Fake(runeWords),
            runeWordsItemMapper = RuneWordsItemMapper(context)
        )

    private fun TestScope.collectStates(viewModel: CombinationViewModel): List<CombinationState> {
        val states = mutableListOf<CombinationState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.combinationState.collect(states::add)
        }
        return states
    }
}
