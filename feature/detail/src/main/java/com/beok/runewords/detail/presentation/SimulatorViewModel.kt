package com.beok.runewords.detail.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.beok.runewords.common.model.Result
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.model.asResult
import com.beok.runewords.common.option.RuneWordOptionRoller
import com.beok.runewords.detail.domain.RuneWordsDetailRepository
import com.beok.runewords.detail.presentation.mapper.RuneWordsItemMapper
import com.beok.runewords.detail.presentation.model.CraftResult
import com.beok.runewords.detail.presentation.model.RuneWordsItem
import com.beok.runewords.detail.presentation.model.SimulatorState
import com.beok.runewords.detail.presentation.navigation.Simulator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * 룬워드 제작 시뮬레이터.
 *
 * 룬을 넣으면 다음 빈 소켓에 들어간다. 마지막 소켓을 채우면 룬 순서를 검사한다.
 * 순서가 맞으면 가변 옵션 수치를 굴려 룬워드를 만든다.
 */
@HiltViewModel
internal class SimulatorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    runeWordsDetailRepository: RuneWordsDetailRepository,
    runeWordsItemMapper: RuneWordsItemMapper
) : ViewModel() {

    private val runeWordsName: String = savedStateHandle.toRoute<Simulator>().runeWordName
    private val optionRoller = RuneWordOptionRoller(Random.Default)

    // 소켓을 채우는 동안 원격 동기화로 같은 룬워드가 다시 발행될 수 있다. 그래서 진행 상태를 따로 보관한다.
    private val crafting = MutableStateFlow(Crafting())

    val simulatorState: StateFlow<SimulatorState> = combine(
        runeWordsDetailRepository.fetchInfo(runeWordsName).asResult(),
        crafting
    ) { detailResult, crafting ->
        when (detailResult) {
            is Result.Error -> SimulatorState.Failed
            Result.Loading -> SimulatorState.Loading
            is Result.Success -> {
                val item = runeWordsItemMapper.toItem(detailResult.data)
                if (item.runeCombination.isEmpty()) {
                    SimulatorState.Failed
                } else {
                    SimulatorState.Content(
                        item = item,
                        socketedRunes = crafting.socketedRunes,
                        result = crafting.result
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SimulatorState.Loading
    )

    fun insertRune(rune: Rune) {
        val item = currentItem() ?: return
        val recipe = item.runeCombination
        crafting.update { current ->
            if (current.socketedRunes.size >= recipe.size) return@update current
            val socketedRunes = current.socketedRunes + rune
            Crafting(
                socketedRunes = socketedRunes,
                result = when {
                    socketedRunes.size < recipe.size -> CraftResult.None
                    socketedRunes == recipe -> CraftResult.Success(optionRoller.roll(item.optionSections))
                    else -> CraftResult.Failed
                }
            )
        }
    }

    /** 만든 룬워드의 가변 옵션 수치를 다시 굴린다. */
    fun reroll() {
        val item = currentItem() ?: return
        crafting.update { current ->
            if (current.result !is CraftResult.Success) return@update current
            current.copy(result = CraftResult.Success(optionRoller.roll(item.optionSections)))
        }
    }

    /** 소켓에서 룬을 모두 뺀다. */
    fun clearSockets() {
        crafting.value = Crafting()
    }

    private fun currentItem(): RuneWordsItem? = (simulatorState.value as? SimulatorState.Content)?.item

    private data class Crafting(
        val socketedRunes: List<Rune> = emptyList(),
        val result: CraftResult = CraftResult.None
    )
}
