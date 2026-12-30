package com.example.ui.components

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
import androidx.compose.ui.unit.dp
import com.example.game.ClashEffect
import com.example.game.HelmPlume
import com.example.game.HorseCoat
import com.example.game.LanceStyle
import com.example.game.WeatherKind
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight
import com.example.ui.theme.TiltOakDark
import com.example.ui.theme.TiltOakHighlight
import com.example.ui.theme.TiltOakMid
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawWeatherParticles(weather: WeatherKind, wave: Float) {
    when (weather) {
        WeatherKind.NONE -> Unit
        WeatherKind.RAIN -> {
            for (i in 0 until 26) {
                val px = ((i * 73f + wave * 38f) % size.width)
                val py = ((i * 41f + wave * 125f) % size.height)
                drawLine(
                    color = Color(0x66DCEEFF),
                    start = Offset(px, py),
                    end = Offset(px - 6.dp.toPx(), py + 14.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        WeatherKind.SNOW -> {
            for (i in 0 until 24) {
                val drift = sin(wave + i * 0.8f) * 8.dp.toPx()
                val px = ((i * 67f) % size.width) + drift
                val py = ((i * 39f + wave * 32f) % size.height)
                drawCircle(
                    color = Color(0xCCFFFFFF),
                    radius = (1.6f + (i % 3) * 0.7f).dp.toPx(),
                    center = Offset(px, py),
                )
            }
        }
        WeatherKind.LEAVES -> {
            val colors = listOf(Color(0xFFE07A28), Color(0xFFD9A32A), Color(0xFFB54128))
            for (i in 0 until 14) {
                val drift = sin(wave + i * 1.1f) * 14.dp.toPx()
                val px = ((i * 89f + wave * 18f) % size.width) + drift
                val py = ((i * 53f + wave * 28f) % size.height)
                rotate(degrees = (wave * 40f + i * 33f), pivot = Offset(px, py)) {
                    drawOval(
                        color = colors[i % colors.size].copy(alpha = 0.85f),
                        topLeft = Offset(px - 3.5.dp.toPx(), py - 2.dp.toPx()),
                        size = Size(7.dp.toPx(), 4.dp.toPx()),
                    )
                }
            }
        }
        WeatherKind.EMBERS -> {
            for (i in 0 until 16) {
                val sway = sin(wave * 1.3f + i) * 6.dp.toPx()
                val px = ((i * 77f) % size.width) + sway
                val rawY = size.height - ((i * 43f + wave * 34f) % size.height)
                val alpha = 0.45f + 0.4f * sin(wave * 2f + i).toFloat().coerceAtLeast(0f)
                drawCircle(
                    color = Color(0xFFFFB74D).copy(alpha = alpha),
                    radius = (1.5f + (i % 2) * 0.8f).dp.toPx(),
                    center = Offset(px, rawY),
                )
            }
        }
        WeatherKind.GOLD_MOTES -> {
            for (i in 0 until 20) {
                val sway = sin(wave * 0.9f + i * 1.1f) * 9.dp.toPx()
                val px = ((i * 71f) % size.width) + sway
                val py = size.height - ((i * 37f + wave * 20f) % size.height)
                val pulse = 0.4f + 0.55f * sin(wave * 2.2f + i * 0.7f).coerceAtLeast(0f)
                drawCircle(
                    color = Color(0xFFFFE57F).copy(alpha = pulse),
                    radius = (1.6f + (i % 3) * 0.7f).dp.toPx(),
                    center = Offset(px, py),
                )
                if (i % 3 == 0) {
                    drawCircle(
                        color = Color.White.copy(alpha = pulse * 0.75f),
                        radius = 0.9.dp.toPx(),
                        center = Offset(px, py),
                    )
                }
            }
        }
    }
}

internal fun DrawScope.drawTorchBrazier(pos: Offset, wave: Float) {
    val flicker = 0.88f + 0.16f * sin(wave * 3.1f + pos.x * 0.05f)
    // Ambient warm glow pool
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x66FFAA33), Color(0x22FF6B1A), Color.Transparent),
            center = pos,
            radius = 22.dp.toPx() * flicker,
        ),
        radius = 22.dp.toPx() * flicker,
        center = pos,
    )
    // Iron bowl
    drawCircle(Color(0xFF1F1B18), 5.5.dp.toPx(), pos)
    drawCircle(Color(0xFF4A423C), 4.2.dp.toPx(), pos, style = Stroke(1.2.dp.toPx()))
    // Flame core
    val flame = Path().apply {
        moveTo(pos.x - 3.6.dp.toPx(), pos.y + 0.5.dp.toPx())
        quadraticTo(pos.x - 1.5.dp.toPx(), pos.y - 6.dp.toPx() * flicker, pos.x + sin(wave * 4f) * 1.5.dp.toPx(), pos.y - 9.dp.toPx() * flicker)
        quadraticTo(pos.x + 2.dp.toPx(), pos.y - 5.dp.toPx() * flicker, pos.x + 3.6.dp.toPx(), pos.y + 0.5.dp.toPx())
        close()
    }
    drawPath(flame, Color(0xFFFF7A1A))
    drawCircle(Color(0xFFFFE57F), 2.3.dp.toPx(), Offset(pos.x, pos.y - 1.5.dp.toPx()))
}

