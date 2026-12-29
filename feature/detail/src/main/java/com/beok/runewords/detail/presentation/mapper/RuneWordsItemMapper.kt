package com.beok.runewords.detail.presentation.mapper

import android.content.Context
import com.beok.runewords.common.ext.resourceIDByName
import com.beok.runewords.common.model.Rune
import com.beok.runewords.detail.domain.model.RuneWordsDetail
import com.beok.runewords.detail.presentation.model.RuneWordsItem
import com.beok.runewords.common.option.RuneWordOptionCatalog
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

// 원거리 무기에는 아마존 활이 들어간다. 도검, 도끼 등은 한손 무기도 있어서 넣지 않는다.
private val TwoHandedTypes = setOf("pole_arm", "spear", "staff", "ranged_weapon")

// 한손 무기에도 만들 수 있지만 주로 양손 무기(발록 블레이드)에 만든다.
private const val OathName = "oath"

internal class RuneWordsItemMapper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun toItem(runeWordsDetail: RuneWordsDetail): RuneWordsItem = RuneWordsItem(
        name = runeWordsDetail.name,
        nameResourceID = context.resourceIDByName(runeWordsDetail.name),
        runeCombination = runeWordsDetail.runeCombination.mapNotNull(Rune::findByName),
        typeResourceIDs = runeWordsDetail.type
            .map(context::resourceIDByName)
            .filter { it > 0 },
        isTwoHanded = runeWordsDetail.name == OathName ||
            runeWordsDetail.type.isNotEmpty() && TwoHandedTypes.containsAll(runeWordsDetail.type),
        optionSections = RuneWordOptionCatalog.find(runeWordsDetail.name).orEmpty(),
        levelLimit = runeWordsDetail.levelLimit,
        mode = runeWordsDetail.mode
    )
}
