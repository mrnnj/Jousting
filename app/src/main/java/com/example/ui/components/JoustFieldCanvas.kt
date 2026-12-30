package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.example.game.ArenaTheme
import com.example.game.BlowType
import com.example.game.ClashEffect
import com.example.game.HelmPlume
import com.example.game.HorseCoat
import com.example.game.JoustEngine
import com.example.game.JoustPhase
import com.example.game.JoustState
import com.example.game.LanceStyle
import com.example.game.WeatherKind
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight
import com.example.ui.theme.TiltOakDark
import com.example.ui.theme.TiltOakHighlight
import com.example.ui.theme.TiltOakMid
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactile 3D miniature tabletop jousting lists diorama with selectable Arena Themes,
 * live weather particles, torch braziers, cheering grandstand banners, articulated galloping
 * knights wearing custom Coat of Arms colors, camera shake, shockwave, and clash callout popups.
 */
@Composable
fun JoustFieldCanvas(
    state: JoustState,
    arenaTheme: ArenaTheme = ArenaTheme.ROYAL_LISTS,
    clashEffect: ClashEffect = ClashEffect.CLASSIC_WOOD,
    horseCoatA: HorseCoat = HorseCoat.BAY,
    lanceStyleA: LanceStyle = LanceStyle.ASH,
    helmPlumeA: HelmPlume = HelmPlume.TRIM,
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

    val infinite = rememberInfiniteTransition(label = "arena_anim")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_phase",
    )

    val burstProgress = remember { Animatable(0f) }
    var clashPopup by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.impactFlashToken) {
        if (state.impactFlashToken > 0) {
            val sA = state.riderA.lastStrike
            val sB = state.riderB.lastStrike
            clashPopup = when {
                state.riderA.isUnhorsed || state.riderB.isUnhorsed -> "UNHORSED!"
                sA?.lanceBroken == true || sB?.lanceBroken == true -> "LANCE SHATTERED! +1"
                sA?.finalBlow == BlowType.HEAVY || sB?.finalBlow == BlowType.HEAVY -> "HEAVY BLOW!"
                sA?.shieldDowngraded == true || sB?.shieldDowngraded == true -> "SHIELDED!"
                else -> "POINT OF CONTACT!"
            }
            burstProgress.snapTo(1f)
            burstProgress.animateTo(0f, animationSpec = tween(durationMillis = 820))
            delay(650)
            clashPopup = null
        }
    }

    val splinterProgress = remember { Animatable(0f) }
    LaunchedEffect(state.splinterBurstToken) {
        if (state.splinterBurstToken > 0) {
            splinterProgress.snapTo(1f)
            splinterProgress.animateTo(0f, animationSpec = tween(durationMillis = 1080))
        }
    }

    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(state.heavyShakeToken) {
        if (state.heavyShakeToken > 0) {
            for (amp in listOf(18f, -15f, 11f, -8f, 5f, -2f, 0f)) {
                shakeX.animateTo(amp, tween(38))
            }
        }
    }

    val armsA = state.riderA.profile.resolvedCoatOfArms
    val armsB = state.riderB.profile.resolvedCoatOfArms
    val colorA = armsA.primary.color
    val trimA = armsA.trim.highlightColor
    val colorB = armsB.primary.color
    val trimB = armsB.trim.highlightColor

    val woodFrameDark = if (isDark) arenaTheme.frameDark.copy(alpha = 0.92f) else arenaTheme.frameDark
    val turfTop = if (isDark) arenaTheme.turfTop.copy(alpha = 0.65f) else arenaTheme.turfTop
    val turfBottom = if (isDark) arenaTheme.turfBottom.copy(alpha = 0.72f) else arenaTheme.turfBottom
    val laneLight = if (isDark) arenaTheme.laneLight.copy(alpha = 0.72f) else arenaTheme.laneLight
    val laneDark = if (isDark) arenaTheme.laneDark.copy(alpha = 0.72f) else arenaTheme.laneDark
    val sandTrack = if (isDark) arenaTheme.sandTrack.copy(alpha = 0.62f) else arenaTheme.sandTrack
    val inkColor = Color(0xFFFFF5DF)
    val bonus1Color = HeraldicGoldLight.copy(alpha = if (isDark) 0.25f else 0.34f)
    val bonus2Color = HeraldicGold.copy(alpha = if (isDark) 0.42f else 0.50f)
    val failRed = Color(0xFFD2342A)

    val posBonusA = JoustEngine.positionBonus(state.riderA.position)
    val posBonusB = JoustEngine.positionBonus(state.riderB.position)
    val isCharging = state.phase == JoustPhase.THE_CHARGE
    val nearContact = state.riderA.position + state.riderB.position >= 17
    val isContact = state.riderA.position + state.riderB.position >= JoustEngine.FIELD_LENGTH &&
        state.phase in setOf(
            JoustPhase.REVEAL_TACTICS,
            JoustPhase.TASTE_OF_THE_LANCE,
            JoustPhase.RUN_SUMMARY,
            JoustPhase.FAILURE_TO_START,
            JoustPhase.JOUST_OVER,
        )
    val showBraziers = arenaTheme.weather == WeatherKind.EMBERS || arenaTheme.weather == WeatherKind.SNOW
    val fieldCd = stringResource(R.string.cd_joust_field)

    // Carved Walnut / Themed Tabletop Arena Frame
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeX.value }
            .semantics { contentDescription = fieldCd },
        shape = RoundedCornerShape(20.dp),
        color = woodFrameDark,
        border = BorderStroke(2.2.dp, arenaTheme.frameAccent.copy(alpha = 0.85f)),
        shadowElevation = 12.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${state.riderA.profile.name} ${state.riderA.position}/24" + if (posBonusA > 0) " (+$posBonusA)" else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = trimA,
                )
                Text(
                    text = arenaTheme.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = arenaTheme.frameAccent,
                )
                Text(
                    text = (if (posBonusB > 0) "(+$posBonusB) " else "") + "${state.riderB.position}/24 ${state.riderB.profile.name}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = trimB,
                )
            }

            Spacer(Modifier.height(6.dp))

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (verticalMode) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(286.dp)) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(turfTop, turfBottom)),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(arenaTheme.sunlightTop, Color.Transparent),
                                Offset(size.width * 0.5f, size.height * 0.5f),
                                size.height * 0.6f,
                            ),
                            radius = size.height * 0.6f,
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                        )

                        val padY = 20.dp.toPx()
                        val usableH = size.height - padY * 2f
                        val step = usableH / JoustEngine.FIELD_LENGTH.toFloat()
                        val cx = size.width / 2f
                        val laneW = 60.dp.toPx()
                        val barrierW = 16.dp.toPx()
                        val leftLaneX = cx - barrierW / 2f - laneW
                        val rightLaneX = cx + barrierW / 2f

                        drawCrowdDotsVertical(leftLaneX - 24.dp.toPx(), padY, usableH, wavePhase, colorA, colorB)
                        drawCrowdDotsVertical(rightLaneX + laneW + 24.dp.toPx(), padY, usableH, wavePhase + 1.5f, colorB, colorA)

                        drawRoundRect(Color(0x48120C06), Offset(leftLaneX - 2.dp.toPx(), padY + 2.dp.toPx()), Size(laneW + 4.dp.toPx(), usableH), CornerRadius(9.dp.toPx(), 9.dp.toPx()))
                        drawRoundRect(Color(0x48120C06), Offset(rightLaneX - 2.dp.toPx(), padY + 2.dp.toPx()), Size(laneW + 4.dp.toPx(), usableH), CornerRadius(9.dp.toPx(), 9.dp.toPx()))
                        drawRoundRect(Brush.horizontalGradient(listOf(sandTrack.copy(alpha = 0.85f), laneLight, laneDark)), Offset(leftLaneX, padY), Size(laneW, usableH), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
                        drawRoundRect(Brush.horizontalGradient(listOf(laneDark, laneLight, sandTrack.copy(alpha = 0.85f))), Offset(rightLaneX, padY), Size(laneW, usableH), CornerRadius(8.dp.toPx(), 8.dp.toPx()))

                        drawRect(bonus1Color, Offset(leftLaneX, padY + step * 12.5f), Size(laneW, step * 3f))
                        drawRect(bonus2Color, Offset(leftLaneX, padY + step * 15.5f), Size(laneW, step * 3.5f))
                        drawRect(bonus1Color, Offset(rightLaneX, padY + step * 8.5f), Size(laneW, step * 3f))
                        drawRect(bonus2Color, Offset(rightLaneX, padY + step * 5f), Size(laneW, step * 3.5f))

                        for (i in 0..JoustEngine.FIELD_LENGTH) {
                            val y = padY + i * step
                            val isMajor = i == 0 || i == 12 || i == 24
                            val col = if (i == 12) HeraldicGoldLight else Color.White.copy(alpha = 0.22f)
                            drawLine(col, Offset(leftLaneX, y), Offset(leftLaneX + laneW, y), if (isMajor) 2.2.dp.toPx() else 0.9.dp.toPx())
                            drawLine(col, Offset(rightLaneX, y), Offset(rightLaneX + laneW, y), if (isMajor) 2.2.dp.toPx() else 0.9.dp.toPx())
                        }

                        drawFailXMark(Offset(leftLaneX + laneW / 2f, padY + step * 5f), 5.5.dp.toPx(), failRed)
                        drawFailXMark(Offset(rightLaneX + laneW / 2f, padY + step * 19f), 5.5.dp.toPx(), failRed)

                        drawRoundRect(Color(0x5A0A0604), Offset(cx - barrierW * 0.16f, padY + step * 4f + 2.dp.toPx()), Size(barrierW * 0.6f, step * 16f), CornerRadius(4.dp.toPx(), 4.dp.toPx()))
                        drawRoundRect(Brush.horizontalGradient(listOf(TiltOakHighlight, TiltOakMid, TiltOakDark)), Offset(cx - barrierW * 0.32f, padY + step * 4f), Size(barrierW * 0.64f, step * 16f), CornerRadius(4.dp.toPx(), 4.dp.toPx()))
                        listOf(4, 8, 12, 16, 20).forEach { post ->
                            val py = padY + step * post
                            drawCircle(Color(0x550A0604), 5.dp.toPx(), Offset(cx + 1.5.dp.toPx(), py + 2.dp.toPx()))
                            drawCircle(if (post == 12) HeraldicGoldLight else TiltOakDark, if (post == 12) 6.5.dp.toPx() else 4.5.dp.toPx(), Offset(cx, py))
                        }

                        drawPavilionTent3D(Offset(leftLaneX + laneW / 2f, padY + 4.dp.toPx()), colorA, trimA, wavePhase)
                        drawPavilionTent3D(Offset(rightLaneX + laneW / 2f, size.height - padY + 6.dp.toPx()), colorB, trimB, wavePhase + 2f)

                        if (showBraziers) {
                            drawTorchBrazier(Offset(20.dp.toPx(), 24.dp.toPx()), wavePhase)
                            drawTorchBrazier(Offset(size.width - 20.dp.toPx(), 24.dp.toPx()), wavePhase + 1.2f)
                            drawTorchBrazier(Offset(20.dp.toPx(), size.height - 24.dp.toPx()), wavePhase + 2.4f)
                            drawTorchBrazier(Offset(size.width - 20.dp.toPx(), size.height - 24.dp.toPx()), wavePhase + 0.6f)
                        }

                        val ay = padY + step * animPosA
                        val by = padY + step * (JoustEngine.FIELD_LENGTH - animPosB)

                        if (animPosA > 0.5f && !isContact) drawDustPuff(Offset(leftLaneX + laneW / 2f, ay - 16.dp.toPx()), wavePhase)
                        if (animPosB > 0.5f && !isContact) drawDustPuff(Offset(rightLaneX + laneW / 2f, by + 16.dp.toPx()), wavePhase + 1.2f)

                        drawKnightMiniatureVertical(Offset(leftLaneX + laneW / 2f, ay), true, colorA, armsA.secondary.color, trimA, state.riderA.isUnhorsed)
                        drawKnightMiniatureVertical(Offset(rightLaneX + laneW / 2f, by), false, colorB, armsB.secondary.color, trimB, state.riderB.isUnhorsed)

                        drawWeatherParticles(arenaTheme.weather, wavePhase)
                        drawClashShockwaveAndSplinters(
                            center = Offset(cx, (ay + by) / 2f),
                            burst = burstProgress.value,
                            splinter = splinterProgress.value,
                            clashEffect = clashEffect,
                        )
                    }
                } else {
                    Canvas(modifier = Modifier.fillMaxWidth().height(206.dp)) {
                        // Theme-aware mowed grass arena backdrop
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(turfTop, turfBottom)),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                        )
                        val bandCount = 12
                        val bw = size.width / bandCount
                        for (b in 0 until bandCount step 2) {
                            drawRect(Color.White.copy(alpha = 0.048f), Offset(b * bw, 0f), Size(bw, size.height))
                        }
                        // Sky tint strip behind the wooden grandstand
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(arenaTheme.skyTint, Color.Transparent)),
                            size = Size(size.width, size.height * 0.28f),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                        )
                        // Diagonal theme sunlight wash
                        drawRect(
                            brush = Brush.linearGradient(
                                listOf(arenaTheme.sunlightTop, Color.Transparent, Color(0x38100A05)),
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height),
                            )
                        )

                        val padX = 20.dp.toPx()
                        val usableW = size.width - padX * 2f
                        val step = usableW / JoustEngine.FIELD_LENGTH.toFloat()

                        val crowdBandY = size.height * 0.09f
                        val laneH = size.height * 0.29f
                        val topLaneY = size.height * 0.22f
                        val barrierY = topLaneY + laneH
                        val barrierH = size.height * 0.12f
                        val botLaneY = barrierY + barrierH

                        // Timber grandstand awning + fluttering tournament banners + cheering crowd
                        drawRoundRect(Color(0xA021150E), Offset(padX - 8.dp.toPx(), 0f), Size(usableW + 16.dp.toPx(), crowdBandY + 12.dp.toPx()), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
                        drawLine(arenaTheme.frameAccent.copy(alpha = 0.55f), Offset(padX - 8.dp.toPx(), crowdBandY + 12.dp.toPx()), Offset(padX + usableW + 8.dp.toPx(), crowdBandY + 12.dp.toPx()), 1.4.dp.toPx())
                        drawCrowdDotsHorizontal(padX, usableW, crowdBandY, wavePhase, colorA, colorB)
                        drawGrandstandBanners(padX + 14.dp.toPx(), usableW - 28.dp.toPx(), crowdBandY + 9.dp.toPx(), wavePhase, colorA, colorB)

                        // Grounded dirt-and-turf lanes with 3D ambient shadow
                        drawRoundRect(Color(0x480E0805), Offset(padX - 2.dp.toPx(), topLaneY + 3.dp.toPx()), Size(usableW + 4.dp.toPx(), laneH), CornerRadius(9.dp.toPx(), 9.dp.toPx()))
                        drawRoundRect(Color(0x480E0805), Offset(padX - 2.dp.toPx(), botLaneY + 3.dp.toPx()), Size(usableW + 4.dp.toPx(), laneH), CornerRadius(9.dp.toPx(), 9.dp.toPx()))
                        drawRoundRect(Brush.verticalGradient(listOf(laneDark, sandTrack.copy(alpha = 0.72f), laneLight)), Offset(padX, topLaneY), Size(usableW, laneH), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
                        drawRoundRect(Brush.verticalGradient(listOf(laneLight, sandTrack.copy(alpha = 0.72f), laneDark)), Offset(padX, botLaneY), Size(usableW, laneH), CornerRadius(8.dp.toPx(), 8.dp.toPx()))

                        // Position bonus zones
                        drawRect(bonus1Color, Offset(padX + step * 12.5f, topLaneY), Size(step * 3f, laneH))
                        drawRect(bonus2Color, Offset(padX + step * 15.5f, topLaneY), Size(step * 3.5f, laneH))
                        drawRect(bonus1Color, Offset(padX + step * 8.5f, botLaneY), Size(step * 3f, laneH))
                        drawRect(bonus2Color, Offset(padX + step * 5f, botLaneY), Size(step * 3.5f, laneH))

                        for (i in 0..JoustEngine.FIELD_LENGTH) {
                            val x = padX + i * step
                            val isMajor = i == 0 || i == 12 || i == 24
                            val col = if (i == 12) HeraldicGoldLight else Color.White.copy(alpha = 0.24f)
                            drawLine(col, Offset(x, topLaneY), Offset(x, topLaneY + laneH), if (isMajor) 2.2.dp.toPx() else 0.9.dp.toPx())
                            drawLine(col, Offset(x, botLaneY), Offset(x, botLaneY + laneH), if (isMajor) 2.2.dp.toPx() else 0.9.dp.toPx())
                        }

                        drawFailXMark(Offset(padX + step * 5f, topLaneY + laneH * 0.5f), 6.dp.toPx(), failRed)
                        drawFailXMark(Offset(padX + step * 19f, botLaneY + laneH * 0.5f), 6.dp.toPx(), failRed)

                        val labelStyle = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFEBA8))
                        val p1 = textMeasurer.measure("+1", labelStyle)
                        val p2 = textMeasurer.measure("+2", labelStyle)
                        drawText(p1, topLeft = Offset(padX + step * 14f - p1.size.width / 2f, topLaneY + 3.dp.toPx()))
                        drawText(p2, topLeft = Offset(padX + step * 17.2f - p2.size.width / 2f, topLaneY + 3.dp.toPx()))
                        drawText(p1, topLeft = Offset(padX + step * 10f - p1.size.width / 2f, botLaneY + laneH - p1.size.height - 2.dp.toPx()))
                        drawText(p2, topLeft = Offset(padX + step * 6.8f - p2.size.width / 2f, botLaneY + laneH - p2.size.height - 2.dp.toPx()))

                        // 3D Carved Oak Tilt Barrier with cast shadow & gold-capped posts
                        val bLeft = padX + step * 4f
                        val bRight = padX + step * 20f
                        val bMidY = barrierY + barrierH * 0.5f
                        drawRoundRect(
                            color = Color(0x660B0704),
                            topLeft = Offset(bLeft + 2.dp.toPx(), barrierY + barrierH * 0.42f),
                            size = Size(bRight - bLeft, barrierH * 0.56f),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(TiltOakHighlight, TiltOakMid, TiltOakDark), barrierY + barrierH * 0.14f, barrierY + barrierH * 0.78f),
                            topLeft = Offset(bLeft, barrierY + barrierH * 0.16f),
                            size = Size(bRight - bLeft, barrierH * 0.60f),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                        drawLine(Color(0x55FFF0D4), Offset(bLeft + 4.dp.toPx(), barrierY + barrierH * 0.24f), Offset(bRight - 4.dp.toPx(), barrierY + barrierH * 0.24f), 1.4.dp.toPx())

                        listOf(4, 8, 12, 16, 20).forEach { postSpace ->
                            val px = padX + step * postSpace
                            val isCenter = postSpace == 12
                            val r = if (isCenter) 7.5.dp.toPx() else 5.dp.toPx()
                            drawCircle(Color(0x66080503), r, Offset(px + 1.dp.toPx(), bMidY + 2.dp.toPx()))
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(if (isCenter) Color(0xFFFFF3BA) else TiltOakHighlight, if (isCenter) HeraldicGold else TiltOakDark),
                                    Offset(px - r * 0.28f, bMidY - r * 0.28f),
                                    r * 1.4f,
                                ),
                                radius = r,
                                center = Offset(px, bMidY),
                            )
                        }

                        // 3D Pavilion Tents & optional flickering torch braziers
                        drawPavilionTent3D(Offset(padX, topLaneY + 1.dp.toPx()), colorA, trimA, wavePhase)
                        drawPavilionTent3D(Offset(padX + usableW, botLaneY + laneH + 4.dp.toPx()), colorB, trimB, wavePhase + 1.8f)

                        if (showBraziers) {
                            drawTorchBrazier(Offset(padX + usableW * 0.25f, bMidY), wavePhase)
                            drawTorchBrazier(Offset(padX + usableW * 0.75f, bMidY), wavePhase + 1.4f)
                        }

                        val ax = padX + step * animPosA
                        val bx = padX + step * (JoustEngine.FIELD_LENGTH - animPosB)

                        if (isContact) {
                            val contactX = (ax + bx) / 2f
                            drawLine(HeraldicGoldLight.copy(alpha = 0.90f), Offset(contactX, topLaneY - 2.dp.toPx()), Offset(contactX, botLaneY + laneH + 2.dp.toPx()), 2.6.dp.toPx())
                        } else {
                            if (animPosA > 0.5f) {
                                drawDustPuff(Offset(ax - 22.dp.toPx(), topLaneY + laneH * 0.74f), wavePhase)
                                drawDustPuff(Offset(ax - 32.dp.toPx(), topLaneY + laneH * 0.68f), wavePhase + 2.1f)
                            }
                            if (animPosB > 0.5f) {
                                drawDustPuff(Offset(bx + 22.dp.toPx(), botLaneY + laneH * 0.74f), wavePhase + 1.5f)
                                drawDustPuff(Offset(bx + 32.dp.toPx(), botLaneY + laneH * 0.68f), wavePhase + 3.1f)
                            }
                        }

                        // Detailed articulated 3D miniature mounted knights
                        drawDetailedKnightMiniature(
                            center = Offset(ax, topLaneY + laneH * 0.50f),
                            facingRight = true,
                            primaryColor = colorA,
                            secondaryColor = armsA.secondary.color,
                            trimColor = trimA,
                            isUnhorsed = state.riderA.isUnhorsed,
                            isCharging = isCharging,
                            wave = wavePhase,
                            nearContact = nearContact,
                            horseCoat = horseCoatA,
                            lanceStyle = lanceStyleA,
                            helmPlume = helmPlumeA,
                        )
                        drawDetailedKnightMiniature(
                            center = Offset(bx, botLaneY + laneH * 0.50f),
                            facingRight = false,
                            primaryColor = colorB,
                            secondaryColor = armsB.secondary.color,
                            trimColor = trimB,
                            isUnhorsed = state.riderB.isUnhorsed,
                            isCharging = isCharging,
                            wave = wavePhase,
                            nearContact = nearContact,
                            horseCoat = HorseCoat.DAPPLE,
                            lanceStyle = if (state.circuitBossId != null) LanceStyle.GILDED else LanceStyle.ASH,
                        )

                        // Live atmospheric weather overlay + clash shockwave/splinters
                        drawWeatherParticles(arenaTheme.weather, wavePhase)
                        val flashX = ((ax + bx) / 2f).coerceIn(padX, padX + usableW)
                        drawClashShockwaveAndSplinters(
                            center = Offset(flashX, bMidY),
                            burst = burstProgress.value,
                            splinter = splinterProgress.value,
                            clashEffect = clashEffect,
                        )
                    }
                }

                // Animated floating impact callout banner!
                androidx.compose.animation.AnimatedVisibility(
                    visible = clashPopup != null,
                    enter = scaleIn(initialScale = 0.6f) + fadeIn(),
                    exit = scaleOut(targetScale = 1.25f) + fadeOut(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xE81C110B),
                        border = BorderStroke(2.dp, HeraldicGoldLight),
                        shadowElevation = 8.dp,
                    ) {
                        Text(
                            text = clashPopup.orEmpty(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = HeraldicGoldLight,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("✕ Fail-to-Start (5)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFB2A8))
                Text("Gold Zones: +1 / +2 Strike", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.85f))
            }
        }
    }
}

