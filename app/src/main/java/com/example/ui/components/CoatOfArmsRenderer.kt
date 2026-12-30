package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.CoatOfArms
import com.example.game.FieldDivision
import com.example.game.HeraldicCharge
import com.example.game.ShieldFinish
import com.example.game.ShieldShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive 3D tilt-and-sheen heraldic shield showcase. Drag anywhere on it to rotate
 * and watch directional light gleam across the beveled metal rim, enamel finish, and charge.
 */
@Composable
fun Interactive3DShield(
    arms: CoatOfArms,
    size: Dp = 128.dp,
    modifier: Modifier = Modifier,
) {
    var targetRotX by remember { mutableFloatStateOf(0f) }
    var targetRotY by remember { mutableFloatStateOf(0f) }

    val rotX by animateFloatAsState(
        targetValue = targetRotX,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "shield_rot_x",
    )
    val rotY by animateFloatAsState(
        targetValue = targetRotY,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "shield_rot_y",
    )

    Box(
        modifier = modifier
            .size(size)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        targetRotX = 0f
                        targetRotY = 0f
                    },
                    onDragCancel = {
                        targetRotX = 0f
                        targetRotY = 0f
                    },
                    onDrag = { _, drag ->
                        targetRotY = (targetRotY + drag.x * 0.45f).coerceIn(-28f, 28f)
                        targetRotX = (targetRotX - drag.y * 0.45f).coerceIn(-22f, 22f)
                    },
                )
            }
            .graphicsLayer {
                rotationX = rotX
                rotationY = rotY
                cameraDistance = 12f * density
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCoatOfArms3D(
                arms = arms,
                lightOffsetX = (-rotY / 28f).coerceIn(-1f, 1f),
                lightOffsetY = (rotX / 22f).coerceIn(-1f, 1f),
            )
        }
    }
}

