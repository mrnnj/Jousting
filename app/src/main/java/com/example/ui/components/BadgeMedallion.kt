package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.BadgeCategory
import com.example.game.BadgeDefinition
import com.example.game.BadgeGlyph
import com.example.game.BadgeTier
import com.example.ui.theme.HeraldicGoldLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun BadgeTier.rimColors(): Triple<Color, Color, Color> = when (this) {
    BadgeTier.BRONZE -> Triple(Color(0xFFE6A972), Color(0xFFA86432), Color(0xFF5D3214))
    BadgeTier.SILVER -> Triple(Color(0xFFF3F6FA), Color(0xFFA9B4C2), Color(0xFF555E6B))
    BadgeTier.GOLD -> Triple(Color(0xFFFFEC9E), Color(0xFFD6A128), Color(0xFF7B5309))
    BadgeTier.ROYAL -> Triple(Color(0xFFFFE999), Color(0xFFC82838), Color(0xFF5E0D18))
}

fun BadgeCategory.enamelColors(): Pair<Color, Color> = when (this) {
    BadgeCategory.JOUST -> Color(0xFF9C2029) to Color(0xFF520D14)
    BadgeCategory.TACTICS -> Color(0xFF285896) to Color(0xFF132D52)
    BadgeCategory.TOURNEY -> Color(0xFF246D4A) to Color(0xFF0E3A25)
    BadgeCategory.GLORY -> Color(0xFF6B3C8E) to Color(0xFF361B4A)
}

fun BadgeGlyph.icon(): ImageVector = when (this) {
    BadgeGlyph.SWORD -> Icons.Default.SportsKabaddi
    BadgeGlyph.SHIELD -> Icons.Default.Shield
    BadgeGlyph.LANCE -> Icons.Default.MilitaryTech
    BadgeGlyph.CROWN -> Icons.Default.WorkspacePremium
    BadgeGlyph.HORSE -> Icons.Default.EmojiEvents
    BadgeGlyph.FLAME -> Icons.Default.LocalFireDepartment
    BadgeGlyph.TARGET -> Icons.Default.GpsFixed
    BadgeGlyph.STAR -> Icons.Default.Star
    BadgeGlyph.COMPASS -> Icons.Default.Explore
    BadgeGlyph.PALETTE -> Icons.Default.Palette
    BadgeGlyph.TROPHY -> Icons.Default.EmojiEvents
    BadgeGlyph.MEDAL -> Icons.Default.MilitaryTech
}

/**
 * 3D sculpted heraldic wax-seal / metallic coin medallion with fluted outer rim,
 * hanging swallowtail ribbons, recessed enamel field, double filigree ring, and
 * embossed center emblem.
 */
