package com.beok.runewords.ranking.presentation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.beok.runewords.ranking.presentation.model.RankingState

private const val FadeOutMillis = 90
private const val FadeInMillis = 210
private const val ContentInitialScale = 0.96f
private const val PressedScale = 0.96f

/** 로딩에서 내용으로 바뀔 때 Material fade through: 앞 화면이 빨리 사라지고 새 화면이 살짝 커지며 나타난다. */
internal fun AnimatedContentTransitionScope<RankingState>.rankingFadeThrough(): ContentTransform =
    (
        fadeIn(tween(FadeInMillis, delayMillis = FadeOutMillis, easing = LinearOutSlowInEasing)) +
            scaleIn(
                animationSpec = tween(FadeInMillis, delayMillis = FadeOutMillis, easing = LinearOutSlowInEasing),
                initialScale = ContentInitialScale
            )
        ) togetherWith fadeOut(tween(FadeOutMillis))

/** 누르는 동안 살짝 줄어 손가락 아래 항목이 반응하는 것을 보인다. 손을 떼면 spring으로 돌아온다. */
@Composable
internal fun Modifier.pressScale(interactionSource: InteractionSource): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) PressedScale else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pressScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
