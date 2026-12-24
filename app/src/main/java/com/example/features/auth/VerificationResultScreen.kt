package com.example.features.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppStrings
import com.example.core.ui.rememberAnimationsEnabled
import kotlinx.coroutines.delay

/**
 * Reusable verifying -> success transition screen shown ONLY after a valid demo code is accepted.
 * Animates a brief loading state followed by a circular #239B68 badge with a drawn checkmark.
 */
@Composable
fun VerificationResultScreen(
    language: String,
    title: String,
    subtitle: String,
    noticeText: String,
    primaryButtonText: String,
    primaryButtonTestTag: String,
    onContinue: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val animationsEnabled = rememberAnimationsEnabled()
    var isSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(if (animationsEnabled) 750L else 150L)
        isSuccess = true
    }

    AuthHeroScaffold(
        language = language,
        heroArtwork = {
            AnimatedContent(
                targetState = isSuccess,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.85f)) togetherWith
                        (fadeOut(tween(180)) + scaleOut(targetScale = 0.85f))
                },
                label = "hero_result_icon"
            ) { verified ->
                if (verified) {
                    AnimatedSuccessBadge(size = 104.dp, animate = animationsEnabled)
                } else {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(44.dp),
                            color = AuthFlowTokens.Gold,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            strokeWidth = 4.dp
                        )
                    }
                }
            }
        },
        onBack = onBack
    ) {
        AnimatedContent(
            targetState = isSuccess,
            transitionSpec = {
                (fadeIn(tween(260)) + scaleIn(initialScale = 0.96f)) togetherWith
                    fadeOut(tween(160))
            },
            label = "result_sheet_state"
        ) { verified ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (!verified) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = AppStrings.tr(language, "جارٍ التحقق...", "Vérification en cours..."),
                        color = AuthFlowTokens.TextPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = AppStrings.tr(
                            language,
                            "لحظات قليلة فقط لإتمام خطوة المعاينة التجريبية.",
                            "Quelques instants pour valider l'étape de démonstration."
                        ),
                        color = AuthFlowTokens.TextSecondary,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                } else {
                    Text(
                        text = title,
                        color = AuthFlowTokens.TextPrimary,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subtitle,
                        color = AuthFlowTokens.TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    AuthDemoNoticeBar(text = noticeText)
                    Spacer(modifier = Modifier.height(24.dp))
                    AuthGradientButton(
                        text = primaryButtonText,
                        enabled = true,
                        isLoading = false,
                        onClick = onContinue,
                        testTag = primaryButtonTestTag
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedSuccessBadge(
    size: androidx.compose.ui.unit.Dp,
    animate: Boolean
) {
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(animate) {
        if (animate) {
            progress.animateTo(1f, animationSpec = tween(durationMillis = 480, easing = AuthFlowTokens.EaseOut))
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.80f)
                .clip(CircleShape)
                .background(AuthFlowTokens.SuccessGreen),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
                val w = this.size.width
                val h = this.size.height
                val fullPath = Path().apply {
                    moveTo(w * 0.14f, h * 0.54f)
                    lineTo(w * 0.40f, h * 0.78f)
                    lineTo(w * 0.88f, h * 0.24f)
                }
                val pathMeasure = PathMeasure()
                pathMeasure.setPath(fullPath, false)
                val drawn = Path()
                pathMeasure.getSegment(0f, pathMeasure.length * progress.value, drawn, true)
                drawPath(
                    path = drawn,
                    color = Color.White,
                    style = Stroke(
                        width = 4.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                // Tiny gold celebration dot at the tip once completed
                if (progress.value > 0.96f) {
                    drawCircle(
                        color = AuthFlowTokens.Gold,
                        radius = 2.5.dp.toPx(),
                        center = Offset(w * 0.92f, h * 0.18f)
                    )
                }
            }
        }
    }
}