@Composable
fun BadgeMedallion(
    badge: BadgeDefinition,
    unlocked: Boolean,
    size: Dp = 56.dp,
    showRibbons: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val (rimLight, rimMid, rimDark) = badge.tier.rimColors()
    val (enamelTop, enamelBot) = badge.category.enamelColors()

    val outerLight = if (unlocked) rimLight else Color(0xFF8E8A82)
    val outerMid = if (unlocked) rimMid else Color(0xFF66625B)
    val outerDark = if (unlocked) rimDark else Color(0xFF3D3A35)
    val discTop = if (unlocked) enamelTop else Color(0xFF4F4C47)
    val discBot = if (unlocked) enamelBot else Color(0xFF2E2C28)
    val glyphTint = if (unlocked) Color(0xFFFFF5D8) else Color(0xFFB5B0A6).copy(alpha = 0.72f)

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = if (showRibbons) h * 0.44f else h * 0.50f
            val outerR = minOf(w, h) * (if (showRibbons) 0.40f else 0.46f)

            // Swallowtail heraldic ribbons beneath unlocked medallions
            if (showRibbons) {
                val ribW = outerR * 0.42f
                val ribBot = h * 0.96f
                val ribTop = cy + outerR * 0.35f
                val leftRib = Path().apply {
                    moveTo(cx - outerR * 0.56f, ribTop)
                    lineTo(cx - outerR * 0.56f + ribW, ribTop)
                    lineTo(cx - outerR * 0.32f + ribW * 0.65f, ribBot)
                    lineTo(cx - outerR * 0.52f + ribW * 0.32f, ribBot - outerR * 0.20f)
                    lineTo(cx - outerR * 0.76f, ribBot)
                    close()
                }
                val rightRib = Path().apply {
                    moveTo(cx + outerR * 0.56f, ribTop)
                    lineTo(cx + outerR * 0.56f - ribW, ribTop)
                    lineTo(cx + outerR * 0.32f - ribW * 0.65f, ribBot)
                    lineTo(cx + outerR * 0.52f - ribW * 0.32f, ribBot - outerR * 0.20f)
                    lineTo(cx + outerR * 0.76f, ribBot)
                    close()
                }
                val ribColor = if (unlocked) enamelTop else Color(0xFF514D46)
                drawPath(leftRib, color = ribColor.copy(alpha = if (unlocked) 0.92f else 0.45f))
                drawPath(rightRib, color = ribColor.copy(alpha = if (unlocked) 0.78f else 0.35f))
            }

            // Ground shadow
            drawCircle(
                color = Color(0x48100904),
                radius = outerR * 1.03f,
                center = Offset(cx + outerR * 0.05f, cy + outerR * 0.11f),
            )

            // Scalloped fluted outer seal edge (16 lobes for Royal/Gold, 12 for Silver/Bronze)
            val lobes = if (badge.tier == BadgeTier.ROYAL || badge.tier == BadgeTier.GOLD) 16 else 12
            val scalloped = Path().apply {
                val steps = lobes * 4
                for (i in 0..steps) {
                    val angle = (2.0 * PI * i) / steps
                    val wave = 0.94f + 0.07f * cos(lobes * angle).toFloat()
                    val px = cx + outerR * wave * cos(angle).toFloat()
                    val py = cy + outerR * wave * sin(angle).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(
                path = scalloped,
                brush = Brush.linearGradient(
                    colors = listOf(outerLight, outerMid, outerDark),
                    start = Offset(cx - outerR, cy - outerR),
                    end = Offset(cx + outerR, cy + outerR),
                ),
            )
            drawPath(
                path = scalloped,
                color = outerDark.copy(alpha = 0.75f),
                style = Stroke(width = (w * 0.025f).coerceAtLeast(1f)),
            )

            // Inner beveled metallic collar
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(outerLight, outerMid, outerDark),
                    center = Offset(cx - outerR * 0.25f, cy - outerR * 0.25f),
                    radius = outerR * 1.2f,
                ),
                radius = outerR * 0.84f,
                center = Offset(cx, cy),
            )

            // Recessed enamel inner field
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(discTop, discBot),
                    start = Offset(cx, cy - outerR * 0.72f),
                    end = Offset(cx, cy + outerR * 0.72f),
                ),
                radius = outerR * 0.72f,
                center = Offset(cx, cy),
            )

            // Double inner filigree ring
            drawCircle(
                color = if (unlocked) rimLight.copy(alpha = 0.75f) else Color(0x55DCD7CD),
                radius = outerR * 0.65f,
                center = Offset(cx, cy),
                style = Stroke(width = (w * 0.020f).coerceAtLeast(0.8f)),
            )

            // Specular metallic top sheen crescent
            if (unlocked) {
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.30f), Color.Transparent),
                        start = Offset(cx - outerR * 0.4f, cy - outerR * 0.7f),
                        end = Offset(cx + outerR * 0.3f, cy + outerR * 0.1f),
                    ),
                    radius = outerR * 0.68f,
                    center = Offset(cx, cy),
                )
            }
        }

        val iconOffsetY = if (showRibbons) -(size * 0.06f) else 0.dp
        Icon(
            imageVector = if (unlocked) badge.glyph.icon() else Icons.Default.Lock,
            contentDescription = if (unlocked) "${badge.title} badge unlocked" else "${badge.title} badge locked",
            tint = glyphTint,
            modifier = Modifier
                .padding(bottom = (-iconOffsetY).coerceAtLeast(0.dp) * 2f)
                .size(size * if (showRibbons) 0.38f else 0.44f),
        )
    }
}

/**
 * Animated celebratory ribbon banner shown whenever a new badge unlocks mid-session.
 */
@Composable
fun AchievementUnlockBanner(
    badge: BadgeDefinition?,
    extraCount: Int,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = badge != null,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        ) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier,
    ) {
        if (badge != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("achievement_unlock_banner")
                    .clickable(onClick = onTap),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xF51D130D),
                border = BorderStroke(2.dp, HeraldicGoldLight),
                shadowElevation = 12.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BadgeMedallion(badge = badge, unlocked = true, size = 48.dp, showRibbons = false)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (extraCount > 0) "BADGE UNLOCKED · +$extraCount MORE" else "BADGE UNLOCKED",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = HeraldicGoldLight,
                        )
                        Text(
                            text = badge.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFF6E4),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = badge.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE6D5B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    HeraldicTagPill(
                        text = "+${badge.tier.points} HP",
                        containerColor = HeraldicGoldLight.copy(alpha = 0.22f),
                        contentColor = HeraldicGoldLight,
                    )
                }
            }
        }
    }
}