internal fun DrawScope.drawGrandstandBanners(startX: Float, usableW: Float, y: Float, wave: Float, c1: Color, c2: Color) {
    // Timber railing posts
    val posts = 6
    for (i in 0 until posts) {
        val px = startX + (usableW * i / (posts - 1f))
        val col = if (i % 2 == 0) c1 else c2
        val sway = sin(wave + i * 0.7f) * 2.dp.toPx()
        val banner = Path().apply {
            moveTo(px - 4.5.dp.toPx(), y)
            lineTo(px + 4.5.dp.toPx(), y)
            lineTo(px + 4.5.dp.toPx() + sway * 0.5f, y + 11.dp.toPx())
            lineTo(px + sway, y + 15.dp.toPx())
            lineTo(px - 4.5.dp.toPx() + sway * 0.5f, y + 11.dp.toPx())
            close()
        }
        drawPath(banner, col.copy(alpha = 0.88f))
        drawLine(HeraldicGoldLight.copy(alpha = 0.85f), Offset(px - 4.5.dp.toPx(), y), Offset(px + 4.5.dp.toPx(), y), 1.4.dp.toPx())
    }
}

/**
 * Rich articulated 3D miniature mounted knight & galloping destrier.
 * Includes animated stride bounce, articulated legs, flowing caparison draped in coat-of-arms colors,
 * heraldic shield strapped to the rider's flank, steel pauldrons/helm, billowing plume, and tapered lance.
 */
