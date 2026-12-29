package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.KnightHeraldry
import com.example.game.ShieldPattern
import com.example.game.TacticCard
import com.example.ui.theme.DiceRedFace
import com.example.ui.theme.DiceRedInk
import com.example.ui.theme.DiceWhiteFace
import com.example.ui.theme.DiceWhiteInk
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGoldLight
import com.example.ui.theme.KnightCrimsonColor
import com.example.ui.theme.KnightGoldColor
import com.example.ui.theme.KnightGoldTrim
import com.example.ui.theme.KnightIvoryTrim
import com.example.ui.theme.KnightSableColor
import com.example.ui.theme.KnightSapphireColor
import com.example.ui.theme.RoyalSapphire

fun KnightHeraldry.bannerColor(): Color = when (this) {
    KnightHeraldry.CRIMSON -> KnightCrimsonColor
    KnightHeraldry.SAPPHIRE -> KnightSapphireColor
    KnightHeraldry.GOLD -> KnightGoldColor
    KnightHeraldry.SABLE -> KnightSableColor
}

fun KnightHeraldry.trimColor(): Color = when (this) {
    KnightHeraldry.CRIMSON -> KnightIvoryTrim
    KnightHeraldry.SAPPHIRE -> KnightIvoryTrim
    KnightHeraldry.GOLD -> RoyalSapphire
    KnightHeraldry.SABLE -> KnightGoldTrim
}

@DrawableRes
fun TacticCard.drawableRes(): Int = when (this) {
    TacticCard.LUNGE -> R.drawable.img_tactic_lunge
    TacticCard.SHIELD -> R.drawable.img_tactic_shield
    TacticCard.COUNTER -> R.drawable.img_tactic_counter
}

fun TacticCard.accentColor(): Color = when (this) {
    TacticCard.LUNGE -> KnightCrimsonColor
    TacticCard.SHIELD -> RoyalSapphire
    TacticCard.COUNTER -> ForestEmerald
}

/**
 * Medieval heater shield crest supporting all 5 custom heraldic divisions.
 */
@Composable
fun HeraldicShieldCrest(
    heraldry: KnightHeraldry,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    pattern: ShieldPattern = ShieldPattern.STRIPE,
    label: String? = null,
) {
    val baseColor = heraldry.bannerColor()
    val trimColor = heraldry.trimColor()
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val shieldPath = Path().apply {
                moveTo(w * 0.1f, h * 0.08f)
                lineTo(w * 0.9f, h * 0.08f)
                lineTo(w * 0.9f, h * 0.50f)
                cubicTo(w * 0.9f, h * 0.76f, w * 0.68f, h * 0.90f, w * 0.5f, h * 0.96f)
                cubicTo(w * 0.32f, h * 0.90f, w * 0.1f, h * 0.76f, w * 0.1f, h * 0.50f)
                close()
            }
            clipPath(shieldPath) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(baseColor, baseColor.copy(alpha = 0.85f)),
                    ),
                )
                val stripe = trimColor.copy(alpha = 0.90f)
                when (pattern) {
                    ShieldPattern.STRIPE -> {
                        drawLine(stripe, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeWidth = w * 0.15f)
                    }
                    ShieldPattern.QUARTERED -> {
                        drawRect(stripe, topLeft = Offset(w * 0.5f, 0f), size = Size(w * 0.5f, h * 0.48f))
                        drawRect(stripe, topLeft = Offset(0f, h * 0.48f), size = Size(w * 0.5f, h * 0.52f))
                    }
                    ShieldPattern.CHEVRON -> {
                        val chev = Path().apply {
                            moveTo(0f, h * 0.68f)
                            lineTo(w * 0.5f, h * 0.30f)
                            lineTo(w, h * 0.68f)
                        }
                        drawPath(chev, color = stripe, style = Stroke(width = w * 0.16f))
                    }
                    ShieldPattern.CROSS -> {
                        drawLine(stripe, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeWidth = w * 0.16f)
                        drawLine(stripe, Offset(0f, h * 0.45f), Offset(w, h * 0.45f), strokeWidth = w * 0.16f)
                    }
                    ShieldPattern.HALVED -> {
                        drawRect(stripe, topLeft = Offset(w * 0.5f, 0f), size = Size(w * 0.5f, h))
                    }
                }
            }
            drawPath(
                path = shieldPath,
                color = HeraldicGoldLight,
                style = Stroke(width = (w * 0.07f).coerceAtLeast(2f)),
            )
        }
        if (label != null) {
            Surface(
                color = baseColor.copy(alpha = 0.92f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, HeraldicGoldLight),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                )
            }
        }
    }
}

