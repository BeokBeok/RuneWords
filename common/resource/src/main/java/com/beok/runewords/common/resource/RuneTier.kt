package com.beok.runewords.common.resource

import androidx.compose.ui.graphics.Color
import com.beok.runewords.common.model.Rune

val Rune.number: Int get() = ordinal + 1

/** 디아2 스킨에서 흔히 쓰는 룬 등급 색. 룬 이미지가 묻히지 않도록 반투명으로 깐다. */
val Rune.tierColor: Color
    get() = when (number) {
        in 1..9 -> Color(0xFF9E9E9E)
        in 10..18 -> Color(0xFF4A90E2)
        in 19..24 -> Color(0xFFF2C14E)
        in 25..32 -> Color(0xFFE0483E)
        else -> Color(0xFF9C6ADE)
    }.copy(alpha = 0.3f)
