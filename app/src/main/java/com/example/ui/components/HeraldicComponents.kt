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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.game.CoatOfArms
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
 * 3D beveled heraldic heater/custom shield crest with metallic rim, rivets,
 * enamel specular sheen, and raised embossed charge.
 */
@Composable
fun HeraldicShieldCrest(
    heraldry: KnightHeraldry,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    pattern: ShieldPattern = ShieldPattern.STRIPE,
    coatOfArms: CoatOfArms? = null,
    label: String? = null,
) {
    val arms = remember(heraldry, pattern, coatOfArms) {
        coatOfArms ?: CoatOfArms.defaultFor(heraldry, pattern)
    }
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCoatOfArms3D(arms = arms)
        }
        if (label != null) {
            Surface(
                color = arms.primary.color.copy(alpha = 0.92f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, arms.trim.highlightColor),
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
 * Sculpted 3D beveled Ivory or Crimson tabletop D6 die with concave shaded pips,
 * ground drop shadow, specular lip highlight, and spring 3D tumble animation.
 */
@Composable
fun DieFace(
    value: Int,
    isRed: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    rollToken: Int = 0,
    caption: String? = null,
) {
    val scale = remember { Animatable(1f) }
    val rotX = remember { Animatable(0f) }
    val rotY = remember { Animatable(0f) }

    LaunchedEffect(rollToken, value) {
        if (rollToken > 0) {
            scale.snapTo(0.62f)
            scale.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
        }
    }
    LaunchedEffect(rollToken) {
        if (rollToken > 0) {
            rotX.snapTo(if (isRed) -36f else 36f)
            rotY.snapTo(if (isRed) -32f else 32f)
            rotX.animateTo(0f, spring(dampingRatio = 0.46f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    LaunchedEffect(rollToken) {
        if (rollToken > 0) {
            rotY.animateTo(0f, spring(dampingRatio = 0.46f, stiffness = Spring.StiffnessMediumLow))
        }
    }

    val faceTop = if (isRed) Color(0xFFD64545) else Color(0xFFFFFCF6)
    val faceBottom = if (isRed) Color(0xFF7B141A) else Color(0xFFD8CEBC)
    val sideRim = if (isRed) Color(0xFF560D12) else Color(0xFFAFA28E)
    val bevelHighlight = if (isRed) Color(0xFFFFB3B0).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.90f)
    val pipColor = if (isRed) DiceRedInk else DiceWhiteInk
    val pipRim = if (isRed) Color(0x66000000) else Color(0x38FFFFFF)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    rotationX = rotX.value
                    rotationY = rotY.value
                    cameraDistance = 10f * density
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                val corner = w * 0.22f

                // Ground drop shadow
                drawRoundRect(
                    color = Color(0x45120A06),
                    topLeft = Offset(w * 0.06f, h * 0.12f),
                    size = Size(w * 0.90f, h * 0.88f),
                    cornerRadius = CornerRadius(corner, corner),
                )

                // 3D bottom extrusion base edge
                drawRoundRect(
                    color = sideRim,
                    topLeft = Offset(w * 0.02f, h * 0.06f),
                    size = Size(w * 0.92f, h * 0.90f),
                    cornerRadius = CornerRadius(corner, corner),
                )

                // Top sculpted curved die face
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(faceTop, if (isRed) DiceRedFace else DiceWhiteFace, faceBottom),
                        start = Offset(0f, 0f),
                        end = Offset(w, h),
                    ),
                    topLeft = Offset(w * 0.02f, h * 0.01f),
                    size = Size(w * 0.92f, h * 0.88f),
                    cornerRadius = CornerRadius(corner, corner),
                )

                // Specular inner bevel border
                drawRoundRect(
                    color = bevelHighlight,
                    topLeft = Offset(w * 0.05f, h * 0.04f),
                    size = Size(w * 0.86f, h * 0.82f),
                    cornerRadius = CornerRadius(corner * 0.85f, corner * 0.85f),
                    style = Stroke(width = (w * 0.032f).coerceAtLeast(1.2f)),
                )

                // Recessed concave pips
                val pad = w * 0.24f
                val lx = pad
                val rx = w * 0.96f - pad
                val cx = w * 0.48f
                val ty = h * 0.22f
                val cy = h * 0.45f
                val by = h * 0.68f
                val r = (w * 0.095f).coerceAtLeast(2.6f)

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
                    // Bottom highlight lip of carved pit
                    drawCircle(color = pipRim, radius = r * 1.12f, center = Offset(pt.x, pt.y + r * 0.16f))
                    // Dark cavity fill
                    drawCircle(color = pipColor, radius = r, center = pt)
                    // Subtle inner concave shine
                    drawCircle(color = Color.White.copy(alpha = if (isRed) 0.18f else 0.14f), radius = r * 0.34f, center = Offset(pt.x - r * 0.24f, pt.y - r * 0.24f))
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
        shape = RoundedCornerShape(18.dp),
        color = innerTint,
        shadowElevation = 5.dp,
        border = BorderStroke(1.6.dp, borderColor),
    ) {
        Box(
            modifier = Modifier
                .padding(3.dp)
                .clip(RoundedCornerShape(15.dp))
                .border(
                    width = 0.8.dp,
                    color = HeraldicGoldLight.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(15.dp),
                ),
        ) {
            content()
        }
    }
}