private fun DrawScope.drawCrowdDotsHorizontal(startX: Float, usableW: Float, y: Float, wave: Float, c1: Color, c2: Color) {
    val count = 22
    for (i in 0 until count) {
        val x = startX + (usableW * i / (count - 1f))
        val bob = sin(wave + i * 0.9f) * 2.dp.toPx()
        val col = when (i % 3) {
            0 -> c1
            1 -> c2
            else -> HeraldicGoldLight
        }
        drawCircle(Color(0x55000000), 4.dp.toPx(), Offset(x, y + bob + 1.5.dp.toPx()))
        drawCircle(col, 3.4.dp.toPx(), Offset(x, y + bob))
    }
}

private fun DrawScope.drawCrowdDotsVertical(x: Float, startY: Float, usableH: Float, wave: Float, c1: Color, c2: Color) {
    val count = 14
    for (i in 0 until count) {
        val y = startY + (usableH * i / (count - 1f))
        val bob = sin(wave + i * 1.1f) * 2.dp.toPx()
        val col = if (i % 2 == 0) c1 else c2
        drawCircle(col.copy(alpha = 0.88f), 3.6.dp.toPx(), Offset(x + bob, y))
    }
}

private fun DrawScope.drawPavilionTent3D(base: Offset, color: Color, trim: Color, wave: Float) {
    drawOval(Color(0x550C0805), Offset(base.x - 10.dp.toPx(), base.y - 3.dp.toPx()), Size(22.dp.toPx(), 7.dp.toPx()))
    val left = Path().apply {
        moveTo(base.x - 11.dp.toPx(), base.y)
        lineTo(base.x, base.y - 16.dp.toPx())
        lineTo(base.x, base.y)
        close()
    }
    val right = Path().apply {
        moveTo(base.x + 11.dp.toPx(), base.y)
        lineTo(base.x, base.y - 16.dp.toPx())
        lineTo(base.x, base.y)
        close()
    }
    drawPath(left, color = color)
    drawPath(right, color = color.copy(alpha = 0.65f))
    drawLine(trim, Offset(base.x, base.y - 16.dp.toPx()), Offset(base.x, base.y), 1.4.dp.toPx())
    val sway = sin(wave) * 2.2.dp.toPx()
    val flag = Path().apply {
        moveTo(base.x, base.y - 16.dp.toPx())
        lineTo(base.x + 11.dp.toPx(), base.y - 13.dp.toPx() + sway)
        lineTo(base.x, base.y - 10.dp.toPx())
        close()
    }
    drawPath(flag, color = HeraldicGoldLight)
}

