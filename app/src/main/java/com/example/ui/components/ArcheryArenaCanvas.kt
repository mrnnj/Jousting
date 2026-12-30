package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.ArcheryState
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight
import com.example.ui.theme.KnightCrimsonColor
import com.example.ui.theme.RoyalSapphire
import com.example.ui.theme.TiltOakDark
import com.example.ui.theme.TiltOakHighlight
import com.example.ui.theme.TiltOakMid
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D miniature tabletop archery butt diorama with oak A-frame easel,
 * woven straw target rim, live fluttering wind pennant reacting to windMod,
 * flying/embedded feathered arrows with cast shadows, and bullseye spark burst.
 */
@Composable
fun ArcheryArenaCanvas(
    state: ArcheryState,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "archery_wind")
    val wave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(1700, easing = LinearEasing), RepeatMode.Restart),
        label = "wind_wave",
    )

    val burst = remember { Animatable(0f) }
    val arrowFlight = remember { Animatable(1f) }
    var hitBadge by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.playerShots.size) {
        val last = state.playerShots.lastOrNull() ?: return@LaunchedEffect
        arrowFlight.snapTo(0f)
        arrowFlight.animateTo(1f, tween(340))
        if (last >= 5) {
            burst.snapTo(1f)
            burst.animateTo(0f, tween(680))
        }
        hitBadge = when (last) {
            6 -> "BULLSEYE! 6"
            5 -> "GOLD RING! 5"
            4 -> "SCARLET! 4"
            3 -> "AZURE! 3"
            else -> "HIT · $last"
        }
        delay(850)
        hitBadge = null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF342217),
        border = BorderStroke(2.dp, HeraldicGold.copy(alpha = 0.78f)),
        shadowElevation = 8.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .height(228.dp),
            ) {
                val w = size.width
                val h = size.height

                // Sunlit sky & mowed meadow backdrop
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF3D5E47), Color(0xFF567D42), Color(0xFF385328))
                    ),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                )
                for (b in 0 until 10 step 2) {
                    val bw = w / 10f
                    drawRect(Color.White.copy(alpha = 0.045f), Offset(b * bw, 0f), Size(bw, h))
                }
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0x36FFEAB0), Color.Transparent, Color(0x40120B06)),
                        Offset(0f, 0f),
                        Offset(w, h),
                    )
                )

                val swayOffset = if (state.movingTarget) sin(wave * 1.15f) * w * 0.14f else 0f
                val targetCenter = Offset(w * 0.50f + swayOffset, h * 0.48f)
                val targetR = minOf(w, h) * 0.34f

                // Ground shadow under A-frame target stand
                drawOval(
                    color = Color(0x660B0704),
                    topLeft = Offset(targetCenter.x - targetR * 1.15f, targetCenter.y + targetR * 0.88f),
                    size = Size(targetR * 2.3f, 16.dp.toPx()),
                )

                // Oak A-frame easel legs
                val apex = Offset(targetCenter.x, targetCenter.y - targetR * 1.14f)
                drawLine(TiltOakDark, apex, Offset(targetCenter.x - targetR * 0.92f, targetCenter.y + targetR * 1.05f), 8.dp.toPx(), cap = StrokeCap.Round)
                drawLine(TiltOakHighlight, apex, Offset(targetCenter.x - targetR * 0.92f, targetCenter.y + targetR * 1.05f), 3.dp.toPx(), cap = StrokeCap.Round)
                drawLine(TiltOakDark, apex, Offset(targetCenter.x + targetR * 0.92f, targetCenter.y + targetR * 1.05f), 8.dp.toPx(), cap = StrokeCap.Round)
                drawLine(TiltOakMid, apex, Offset(targetCenter.x + targetR * 0.92f, targetCenter.y + targetR * 1.05f), 3.dp.toPx(), cap = StrokeCap.Round)

                // Fluttering Wind Pennant Mast mounted right behind the butt!
                drawWindPennant(
                    mastBase = Offset(targetCenter.x + targetR * 0.96f, targetCenter.y + targetR * 0.7f),
                    mastTopY = targetCenter.y - targetR * 1.18f,
                    windMod = state.windMod,
                    wave = wave,
                )

                // Left companion straw target stand (blurred distance feel)
                drawMiniDistantTarget(Offset(w * 0.14f, h * 0.44f), targetR * 0.42f)

                // 3D Woven Straw Butt Thickness Rim
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFE5C88B), Color(0xFFA88346), Color(0xFF6B4F24)),
                        Offset(targetCenter.x - 4.dp.toPx(), targetCenter.y - 4.dp.toPx()),
                        targetR * 1.16f,
                    ),
                    radius = targetR * 1.12f,
                    center = Offset(targetCenter.x + 2.dp.toPx(), targetCenter.y + 4.dp.toPx()),
                )

                // Concentric Painted Target Face with subtle directional sheen
                val rings = listOf(
                    1.00f to Color(0xFFF3ECE0),
                    0.82f to Color(0xFF28221E),
                    0.64f to RoyalSapphire,
                    0.44f to KnightCrimsonColor,
                    0.23f to HeraldicGold,
                )
                rings.forEach { (factor, col) ->
                    drawCircle(col, targetR * factor, targetCenter)
                    drawCircle(Color.Black.copy(alpha = 0.22f), targetR * factor, targetCenter, style = Stroke(1.dp.toPx()))
                }
                // Warm golden-hour highlight sheen over upper-left of butt
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                        Offset(targetCenter.x - targetR * 0.35f, targetCenter.y - targetR * 0.38f),
                        targetR * 0.9f,
                    ),
                    radius = targetR,
                    center = targetCenter,
                )

                // Rival's or Player 2's embedded arrows (crimson fletching)
                val secondShots = if (state.isTwoPlayer) state.p2Shots else state.aiShots
                secondShots.forEachIndexed { idx, score ->
                    val ang = idx * 2.2 + 2.8
                    val rNorm = ((6 - score).coerceIn(0, 5) / 5.5f) * targetR * 0.85f
                    val hit = Offset(targetCenter.x + (cos(ang) * rNorm).toFloat(), targetCenter.y + (sin(ang) * rNorm).toFloat())
                    drawEmbeddedArrow(hit, KnightCrimsonColor, fromRight = true, progress = 1f)
                }

                // Player 1's embedded arrows (emerald fletching, newest animates in flight!)
                state.playerShots.forEachIndexed { idx, score ->
                    val ang = idx * 1.9 + 0.35
                    val rNorm = ((6 - score).coerceIn(0, 5) / 5.5f) * targetR * 0.85f
                    val hit = Offset(targetCenter.x + (cos(ang) * rNorm).toFloat(), targetCenter.y + (sin(ang) * rNorm).toFloat())
                    val isNewest = idx == state.playerShots.lastIndex
                    drawEmbeddedArrow(hit, ForestEmerald, fromRight = false, progress = if (isNewest) arrowFlight.value else 1f)
                }

                // Bullseye sparkle burst
                if (burst.value > 0f) {
                    val bR = (10f + (1f - burst.value) * 34f).dp.toPx()
                    drawCircle(
                        color = HeraldicGoldLight.copy(alpha = burst.value * 0.75f),
                        radius = bR,
                        center = targetCenter,
                        style = Stroke(2.5.dp.toPx()),
                    )
                }

                // Subtle wind drift streaks across range
                if (state.windMod != 0) {
                    val dir = if (state.windMod > 0) 1f else -1f
                    for (s in 0 until 6) {
                        val sx = ((s * 68f + wave * 42f * dir) + w * 4f) % w
                        val sy = h * (0.18f + s * 0.12f)
                        drawLine(
                            Color.White.copy(alpha = 0.25f),
                            Offset(sx, sy),
                            Offset(sx + dir * 24.dp.toPx(), sy + sin(wave + s) * 2.dp.toPx()),
                            1.2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            // Floating Shot Verdict Badge
            AnimatedVisibility(
                visible = hitBadge != null,
                enter = scaleIn(initialScale = 0.65f) + fadeIn(),
                exit = scaleOut(targetScale = 1.2f) + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xE81C110B),
                    border = BorderStroke(1.8.dp, HeraldicGoldLight),
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = hitBadge.orEmpty(),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = HeraldicGoldLight,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawWindPennant(mastBase: Offset, mastTopY: Float, windMod: Int, wave: Float) {
    drawLine(TiltOakDark, mastBase, Offset(mastBase.x, mastTopY), 3.6.dp.toPx(), cap = StrokeCap.Round)
    drawCircle(HeraldicGoldLight, 3.2.dp.toPx(), Offset(mastBase.x, mastTopY))
    val len = when (windMod) {
        0 -> 14.dp.toPx()
        else -> 32.dp.toPx()
    }
    val dir = when {
        windMod > 0 -> 1f
        windMod < 0 -> -1f
        else -> 0.5f
    }
    val drop = if (windMod == 0) 14.dp.toPx() else 2.dp.toPx()
    val sway = sin(wave * if (windMod == 0) 1f else 2.8f) * (if (windMod == 0) 1.5f else 4f).dp.toPx()
    val flag = Path().apply {
        moveTo(mastBase.x, mastTopY + 2.dp.toPx())
        lineTo(mastBase.x + dir * len, mastTopY + drop + sway)
        lineTo(mastBase.x, mastTopY + 13.dp.toPx())
        close()
    }
    drawPath(flag, KnightCrimsonColor)
    drawLine(HeraldicGoldLight, Offset(mastBase.x, mastTopY + 7.5.dp.toPx()), Offset(mastBase.x + dir * len * 0.72f, mastTopY + drop * 0.65f + sway * 0.7f), 1.6.dp.toPx())
}

private fun DrawScope.drawMiniDistantTarget(center: Offset, r: Float) {
    drawCircle(Color(0x55A88346), r * 1.12f, center)
    drawCircle(Color(0x88F3ECE0), r, center)
    drawCircle(RoyalSapphire.copy(alpha = 0.6f), r * 0.65f, center)
    drawCircle(KnightCrimsonColor.copy(alpha = 0.65f), r * 0.42f, center)
    drawCircle(HeraldicGold.copy(alpha = 0.7f), r * 0.2f, center)
}

private fun DrawScope.drawEmbeddedArrow(hit: Offset, fletchColor: Color, fromRight: Boolean, progress: Float) {
    val startOffsetX = if (fromRight) 90.dp.toPx() else -90.dp.toPx()
    val startOffsetY = 95.dp.toPx()
    val curTip = Offset(
        hit.x + startOffsetX * (1f - progress),
        hit.y + startOffsetY * (1f - progress) - sin(progress * Math.PI).toFloat() * 28.dp.toPx(),
    )
    val shaftDirX = if (fromRight) 1f else -1f
    val shaftLen = 28.dp.toPx()
    val tail = Offset(curTip.x + shaftDirX * shaftLen, curTip.y - 16.dp.toPx())

    // Cast shadow on target face
    if (progress > 0.75f) {
        drawLine(
            Color(0x55000000),
            Offset(curTip.x, curTip.y + 1.5.dp.toPx()),
            Offset(tail.x + shaftDirX * 2.dp.toPx(), tail.y + 11.dp.toPx()),
            2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
    // Shaft
    drawLine(Color(0xFF4A311C), curTip, tail, 3.dp.toPx(), cap = StrokeCap.Round)
    drawLine(Color(0xFFD2A679), curTip, tail, 1.3.dp.toPx(), cap = StrokeCap.Round)
    // Contact puncture pin
    drawCircle(Color(0xFF1A120C), 2.5.dp.toPx(), curTip)
    // Feathered fletching
    val feather = Path().apply {
        moveTo(tail.x, tail.y)
        lineTo(tail.x - shaftDirX * 9.dp.toPx(), tail.y + 4.dp.toPx())
        lineTo(tail.x - shaftDirX * 6.dp.toPx(), tail.y - 4.dp.toPx())
        close()
    }
    drawPath(feather, fletchColor)
    drawPath(feather, Color.White.copy(alpha = 0.75f), style = Stroke(0.8.dp.toPx()))
}
