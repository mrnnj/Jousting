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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.CoatOfArms
import com.example.game.FootCombatState
import com.example.game.FootMove
import com.example.game.FootWeapon
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight
import com.example.ui.theme.TiltOakDark
import com.example.ui.theme.TiltOakHighlight
import com.example.ui.theme.TiltOakMid
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D miniature tabletop circular sandpit melee yard featuring carved oak posts,
 * rope barriers, flickering torch braziers, and two articulated foot knights wearing
 * custom Coat of Arms tabards who lunge, slash, parry with sparks, or feint!
 */
@Composable
fun FootCombatArenaCanvas(
    state: FootCombatState,
    playerArms: CoatOfArms,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "melee_idle")
    val wave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(2100, easing = LinearEasing), RepeatMode.Restart),
        label = "melee_wave",
    )

    val clashAnim = remember { Animatable(0f) }
    val shakeX = remember { Animatable(0f) }
    var clashBadge by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.round, state.playerHp, state.aiHp, state.lastPlayerMove) {
        val pm = state.lastPlayerMove ?: return@LaunchedEffect
        val am = state.lastAiMove ?: return@LaunchedEffect
        clashBadge = when {
            pm == am -> "BLADES LOCK!"
            pm.beats(am) -> "CLEAN HIT!"
            else -> "COUNTERED!"
        }
        clashAnim.snapTo(1f)
        if (pm != am) {
            for (amp in listOf(10f, -8f, 5f, -2f, 0f)) {
                shakeX.animateTo(amp, tween(34))
            }
        }
        clashAnim.animateTo(0f, tween(680))
        delay(550)
        clashBadge = null
    }

    val rivalColor = Color(0xFF282422)
    val rivalSecondary = Color(0xFF8C1D24)
    val rivalTrim = HeraldicGoldLight

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeX.value },
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF2D1E15),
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
                val cx = w / 2f
                val cy = h * 0.54f

                // Timber arena floor surround
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF423022), Color(0xFF291D14))),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                )

                // Circular packed sandpit ring with sunlit depth
                val pitW = w * 0.86f
                val pitH = h * 0.68f
                val pitTopLeft = Offset(cx - pitW / 2f, cy - pitH / 2f)
                drawOval(Color(0x550A0603), Offset(pitTopLeft.x, pitTopLeft.y + 4.dp.toPx()), Size(pitW, pitH))
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFE5CAA0), Color(0xFFC29E6E), Color(0xFF856642)),
                        Offset(cx, cy - pitH * 0.14f),
                        pitW * 0.55f,
                    ),
                    topLeft = pitTopLeft,
                    size = Size(pitW, pitH),
                )
                drawOval(TiltOakDark, pitTopLeft, Size(pitW, pitH), style = Stroke(3.dp.toPx()))

                // Carved oak fence posts + rope rails around the pit
                val posts = listOf(0.06f, 0.24f, 0.50f, 0.76f, 0.94f)
                val postCoords = posts.map { t ->
                    val ang = Math.PI + t * Math.PI
                    Offset(cx + (cos(ang) * pitW * 0.49f).toFloat(), cy + (sin(ang) * pitH * 0.49f).toFloat())
                }
                for (i in 0 until postCoords.lastIndex) {
                    val a = postCoords[i]
                    val b = postCoords[i + 1]
                    val sag = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f + 5.dp.toPx())
                    val rope = Path().apply {
                        moveTo(a.x, a.y - 12.dp.toPx())
                        quadraticTo(sag.x, sag.y - 12.dp.toPx(), b.x, b.y - 12.dp.toPx())
                    }
                    drawPath(rope, Color(0xFFC9AB7D), style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
                }
                postCoords.forEach { p ->
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(TiltOakHighlight, TiltOakMid, TiltOakDark)),
                        topLeft = Offset(p.x - 4.dp.toPx(), p.y - 18.dp.toPx()),
                        size = Size(8.dp.toPx(), 20.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    )
                }

                // Glowing corner braziers
                drawTorchBrazier(Offset(w * 0.11f, h * 0.24f), wave)
                drawTorchBrazier(Offset(w * 0.89f, h * 0.24f), wave + 1.4f)
                drawTorchBrazier(Offset(w * 0.11f, h * 0.82f), wave + 2.5f)
                drawTorchBrazier(Offset(w * 0.89f, h * 0.82f), wave + 0.8f)

                // Lunge displacement animated when moves resolve
                val lungeAmt = clashAnim.value * 26.dp.toPx()
                val bobA = sin(wave * 1.4f) * 2.dp.toPx()
                val bobB = cos(wave * 1.4f) * 2.dp.toPx()

                val pShift = when (state.lastPlayerMove) {
                    FootMove.SLASH -> lungeAmt
                    FootMove.FEINT -> lungeAmt * 0.65f
                    FootMove.PARRY -> -lungeAmt * 0.18f
                    null -> 0f
                }
                val aShift = when (state.lastAiMove) {
                    FootMove.SLASH -> -lungeAmt
                    FootMove.FEINT -> -lungeAmt * 0.65f
                    FootMove.PARRY -> lungeAmt * 0.18f
                    null -> 0f
                }

                // Two articulated 3D miniature foot knights
                drawFootKnightMiniature(
                    base = Offset(cx - 56.dp.toPx() + pShift, cy + 18.dp.toPx() + bobA),
                    facingRight = true,
                    primary = playerArms.primary.color,
                    secondary = playerArms.secondary.color,
                    trim = playerArms.trim.highlightColor,
                    move = state.lastPlayerMove,
                    actionProgress = clashAnim.value,
                    weapon = state.weapon,
                )
                drawFootKnightMiniature(
                    base = Offset(cx + 56.dp.toPx() + aShift, cy + 18.dp.toPx() + bobB),
                    facingRight = false,
                    primary = rivalColor,
                    secondary = rivalSecondary,
                    trim = rivalTrim,
                    move = state.lastAiMove,
                    actionProgress = clashAnim.value,
                    weapon = FootWeapon.LONGSWORD,
                )

                // Spark burst at crossed blades center
                if (clashAnim.value > 0f) {
                    val sparkCenter = Offset(cx, cy - 12.dp.toPx())
                    val sR = (8f + (1f - clashAnim.value) * 28f).dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFFFFCE2).copy(alpha = clashAnim.value), HeraldicGold.copy(alpha = clashAnim.value * 0.55f), Color.Transparent),
                            sparkCenter,
                            sR,
                        ),
                        radius = sR,
                        center = sparkCenter,
                    )
                    for (i in 0 until 8) {
                        val a = i * 45.0 * Math.PI / 180.0
                        val r0 = sR * 0.25f
                        drawLine(
                            Color(0xFFFFF5CC).copy(alpha = clashAnim.value),
                            Offset(sparkCenter.x + (cos(a) * r0).toFloat(), sparkCenter.y + (sin(a) * r0).toFloat()),
                            Offset(sparkCenter.x + (cos(a) * sR).toFloat(), sparkCenter.y + (sin(a) * sR).toFloat()),
                            2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = clashBadge != null,
                enter = scaleIn(initialScale = 0.65f) + fadeIn(),
                exit = scaleOut(targetScale = 1.2f) + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xE81C110B),
                    border = BorderStroke(1.8.dp, HeraldicGoldLight),
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = clashBadge.orEmpty(),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = HeraldicGoldLight,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawFootKnightMiniature(
    base: Offset,
    facingRight: Boolean,
    primary: Color,
    secondary: Color,
    trim: Color,
    move: FootMove?,
    actionProgress: Float,
    weapon: FootWeapon = FootWeapon.LONGSWORD,
) {
    val dir = if (facingRight) 1f else -1f

    // Ground contact shadow
    drawOval(Color(0x6E0A0603), Offset(base.x - 18.dp.toPx(), base.y - 4.dp.toPx()), Size(36.dp.toPx(), 10.dp.toPx()))

    // Armored steel greaves / boots
    drawLine(Color(0xFF6B747E), Offset(base.x - 7.dp.toPx(), base.y - 16.dp.toPx()), Offset(base.x - 10.dp.toPx(), base.y), 6.dp.toPx(), cap = StrokeCap.Round)
    drawLine(Color(0xFF8B95A1), Offset(base.x + 7.dp.toPx(), base.y - 16.dp.toPx()), Offset(base.x + 11.dp.toPx(), base.y), 6.dp.toPx(), cap = StrokeCap.Round)

    // Heraldic tabard surcoat over plate armor
    val tabard = Path().apply {
        moveTo(base.x - 13.dp.toPx(), base.y - 44.dp.toPx())
        lineTo(base.x + 13.dp.toPx(), base.y - 44.dp.toPx())
        lineTo(base.x + 15.dp.toPx(), base.y - 14.dp.toPx())
        lineTo(base.x, base.y - 10.dp.toPx())
        lineTo(base.x - 15.dp.toPx(), base.y - 14.dp.toPx())
        close()
    }
    drawPath(tabard, Brush.verticalGradient(listOf(primary, secondary)))
    drawPath(tabard, trim, style = Stroke(1.6.dp.toPx()))

    // Specular steel pauldrons
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF9EA8B3), Color(0xFF3E454C))), 7.dp.toPx(), Offset(base.x - 13.dp.toPx(), base.y - 42.dp.toPx()))
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF9EA8B3), Color(0xFF3E454C))), 7.dp.toPx(), Offset(base.x + 13.dp.toPx(), base.y - 42.dp.toPx()))

    // Great helm + visor + feathered crest plume
    val helmCenter = Offset(base.x, base.y - 54.dp.toPx())
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFB4BEC8), Color(0xFF474E56)), Offset(helmCenter.x - 2.dp.toPx(), helmCenter.y - 3.dp.toPx()), 12.dp.toPx()), 10.dp.toPx(), helmCenter)
    drawLine(Color(0xFF1E2226), Offset(helmCenter.x + dir * 2.dp.toPx(), helmCenter.y - 1.dp.toPx()), Offset(helmCenter.x + dir * 8.dp.toPx(), helmCenter.y - 1.dp.toPx()), 2.dp.toPx())
    val plume = Path().apply {
        moveTo(helmCenter.x, helmCenter.y - 9.dp.toPx())
        quadraticTo(helmCenter.x - dir * 13.dp.toPx(), helmCenter.y - 22.dp.toPx(), helmCenter.x - dir * 18.dp.toPx(), helmCenter.y - 8.dp.toPx())
    }
    drawPath(plume, trim, style = Stroke(3.6.dp.toPx(), cap = StrokeCap.Round))

    // Longsword arm with animated swing angle
    val swordAngle = when (move) {
        FootMove.SLASH -> dir * (-20f + 58f * actionProgress)
        FootMove.FEINT -> dir * (15f - 30f * actionProgress)
        FootMove.PARRY -> dir * -35f
        null -> dir * -22f
    }
    val hand = Offset(base.x + dir * 12.dp.toPx(), base.y - 32.dp.toPx())
    rotate(degrees = swordAngle, pivot = hand) {
        when (weapon) {
            FootWeapon.LONGSWORD -> {
                drawLine(Color(0xFFE6ECF2), hand, Offset(hand.x + dir * 28.dp.toPx(), hand.y - 26.dp.toPx()), 3.4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color.White, hand, Offset(hand.x + dir * 28.dp.toPx(), hand.y - 26.dp.toPx()), 1.4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(HeraldicGoldLight, Offset(hand.x - dir * 5.dp.toPx(), hand.y - 5.dp.toPx()), Offset(hand.x + dir * 6.dp.toPx(), hand.y + 4.dp.toPx()), 3.2.dp.toPx(), cap = StrokeCap.Round)
            }
            FootWeapon.MACE -> {
                val head = Offset(hand.x + dir * 22.dp.toPx(), hand.y - 21.dp.toPx())
                drawLine(TiltOakDark, hand, head, 3.6.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFF9EA8B3), Color(0xFF424A52)), head, 9.dp.toPx()),
                    radius = 7.dp.toPx(),
                    center = head,
                )
                drawCircle(HeraldicGoldLight, 7.dp.toPx(), head, style = Stroke(1.3.dp.toPx()))
            }
            FootWeapon.HALBERD -> {
                val tip = Offset(hand.x + dir * 34.dp.toPx(), hand.y - 34.dp.toPx())
                drawLine(TiltOakMid, Offset(hand.x - dir * 6.dp.toPx(), hand.y + 8.dp.toPx()), tip, 3.2.dp.toPx(), cap = StrokeCap.Round)
                val axeHead = Path().apply {
                    moveTo(hand.x + dir * 24.dp.toPx(), hand.y - 23.dp.toPx())
                    lineTo(hand.x + dir * 31.dp.toPx(), hand.y - 16.dp.toPx())
                    lineTo(hand.x + dir * 28.dp.toPx(), hand.y - 29.dp.toPx())
                    close()
                }
                drawPath(axeHead, Color(0xFFE6ECF2))
                drawPath(axeHead, HeraldicGoldLight, style = Stroke(1.dp.toPx()))
            }
        }
    }

    // Heater Buckler Shield raised higher when parrying
    val shieldLift = if (move == FootMove.PARRY) -10.dp.toPx() * (0.4f + actionProgress * 0.6f) else 0f
    val sc = Offset(base.x + dir * 15.dp.toPx(), base.y - 28.dp.toPx() + shieldLift)
    val shield = Path().apply {
        moveTo(sc.x - 8.dp.toPx(), sc.y - 10.dp.toPx())
        lineTo(sc.x + 8.dp.toPx(), sc.y - 10.dp.toPx())
        lineTo(sc.x + 7.dp.toPx(), sc.y + 3.dp.toPx())
        lineTo(sc.x, sc.y + 12.dp.toPx())
        lineTo(sc.x - 7.dp.toPx(), sc.y + 3.dp.toPx())
        close()
    }
    drawPath(shield, Brush.verticalGradient(listOf(primary, secondary)))
    drawPath(shield, trim, style = Stroke(2.dp.toPx()))
}
