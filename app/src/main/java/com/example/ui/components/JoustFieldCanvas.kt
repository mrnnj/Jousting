package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.JoustEngine
import com.example.game.JoustPhase
import com.example.game.JoustState
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight
import com.example.ui.theme.LaneLineDark
import com.example.ui.theme.LaneLineLight
import com.example.ui.theme.TiltOakDark
import com.example.ui.theme.TiltOakHighlight
import com.example.ui.theme.TiltOakMid
import com.example.ui.theme.TurfDark
import com.example.ui.theme.TurfLaneDark
import com.example.ui.theme.TurfLaneLight
import com.example.ui.theme.TurfLight
import kotlin.math.cos
import kotlin.math.sin

/**
 * Living 24-space jousting lists supporting BOTH Horizontal and classic Vertical board layouts,
 * complete with striped pavilion tents, fluttering banners, cheering crowd stands, hoof dust clouds,
 * clash sparks, flying wooden lance splinters, and micro screen-shake on heavy impacts!
 */
@Composable
fun JoustFieldCanvas(
    state: JoustState,
    isDark: Boolean = isSystemInDarkTheme(),
    verticalMode: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()

    val animPosA by animateFloatAsState(
        targetValue = state.riderA.position.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "riderA_pos",
    )
    val animPosB by animateFloatAsState(
        targetValue = state.riderB.position.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "riderB_pos",
    )

    // Fluttering pennant animation
    val infinite = rememberInfiniteTransition(label = "pennant_wave")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_phase",
    )

    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(state.impactFlashToken) {
        if (state.impactFlashToken > 0) {
            burstProgress.snapTo(1f)
            burstProgress.animateTo(0f, animationSpec = tween(durationMillis = 680))
        }
    }

    val splinterProgress = remember { Animatable(0f) }
    LaunchedEffect(state.splinterBurstToken) {
        if (state.splinterBurstToken > 0) {
            splinterProgress.snapTo(1f)
            splinterProgress.animateTo(0f, animationSpec = tween(durationMillis = 900))
        }
    }

    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(state.heavyShakeToken) {
        if (state.heavyShakeToken > 0) {
            for (amp in listOf(14f, -12f, 9f, -6f, 3f, 0f)) {
                shakeX.animateTo(amp, tween(42))
            }
        }
    }

    val colorA = state.riderA.profile.heraldry.bannerColor()
    val trimA = state.riderA.profile.heraldry.trimColor()
    val colorB = state.riderB.profile.heraldry.bannerColor()
    val trimB = state.riderB.profile.heraldry.trimColor()

    val turfColor = if (isDark) TurfDark else TurfLight
    val laneBg = if (isDark) TurfLaneDark else TurfLaneLight
    val lineColor = if (isDark) LaneLineDark else LaneLineLight
    val inkColor = if (isDark) Color(0xFFEDE2D1) else Color(0xFF3E3024)
    val bonus1Color = HeraldicGoldLight.copy(alpha = if (isDark) 0.20f else 0.28f)
    val bonus2Color = HeraldicGold.copy(alpha = if (isDark) 0.34f else 0.38f)
    val failRed = Color(0xFFB3261E)

    val posBonusA = JoustEngine.positionBonus(state.riderA.position)
    val posBonusB = JoustEngine.positionBonus(state.riderB.position)
    val isContact = state.riderA.position + state.riderB.position >= JoustEngine.FIELD_LENGTH &&
        state.phase in setOf(
            JoustPhase.REVEAL_TACTICS,
            JoustPhase.TASTE_OF_THE_LANCE,
            JoustPhase.RUN_SUMMARY,
            JoustPhase.FAILURE_TO_START,
            JoustPhase.JOUST_OVER,
        )
    val fieldCd = stringResource(R.string.cd_joust_field)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeX.value }
            .semantics { contentDescription = fieldCd },
        shape = RoundedCornerShape(18.dp),
        color = turfColor,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)),
        shadowElevation = 3.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${state.riderA.profile.name} ${state.riderA.position}/24" +
                        if (posBonusA > 0) " (+$posBonusA)" else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colorA,
                )
                Text(
                    text = if (verticalMode) "VERTICAL LISTS" else "MID (12)",
                    style = MaterialTheme.typography.labelSmall,
                    color = inkColor.copy(alpha = 0.72f),
                )
                Text(
                    text = (if (posBonusB > 0) "(+$posBonusB) " else "") +
                        "${state.riderB.position}/24 ${state.riderB.profile.name}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colorB,
                )
            }

            Spacer(Modifier.height(6.dp))

            if (verticalMode) {
                Canvas(
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                ) {
                    val padY = 18.dp.toPx()
                    val usableH = size.height - padY * 2f
                    val step = usableH / JoustEngine.FIELD_LENGTH.toFloat()

                    val cx = size.width / 2f
                    val laneW = 54.dp.toPx()
                    val barrierW = 14.dp.toPx()
                    val leftLaneX = cx - barrierW / 2f - laneW
                    val rightLaneX = cx + barrierW / 2f

                    // Crowd stands on far flanks
                    drawCrowdDotsVertical(leftLaneX - 24.dp.toPx(), padY, usableH, wavePhase, colorA, colorB)
                    drawCrowdDotsVertical(rightLaneX + laneW + 24.dp.toPx(), padY, usableH, wavePhase + 1.5f, colorB, colorA)

                    // Pavilion tents at top and bottom ends
                    drawPavilionTent(Offset(leftLaneX + laneW / 2f, padY - 2.dp.toPx()), colorA, trimA, wavePhase)
                    drawPavilionTent(Offset(rightLaneX + laneW / 2f, size.height - padY + 4.dp.toPx()), colorB, trimB, wavePhase + 2f)

                    // Track lanes
                    drawRoundRect(laneBg, Offset(leftLaneX, padY), Size(laneW, usableH), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
                    drawRoundRect(laneBg, Offset(rightLaneX, padY), Size(laneW, usableH), CornerRadius(8.dp.toPx(), 8.dp.toPx()))

                    // Bonus zones: A travels top->bottom (13..15 = +1, 16..18 = +2)
                    drawRect(bonus1Color, Offset(leftLaneX, padY + step * 12.5f), Size(laneW, step * 3f))
                    drawRect(bonus2Color, Offset(leftLaneX, padY + step * 15.5f), Size(laneW, step * 3.5f))
                    // B travels bottom->top
                    drawRect(bonus1Color, Offset(rightLaneX, padY + step * 8.5f), Size(laneW, step * 3f))
                    drawRect(bonus2Color, Offset(rightLaneX, padY + step * 5f), Size(laneW, step * 3.5f))

                    for (i in 0..JoustEngine.FIELD_LENGTH) {
                        val y = padY + i * step
                        val isMajor = i == 0 || i == 12 || i == 24
                        val col = if (i == 12) HeraldicGold else lineColor.copy(alpha = 0.6f)
                        drawLine(col, Offset(leftLaneX, y), Offset(leftLaneX + laneW, y), if (isMajor) 2.dp.toPx() else 1.dp.toPx())
                        drawLine(col, Offset(rightLaneX, y), Offset(rightLaneX + laneW, y), if (isMajor) 2.dp.toPx() else 1.dp.toPx())
                    }

                    drawFailXMark(Offset(leftLaneX + laneW / 2f, padY + step * 5f), 5.5.dp.toPx(), failRed)
                    drawFailXMark(Offset(rightLaneX + laneW / 2f, padY + step * 19f), 5.5.dp.toPx(), failRed)

                    // Vertical oak tilt barrier
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(TiltOakHighlight, TiltOakMid, TiltOakDark)),
                        topLeft = Offset(cx - barrierW * 0.3f, padY + step * 4f),
                        size = Size(barrierW * 0.6f, step * 16f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    )
                    listOf(4, 8, 12, 16, 20).forEach { post ->
                        val py = padY + step * post
                        drawCircle(if (post == 12) HeraldicGoldLight else TiltOakDark, if (post == 12) 6.dp.toPx() else 4.dp.toPx(), Offset(cx, py))
                    }

                    val ay = padY + step * animPosA
                    val by = padY + step * (JoustEngine.FIELD_LENGTH - animPosB)

                    if (animPosA > 0.5f && !isContact) {
                        drawDustPuff(Offset(leftLaneX + laneW / 2f, ay - 14.dp.toPx()), wavePhase)
                    }
                    if (animPosB > 0.5f && !isContact) {
                        drawDustPuff(Offset(rightLaneX + laneW / 2f, by + 14.dp.toPx()), wavePhase + 1.2f)
                    }

                    drawKnightMarkerVertical(Offset(leftLaneX + laneW / 2f, ay), true, colorA, trimA, state.riderA.isUnhorsed)
                    drawKnightMarkerVertical(Offset(rightLaneX + laneW / 2f, by), false, colorB, trimB, state.riderB.isUnhorsed)

                    val midY = (ay + by) / 2f
                    drawImpactAndSplinters(Offset(cx, midY), burstProgress.value, splinterProgress.value)
                }
            } else {
                Canvas(
                    modifier = Modifier.fillMaxWidth().height(158.dp),
                ) {
                    val padX = 18.dp.toPx()
                    val usableW = size.width - padX * 2f
                    val step = usableW / JoustEngine.FIELD_LENGTH.toFloat()

                    val crowdBandY = size.height * 0.08f
                    val laneH = size.height * 0.31f
                    val topLaneY = size.height * 0.17f
                    val barrierY = topLaneY + laneH
                    val barrierH = size.height * 0.11f
                    val botLaneY = barrierY + barrierH

                    // Cheering spectator dots along top rail
                    drawCrowdDotsHorizontal(padX, usableW, crowdBandY, wavePhase, colorA, colorB)

                    // Striped pavilion tents at both ends
                    drawPavilionTent(Offset(padX, topLaneY - 1.dp.toPx()), colorA, trimA, wavePhase)
                    drawPavilionTent(Offset(padX + usableW, botLaneY + laneH + 4.dp.toPx()), colorB, trimB, wavePhase + 1.8f)

                    // Track lanes
                    drawRoundRect(laneBg, Offset(padX, topLaneY), Size(usableW, laneH), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
                    drawRoundRect(laneBg, Offset(padX, botLaneY), Size(usableW, laneH), CornerRadius(8.dp.toPx(), 8.dp.toPx()))

                    // Position bonus zones
                    drawRect(bonus1Color, Offset(padX + step * 12.5f, topLaneY), Size(step * 3f, laneH))
                    drawRect(bonus2Color, Offset(padX + step * 15.5f, topLaneY), Size(step * 3.5f, laneH))
                    drawRect(bonus1Color, Offset(padX + step * 8.5f, botLaneY), Size(step * 3f, laneH))
                    drawRect(bonus2Color, Offset(padX + step * 5f, botLaneY), Size(step * 3.5f, laneH))

                    for (i in 0..JoustEngine.FIELD_LENGTH) {
                        val x = padX + i * step
                        val isMajor = i == 0 || i == 12 || i == 24
                        val sw = if (isMajor) 2.dp.toPx() else 1.dp.toPx()
                        val col = if (i == 12) HeraldicGold.copy(alpha = 0.85f) else lineColor.copy(alpha = 0.65f)
                        drawLine(col, Offset(x, topLaneY), Offset(x, topLaneY + laneH), sw)
                        drawLine(col, Offset(x, botLaneY), Offset(x, botLaneY + laneH), sw)
                    }

                    // Failure to Start X marks
                    drawFailXMark(Offset(padX + step * 5f, topLaneY + laneH * 0.5f), 6.dp.toPx(), failRed)
                    drawFailXMark(Offset(padX + step * 19f, botLaneY + laneH * 0.5f), 6.dp.toPx(), failRed)

                    val labelStyle = TextStyle(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) HeraldicGoldLight else Color(0xFF6B4C00),
                    )
                    val p1 = textMeasurer.measure("+1", labelStyle)
                    val p2 = textMeasurer.measure("+2", labelStyle)
                    drawText(p1, topLeft = Offset(padX + step * 14f - p1.size.width / 2f, topLaneY + 3.dp.toPx()))
                    drawText(p2, topLeft = Offset(padX + step * 17.2f - p2.size.width / 2f, topLaneY + 3.dp.toPx()))
                    drawText(p1, topLeft = Offset(padX + step * 10f - p1.size.width / 2f, botLaneY + laneH - p1.size.height - 2.dp.toPx()))
                    drawText(p2, topLeft = Offset(padX + step * 6.8f - p2.size.width / 2f, botLaneY + laneH - p2.size.height - 2.dp.toPx()))

                    // Oak Tilt Barrier
                    val bLeft = padX + step * 4f
                    val bRight = padX + step * 20f
                    val bMidY = barrierY + barrierH * 0.5f
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(TiltOakHighlight, TiltOakMid, TiltOakDark),
                            startY = barrierY + barrierH * 0.2f,
                            endY = barrierY + barrierH * 0.8f,
                        ),
                        topLeft = Offset(bLeft, barrierY + barrierH * 0.22f),
                        size = Size(bRight - bLeft, barrierH * 0.56f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    )
                    listOf(4, 8, 12, 16, 20).forEach { postSpace ->
                        val px = padX + step * postSpace
                        val isCenter = postSpace == 12
                        drawCircle(
                            color = if (isCenter) HeraldicGoldLight else TiltOakDark,
                            radius = if (isCenter) 7.dp.toPx() else 4.5.dp.toPx(),
                            center = Offset(px, bMidY),
                        )
                        if (isCenter) {
                            drawCircle(TiltOakDark, 7.dp.toPx(), Offset(px, bMidY), style = Stroke(width = 1.5.dp.toPx()))
                        }
                    }

                    val ax = padX + step * animPosA
                    val bx = padX + step * (JoustEngine.FIELD_LENGTH - animPosB)

                    if (isContact) {
                        val contactX = (ax + bx) / 2f
                        drawLine(
                            HeraldicGoldLight.copy(alpha = 0.85f),
                            Offset(contactX, topLaneY - 2.dp.toPx()),
                            Offset(contactX, botLaneY + laneH + 2.dp.toPx()),
                            strokeWidth = 2.5.dp.toPx(),
                        )
                    } else {
                        if (animPosA > 0.5f) drawDustPuff(Offset(ax - 18.dp.toPx(), topLaneY + laneH * 0.62f), wavePhase)
                        if (animPosB > 0.5f) drawDustPuff(Offset(bx + 18.dp.toPx(), botLaneY + laneH * 0.62f), wavePhase + 1.5f)
                    }

                    drawKnightMarker(Offset(ax, topLaneY + laneH * 0.54f), true, colorA, trimA, state.riderA.isUnhorsed)
                    drawKnightMarker(Offset(bx, botLaneY + laneH * 0.54f), false, colorB, trimB, state.riderB.isUnhorsed)

                    val flashX = ((ax + bx) / 2f).coerceIn(padX, padX + usableW)
                    drawImpactAndSplinters(Offset(flashX, bMidY), burstProgress.value, splinterProgress.value)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("✕ Fail-to-Start (5)", style = MaterialTheme.typography.labelSmall, color = failRed.copy(alpha = 0.85f))
                Text("Gold Zones: +1 / +2 Strike", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.75f))
            }
        }
    }
}

