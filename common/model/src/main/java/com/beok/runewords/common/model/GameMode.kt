package com.beok.runewords.common.model

/** 룬워드를 제작할 수 있는 게임 모드. 이름을 Room 캐시에 저장하므로 바꾸면 안 된다. */
enum class GameMode {
    ALL,
    STANDARD,
    LADDER;

    companion object {
        private const val MODE_STANDARD = "standard"
        private const val MODE_LADDER = "ladder"

        /** Firestore의 `mode` 값을 바꾼다. 값이 없으면 두 모드에서 모두 제작할 수 있다. */
        fun from(mode: String?): GameMode = when (mode) {
            MODE_STANDARD -> STANDARD
            MODE_LADDER -> LADDER
            else -> ALL
        }
    }
}
