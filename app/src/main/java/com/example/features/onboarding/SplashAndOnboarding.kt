package com.example.features.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay

// Exact locked palette matched seamlessly to img_splash_sahara.jpg sky tone
private val SplashRoyalBlueTop = Color(0xFF062C78)
private val SplashRoyalBlueMid = Color(0xFF0A3E99)
private val SplashRoyalBlueBlend = Color(0xFF0A3D94)
private val SplashGoldPrimary = Color(0xFFE7BD4F)
private val SplashGoldHighlight = Color(0xFFF9DE88)

private val WelcomeAccentBlue = Color(0xFF1562EA)
private val WelcomeDeepNavy = Color(0xFF0D2859)
private val WelcomeTextBlack = Color(0xFF121A26)
private val WelcomeDotInactive = Color(0xFFD5DEEC)

/**
 * Écran 1 — Splash Screen (Exact Reference Visual Match)
 * - Intense royal blue gradient background
 * - Crisp white house + wrench logo surrounded by a golden arc
 * - "YACINE" in white, "LDF PRO" in gold
 * - Exact slogan: "خدمتكم هي سر تميزنا"
 * - White loading circle animated only during actual initialization delay
 * - Full-width local Tindouf Saharan landscape (flat-topped plateau mountain, palm trees,
 *   Saharan houses, dark desert ground) seamlessly blended into the royal blue sky.
 */
@Composable
fun NativeSplashScreen(onFinished: () -> Unit) {
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1800L)
        isLoading = false
        delay(180L)
        onFinished()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to SplashRoyalBlueTop,
                        0.38f to SplashRoyalBlueMid,
                        0.68f to SplashRoyalBlueBlend,
                        1.0f to Color(0xFF041432)
                    )
                )
            )
    ) {
        val landscapeHeight = (maxHeight * 0.44f).coerceAtLeast(220.dp)
        val logoSize = (minWidth * 0.34f).coerceIn(112.dp, 148.dp)

        // Mandatory Full-Width Local Saharan Landscape (mountain plateau, palms, houses, desert ground)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(landscapeHeight)
                .align(Alignment.BottomCenter)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_splash_sahara),
                contentDescription = "مشهد صحراوي لتندوف بجبل وهضبة ونخيل ومنازل صحراوية",
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                modifier = Modifier.fillMaxSize()
            )
            // Seamless top edge fade into the royal blue splash background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(landscapeHeight * 0.46f)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SplashRoyalBlueMid,
                                SplashRoyalBlueMid.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Upper-center Logo, Brand Typography, Slogan & White Loading Spinner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = (maxHeight * 0.14f).coerceAtLeast(48.dp), start = 24.dp, end = 24.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            YacineHouseWrenchEmblem(size = logoSize)

            Spacer(modifier = Modifier.height(14.dp))

            // Force LTR so "YACINE" (white) and "LDF PRO" (gold) always sit cleanly side-by-side
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "YACINE ",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 31.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "LDF PRO",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 31.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        ),
                        color = SplashGoldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "خدمتكم هي سر تميزنا",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White.copy(alpha = 0.94f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            AnimatedVisibility(visible = isLoading, exit = fadeOut()) {
                CircularProgressIndicator(
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.24f),
                    strokeWidth = 3.dp,
                    modifier = Modifier
                        .size(30.dp)
                        .testTag("splash_loading_spinner")
                )
            }
        }
    }
}

/**
 * Vector emblem: white house outline + white wrench centered, framed by an elegant golden arc.
 */