fun DrawScope.drawCoatOfArms3D(
    arms: CoatOfArms,
    lightOffsetX: Float = 0f,
    lightOffsetY: Float = 0f,
) {
    val w = size.width
    val h = size.height
    val path = buildShieldPath(arms.shape, w, h, inset = 0.08f)

    // 1. Grounded soft ambient drop shadow
    withTransform({
        translate(left = w * (0.03f - lightOffsetX * 0.03f), top = h * (0.05f + lightOffsetY * 0.02f))
    }) {
        drawPath(path, color = Color(0x52120B08))
    }

    // 2. Sculpted field interior
    val primaryColor = arms.primary.color
    val secondaryColor = arms.secondary.color
    val trimColor = arms.trim.color
    val trimHi = arms.trim.highlightColor

    clipPath(path) {
        // Base field with subtle dome curvature shading
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.blendLight(0.18f),
                    primaryColor,
                    primaryColor.blendDark(0.32f),
                ),
                center = Offset(w * (0.38f + lightOffsetX * 0.16f), h * (0.32f - lightOffsetY * 0.12f)),
                radius = w * 0.78f,
            )
        )

        // Field Division Pattern
        drawDivision(arms.division, secondaryColor, w, h)

        // Optional embossed charge / emblem with 3D drop shadow + metallic gradient
        if (arms.charge != HeraldicCharge.NONE) {
            val chargeBrush = Brush.linearGradient(
                colors = listOf(trimHi, trimColor, trimColor.blendDark(0.30f)),
                start = Offset(w * 0.30f, h * 0.25f),
                end = Offset(w * 0.72f, h * 0.75f),
            )
            // Shadow layer slightly down-right
            withTransform({
                translate(left = w * 0.022f, top = h * 0.028f)
            }) {
                drawCharge(arms.charge, Color(0x70100A06), w, h, strokeOnly = false)
            }
            // Main sculpted metallic charge
            drawCharge(arms.charge, null, w, h, brush = chargeBrush)
            // Subtle crisp highlight rim
            drawCharge(arms.charge, trimHi.copy(alpha = 0.45f), w, h, strokeOnly = true)
        }

        // Surface Finish Layer (3D Specular Sheen, Gilded Inner Trim, or Battle Scars)
        when (arms.finish) {
            ShieldFinish.ENAMEL -> {
                val glossShift = w * (0.14f * lightOffsetX)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.26f),
                        ),
                        start = Offset(w * 0.1f + glossShift, h * 0.02f),
                        end = Offset(w * 0.92f + glossShift, h * 0.95f),
                    )
                )
            }
            ShieldFinish.GILDED -> {
                val innerPath = buildShieldPath(arms.shape, w, h, inset = 0.15f)
                drawPath(innerPath, color = trimHi.copy(alpha = 0.55f), style = Stroke(width = (w * 0.024f).coerceAtLeast(1f)))
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            trimHi.copy(alpha = 0.32f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f),
                            Color.Black.copy(alpha = 0.28f),
                        ),
                        start = Offset(w * (0.05f + 0.22f * lightOffsetX), 0f),
                        end = Offset(w * (0.95f + 0.22f * lightOffsetX), h),
                    )
                )
            }
            ShieldFinish.WEATHERED -> {
                // Dark battle patina + subtle lance scuff scratches
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color(0x55120D0A)),
                        center = Offset(w * 0.5f, h * 0.45f),
                        radius = w * 0.58f,
                    )
                )
                drawLine(Color.White.copy(alpha = 0.26f), Offset(w * 0.28f, h * 0.28f), Offset(w * 0.58f, h * 0.44f), (w * 0.018f).coerceAtLeast(1f))
                drawLine(Color.Black.copy(alpha = 0.32f), Offset(w * 0.28f, h * 0.295f), Offset(w * 0.58f, h * 0.455f), (w * 0.016f).coerceAtLeast(1f))
                drawLine(Color.White.copy(alpha = 0.20f), Offset(w * 0.62f, h * 0.58f), Offset(w * 0.78f, h * 0.42f), (w * 0.015f).coerceAtLeast(1f))
            }
        }

        // Inner bevel AO shadow along rim
        drawPath(
            path = path,
            color = Color(0x660D0906),
            style = Stroke(width = (w * 0.065f).coerceAtLeast(2.2f)),
        )
    }

    // 3. Outer 3D Beveled Metal Rim (thick base + top-left specular sweep)
    val rimWidth = (w * 0.075f).coerceAtLeast(2.6f)
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(trimHi, trimColor, trimColor.blendDark(0.45f), trimColor),
            start = Offset(w * (0.1f + lightOffsetX * 0.2f), h * 0.05f),
            end = Offset(w * (0.9f + lightOffsetX * 0.2f), h * 0.95f),
        ),
        style = Stroke(width = rimWidth, join = StrokeJoin.Round),
    )
    drawPath(
        path = path,
        color = trimHi.copy(alpha = 0.6f),
        style = Stroke(width = (w * 0.018f).coerceAtLeast(0.8f), join = StrokeJoin.Round),
    )

    // Tiny forged brass rivets on larger shields
    if (w >= 44f) {
        val rivets = when (arms.shape) {
            ShieldShape.ROUND -> (0 until 8).map {
                val a = it * (PI * 2.0 / 8.0)
                Offset(w * 0.5f + (cos(a) * w * 0.39f).toFloat(), h * 0.5f + (sin(a) * h * 0.39f).toFloat())
            }
            ShieldShape.LOZENGE -> listOf(
                Offset(w * 0.5f, h * 0.12f), Offset(w * 0.88f, h * 0.5f),
                Offset(w * 0.5f, h * 0.88f), Offset(w * 0.12f, h * 0.5f),
            )
            else -> listOf(
                Offset(w * 0.18f, h * 0.12f), Offset(w * 0.5f, h * 0.10f), Offset(w * 0.82f, h * 0.12f),
                Offset(w * 0.16f, h * 0.45f), Offset(w * 0.84f, h * 0.45f),
                Offset(w * 0.5f, h * 0.88f),
            )
        }
        val rSize = (w * 0.022f).coerceAtLeast(1.6f)
        rivets.forEach { pt ->
            drawCircle(Color(0x66150E0A), rSize * 1.15f, Offset(pt.x + 0.8f, pt.y + 1.0f))
            drawCircle(trimHi, rSize, pt)
        }
    }
}

