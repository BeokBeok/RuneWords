package com.beok.runewords.ranking.presentation.model

import androidx.compose.runtime.Immutable

/** 전주 대비 순위 변동. 전주 데이터가 없으면 이 값 대신 null을 쓴다. */
@Immutable
internal sealed interface RankChange {

    data class Up(val steps: Int) : RankChange

    data class Down(val steps: Int) : RankChange

    data object Same : RankChange

    /** 전주 순위권 밖에서 들어왔다. */
    data object New : RankChange
}

/** [previous]가 비어 있으면 전주 데이터가 없는 것이므로 New가 아니라 null이다. */
internal fun <T> rankChange(item: T, rank: Int, previous: List<T>): RankChange? {
    if (previous.isEmpty()) return null
    val previousRank = previous.indexOf(item) + 1
    return when {
        previousRank == 0 -> RankChange.New
        previousRank > rank -> RankChange.Up(steps = previousRank - rank)
        previousRank < rank -> RankChange.Down(steps = rank - previousRank)
        else -> RankChange.Same
    }
}
