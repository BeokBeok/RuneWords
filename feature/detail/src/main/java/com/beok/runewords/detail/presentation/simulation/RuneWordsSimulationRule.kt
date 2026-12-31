package com.beok.runewords.detail.presentation.simulation

import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.option.RuneWordOptionSection

/** 이미 넣은 룬이 아니고 빈 홈이 남아 있을 때만 넣는다. */
internal fun canSocket(index: Int, socketed: List<Int>, runes: List<Rune>): Boolean =
    index !in socketed && socketed.size < runes.size

internal fun isComplete(socketed: List<Int>, runes: List<Rune>): Boolean =
    runes.isNotEmpty() && socketed.size == runes.size

/** 같은 룬이 두 번 들어가는 룬워드가 있어 인덱스가 아니라 룬 순서로 비교한다. */
internal fun isRuneWord(socketed: List<Int>, runes: List<Rune>): Boolean =
    isComplete(socketed, runes) && socketed.map(runes::get) == runes

/** 게임처럼 홈을 배치한다. 화면에 보이는 줄마다, 왼쪽부터 룬이 들어가는 순서(0부터)를 담는다. */
internal fun socketRows(socketCount: Int, isTwoHanded: Boolean): List<List<Int>> = when {
    // 양손 무기의 4소켓은 2x2가 아니라 세로 한 줄이다.
    socketCount == 4 && !isTwoHanded -> listOf(listOf(0, 3), listOf(2, 1))
    socketCount == 5 -> listOf(listOf(1, 4), listOf(0), listOf(3, 2))
    socketCount == 6 -> listOf(listOf(0, 3), listOf(1, 4), listOf(2, 5))
    else -> List(socketCount) { listOf(it) }
}

/** 아이템 종류마다 옵션이 다르면 고른 구역 하나만 쓴다. 고른 종류는 칩에 보이므로 제목은 뺀다. */
internal fun craftSections(
    sections: List<RuneWordOptionSection>,
    selectedIndex: Int
): List<RuneWordOptionSection> {
    val selected = if (sections.size > 1) listOf(sections[selectedIndex]) else sections
    return selected.map { it.copy(title = null) }
}
