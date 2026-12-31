package com.beok.runewords.detail.presentation.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Stable
import com.beok.runewords.common.ext.EMPTY
import com.beok.runewords.common.model.GameMode
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.option.RuneWordOptionSection

@Stable
internal data class RuneWordsItem(
    val name: String = String.EMPTY,
    @StringRes val nameResourceID: Int = 0,
    val runeCombination: List<Rune> = emptyList(),
    val typeResourceIDs: List<Int> = emptyList(),
    /** 양손 무기에 만드는 룬워드인지 여부. 한손 무기에도 만들 수 있으면 서약만 true다. */
    val isTwoHanded: Boolean = false,
    val optionSections: List<RuneWordOptionSection> = emptyList(),
    val levelLimit: Int = 1,
    val mode: GameMode = GameMode.ALL
) {

    fun isEmpty() = name.isEmpty() && runeCombination.isEmpty() && typeResourceIDs.isEmpty()
}