private fun DrawScope.drawDustPuff(center: Offset, wave: Float) {
    val r1 = (4.8f + sin(wave) * 1.4f).dp.toPx()
    val r2 = (3.4f + cos(wave) * 1.1f).dp.toPx()
    drawCircle(Color(0xFFE0D1B4).copy(alpha = 0.52f), r1, center)
    drawCircle(Color(0xFFF3EAD7).copy(alpha = 0.36f), r2, Offset(center.x - 5.dp.toPx(), center.y - 2.dp.toPx()))
}

private fun DrawScope.drawFailXMark(center: Offset, radius: Float, color: Color) {
    val sw = 2.6.dp.toPx()
    drawLine(Color(0x660A0503), Offset(center.x - radius, center.y - radius + 1.5.dp.toPx()), Offset(center.x + radius, center.y + radius + 1.5.dp.toPx()), sw)
    drawLine(color, Offset(center.x - radius, center.y - radius), Offset(center.x + radius, center.y + radius), sw, cap = StrokeCap.Round)
    drawLine(color, Offset(center.x - radius, center.y + radius), Offset(center.x + radius, center.y - radius), sw, cap = StrokeCap.Round)
}

private fun DrawScope.drawKnightMiniatureVertical(
    center: Offset,
    facingDown: Boolean,
    bodyColor: Color,
    secondaryColor: Color,
    trimColor: Color,
    isUnhorsed: Boolean,
) {
    val dir = if (facingDown) 1f else -1f
    drawOval(Color(0x660B0704), Offset(center.x - 10.dp.toPx(), center.y - 6.dp.toPx()), Size(22.dp.toPx(), 24.dp.toPx()))
    if (!isUnhorsed) {
        val end = Offset(center.x, center.y + dir * 24.dp.toPx())
        drawLine(TiltOakMid, Offset(center.x, center.y - dir * 5.dp.toPx()), end, 3.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(Color(0xFFF5F8FA), 2.5.dp.toPx(), end)
    }
    drawRoundRect(Brush.horizontalGradient(listOf(bodyColor, secondaryColor)), Offset(center.x - 11.dp.toPx(), center.y - 13.dp.toPx()), Size(22.dp.toPx(), 26.dp.toPx()), CornerRadius(7.dp.toPx(), 7.dp.toPx()))
    drawRoundRect(trimColor, Offset(center.x - 11.dp.toPx(), center.y - 13.dp.toPx()), Size(22.dp.toPx(), 26.dp.toPx()), CornerRadius(7.dp.toPx(), 7.dp.toPx()), style = Stroke(1.6.dp.toPx()))
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFAAB4BE), Color(0xFF474E56)), Offset(center.x - 1.dp.toPx(), center.y - 4.dp.toPx()), 7.dp.toPx()), 5.8.dp.toPx(), Offset(center.x, center.y - dir * 2.dp.toPx()))
}
