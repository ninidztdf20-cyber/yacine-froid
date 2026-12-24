package com.example.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed

private val BlueShadowTint = Color(0xFF1565C0)

/**
 * Three-level soft blue-tinted Depth System (replaces harsh grey shadows).
 */
fun Modifier.depthLevel1(shape: Shape = RoundedCornerShape(14.dp)): Modifier = this.shadow(
    elevation = 4.dp,
    shape = shape,
    ambientColor = BlueShadowTint.copy(alpha = 0.14f),
    spotColor = BlueShadowTint.copy(alpha = 0.18f)
)

fun Modifier.depthLevel2(shape: Shape = RoundedCornerShape(18.dp)): Modifier = this.shadow(
    elevation = 9.dp,
    shape = shape,
    ambientColor = BlueShadowTint.copy(alpha = 0.18f),
    spotColor = BlueShadowTint.copy(alpha = 0.24f)
)

fun Modifier.depthLevel3(shape: Shape = RoundedCornerShape(22.dp)): Modifier = this.shadow(
    elevation = 16.dp,
    shape = shape,
    ambientColor = BlueShadowTint.copy(alpha = 0.22f),
    spotColor = BlueShadowTint.copy(alpha = 0.30f)
)

/**
 * Warm multi-stop gold gradient matching the royal-blue/gold design language.
 */
val GoldGradientBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFF3B83F), BrandGold, Color(0xFFC27B0F))
)

/**
 * Pill CTA button with warm gold gradient, press-in scale feedback, and light haptic tap.
 */
@Composable
fun GradientGoldPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .pressScale(interaction, pressedScale = 0.94f)
            .depthLevel2(RoundedCornerShape(999.dp))
            .clip(RoundedCornerShape(999.dp))
            .background(GoldGradientBrush)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = Color.White.copy(alpha = 0.35f))
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

/**
 * Gentle staggered fade + lift entrance animation for cards (low-end friendly, skips under reduced motion).
 */
fun Modifier.staggeredEntrance(index: Int): Modifier = composed {
    val animEnabled = rememberAnimationsEnabled()
    var visible by remember { mutableStateOf(!animEnabled) }
    LaunchedEffect(Unit) {
        if (animEnabled) {
            kotlinx.coroutines.delay((index.coerceAtMost(8) * 35L))
            visible = true
        }
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = if (animEnabled) 280 else 0, easing = FastOutSlowInEasing),
        label = "stagger_$index"
    )
    this.graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * 18.dp.toPx()
    }
}

/**
 * Lightweight Compose Canvas illustration for empty and error states matching the blue/gold palette.
 */
@Composable
fun IllustratedStateArt(
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(88.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Soft layered glow halo
            drawCircle(
                color = if (isError) EmergencyRed.copy(alpha = 0.12f) else BrandBluePrimary.copy(alpha = 0.10f),
                radius = w * 0.46f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = if (isError) EmergencyRed.copy(alpha = 0.18f) else BrandGold.copy(alpha = 0.18f),
                radius = w * 0.34f,
                center = Offset(cx, cy + 2f)
            )
            if (isError) {
                // Friendly warning shield glyph
                drawRoundRect(
                    color = EmergencyRed,
                    topLeft = Offset(cx - w * 0.18f, cy - h * 0.22f),
                    size = Size(w * 0.36f, h * 0.44f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawLine(Color.White, Offset(cx, cy - h * 0.10f), Offset(cx, cy + h * 0.04f), strokeWidth = 6f, cap = StrokeCap.Round)
                drawCircle(Color.White, radius = 4f, center = Offset(cx, cy + h * 0.13f))
            } else {
                // Tidy royal-blue toolbox card with golden clasp & sparkle
                drawRoundRect(
                    color = BrandBluePrimary,
                    topLeft = Offset(cx - w * 0.24f, cy - h * 0.12f),
                    size = Size(w * 0.48f, h * 0.32f),
                    cornerRadius = CornerRadius(16f, 16f)
                )
                drawArc(
                    color = BrandBluePrimary,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.12f, cy - h * 0.24f),
                    size = Size(w * 0.24f, h * 0.24f),
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
                drawRoundRect(
                    color = BrandGold,
                    topLeft = Offset(cx - w * 0.07f, cy - h * 0.01f),
                    size = Size(w * 0.14f, h * 0.10f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawCircle(BrandGold, radius = 5f, center = Offset(cx + w * 0.28f, cy - h * 0.22f))
                drawCircle(Color(0xFF38BDF8), radius = 4f, center = Offset(cx - w * 0.28f, cy - h * 0.18f))
            }
        }
    }
}

/**
 * Shared dynamic category accent color keeping harmony with royal blue (#1565C0) and gold (#D9931F).
 */
fun applianceAccentColor(categoryId: String): Color = when (categoryId) {
    "ac" -> Color(0xFF0284C7)
    "fridge" -> Color(0xFF06B6D4)
    "freezer" -> Color(0xFF6366F1)
    "washer" -> Color(0xFF1565C0)
    "dishwasher" -> Color(0xFF0D9488)
    "heating" -> Color(0xFFD97706)
    "electric" -> Color(0xFFEAB308)
    else -> Color(0xFF10B981)
}

/**
 * Delicate curved wave section divider echoing the flowing gold-and-blue header wave.
 */
@Composable
fun CurvedWaveDivider(
    tint: Color = BrandGold,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
    ) {
        val w = size.width
        val h = size.height
        val midY = h * 0.52f
        val amp = h * 0.34f

        val wavePath = Path().apply {
            moveTo(0f, midY)
            cubicTo(w * 0.24f, midY - amp, w * 0.42f, midY + amp, w * 0.66f, midY - amp * 0.45f)
            cubicTo(w * 0.80f, midY - amp * 0.9f, w * 0.91f, midY + amp * 0.65f, w, midY)
        }
        val secondaryPath = Path().apply {
            moveTo(0f, midY + h * 0.18f)
            cubicTo(w * 0.28f, midY - amp * 0.35f, w * 0.56f, midY + amp * 0.95f, w, midY - amp * 0.25f)
        }

        drawPath(
            path = secondaryPath,
            color = BrandBluePrimary.copy(alpha = 0.14f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = wavePath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    tint.copy(alpha = 0.55f),
                    BrandBluePrimary.copy(alpha = 0.35f),
                    tint.copy(alpha = 0.55f),
                    Color.Transparent
                )
            ),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = tint.copy(alpha = 0.7f),
            radius = 2.6.dp.toPx(),
            center = Offset(w * 0.5f, midY + amp * 0.08f)
        )
    }
}

