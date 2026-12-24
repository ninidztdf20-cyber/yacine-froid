package com.example.features.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppStrings
import com.example.core.ui.GlassIconBadge
import com.example.core.ui.GlassTier
import com.example.core.ui.glassSurface
import com.example.core.ui.pressScale
import com.example.core.ui.rememberAnimationsEnabled

/**
 * Dedicated design tokens for the YACINE LDF PRO onboarding & verification flow.
 */
object AuthFlowTokens {
    val DeepNavy = Color(0xFF0B2A6F)
    val DeepNavyDark = Color(0xFF061942)
    val RoyalBlue = Color(0xFF1E6BFF)
    val ElectricBlue = Color(0xFF2A35E8)
    val Gold = Color(0xFFD9AD45)
    val White = Color(0xFFFFFFFF)
    val LightBlueBg = Color(0xFFF4F7FC)
    val TextPrimary = Color(0xFF142238)
    val TextSecondary = Color(0xFF788395)
    val InputBorder = Color(0xFFE1E7F0)
    val SuccessGreen = Color(0xFF239B68)
    val SuccessSoft = Color(0xFFE6F6EE)
    val ErrorRed = Color(0xFFD94343)
    val ErrorSoft = Color(0xFFFDECEC)

    val FieldRadius = 16.dp
    val ButtonRadius = 16.dp
    val SheetTopRadius = 32.dp
    val EaseOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
}

/**
 * Shared deep-navy hero header + overlapping 32.dp white rounded authentication sheet.
 * Keyboard-aware, SafeArea-safe, responsive on compact and tall phones, respects reduced motion.
 */