private fun DrawScope.drawCrowdDotsHorizontal(
    startX: Float,
    usableW: Float,
    y: Float,
    wave: Float,
    c1: Color,
    c2: Color,
) {
    val count = 18
    for (i in 0 until count) {
        val x = startX + (usableW * i / (count - 1f))
        val bob = sin(wave + i * 0.9f) * 2.dp.toPx()
        val col = when (i % 3) {
            0 -> c1.copy(alpha = 0.65f)
            1 -> c2.copy(alpha = 0.65f)
            else -> HeraldicGold.copy(alpha = 0.7f)
        }
        drawCircle(col, radius = 3.2.dp.toPx(), center = Offset(x, y + bob))
    }
}

private fun DrawScope.drawCrowdDotsVertical(
    x: Float,
    startY: Float,
    usableH: Float,
    wave: Float,
    c1: Color,
    c2: Color,
) {
    val count = 12
    for (i in 0 until count) {
        val y = startY + (usableH * i / (count - 1f))
        val bob = sin(wave + i * 1.1f) * 2.dp.toPx()
        val col = if (i % 2 == 0) c1.copy(alpha = 0.6f) else c2.copy(alpha = 0.6f)
        drawCircle(col, radius = 3.6.dp.toPx(), center = Offset(x + bob, y))
    }
}

