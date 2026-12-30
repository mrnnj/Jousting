package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Celebratory heraldic petal & gilded ribbon burst for Victory, Unhorsing, and Tournament Crowns.
 */
@Composable
fun VictoryPetalBurst(
    trigger: Any,
    modifier: Modifier = Modifier,
) {
    val progress = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 2800, easing = LinearEasing))
    }

    if (progress.value >= 1f) return

    val colors = remember {
        listOf(
            Color(0xFFFFD154),
            Color(0xFFB3261E),
            Color(0xFF1D4E89),
            Color(0xFFFFF5DF),
            Color(0xFF2E7D32),
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val fade = (1f - t).coerceIn(0f, 1f)
        val count = 36
        for (i in 0 until count) {
            val seed = (i * 97 + 13) % 100
            val startX = (seed / 100f) * size.width
            val driftX = sin(t * 6.2f + i * 0.8f) * 28.dp.toPx()
            val fallY = -20.dp.toPx() + (size.height * (0.2f + (i % 5) * 0.19f) + 260.dp.toPx()) * t
            val spin = t * (160f + (i % 4) * 90f) + i * 25f
            val px = startX + driftX
            val py = fallY + cos(i.toFloat()) * 14.dp.toPx()
            val col = colors[i % colors.size].copy(alpha = fade * 0.92f)
            rotate(degrees = spin, pivot = Offset(px, py)) {
                drawRect(
                    color = col,
                    topLeft = Offset(px - 4.dp.toPx(), py - 2.2.dp.toPx()),
                    size = Size(8.dp.toPx(), 4.4.dp.toPx()),
                )
            }
        }
    }
}
