package com.beok.runewords.ranking.presentation.model

import androidx.compose.runtime.Immutable

/** 전주 대비 순위 변동. 전주 데이터가 없으면 이 값 대신 null을 쓴다. */
@Immutable
internal sealed interface RankChange {

    data class Up(val steps: Int) : RankChange

    data class Down(val steps: Int) : RankChange

    data object Same : RankChange
}

/**
 * [previous]는 전주의 전체 순위다. 비어 있으면 전주 데이터가 없는 것이므로 null이다.
 * 전주에 클릭이 없던 항목은 전주 마지막 순위의 다음 순위로 본다.
 */
internal fun <T> rankChange(item: T, rank: Int, previous: List<T>): RankChange? {
    if (previous.isEmpty()) return null
    val index = previous.indexOf(item)
    val previousRank = if (index >= 0) index + 1 else previous.size + 1
    return when {
        previousRank > rank -> RankChange.Up(steps = previousRank - rank)
        previousRank < rank -> RankChange.Down(steps = rank - previousRank)
        else -> RankChange.Same
    }
}
