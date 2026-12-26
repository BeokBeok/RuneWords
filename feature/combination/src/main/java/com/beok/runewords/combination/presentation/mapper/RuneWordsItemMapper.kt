package com.beok.runewords.combination.presentation.mapper

import android.content.Context
import com.beok.runewords.combination.domain.model.RuneWords
import com.beok.runewords.combination.presentation.model.RuneWordsItem
import com.beok.runewords.common.ext.resourceIDByName
import com.beok.runewords.common.model.Rune
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class RuneWordsItemMapper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /** 낮은 레벨부터 정렬한다. 레벨이 같으면 받은 순서를 유지한다. */
    fun toItems(runeWords: List<RuneWords>): List<RuneWordsItem> = runeWords
        .distinctBy(RuneWords::name)
        .mapNotNull { item ->
            val nameResourceID = context.resourceIDByName(item.name)
            if (nameResourceID < 1) return@mapNotNull null
            RuneWordsItem(
                name = item.name,
                nameResourceID = nameResourceID,
                mode = item.mode,
                runeCombination = item.runeCombination.mapNotNull(Rune::findByName),
                typeResourceIDs = item.type.map(context::resourceIDByName).filter { it > 0 },
                levelLimit = item.levelLimit
            )
        }
        .sortedBy(RuneWordsItem::levelLimit)
}