private fun DrawScope.drawPavilionTent(base: Offset, color: Color, trim: Color, wave: Float) {
    val tent = Path().apply {
        moveTo(base.x - 10.dp.toPx(), base.y)
        lineTo(base.x, base.y - 12.dp.toPx())
        lineTo(base.x + 10.dp.toPx(), base.y)
        close()
    }
    drawPath(tent, color = color.copy(alpha = 0.85f))
    drawPath(tent, color = trim, style = Stroke(width = 1.dp.toPx()))
    // Fluttering pennant
    val tipX = base.x + 8.dp.toPx()
    val sway = sin(wave) * 2.dp.toPx()
    val flag = Path().apply {
        moveTo(base.x, base.y - 12.dp.toPx())
        lineTo(tipX, base.y - 10.dp.toPx() + sway)
        lineTo(base.x, base.y - 7.dp.toPx())
        close()
    }
    drawPath(flag, color = HeraldicGoldLight)
}

private fun DrawScope.drawDustPuff(center: Offset, wave: Float) {
    val r1 = (3.5f + sin(wave) * 1.2f).dp.toPx()
    val r2 = (2.5f + cos(wave) * 1f).dp.toPx()
    drawCircle(Color(0xFFD9CDB8).copy(alpha = 0.6f), r1, center)
    drawCircle(Color(0xFFE7DEC9).copy(alpha = 0.45f), r2, Offset(center.x - 4.dp.toPx(), center.y - 2.dp.toPx()))
}