@Composable
fun AuthHeroScaffold(
    language: String,
    heroArtwork: @Composable (heroHeight: Dp) -> Unit,
    onBack: (() -> Unit)? = null,
    sheetContent: @Composable ColumnScope.() -> Unit
) {
    val animationsEnabled = rememberAnimationsEnabled()
    var entered by remember { mutableStateOf(!animationsEnabled) }
    LaunchedEffect(Unit) { entered = true }
    val d = { ms: Int -> if (animationsEnabled) ms else 0 }

    val sheetAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(d(460), delayMillis = d(120), easing = FastOutSlowInEasing),
        label = "auth_sheet_alpha"
    )
    val sheetOffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else 32.dp,
        animationSpec = tween(d(580), delayMillis = d(120), easing = AuthFlowTokens.EaseOut),
        label = "auth_sheet_slide"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to AuthFlowTokens.DeepNavyDark,
                    0.42f to AuthFlowTokens.DeepNavy,
                    1f to AuthFlowTokens.RoyalBlue
                )
            )
            .drawBehind {
                val step = 40.dp.toPx()
                val line = Color.White.copy(alpha = 0.045f)
                var x = -size.height * 0.15f
                while (x < size.width + step) {
                    drawLine(line, Offset(x, 0f), Offset(x + size.height * 0.25f, size.height * 0.55f), strokeWidth = 0.8f)
                    x += step
                }
                var y = step
                while (y < size.height * 0.5f) {
                    drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.7f)
                    y += step
                }
                drawCircle(
                    color = AuthFlowTokens.Gold.copy(alpha = 0.14f),
                    radius = size.width * 0.40f,
                    center = Offset(size.width * 0.92f, size.height * 0.08f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val viewportHeight = maxHeight
            val heroHeight = (viewportHeight * 0.30f).coerceIn(190.dp, 260.dp)
            val overlap = 30.dp
            val minSheetHeight = (viewportHeight - heroHeight + overlap).coerceAtLeast(0.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Header brand row + hero illustration area
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heroHeight)
                            .statusBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AuthBrandHeader(language = language, onBack = onBack)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            heroArtwork(heroHeight)
                        }
                        Spacer(modifier = Modifier.height(overlap * 0.5f))
                    }

                    // Overlapping white authentication sheet
                    val sheetShape = RoundedCornerShape(
                        topStart = AuthFlowTokens.SheetTopRadius,
                        topEnd = AuthFlowTokens.SheetTopRadius
                    )
                    Surface(
                        shape = sheetShape,
                        color = AuthFlowTokens.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = heroHeight - overlap)
                            .heightIn(min = minSheetHeight)
                            .graphicsLayer {
                                alpha = sheetAlpha
                                translationY = sheetOffsetY.toPx()
                            }
                            .shadow(
                                elevation = 20.dp,
                                shape = sheetShape,
                                ambientColor = AuthFlowTokens.DeepNavyDark.copy(alpha = 0.5f),
                                spotColor = AuthFlowTokens.DeepNavyDark.copy(alpha = 0.5f)
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 500.dp)
                                .navigationBarsPadding()
                                .padding(horizontal = 24.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            content = sheetContent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuthBrandHeader(
    language: String,
    onBack: (() -> Unit)?
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val backInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.align(if (isRtl) Alignment.CenterEnd else Alignment.CenterStart)
        ) {
            GlassIconBadge(
                size = 38.dp,
                shape = RoundedCornerShape(11.dp),
                tier = GlassTier.HERO_DARK,
                accentTint = AuthFlowTokens.Gold
            ) {
                Image(
                    painter = painterResource(id = R.drawable.yacine_pro_icon_fg),
                    contentDescription = "YACINE LDF PRO",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("YACINE", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("LDF PRO", color = AuthFlowTokens.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
                Text(
                    AppStrings.tr(language, "خدمتكم هي سر تميزنا", "Votre confort, notre excellence"),
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 10.5.sp
                )
            }
        }

        if (onBack != null) {
            Box(
                modifier = Modifier
                    .align(if (isRtl) Alignment.CenterStart else Alignment.CenterEnd)
                    .size(48.dp)
                    .pressScale(backInteraction, pressedScale = 0.90f)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = backInteraction,
                        indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                        onClick = onBack
                    )
                    .testTag("auth_step_back_button"),
                contentAlignment = Alignment.Center
            ) {
                GlassIconBadge(
                    size = 40.dp,
                    shape = CircleShape,
                    tier = GlassTier.HERO_DARK
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = AppStrings.tr(language, "رجوع", "Retour"),
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AuthGradientButton(
    text: String,
    enabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val elevation by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            isPressed -> 3.dp
            else -> 12.dp
        },
        animationSpec = tween(140),
        label = "auth_btn_elev"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .pressScale(interactionSource, pressedScale = 0.975f)
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(AuthFlowTokens.ButtonRadius),
                ambientColor = AuthFlowTokens.RoyalBlue.copy(alpha = 0.45f),
                spotColor = AuthFlowTokens.RoyalBlue.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(AuthFlowTokens.ButtonRadius))
            .background(
                Brush.horizontalGradient(
                    colors = if (enabled) {
                        listOf(AuthFlowTokens.RoyalBlue, AuthFlowTokens.ElectricBlue)
                    } else {
                        listOf(AuthFlowTokens.RoyalBlue.copy(alpha = 0.6f), AuthFlowTokens.ElectricBlue.copy(alpha = 0.6f))
                    }
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.3f)),
                enabled = enabled && !isLoading,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isLoading,
            transitionSpec = {
                (fadeIn(tween(160)) + scaleIn(initialScale = 0.9f)) togetherWith
                    (fadeOut(tween(120)) + scaleOut(targetScale = 0.9f))
            },
            label = "auth_btn_loading"
        ) { loading ->
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.4.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = text,
                        color = Color.White,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AuthDemoNoticeBar(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassSurface(
                shape = RoundedCornerShape(14.dp),
                tier = GlassTier.SUBTLE,
                accentTint = AuthFlowTokens.Gold
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = AuthFlowTokens.DeepNavy,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                color = AuthFlowTokens.DeepNavy,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun AuthInlineMessage(
    message: String?,
    isError: Boolean
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = expandVertically(tween(180)) + fadeIn(tween(180)),
        exit = shrinkVertically(tween(140)) + fadeOut(tween(120))
    ) {
        message?.let { msg ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isError) AuthFlowTokens.ErrorSoft else AuthFlowTokens.SuccessSoft,
                border = BorderStroke(1.dp, (if (isError) AuthFlowTokens.ErrorRed else AuthFlowTokens.SuccessGreen).copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    text = msg,
                    color = if (isError) AuthFlowTokens.ErrorRed else AuthFlowTokens.SuccessGreen,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }
    }
}

/**
 * Six individual OTP digit boxes with LTR ordering, active focus highlight,
 * automatic focus advance, multi-digit paste support, and animated digit entry.
 */
@Composable
fun AuthOtpSixDigitInput(
    code: String,
    isError: Boolean,
    enabled: Boolean,
    onCodeChange: (String) -> Unit,
    testTagPrefix: String = "otp_box"
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { focusRequester.requestFocus() },
            contentAlignment = Alignment.Center
        ) {
            // Invisible single TextField drives native paste, backspace, and numeric keyboard seamlessly
            BasicTextField(
                value = code,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(6)
                    onCodeChange(digits)
                },
                enabled = enabled,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                cursorBrush = SolidColor(Color.Transparent),
                textStyle = TextStyle(color = Color.Transparent, fontSize = 1.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { isFocused = it.isFocused }
                    .testTag("${testTagPrefix}_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(6) { idx ->
                    val char = code.getOrNull(idx)?.toString() ?: ""
                    val active = isFocused && (idx == code.length || (code.length == 6 && idx == 5))
                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isError -> AuthFlowTokens.ErrorRed
                            active -> AuthFlowTokens.RoyalBlue
                            char.isNotEmpty() -> AuthFlowTokens.DeepNavy.copy(alpha = 0.45f)
                            else -> AuthFlowTokens.InputBorder
                        },
                        animationSpec = tween(160),
                        label = "otp_border_$idx"
                    )
                    val bgColor by animateColorAsState(
                        targetValue = if (active) AuthFlowTokens.White else AuthFlowTokens.LightBlueBg,
                        animationSpec = tween(160),
                        label = "otp_bg_$idx"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .border(
                                width = if (active || isError) 1.8.dp else 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("${testTagPrefix}_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = char,
                            transitionSpec = {
                                (fadeIn(tween(130)) + scaleIn(initialScale = 0.72f, animationSpec = tween(150))) togetherWith
                                    fadeOut(tween(100))
                            },
                            label = "otp_char_$idx"
                        ) { digit ->
                            Text(
                                text = digit,
                                color = AuthFlowTokens.TextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Elegant layered Canvas envelope illustration with restrained floating motion.
 */
@Composable
fun AuthEnvelopeIllustration(modifier: Modifier = Modifier) {
    val animEnabled = rememberAnimationsEnabled()
    val floatOffset by if (animEnabled) {
        rememberInfiniteTransition(label = "env_float").animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "env_float_y"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Box(
        modifier = modifier
            .size(124.dp)
            .graphicsLayer { translationY = floatOffset.dp.toPx() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Soft ambient blue halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AuthFlowTokens.RoyalBlue.copy(alpha = 0.36f), Color.Transparent)
                ),
                radius = w * 0.50f,
                center = Offset(w * 0.5f, h * 0.52f)
            )
            // Envelope body
            val bodyTop = h * 0.28f
            val bodyH = h * 0.48f
            val bodyLeft = w * 0.14f
            val bodyW = w * 0.72f
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            // Envelope inner flap lines
            val flapPath = Path().apply {
                moveTo(bodyLeft + 6f, bodyTop + 6f)
                lineTo(w * 0.5f, bodyTop + bodyH * 0.56f)
                lineTo(bodyLeft + bodyW - 6f, bodyTop + 6f)
            }
            drawPath(
                path = flapPath,
                color = AuthFlowTokens.RoyalBlue,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Subtle gold wax seal badge
            drawCircle(
                color = AuthFlowTokens.Gold,
                radius = w * 0.11f,
                center = Offset(w * 0.78f, bodyTop + 2f)
            )
            drawCircle(
                color = AuthFlowTokens.DeepNavy,
                radius = w * 0.045f,
                center = Offset(w * 0.78f, bodyTop + 2f)
            )
        }
    }
}

/**
 * Elegant layered Canvas smartphone + chat-bubble illustration with subtle floating motion.
 */
@Composable
fun AuthSmartphoneIllustration(modifier: Modifier = Modifier) {
    val animEnabled = rememberAnimationsEnabled()
    val floatOffset by if (animEnabled) {
        rememberInfiniteTransition(label = "phone_float").animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "phone_float_y"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Box(
        modifier = modifier
            .size(124.dp)
            .graphicsLayer { translationY = floatOffset.dp.toPx() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AuthFlowTokens.RoyalBlue.copy(alpha = 0.36f), Color.Transparent)
                ),
                radius = w * 0.50f,
                center = Offset(w * 0.5f, h * 0.52f)
            )
            // Phone outer frame
            val pW = w * 0.44f
            val pH = h * 0.74f
            val pLeft = w * 0.24f
            val pTop = h * 0.14f
            drawRoundRect(
                color = AuthFlowTokens.White,
                topLeft = Offset(pLeft, pTop),
                size = Size(pW, pH),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
            // Inner blue screen
            drawRoundRect(
                color = AuthFlowTokens.LightBlueBg,
                topLeft = Offset(pLeft + 5.dp.toPx(), pTop + 10.dp.toPx()),
                size = Size(pW - 10.dp.toPx(), pH - 20.dp.toPx()),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
            // Speaker notch
            drawLine(
                color = AuthFlowTokens.InputBorder,
                start = Offset(pLeft + pW * 0.34f, pTop + 5.dp.toPx()),
                end = Offset(pLeft + pW * 0.66f, pTop + 5.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Gold-outlined chat bubble floating to the side
            drawRoundRect(
                color = AuthFlowTokens.Gold,
                topLeft = Offset(w * 0.56f, h * 0.24f),
                size = Size(w * 0.30f, h * 0.20f),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            // Dashed connection curve
            drawLine(
                color = Color.White.copy(alpha = 0.5f),
                start = Offset(pLeft + pW * 0.5f, pTop + pH * 0.46f),
                end = Offset(w * 0.68f, h * 0.34f),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
            )
            // Dots inside bubble representing simulated SMS code
            val dotY = h * 0.34f
            listOf(0.64f, 0.71f, 0.78f).forEach { fx ->
                drawCircle(
                    color = AuthFlowTokens.DeepNavy,
                    radius = 2.2.dp.toPx(),
                    center = Offset(w * fx, dotY)
                )
            }
        }
    }
}
