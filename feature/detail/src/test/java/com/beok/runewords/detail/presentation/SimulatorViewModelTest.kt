package com.beok.runewords.detail.presentation

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.option.OptionArg
import com.beok.runewords.common.test.MainCoroutineTestExtension
import com.beok.runewords.detail.domain.RuneWordsDetailRepository
import com.beok.runewords.detail.domain.model.RuneWordsDetail
import com.beok.runewords.detail.presentation.mapper.RuneWordsItemMapper
import com.beok.runewords.detail.presentation.model.CraftResult
import com.beok.runewords.detail.presentation.model.SimulatorState
import io.mockk.every
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainCoroutineTestExtension::class)
internal class SimulatorViewModelTest {

    private val repository = object : RuneWordsDetailRepository {
        override fun fetchInfo(name: String): Flow<RuneWordsDetail> = flowOf(
            RuneWordsDetail(
                name = "eternity",
                runeCombination = listOf("amn", "ber", "ist", "sol", "sur"),
                type = listOf("melee_weapons"),
                option = "",
                levelLimit = 63
            )
        )
    }
    private val context: Context = mockk {
        every { packageName } returns "com.beok.runewords"
        every { resources } returns mockk {
            every { getIdentifier(any(), "string", any()) } returns 1
        }
    }
    private val viewModel by lazy {
        SimulatorViewModel(
            savedStateHandle = SavedStateHandle(mapOf("runeWordName" to "eternity")),
            runeWordsDetailRepository = repository,
            runeWordsItemMapper = RuneWordsItemMapper(context)
        )
    }
    private val recipe = listOf(Rune.AMN, Rune.BER, Rune.IST, Rune.SOL, Rune.SUR)

    @Test
    fun `룬을 순서대로 모두 넣으면_가변 옵션을 굴려 룬워드를 만든다`() = runTest {
        // given
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.simulatorState.collect {} }

        // when
        recipe.forEach(viewModel::insertRune)

        // then
        val content = assertIs<SimulatorState.Content>(viewModel.simulatorState.value)
        assertEquals(expected = recipe, actual = content.socketedRunes)
        val result = assertIs<CraftResult.Success>(content.result)
        val rolledArgs = result.options.sections.flatMap { it.options }.flatMap { it.args }
        assertTrue(rolledArgs.none { it is OptionArg.Range })
        assertTrue(rolledArgs.any { it is OptionArg.RolledRange })
    }

    @Test
    fun `소켓이 남아 있으면_결과가 없다`() = runTest {
        // given
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.simulatorState.collect {} }

        // when
        recipe.take(n = 3).forEach(viewModel::insertRune)

        // then
        val content = assertIs<SimulatorState.Content>(viewModel.simulatorState.value)
        assertTrue(content.hasEmptySocket)
        assertEquals(expected = CraftResult.None, actual = content.result)
    }

    @Test
    fun `룬 순서가 다르면_룬워드를 만들지 않는다`() = runTest {
        // given
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.simulatorState.collect {} }

        // when
        recipe.reversed().forEach(viewModel::insertRune)

        // then
        val content = assertIs<SimulatorState.Content>(viewModel.simulatorState.value)
        assertEquals(expected = CraftResult.Failed, actual = content.result)
    }

    @Test
    fun `소켓을 모두 채우면_룬을 더 넣지 않는다`() = runTest {
        // given
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.simulatorState.collect {} }
        recipe.forEach(viewModel::insertRune)

        // when
        viewModel.insertRune(Rune.ZOD)

        // then
        val content = assertIs<SimulatorState.Content>(viewModel.simulatorState.value)
        assertEquals(expected = recipe, actual = content.socketedRunes)
    }

    @Test
    fun `룬을 빼면_빈 소켓으로 돌아간다`() = runTest {
        // given
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.simulatorState.collect {} }
        recipe.forEach(viewModel::insertRune)

        // when
        viewModel.clearSockets()

        // then
        val content = assertIs<SimulatorState.Content>(viewModel.simulatorState.value)
        assertTrue(content.socketedRunes.isEmpty())
        assertEquals(expected = CraftResult.None, actual = content.result)
    }
}