@Composable
private fun YacineHouseWrenchEmblem(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Golden sweeping arc around the house emblem
        val arcInset = w * 0.06f
        val arcDiameter = w - arcInset * 2f
        drawArc(
            brush = Brush.linearGradient(
                colors = listOf(SplashGoldHighlight, SplashGoldPrimary, Color(0xFFC8982A))
            ),
            startAngle = 148f,
            sweepAngle = 258f,
            useCenter = false,
            topLeft = Offset(arcInset, arcInset),
            size = Size(arcDiameter, arcDiameter),
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
        )
        // Secondary fine inner gold accent arc
        val innerInset = w * 0.135f
        val innerDiameter = w - innerInset * 2f
        drawArc(
            color = SplashGoldHighlight.copy(alpha = 0.65f),
            startAngle = 200f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(innerInset, innerInset),
            size = Size(innerDiameter, innerDiameter),
            style = Stroke(width = w * 0.016f, cap = StrokeCap.Round)
        )

        // Crisp white house silhouette (roof + walls)
        val houseStroke = w * 0.068f
        val roofPath = Path().apply {
            moveTo(cx - w * 0.29f, cy + h * 0.00f)
            lineTo(cx, cy - h * 0.25f)
            lineTo(cx + w * 0.29f, cy + h * 0.00f)
        }
        drawPath(
            path = roofPath,
            color = Color.White,
            style = Stroke(width = houseStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val wallsPath = Path().apply {
            moveTo(cx - w * 0.20f, cy + h * 0.01f)
            lineTo(cx - w * 0.20f, cy + h * 0.24f)
            lineTo(cx + w * 0.20f, cy + h * 0.24f)
            lineTo(cx + w * 0.20f, cy + h * 0.01f)
        }
        drawPath(
            path = wallsPath,
            color = Color.White,
            style = Stroke(width = w * 0.058f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Crisp white wrench angled cleanly inside the house
        rotate(degrees = -42f, pivot = Offset(cx, cy + h * 0.085f)) {
            val shaftW = w * 0.068f
            val shaftTop = cy - h * 0.045f
            val shaftBottom = cy + h * 0.205f
            drawLine(
                color = Color.White,
                start = Offset(cx, shaftTop),
                end = Offset(cx, shaftBottom),
                strokeWidth = shaftW,
                cap = StrokeCap.Round
            )
            // Upper open-jaw wrench head
            drawArc(
                color = Color.White,
                startAngle = 305f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.072f, shaftTop - w * 0.095f),
                size = Size(w * 0.144f, w * 0.144f),
                style = Stroke(width = w * 0.046f, cap = StrokeCap.Round)
            )
            // Bottom rounded handle collar
            drawCircle(
                color = Color.White,
                radius = w * 0.042f,
                center = Offset(cx, shaftBottom)
            )
        }
    }
}

/**
 * Écran 2 — Bienvenue chez YACINE LDF PRO (Exact Reference Visual Match)
 * - Single local photorealistic photo of Yacine (navy uniform, cap, YACINE LDF PRO logo on back)
 *   repairing an open front-loading washing machine in a bright clean interior.
 * - Seamless white vertical gradient into the bottom pure white area.
 * - Exact text hierarchy:
 *   Large blue: "مرحبا بك في"
 *   Bold dark navy: "YACINE LDF PRO"
 *   Two lines black body: "نقدم لك خدمة صيانة منزلية" / "باحترافية في تندوف"
 * - Large rounded blue button "ابدأ الآن" with arrow.
 * - 4 static visual progress dots (1st blue, 3 light gray; non-interactive).
 */
@Composable
fun OnboardingScreen(
    language: String,
    onComplete: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val photoHeight = maxHeight * 0.59f

        // Upper single photorealistic Yacine photograph
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(photoHeight)
                .align(Alignment.TopCenter)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_yacine_uniform),
                contentDescription = "ياسين يقوم بصيانة غسالة مفتوحة بملابس العمل الرسمية",
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            // Smooth white gradient transition into lower white text area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(photoHeight * 0.36f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.55f),
                                Color.White
                            )
                        )
                    )
            )
        }

        // Bottom crisp white section — exact locked hierarchy
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.White)
                .navigationBarsPadding()
                .padding(horizontal = 28.dp)
                .padding(top = 6.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "مرحبا بك في",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 34.sp
                ),
                color = WelcomeAccentBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(2.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "YACINE LDF PRO",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        lineHeight = 32.sp
                    ),
                    color = WelcomeDeepNavy,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "نقدم لك خدمة صيانة منزلية\nباحترافية في تندوف",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 26.sp
                ),
                color = WelcomeTextBlack,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = onComplete,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WelcomeAccentBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = WelcomeAccentBlue.copy(alpha = 0.35f),
                        spotColor = WelcomeAccentBlue.copy(alpha = 0.35f)
                    )
                    .testTag("welcome_start_button")
            ) {
                Text(
                    text = "ابدأ الآن",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 4 static visual indicator dots (non-interactive)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) { index ->
                    val isFirst = index == 0
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (isFirst) 22.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (isFirst) WelcomeAccentBlue else WelcomeDotInactive)
                    )
                }
            }
        }
    }
}