/**
 * Tactile 3D-styled White or Red D6 die with spring tumble bounce animation on each roll.
 */
@Composable
fun DieFace(
    value: Int,
    isRed: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    rollToken: Int = 0,
    caption: String? = null,
) {
    val scale = remember { Animatable(1f) }
    val tilt = remember { Animatable(0f) }

    LaunchedEffect(rollToken, value) {
        if (rollToken > 0) {
            scale.snapTo(0.68f)
            tilt.snapTo(if (isRed) -22f else 22f)
            scale.animateTo(1f, spring(dampingRatio = 0.40f, stiffness = Spring.StiffnessMedium))
        }
    }
    LaunchedEffect(rollToken) {
        if (rollToken > 0) {
            tilt.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
        }
    }

    val faceColor = if (isRed) DiceRedFace else DiceWhiteFace
    val pipColor = if (isRed) DiceRedInk else DiceWhiteInk
    val borderColor = if (isRed) HeraldicGoldLight.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier
                .size(size)
                .scale(scale.value)
                .rotate(tilt.value),
            shape = RoundedCornerShape(10.dp),
            color = faceColor,
            shadowElevation = 4.dp,
            border = BorderStroke(1.5.dp, borderColor),
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.17f)) {
                val w = this.size.width
                val h = this.size.height
                val r = (w * 0.145f).coerceAtLeast(3f)
                val cx = w / 2f
                val cy = h / 2f
                val lx = w * 0.16f
                val rx = w * 0.84f
                val ty = h * 0.16f
                val by = h * 0.84f

                val pips = when (value.coerceIn(1, 6)) {
                    1 -> listOf(Offset(cx, cy))
                    2 -> listOf(Offset(lx, ty), Offset(rx, by))
                    3 -> listOf(Offset(lx, ty), Offset(cx, cy), Offset(rx, by))
                    4 -> listOf(Offset(lx, ty), Offset(rx, ty), Offset(lx, by), Offset(rx, by))
                    5 -> listOf(Offset(lx, ty), Offset(rx, ty), Offset(cx, cy), Offset(lx, by), Offset(rx, by))
                    else -> listOf(
                        Offset(lx, ty), Offset(rx, ty),
                        Offset(lx, cy), Offset(rx, cy),
                        Offset(lx, by), Offset(rx, by),
                    )
                }
                pips.forEach { pt ->
                    drawCircle(color = pipColor, radius = r, center = pt)
                }
            }
        }
        if (caption != null) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TacticCardImage(
    tactic: TacticCard,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val res = tactic.drawableRes()
    val previewPainter = if (LocalInspectionMode.current) painterResource(res) else null
    AsyncImage(
        model = res,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier.aspectRatio(3f / 4f),
    )
}

@Composable
fun ParchmentOrnamentDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(Color.Transparent, color))),
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .size(8.dp)
                .rotate(45f)
                .background(color),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(color, Color.Transparent))),
        )
    }
}

@Composable
fun HeraldicTagPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun DoubleBorderCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    innerTint: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = innerTint,
        shadowElevation = 2.dp,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Box(
            modifier = Modifier
                .padding(3.dp)
                .clip(RoundedCornerShape(13.dp))
                .border(
                    width = 0.75.dp,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(13.dp),
                ),
        ) {
            content()
        }
    }
}