private fun DrawScope.drawImpactAndSplinters(center: Offset, burst: Float, splinter: Float) {
    if (burst > 0f) {
        val outerR = (10f + (1f - burst) * 30f).dp.toPx()
        val innerR = outerR * 0.45f
        drawCircle(HeraldicGoldLight.copy(alpha = burst * 0.65f), outerR * 0.72f, center)
        for (r in 0 until 8) {
            val angle = (r * 45.0) * (Math.PI / 180.0)
            drawLine(
                Color(0xFFFFF5CC).copy(alpha = burst),
                Offset(center.x + (cos(angle) * innerR).toFloat(), center.y + (sin(angle) * innerR).toFloat()),
                Offset(center.x + (cos(angle) * outerR).toFloat(), center.y + (sin(angle) * outerR).toFloat()),
                strokeWidth = 2.5.dp.toPx(),
            )
        }
    }
    if (splinter > 0f) {
        val t = 1f - splinter
        val shards = listOf(-1.2f to -1.5f, 1.3f to -1.8f, -0.7f to 1.4f, 1.6f to 1.1f, 0.2f to -2.1f, -1.7f to 0.3f)
        shards.forEachIndexed { idx, (vx, vy) ->
            val sx = center.x + vx * t * 34.dp.toPx()
            val sy = center.y + vy * t * 28.dp.toPx() + t * t * 14.dp.toPx()
            val len = 8.dp.toPx()
            val ang = t * 5f + idx
            drawLine(
                color = (if (idx % 2 == 0) TiltOakHighlight else Color(0xFFD2A679)).copy(alpha = splinter),
                start = Offset(sx - cos(ang) * len / 2f, sy - sin(ang) * len / 2f),
                end = Offset(sx + cos(ang) * len / 2f, sy + sin(ang) * len / 2f),
                strokeWidth = 2.4.dp.toPx(),
            )
        }
    }
}