private fun buildShieldPath(shape: ShieldShape, w: Float, h: Float, inset: Float): Path {
    val l = w * inset
    val r = w * (1f - inset)
    val t = h * inset
    val b = h * (1f - inset)
    val cx = w * 0.5f
    val cy = h * 0.5f
    return Path().apply {
        when (shape) {
            ShieldShape.HEATER -> {
                moveTo(l, t + h * 0.02f)
                lineTo(r, t + h * 0.02f)
                lineTo(r, t + (b - t) * 0.46f)
                cubicTo(r, b - (b - t) * 0.20f, cx + (r - l) * 0.22f, b - (b - t) * 0.05f, cx, b)
                cubicTo(cx - (r - l) * 0.22f, b - (b - t) * 0.05f, l, b - (b - t) * 0.20f, l, t + (b - t) * 0.46f)
                close()
            }
            ShieldShape.TOURNAMENT -> {
                // Classic notched jousting bouche targe
                moveTo(l, t + h * 0.02f)
                lineTo(r, t + h * 0.02f)
                lineTo(r, t + (b - t) * 0.20f)
                // Lance notch on right edge
                quadraticTo(r - (r - l) * 0.20f, t + (b - t) * 0.30f, r, t + (b - t) * 0.40f)
                lineTo(r, t + (b - t) * 0.62f)
                cubicTo(r, b - (b - t) * 0.14f, cx + (r - l) * 0.24f, b, cx, b)
                cubicTo(cx - (r - l) * 0.24f, b, l, b - (b - t) * 0.14f, l, t + (b - t) * 0.62f)
                close()
            }
            ShieldShape.KITE -> {
                moveTo(l, t + (b - t) * 0.14f)
                quadraticTo(cx, t - (b - t) * 0.05f, r, t + (b - t) * 0.14f)
                cubicTo(r, t + (b - t) * 0.56f, cx + (r - l) * 0.14f, b - (b - t) * 0.12f, cx, b)
                cubicTo(cx - (r - l) * 0.14f, b - (b - t) * 0.12f, l, t + (b - t) * 0.56f, l, t + (b - t) * 0.14f)
                close()
            }
            ShieldShape.ROUND -> {
                addOval(Rect(l, t, r, b))
            }
            ShieldShape.PAVISE -> {
                val cut = (r - l) * 0.12f
                moveTo(l + cut, t)
                lineTo(r - cut, t)
                lineTo(r, t + cut)
                lineTo(r, b - cut * 1.4f)
                lineTo(cx, b)
                lineTo(l, b - cut * 1.4f)
                lineTo(l, t + cut)
                close()
            }
            ShieldShape.LOZENGE -> {
                moveTo(cx, t)
                lineTo(r, cy)
                lineTo(cx, b)
                lineTo(l, cy)
                close()
            }
        }
    }
}

