package com.beok.runewords.ranking.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beok.runewords.ranking.R

/** 메달 색 한 벌. 테마와 상관없이 같은 색이라 숫자도 늘 같은 어두운 색을 쓴다. */
private class Metal(val face: Color, val edge: Color, val shade: Color, val text: Color)

private val Gold = Metal(Color(0xFFE8C766), Color(0xFFB8922E), Color(0xFF9C7A22), Color(0xFF4A3A0A))
private val Silver = Metal(Color(0xFFCDD3DB), Color(0xFF8A939E), Color(0xFF6F7884), Color(0xFF2C3138))
private val Bronze = Metal(Color(0xFFD9A577), Color(0xFF9A6538), Color(0xFF7E512B), Color(0xFF3E2410))

/**
 * 순위 아이콘. 1위는 왕관, 2·3위는 은·동 메달, 4위부터는 숫자만 둔다.
 * 리본은 메달과 같은 금속의 진한 색으로 칠한다. 빨강·파랑 리본은 룬 등급 색과 헷갈린다.
 */
@Composable
internal fun RankIcon(rank: Int, modifier: Modifier = Modifier) {
    val description = stringResource(id = R.string.ranking_rank, rank)
    val iconModifier = modifier
        .size(32.dp)
        .semantics { contentDescription = description }
    val metal = when (rank) {
        1 -> Gold
        2 -> Silver
        3 -> Bronze
        else -> null
    }
    if (metal == null) {
        Box(modifier = iconModifier, contentAlignment = Alignment.Center) {
            Text(
                text = rank.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        return
    }
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = iconModifier) {
        val numberCenter = if (rank == 1) drawCrown(metal) else drawMedal(metal)
        val layout = textMeasurer.measure(
            text = rank.toString(),
            style = TextStyle(color = metal.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        )
        drawText(
            textLayoutResult = layout,
            topLeft = numberCenter - Offset(layout.size.width / 2f, layout.size.height / 2f)
        )
    }
}

/** 32x32 격자 기준으로 그린다. 숫자를 놓을 중심을 돌려준다. */
private fun DrawScope.drawMedal(metal: Metal): Offset {
    val u = size.width / GRID
    fun ribbon(x0: Float, x1: Float, x2: Float, x3: Float, color: Color) = drawPath(
        Path().apply {
            moveTo(x0 * u, 0f)
            lineTo(x1 * u, 0f)
            lineTo(x2 * u, 14 * u)
            lineTo(x3 * u, 14 * u)
            close()
        },
        color
    )
    ribbon(x0 = 9f, x1 = 15f, x2 = 18f, x3 = 12f, color = metal.edge)
    ribbon(x0 = 17f, x1 = 23f, x2 = 20f, x3 = 14f, color = metal.shade)
    val center = Offset(16 * u, 21 * u)
    drawCircle(metal.face, radius = 10 * u, center = center)
    drawCircle(metal.edge, radius = 10 * u, center = center, style = Stroke(width = 2 * u))
    return center
}

private fun DrawScope.drawCrown(metal: Metal): Offset {
    val u = size.width / GRID
    val body = Path().apply {
        moveTo(3 * u, 11 * u)
        lineTo(10 * u, 17 * u)
        lineTo(16 * u, 5 * u)
        lineTo(22 * u, 17 * u)
        lineTo(29 * u, 11 * u)
        lineTo(26 * u, 26 * u)
        lineTo(6 * u, 26 * u)
        close()
    }
    drawPath(body, metal.face)
    drawPath(body, metal.edge, style = Stroke(width = 1.6f * u))
    drawRect(metal.edge, topLeft = Offset(6 * u, 26 * u), size = Size(20 * u, 3 * u))
    listOf(Offset(3 * u, 10 * u), Offset(16 * u, 4.5f * u), Offset(29 * u, 10 * u))
        .forEach { drawCircle(metal.edge, radius = 2 * u, center = it) }
    return Offset(16 * u, 20.5f * u)
}

private const val GRID = 32f