private fun DrawScope.drawFailXMark(center: Offset, radius: Float, color: Color) {
    val sw = 2.4.dp.toPx()
    drawLine(color, Offset(center.x - radius, center.y - radius), Offset(center.x + radius, center.y + radius), sw)
    drawLine(color, Offset(center.x - radius, center.y + radius), Offset(center.x + radius, center.y - radius), sw)
}

private fun DrawScope.drawKnightMarker(
    center: Offset,
    facingRight: Boolean,
    bodyColor: Color,
    trimColor: Color,
    isUnhorsed: Boolean,
) {
    val dir = if (facingRight) 1f else -1f
    val lanceLen = 22.dp.toPx()
    if (!isUnhorsed) {
        drawLine(TiltOakDark, Offset(center.x - dir * 5.dp.toPx(), center.y - 2.dp.toPx()), Offset(center.x + dir * lanceLen, center.y - 4.dp.toPx()), 3.dp.toPx())
        drawCircle(Color(0xFFEAECEF), 2.4.dp.toPx(), Offset(center.x + dir * lanceLen, center.y - 4.dp.toPx()))
    }
    val bodyW = 24.dp.toPx()
    val bodyH = 16.dp.toPx()
    drawRoundRect(bodyColor, Offset(center.x - bodyW / 2f, center.y - bodyH / 2f + 2.dp.toPx()), Size(bodyW, bodyH), CornerRadius(7.dp.toPx(), 7.dp.toPx()))
    drawRoundRect(HeraldicGoldLight, Offset(center.x - bodyW / 2f, center.y - bodyH / 2f + 2.dp.toPx()), Size(bodyW, bodyH), CornerRadius(7.dp.toPx(), 7.dp.toPx()), style = Stroke(1.6.dp.toPx()))
    val helmCenter = Offset(center.x - dir * 1.dp.toPx(), center.y - 5.dp.toPx())
    drawCircle(Color(0xFFD8DEE4), 6.5.dp.toPx(), helmCenter)
    drawCircle(bodyColor, 6.5.dp.toPx(), helmCenter, style = Stroke(1.4.dp.toPx()))
    val plumePath = Path().apply {
        moveTo(helmCenter.x - dir * 2.dp.toPx(), helmCenter.y - 5.dp.toPx())
        quadraticTo(helmCenter.x - dir * 10.dp.toPx(), helmCenter.y - 14.dp.toPx(), helmCenter.x - dir * 14.dp.toPx(), helmCenter.y - 5.dp.toPx())
    }
    drawPath(plumePath, color = trimColor, style = Stroke(3.dp.toPx()))
}

private fun DrawScope.drawKnightMarkerVertical(
    center: Offset,
    facingDown: Boolean,
    bodyColor: Color,
    trimColor: Color,
    isUnhorsed: Boolean,
) {
    val dir = if (facingDown) 1f else -1f
    if (!isUnhorsed) {
        drawLine(TiltOakDark, Offset(center.x, center.y - dir * 4.dp.toPx()), Offset(center.x, center.y + dir * 20.dp.toPx()), 2.8.dp.toPx())
        drawCircle(Color(0xFFEAECEF), 2.3.dp.toPx(), Offset(center.x, center.y + dir * 20.dp.toPx()))
    }
    drawRoundRect(bodyColor, Offset(center.x - 10.dp.toPx(), center.y - 12.dp.toPx()), Size(20.dp.toPx(), 24.dp.toPx()), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
    drawRoundRect(HeraldicGoldLight, Offset(center.x - 10.dp.toPx(), center.y - 12.dp.toPx()), Size(20.dp.toPx(), 24.dp.toPx()), CornerRadius(6.dp.toPx(), 6.dp.toPx()), style = Stroke(1.5.dp.toPx()))
    drawCircle(trimColor, 4.dp.toPx(), Offset(center.x, center.y - dir * 3.dp.toPx()))
}