private fun DrawScope.drawDivision(div: FieldDivision, secondary: Color, w: Float, h: Float) {
    val brush = Brush.verticalGradient(listOf(secondary.blendLight(0.14f), secondary, secondary.blendDark(0.26f)))
    when (div) {
        FieldDivision.STRIPE -> {
            drawRect(brush = brush, topLeft = Offset(w * 0.39f, 0f), size = Size(w * 0.22f, h))
        }
        FieldDivision.QUARTERED -> {
            drawRect(brush = brush, topLeft = Offset(w * 0.5f, 0f), size = Size(w * 0.5f, h * 0.48f))
            drawRect(brush = brush, topLeft = Offset(0f, h * 0.48f), size = Size(w * 0.5f, h * 0.52f))
        }
        FieldDivision.CHEVRON -> {
            val chev = Path().apply {
                moveTo(0f, h * 0.72f)
                lineTo(w * 0.5f, h * 0.28f)
                lineTo(w, h * 0.72f)
                lineTo(w, h * 0.90f)
                lineTo(w * 0.5f, h * 0.46f)
                lineTo(0f, h * 0.90f)
                close()
            }
            drawPath(chev, brush = brush)
        }
        FieldDivision.CROSS -> {
            drawRect(brush = brush, topLeft = Offset(w * 0.40f, 0f), size = Size(w * 0.20f, h))
            drawRect(brush = brush, topLeft = Offset(0f, h * 0.38f), size = Size(w, h * 0.18f))
        }
        FieldDivision.HALVED -> {
            drawRect(brush = brush, topLeft = Offset(w * 0.5f, 0f), size = Size(w * 0.5f, h))
        }
        FieldDivision.BEND -> {
            val bend = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.26f, 0f)
                lineTo(w, h * 0.74f)
                lineTo(w, h)
                lineTo(w * 0.74f, h)
                lineTo(0f, h * 0.26f)
                close()
            }
            drawPath(bend, brush = brush)
        }
        FieldDivision.SALTIRE -> {
            val sw = w * 0.18f
            drawLine(brush, Offset(0f, 0f), Offset(w, h), strokeWidth = sw)
            drawLine(brush, Offset(w, 0f), Offset(0f, h), strokeWidth = sw)
        }
        FieldDivision.CHEQUY -> {
            val cols = 4
            val rows = 5
            val cw = w / cols
            val rh = h / rows
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if ((r + c) % 2 == 0) {
                        drawRect(brush = brush, topLeft = Offset(c * cw, r * rh), size = Size(cw + 0.5f, rh + 0.5f))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawCharge(
    charge: HeraldicCharge,
    solidColor: Color?,
    w: Float,
    h: Float,
    brush: Brush? = null,
    strokeOnly: Boolean = false,
) {
    val cx = w * 0.5f
    val cy = h * 0.47f
    val s = minOf(w, h) * 0.26f
    val style = if (strokeOnly) Stroke(width = (w * 0.015f).coerceAtLeast(0.8f)) else null

    fun paintPath(p: Path) {
        if (strokeOnly && solidColor != null) drawPath(p, color = solidColor, style = style!!)
        else if (brush != null) drawPath(p, brush = brush)
        else if (solidColor != null) drawPath(p, color = solidColor)
    }

    when (charge) {
        HeraldicCharge.NONE -> Unit
        HeraldicCharge.CROWN -> {
            val p = Path().apply {
                moveTo(cx - s * 0.95f, cy + s * 0.52f)
                lineTo(cx - s * 1.12f, cy - s * 0.35f)
                lineTo(cx - s * 0.42f, cy + s * 0.05f)
                lineTo(cx, cy - s * 0.72f)
                lineTo(cx + s * 0.42f, cy + s * 0.05f)
                lineTo(cx + s * 1.12f, cy - s * 0.35f)
                lineTo(cx + s * 0.95f, cy + s * 0.52f)
                close()
            }
            paintPath(p)
            if (!strokeOnly) {
                val base = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            cx - s * 0.95f, cy + s * 0.56f, cx + s * 0.95f, cy + s * 0.80f, CornerRadius(3f, 3f)
                        )
                    )
                }
                paintPath(base)
            }
        }
        HeraldicCharge.FLEUR -> {
            val center = Path().apply {
                moveTo(cx, cy - s * 1.10f)
                cubicTo(cx + s * 0.36f, cy - s * 0.42f, cx + s * 0.24f, cy + s * 0.30f, cx, cy + s * 0.85f)
                cubicTo(cx - s * 0.24f, cy + s * 0.30f, cx - s * 0.36f, cy - s * 0.42f, cx, cy - s * 1.10f)
                close()
            }
            val leftPetal = Path().apply {
                moveTo(cx - s * 0.08f, cy + s * 0.28f)
                cubicTo(cx - s * 0.95f, cy + s * 0.20f, cx - s * 1.05f, cy - s * 0.52f, cx - s * 0.42f, cy - s * 0.38f)
                cubicTo(cx - s * 0.24f, cy - s * 0.30f, cx - s * 0.30f, cy + s * 0.05f, cx - s * 0.08f, cy + s * 0.28f)
                close()
            }
            val rightPetal = Path().apply {
                moveTo(cx + s * 0.08f, cy + s * 0.28f)
                cubicTo(cx + s * 0.95f, cy + s * 0.20f, cx + s * 1.05f, cy - s * 0.52f, cx + s * 0.42f, cy - s * 0.38f)
                cubicTo(cx + s * 0.24f, cy - s * 0.30f, cx + s * 0.30f, cy + s * 0.05f, cx + s * 0.08f, cy + s * 0.28f)
                close()
            }
            val bar = Path().apply {
                addRect(Rect(cx - s * 0.60f, cy + s * 0.22f, cx + s * 0.60f, cy + s * 0.42f))
            }
            paintPath(center); paintPath(leftPetal); paintPath(rightPetal); paintPath(bar)
        }
        HeraldicCharge.SWORDS -> {
            val sw = (s * 0.22f).coerceAtLeast(1.8f)
            val col = solidColor ?: Color.White
            val drawFn: (Offset, Offset) -> Unit = { a, b ->
                if (brush != null && !strokeOnly) drawLine(brush, a, b, sw, cap = StrokeCap.Round)
                else drawLine(col, a, b, if (strokeOnly) sw * 0.35f else sw, cap = StrokeCap.Round)
            }
            // Blades
            drawFn(Offset(cx - s * 0.85f, cy - s * 0.85f), Offset(cx + s * 0.85f, cy + s * 0.85f))
            drawFn(Offset(cx + s * 0.85f, cy - s * 0.85f), Offset(cx - s * 0.85f, cy + s * 0.85f))
            // Crossguards
            drawFn(Offset(cx - s * 0.72f, cy + s * 0.20f), Offset(cx - s * 0.20f, cy + s * 0.72f))
            drawFn(Offset(cx + s * 0.72f, cy + s * 0.20f), Offset(cx + s * 0.20f, cy + s * 0.72f))
        }
        HeraldicCharge.SUN -> {
            val p = Path().apply {
                val rays = 12
                for (i in 0 until rays * 2) {
                    val r = if (i % 2 == 0) s * 1.12f else s * 0.56f
                    val a = i * (PI / rays) - PI / 2
                    val x = cx + (cos(a) * r).toFloat()
                    val y = cy + (sin(a) * r).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            paintPath(p)
        }
        HeraldicCharge.STAR -> {
            val p = Path().apply {
                val pts = 6
                for (i in 0 until pts * 2) {
                    val r = if (i % 2 == 0) s * 1.10f else s * 0.42f
                    val a = i * (PI / pts) - PI / 2
                    val x = cx + (cos(a) * r).toFloat()
                    val y = cy + (sin(a) * r).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            paintPath(p)
        }
        HeraldicCharge.TOWER -> {
            val p = Path().apply {
                moveTo(cx - s * 0.78f, cy + s * 0.90f)
                lineTo(cx - s * 0.62f, cy - s * 0.35f)
                lineTo(cx - s * 0.78f, cy - s * 0.35f)
                lineTo(cx - s * 0.78f, cy - s * 0.92f)
                lineTo(cx - s * 0.42f, cy - s * 0.92f)
                lineTo(cx - s * 0.42f, cy - s * 0.62f)
                lineTo(cx - s * 0.18f, cy - s * 0.62f)
                lineTo(cx - s * 0.18f, cy - s * 0.92f)
                lineTo(cx + s * 0.18f, cy - s * 0.92f)
                lineTo(cx + s * 0.18f, cy - s * 0.62f)
                lineTo(cx + s * 0.42f, cy - s * 0.62f)
                lineTo(cx + s * 0.42f, cy - s * 0.92f)
                lineTo(cx + s * 0.78f, cy - s * 0.92f)
                lineTo(cx + s * 0.78f, cy - s * 0.35f)
                lineTo(cx + s * 0.62f, cy - s * 0.35f)
                lineTo(cx + s * 0.78f, cy + s * 0.90f)
                close()
            }
            paintPath(p)
            if (!strokeOnly) {
                drawRoundRect(
                    Color(0x55120A06),
                    topLeft = Offset(cx - s * 0.22f, cy + s * 0.18f),
                    size = Size(s * 0.44f, s * 0.72f),
                    cornerRadius = CornerRadius(s * 0.22f, s * 0.22f),
                )
            }
        }
        HeraldicCharge.LION -> {
            // Bold stylized rampant heraldic lion silhouette
            val p = Path().apply {
                moveTo(cx + s * 0.35f, cy - s * 0.92f) // crown of head
                lineTo(cx + s * 0.58f, cy - s * 0.68f) // snout
                lineTo(cx + s * 0.34f, cy - s * 0.46f) // jaw
                lineTo(cx + s * 0.88f, cy - s * 0.56f) // raised paw
                lineTo(cx + s * 0.42f, cy - s * 0.20f) // chest
                lineTo(cx + s * 0.78f, cy + s * 0.12f) // lower paw
                lineTo(cx + s * 0.26f, cy + s * 0.14f) // belly
                lineTo(cx + s * 0.66f, cy + s * 0.92f) // front leg
                lineTo(cx + s * 0.20f, cy + s * 0.92f)
                lineTo(cx + s * 0.04f, cy + s * 0.42f)
                lineTo(cx - s * 0.26f, cy + s * 0.92f) // rear leg
                lineTo(cx - s * 0.64f, cy + s * 0.92f)
                lineTo(cx - s * 0.34f, cy + s * 0.18f) // haunch
                cubicTo(cx - s * 0.98f, cy + s * 0.20f, cx - s * 1.05f, cy - s * 0.72f, cx - s * 0.54f, cy - s * 0.82f) // tail
                cubicTo(cx - s * 0.74f, cy - s * 0.45f, cx - s * 0.56f, cy - s * 0.10f, cx - s * 0.22f, cy - s * 0.18f)
                lineTo(cx - s * 0.06f, cy - s * 0.86f) // mane
                close()
            }
            paintPath(p)
        }
        HeraldicCharge.ROSE -> {
            val petals = 5
            for (i in 0 until petals) {
                val a = i * (2 * PI / petals) - PI / 2
                val px = cx + (cos(a) * s * 0.48f).toFloat()
                val py = cy + (sin(a) * s * 0.48f).toFloat()
                val pr = s * 0.48f
                if (strokeOnly && solidColor != null) drawCircle(solidColor, pr, Offset(px, py), style = style!!)
                else if (brush != null) drawCircle(brush, pr, Offset(px, py))
                else if (solidColor != null) drawCircle(solidColor, pr, Offset(px, py))
            }
            if (!strokeOnly) {
                drawCircle(Color(0x55120A06), s * 0.24f, Offset(cx, cy))
            }
        }
        HeraldicCharge.WINGS -> {
            val left = Path().apply {
                moveTo(cx - s * 0.08f, cy + s * 0.45f)
                cubicTo(cx - s * 0.70f, cy + s * 0.35f, cx - s * 1.10f, cy - s * 0.25f, cx - s * 1.08f, cy - s * 0.88f)
                lineTo(cx - s * 0.48f, cy - s * 0.32f)
                lineTo(cx - s * 0.78f, cy - s * 0.76f)
                lineTo(cx - s * 0.12f, cy - s * 0.10f)
                close()
            }
            val right = Path().apply {
                moveTo(cx + s * 0.08f, cy + s * 0.45f)
                cubicTo(cx + s * 0.70f, cy + s * 0.35f, cx + s * 1.10f, cy - s * 0.25f, cx + s * 1.08f, cy - s * 0.88f)
                lineTo(cx + s * 0.48f, cy - s * 0.32f)
                lineTo(cx + s * 0.78f, cy - s * 0.76f)
                lineTo(cx + s * 0.12f, cy - s * 0.10f)
                close()
            }
            paintPath(left); paintPath(right)
        }
    }
}

private fun Color.blendLight(amount: Float): Color = Color(
    red = (red + (1f - red) * amount).coerceIn(0f, 1f),
    green = (green + (1f - green) * amount).coerceIn(0f, 1f),
    blue = (blue + (1f - blue) * amount).coerceIn(0f, 1f),
    alpha = alpha,
)

private fun Color.blendDark(amount: Float): Color = Color(
    red = (red * (1f - amount)).coerceIn(0f, 1f),
    green = (green * (1f - amount)).coerceIn(0f, 1f),
    blue = (blue * (1f - amount)).coerceIn(0f, 1f),
    alpha = alpha,
)