internal fun DrawScope.drawDetailedKnightMiniature(
    center: Offset,
    facingRight: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    trimColor: Color,
    isUnhorsed: Boolean,
    isCharging: Boolean,
    wave: Float,
    nearContact: Boolean,
    horseCoat: HorseCoat = HorseCoat.BAY,
    lanceStyle: LanceStyle = LanceStyle.ASH,
    helmPlume: HelmPlume = HelmPlume.TRIM,
) {
    val dir = if (facingRight) 1f else -1f
    val gallop = if (isCharging && !isUnhorsed) sin(wave * 3.8f + (if (facingRight) 0f else 1.6f)) else 0f
    val bounceY = -kotlin.math.abs(gallop) * 3.2.dp.toPx()
    val tiltDeg = if (isUnhorsed) -dir * 42f else gallop * 4.5f

    // Grounded miniature shadow beneath the hooves (stays pinned to turf!)
    drawOval(
        color = Color(0x6E0A0603),
        topLeft = Offset(center.x - 19.dp.toPx(), center.y + 8.dp.toPx()),
        size = Size(38.dp.toPx(), 10.dp.toPx()),
    )

    val figCenter = Offset(center.x, center.y + bounceY)

    rotate(degrees = tiltDeg, pivot = figCenter) {
        // Tail streaming behind horse
        val tailPath = Path().apply {
            moveTo(figCenter.x - dir * 13.dp.toPx(), figCenter.y + 1.dp.toPx())
            quadraticTo(
                figCenter.x - dir * 22.dp.toPx(),
                figCenter.y - 2.dp.toPx() + gallop * 2.dp.toPx(),
                figCenter.x - dir * 24.dp.toPx(),
                figCenter.y + 7.dp.toPx(),
            )
        }
        drawPath(tailPath, horseCoat.tailColor, style = Stroke(3.4.dp.toPx(), cap = StrokeCap.Round))

        // Articulated galloping horse legs
        val stride = gallop * 5.dp.toPx()
        val legColor = horseCoat.legColor
        val hoofColor = horseCoat.hoofColor
        val legs = listOf(
            Offset(figCenter.x - dir * 10.dp.toPx(), figCenter.y + 7.dp.toPx()) to Offset(figCenter.x - dir * 13.dp.toPx() - stride, figCenter.y + 15.dp.toPx()),
            Offset(figCenter.x - dir * 5.dp.toPx(), figCenter.y + 7.dp.toPx()) to Offset(figCenter.x - dir * 4.dp.toPx() + stride * 0.7f, figCenter.y + 14.dp.toPx()),
            Offset(figCenter.x + dir * 6.dp.toPx(), figCenter.y + 7.dp.toPx()) to Offset(figCenter.x + dir * 9.dp.toPx() + stride, figCenter.y + 15.dp.toPx()),
            Offset(figCenter.x + dir * 10.dp.toPx(), figCenter.y + 7.dp.toPx()) to Offset(figCenter.x + dir * 15.dp.toPx() - stride * 0.6f, figCenter.y + 14.dp.toPx()),
        )
        legs.forEach { (hip, hoof) ->
            drawLine(legColor, hip, hoof, 2.8.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(hoofColor, 1.8.dp.toPx(), hoof)
        }

        // Barded horse neck & armored chanfron head
        val neckPath = Path().apply {
            moveTo(figCenter.x + dir * 8.dp.toPx(), figCenter.y - 2.dp.toPx())
            quadraticTo(figCenter.x + dir * 16.dp.toPx(), figCenter.y - 9.dp.toPx(), figCenter.x + dir * 20.dp.toPx(), figCenter.y - 5.dp.toPx())
            lineTo(figCenter.x + dir * 18.dp.toPx(), figCenter.y + 3.dp.toPx())
            lineTo(figCenter.x + dir * 9.dp.toPx(), figCenter.y + 6.dp.toPx())
            close()
        }
        drawPath(neckPath, Brush.linearGradient(listOf(primaryColor, secondaryColor)))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, Color(0xFFB4BEC8), Color(0xFF474E56))),
            radius = 4.2.dp.toPx(),
            center = Offset(figCenter.x + dir * 19.5.dp.toPx(), figCenter.y - 3.5.dp.toPx()),
        )
        drawCircle(trimColor, 4.2.dp.toPx(), Offset(figCenter.x + dir * 19.5.dp.toPx(), figCenter.y - 3.5.dp.toPx()), style = Stroke(0.9.dp.toPx()))

        // Flowing heraldic caparison blanket (two-tone Coat of Arms drapery)
        val bodyW = 28.dp.toPx()
        val bodyH = 16.dp.toPx()
        val bodyTopLeft = Offset(figCenter.x - bodyW / 2f, figCenter.y - 6.dp.toPx())
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(primaryColor, secondaryColor)),
            topLeft = bodyTopLeft,
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
        )
        // Diagonal heraldic stripe across caparison
        drawLine(
            color = trimColor.copy(alpha = 0.72f),
            start = Offset(bodyTopLeft.x + 5.dp.toPx(), bodyTopLeft.y + 1.dp.toPx()),
            end = Offset(bodyTopLeft.x + bodyW - 5.dp.toPx(), bodyTopLeft.y + bodyH - 1.dp.toPx()),
            strokeWidth = 2.2.dp.toPx(),
        )
        drawRoundRect(
            color = trimColor,
            topLeft = bodyTopLeft,
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
            style = Stroke(1.6.dp.toPx()),
        )

        // Armored knight torso + pauldrons
        val torso = Offset(figCenter.x - dir * 1.dp.toPx(), figCenter.y - 7.5.dp.toPx())
        drawRoundRect(
            brush = Brush.radialGradient(listOf(Color(0xFFF0F4F8), Color(0xFF9EA8B3), Color(0xFF424A52))),
            topLeft = Offset(torso.x - 6.dp.toPx(), torso.y - 4.dp.toPx()),
            size = Size(12.dp.toPx(), 10.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )

        // Mini heraldic shield mounted on knight's chest/flank
        val sCenter = Offset(figCenter.x + dir * 4.dp.toPx(), figCenter.y - 2.dp.toPx())
        val shieldPath = Path().apply {
            moveTo(sCenter.x - 4.5.dp.toPx(), sCenter.y - 5.dp.toPx())
            lineTo(sCenter.x + 4.5.dp.toPx(), sCenter.y - 5.dp.toPx())
            lineTo(sCenter.x + 4.dp.toPx(), sCenter.y + 1.5.dp.toPx())
            lineTo(sCenter.x, sCenter.y + 5.5.dp.toPx())
            lineTo(sCenter.x - 4.dp.toPx(), sCenter.y + 1.5.dp.toPx())
            close()
        }
        drawPath(shieldPath, primaryColor)
        drawPath(shieldPath, trimColor, style = Stroke(1.2.dp.toPx()))

        // Tapered 3D lance lowering toward point of contact
        if (!isUnhorsed) {
            val tipDrop = if (nearContact) 1.dp.toPx() else -6.dp.toPx()
            val lanceStart = Offset(figCenter.x - dir * 8.dp.toPx(), figCenter.y - 4.dp.toPx())
            val lanceEnd = Offset(figCenter.x + dir * 32.dp.toPx(), figCenter.y - 5.dp.toPx() + tipDrop)
            drawLine(
                brush = Brush.linearGradient(listOf(lanceStyle.lightColor, lanceStyle.midColor, lanceStyle.darkColor), lanceStart, lanceEnd),
                start = lanceStart,
                end = lanceEnd,
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            if (lanceStyle.striped) {
                for (seg in 1..4) {
                    val t0 = seg * 0.19f
                    val t1 = (t0 + 0.09f).coerceAtMost(0.95f)
                    val s = Offset(lanceStart.x + (lanceEnd.x - lanceStart.x) * t0, lanceStart.y + (lanceEnd.y - lanceStart.y) * t0)
                    val e = Offset(lanceStart.x + (lanceEnd.x - lanceStart.x) * t1, lanceStart.y + (lanceEnd.y - lanceStart.y) * t1)
                    drawLine(lanceStyle.lightColor, s, e, strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
                }
            }
            // Metallic cone vamplate handguard
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, Color(0xFF9EA8B3), Color(0xFF434B54))),
                radius = 4.dp.toPx(),
                center = Offset(figCenter.x + dir * 6.dp.toPx(), figCenter.y - 4.5.dp.toPx()),
            )
            // Pennant under lance tip
            val flagSway = sin(wave * 3f + (if (facingRight) 0f else 1.2f)) * 2.dp.toPx()
            val pennant = Path().apply {
                moveTo(figCenter.x + dir * 21.dp.toPx(), figCenter.y - 5.dp.toPx() + tipDrop * 0.7f)
                lineTo(figCenter.x + dir * 13.dp.toPx(), figCenter.y - 1.dp.toPx() + flagSway)
                lineTo(figCenter.x + dir * 23.dp.toPx(), figCenter.y - 4.dp.toPx() + tipDrop * 0.7f)
                close()
            }
            drawPath(pennant, primaryColor)
            // Steel coronel tip glint
            drawCircle(Color(0xFFFFFFFF), 2.7.dp.toPx(), lanceEnd)
        }

        // Specular hammered steel helm + visor slit
        val helmCenter = Offset(figCenter.x - dir * 1.dp.toPx(), figCenter.y - 12.5.dp.toPx())
        drawCircle(Color(0x550B0704), 6.2.dp.toPx(), Offset(helmCenter.x + 1.dp.toPx(), helmCenter.y + 1.5.dp.toPx()))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White, Color(0xFFB4BEC8), Color(0xFF495057)),
                Offset(helmCenter.x - 2.dp.toPx(), helmCenter.y - 2.dp.toPx()),
                8.5.dp.toPx(),
            ),
            radius = 6.2.dp.toPx(),
            center = helmCenter,
        )
        drawLine(
            Color(0xFF1E2226),
            Offset(helmCenter.x + dir * 1.dp.toPx(), helmCenter.y - 0.5.dp.toPx()),
            Offset(helmCenter.x + dir * 5.dp.toPx(), helmCenter.y - 0.5.dp.toPx()),
            1.4.dp.toPx(),
        )
        drawCircle(trimColor.copy(alpha = 0.85f), 6.2.dp.toPx(), helmCenter, style = Stroke(1.1.dp.toPx()))

        // Billowing feathered crest plume
        val plumeColor = helmPlume.resolveColor(trimColor)
        val plumePath = Path().apply {
            moveTo(helmCenter.x - dir * 1.5.dp.toPx(), helmCenter.y - 5.dp.toPx())
            quadraticTo(
                helmCenter.x - dir * 11.dp.toPx(),
                helmCenter.y - 16.dp.toPx() + gallop * 2.4.dp.toPx(),
                helmCenter.x - dir * 17.dp.toPx(),
                helmCenter.y - 3.5.dp.toPx(),
            )
        }
        drawPath(plumePath, color = plumeColor, style = Stroke(helmPlume.thicknessDp.dp.toPx(), cap = StrokeCap.Round))
        if (helmPlume != HelmPlume.TRIM) {
            val highlightPlume = Path().apply {
                moveTo(helmCenter.x - dir * 2.dp.toPx(), helmCenter.y - 6.dp.toPx())
                quadraticTo(
                    helmCenter.x - dir * 10.dp.toPx(),
                    helmCenter.y - 14.dp.toPx() + gallop * 2.dp.toPx(),
                    helmCenter.x - dir * 14.5.dp.toPx(),
                    helmCenter.y - 5.dp.toPx(),
                )
            }
            drawPath(highlightPlume, color = Color.White.copy(alpha = 0.28f), style = Stroke(1.4.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

internal fun DrawScope.drawClashShockwaveAndSplinters(
    center: Offset,
    burst: Float,
    splinter: Float,
    clashEffect: ClashEffect = ClashEffect.CLASSIC_WOOD,
) {
    val ringTint = when (clashEffect) {
        ClashEffect.CLASSIC_WOOD -> HeraldicGoldLight
        ClashEffect.GOLDEN_SPARKS -> Color(0xFFFFE066)
        ClashEffect.FROST_SHARDS -> Color(0xFFB3ECFF)
        ClashEffect.THUNDER_STREAKS -> Color(0xFFD6C2FF)
        ClashEffect.ROYAL_FLAME -> Color(0xFFFF7A2E)
    }
    val coreTint = when (clashEffect) {
        ClashEffect.CLASSIC_WOOD -> HeraldicGold
        ClashEffect.GOLDEN_SPARKS -> Color(0xFFFFB800)
        ClashEffect.FROST_SHARDS -> Color(0xFF4FC3F7)
        ClashEffect.THUNDER_STREAKS -> Color(0xFF7C4DFF)
        ClashEffect.ROYAL_FLAME -> Color(0xFFD9381E)
    }
    val shardA = when (clashEffect) {
        ClashEffect.CLASSIC_WOOD -> TiltOakHighlight
        ClashEffect.GOLDEN_SPARKS -> Color(0xFFFFE57F)
        ClashEffect.FROST_SHARDS -> Color(0xFFE1F5FE)
        ClashEffect.THUNDER_STREAKS -> Color(0xFFEDE7F6)
        ClashEffect.ROYAL_FLAME -> Color(0xFFFFB74D)
    }
    val shardB = when (clashEffect) {
        ClashEffect.CLASSIC_WOOD -> Color(0xFFD2A679)
        ClashEffect.GOLDEN_SPARKS -> Color(0xFFFFB300)
        ClashEffect.FROST_SHARDS -> Color(0xFF29B6F6)
        ClashEffect.THUNDER_STREAKS -> Color(0xFFB388FF)
        ClashEffect.ROYAL_FLAME -> Color(0xFFFF5722)
    }

    if (burst > 0f) {
        val ringR = (14f + (1f - burst) * 48f).dp.toPx()
        drawCircle(
            color = ringTint.copy(alpha = burst * 0.72f),
            radius = ringR,
            center = center,
            style = Stroke(width = (3.5f * burst + 0.8f).dp.toPx()),
        )
        val outerR = (14f + (1f - burst) * 34f).dp.toPx()
        val innerR = outerR * 0.42f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFFCE0).copy(alpha = burst * 0.94f), coreTint.copy(alpha = burst * 0.56f), Color.Transparent),
                center,
                outerR,
            ),
            radius = outerR,
            center = center,
        )
        for (r in 0 until 12) {
            val angle = (r * 30.0) * (Math.PI / 180.0)
            drawLine(
                ringTint.copy(alpha = burst),
                Offset(center.x + (cos(angle) * innerR).toFloat(), center.y + (sin(angle) * innerR).toFloat()),
                Offset(center.x + (cos(angle) * outerR).toFloat(), center.y + (sin(angle) * outerR).toFloat()),
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
    if (splinter > 0f) {
        val t = 1f - splinter
        val shards = listOf(
            -1.4f to -1.7f, 1.5f to -2.0f, -0.9f to 1.6f, 1.8f to 1.3f,
            0.3f to -2.3f, -1.9f to 0.5f, 1.0f to -0.9f, -0.3f to -1.4f, 1.2f to 0.4f,
        )
        shards.forEachIndexed { idx, (vx, vy) ->
            val sx = center.x + vx * t * 44.dp.toPx()
            val sy = center.y + vy * t * 34.dp.toPx() + t * t * 20.dp.toPx()
            val len = 10.5.dp.toPx()
            val ang = t * 6.2f + idx
            drawLine(
                Color(0x660B0704).copy(alpha = splinter * 0.6f),
                Offset(sx - cos(ang) * len / 2f, sy - sin(ang) * len / 2f + 3.dp.toPx()),
                Offset(sx + cos(ang) * len / 2f, sy + sin(ang) * len / 2f + 3.dp.toPx()),
                2.8.dp.toPx(),
            )
            drawLine(
                (if (idx % 2 == 0) shardA else shardB).copy(alpha = splinter),
                Offset(sx - cos(ang) * len / 2f, sy - sin(ang) * len / 2f),
                Offset(sx + cos(ang) * len / 2f, sy + sin(ang) * len / 2f),
                2.6.dp.toPx(),
            )
        }
    }
}
