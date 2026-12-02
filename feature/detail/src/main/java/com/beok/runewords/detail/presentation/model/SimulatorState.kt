package com.beok.runewords.detail.presentation.model

import androidx.compose.runtime.Immutable
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.option.RolledRuneWordOptions

internal sealed interface SimulatorState {

    data object Loading : SimulatorState

    data object Failed : SimulatorState

    /**
     * [socketedRunes]는 아이템에 넣은 룬이다. 넣은 순서대로 들어 있다.
     * 소켓 수는 [RuneWordsItem.runeCombination]의 크기와 같다.
     */
    @Immutable
    data class Content(
        val item: RuneWordsItem,
        val socketedRunes: List<Rune> = emptyList(),
        val result: CraftResult = CraftResult.None
    ) : SimulatorState {

        val socketCount: Int get() = item.runeCombination.size

        val hasEmptySocket: Boolean get() = socketedRunes.size < socketCount
    }
}

internal sealed interface CraftResult {

    /** 빈 소켓이 남아 있다. */
    data object None : CraftResult

    /** 룬을 순서대로 넣어 룬워드가 만들어졌다. */
    @Immutable
    data class Success(val options: RolledRuneWordOptions) : CraftResult

    /** 소켓을 모두 채웠지만 룬 순서가 맞지 않아 룬워드가 만들어지지 않았다. */
    data object Failed : CraftResult
}
