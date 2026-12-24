package com.example.features.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.core.ui.rememberAnimationsEnabled
import com.example.ui.theme.BrandGold
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.sin

/**
 * Returns a natural time-of-day Arabic or French greeting.
 */
fun timeOfDayGreeting(language: String, greetName: String): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val base = when (hour) {
        in 5..11 -> AppStrings.tr(language, "صباح الخير", "Bonjour")
        in 12..17 -> AppStrings.tr(language, "مساء الخير", "Bon après-midi")
        else -> AppStrings.tr(language, "طاب مساؤك", "Bonsoir")
    }
    return if (greetName.isNotBlank()) "$base، $greetName" else base
}

/**
 * Liquid slowly-flowing gold-orange (#D9931F) wave sweeping across the visual top-right
 * of the royal-blue header. Automatically freezes when reduced motion is enabled.
 */
fun Modifier.liquidGoldWaveBackground(
    waveColor: Color = BrandGold
): Modifier = composed {
    val animEnabled = rememberAnimationsEnabled()
    val phase by if (animEnabled) {
        rememberInfiniteTransition(label = "liquid_wave").animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    this.drawBehind {
        val w = size.width
        val h = size.height
        val shift1 = sin(phase) * (h * 0.055f)
        val shift2 = sin(phase + 1.4f) * (h * 0.045f)

        val mainWave = Path().apply {
            moveTo(w * 0.42f, 0f)
            cubicTo(
                w * 0.56f, h * 0.46f + shift1,
                w * 0.78f, h * 0.16f - shift2,
                w, h * 0.62f + shift1 * 0.5f
            )
            lineTo(w, 0f)
            close()
        }
        drawPath(path = mainWave, color = waveColor)

        val sheenWave = Path().apply {
            moveTo(w * 0.56f, 0f)
            cubicTo(
                w * 0.72f, h * 0.30f - shift2,
                w * 0.87f, h * 0.09f + shift1 * 0.6f,
                w, h * 0.38f - shift2 * 0.4f
            )
            lineTo(w, 0f)
            close()
        }
        drawPath(
            path = sheenWave,
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.06f))
            )
        )
        // Delicate curved specular rim tracing the gold wave crest
        val crestHighlight = Path().apply {
            moveTo(w * 0.42f, 0f)
            cubicTo(
                w * 0.56f, h * 0.46f + shift1,
                w * 0.78f, h * 0.16f - shift2,
                w, h * 0.62f + shift1 * 0.5f
            )
        }
        drawPath(
            path = crestHighlight,
            color = Color.White.copy(alpha = 0.32f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Diagonal light sweep sheen gliding across a primary CTA pill button.
 */
fun Modifier.lightSweepShimmer(enabled: Boolean = true): Modifier = composed {
    val animEnabled = rememberAnimationsEnabled() && enabled
    val sweep by if (animEnabled) {
        rememberInfiniteTransition(label = "btn_sweep").animateFloat(
            initialValue = -0.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sweep_pos"
        )
    } else {
        remember { mutableStateOf(-2f) }
    }

    this.drawWithContent {
        drawContent()
        if (animEnabled) {
            val startX = size.width * sweep
            val endX = startX + size.width * 0.36f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.34f), Color.Transparent),
                    start = Offset(startX, 0f),
                    end = Offset(endX, size.height)
                )
            )
        }
    }
}

/**
 * Subtle 3D tilt & press-scale micro-interaction on card touch (respects reduced motion).
 */
fun Modifier.tiltOnTouch(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.955f
): Modifier = composed {
    val animEnabled = rememberAnimationsEnabled()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && animEnabled) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tilt_scale"
    )
    val tiltX by animateFloatAsState(
        targetValue = if (pressed && animEnabled) 6f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tilt_x"
    )
    val tiltY by animateFloatAsState(
        targetValue = if (pressed && animEnabled) -4f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tilt_y"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        rotationX = tiltX
        rotationY = tiltY
        cameraDistance = 12f * density
    }
}

/**
 * Lightweight GPU-composited micro-animation badge for signature appliances:
 * - washer: gently spinning drum ring
 * - ac: drifting cool breeze arcs
 * - fridge: soft breathing frost glow
 */
@Composable
fun ApplianceMicroEffectBadge(
    categoryId: String,
    modifier: Modifier = Modifier
) {
    if (categoryId !in listOf("washer", "ac", "fridge")) return
    val animEnabled = rememberAnimationsEnabled()
    val infinite = if (animEnabled) rememberInfiniteTransition(label = "app_fx_$categoryId") else null

    when (categoryId) {
        "washer" -> {
            val spin by infinite?.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing)),
                label = "drum_spin"
            ) ?: remember { mutableStateOf(0f) }
            Box(modifier = modifier.size(18.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    rotate(spin) {
                        drawArc(
                            color = Color(0xFF1565C0).copy(alpha = 0.75f),
                            startAngle = 0f,
                            sweepAngle = 210f,
                            useCenter = false,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawCircle(
                            color = BrandGold,
                            radius = 2.dp.toPx(),
                            center = Offset(size.width * 0.5f, size.height * 0.14f)
                        )
                    }
                }
            }
        }
        "ac" -> {
            val drift by infinite?.animateFloat(
                initialValue = -2f,
                targetValue = 2f,
                animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Reverse),
                label = "ac_breeze"
            ) ?: remember { mutableStateOf(0f) }
            Box(modifier = modifier.size(18.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val breezeColor = Color(0xFF0EA5E9).copy(alpha = 0.85f)
                    val p1 = Path().apply {
                        moveTo(size.width * 0.1f, size.height * 0.35f + drift)
                        quadraticTo(size.width * 0.5f, size.height * 0.1f + drift, size.width * 0.9f, size.height * 0.35f + drift)
                    }
                    val p2 = Path().apply {
                        moveTo(size.width * 0.2f, size.height * 0.7f - drift * 0.7f)
                        quadraticTo(size.width * 0.5f, size.height * 0.48f - drift * 0.7f, size.width * 0.85f, size.height * 0.7f - drift * 0.7f)
                    }
                    drawPath(p1, breezeColor, style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round))
                    drawPath(p2, breezeColor.copy(alpha = 0.55f), style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round))
                }
            }
        }
        "fridge" -> {
            val pulse by infinite?.animateFloat(
                initialValue = 0.35f,
                targetValue = 0.95f,
                animationSpec = infiniteRepeatable(tween(1700, easing = LinearEasing), RepeatMode.Reverse),
                label = "fridge_glow"
            ) ?: remember { mutableStateOf(0.6f) }
            Box(modifier = modifier.size(16.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = pulse * 0.45f),
                        radius = size.minDimension * 0.5f
                    )
                    drawCircle(
                        color = Color(0xFF0284C7).copy(alpha = pulse),
                        radius = size.minDimension * 0.26f
                    )
                }
            }
        }
    }
}
