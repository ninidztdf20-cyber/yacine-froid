package com.example.features.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.AutofillNode
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalAutofill
import androidx.compose.ui.platform.LocalAutofillTree
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.AppStrings
import com.example.core.ui.pressScale
import com.example.core.ui.rememberAnimationsEnabled
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedContainer
import com.example.ui.theme.LoginBorder
import com.example.ui.theme.LoginBrightBlue
import com.example.ui.theme.LoginDeepNavy
import com.example.ui.theme.LoginFieldBackground
import com.example.ui.theme.LoginGold
import com.example.ui.theme.LoginRoyalBlue
import com.example.ui.theme.LoginTextPrimary
import com.example.ui.theme.LoginTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import kotlinx.coroutines.launch

private val SmoothEaseOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/**
 * Refined Login & Registration Screen for YACINE LDF PRO.
 * Recreates the reference layered composition: deep navy technical backdrop with
 * restrained airflow lines, upper-left brand header, upper-right circular back button,
 * atmospheric overlapping split-AC technician photography, edge-to-edge rounded white panel,
 * sleek autofill-ready inputs, smooth gradient button, and coordinated 7-step entrance motion.
 * Preserves all existing Firebase Auth handlers, validation, and navigation callbacks.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PremiumLoginScreen(
    language: String = "ar",
    initialRegisterMode: Boolean = false,
    onSignedIn: () -> Unit,
    onBack: (() -> Unit)? = null,
    onOpenDemoVerification: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val animationsEnabled = rememberAnimationsEnabled()
    val scrollState = rememberScrollState()

    var isRegisterMode by rememberSaveable { mutableStateOf(initialRegisterMode) }
    var fullName by rememberSaveable { mutableStateOf("") }
    var identifier by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    var isEmailLoading by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    var showForgotDialog by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf<LegalDocType?>(null) }

    val isBusy = isEmailLoading || isGoogleLoading

    // Non-blocking 7-step entrance choreography (instant when reduced motion is enabled)
    var entered by remember { mutableStateOf(!animationsEnabled) }
    LaunchedEffect(Unit) { entered = true }
    val d = { ms: Int -> if (animationsEnabled) ms else 0 }

    // 1. Background & technical airflow pattern
    val bgAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(560), easing = FastOutSlowInEasing),
        label = "bg_alpha"
    )
    val patternAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(680), delayMillis = d(70), easing = FastOutSlowInEasing),
        label = "pattern_alpha"
    )

    // 2. Logo & header slight upward settle
    val brandAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(440), delayMillis = d(80), easing = FastOutSlowInEasing),
        label = "brand_alpha"
    )
    val brandOffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else 10.dp,
        animationSpec = tween(durationMillis = d(460), delayMillis = d(80), easing = SmoothEaseOut),
        label = "brand_offset_y"
    )

    // 3. Hero photograph fade + restrained scale 0.96 -> 1.0
    val heroAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(740), delayMillis = d(140), easing = FastOutSlowInEasing),
        label = "hero_alpha"
    )
    val heroScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.96f,
        animationSpec = tween(durationMillis = d(820), delayMillis = d(140), easing = SmoothEaseOut),
        label = "hero_scale"
    )
    val heroOffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else 14.dp,
        animationSpec = tween(durationMillis = d(780), delayMillis = d(140), easing = SmoothEaseOut),
        label = "hero_offset_y"
    )

    // 4. White panel smooth rise from bottom
    val panelAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(500), delayMillis = d(160), easing = FastOutSlowInEasing),
        label = "panel_alpha"
    )
    val panelOffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else 40.dp,
        animationSpec = tween(durationMillis = d(700), delayMillis = d(160), easing = SmoothEaseOut),
        label = "panel_offset_y"
    )

    // 5. Heading & subtitle
    val headingAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(360), delayMillis = d(290), easing = FastOutSlowInEasing),
        label = "heading_alpha"
    )
    val headingOffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else 8.dp,
        animationSpec = tween(durationMillis = d(380), delayMillis = d(290), easing = SmoothEaseOut),
        label = "heading_offset_y"
    )

    // 6. Staggered input fields
    val field1Alpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(360), delayMillis = d(360), easing = FastOutSlowInEasing),
        label = "field1_alpha"
    )
    val field1OffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else 10.dp,
        animationSpec = tween(durationMillis = d(380), delayMillis = d(360), easing = SmoothEaseOut),
        label = "field1_offset_y"
    )
    val field2Alpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(360), delayMillis = d(430), easing = FastOutSlowInEasing),
        label = "field2_alpha"
    )
    val field2OffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else 10.dp,
        animationSpec = tween(durationMillis = d(380), delayMillis = d(430), easing = SmoothEaseOut),
        label = "field2_offset_y"
    )

    // 7. Primary button & footer links appear last
    val buttonAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(360), delayMillis = d(500), easing = FastOutSlowInEasing),
        label = "button_alpha"
    )
    val buttonOffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else 12.dp,
        animationSpec = tween(durationMillis = d(400), delayMillis = d(500), easing = SmoothEaseOut),
        label = "button_offset_y"
    )
    val footerAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = d(360), delayMillis = d(580), easing = FastOutSlowInEasing),
        label = "footer_alpha"
    )
    val footerOffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else 8.dp,
        animationSpec = tween(durationMillis = d(380), delayMillis = d(580), easing = SmoothEaseOut),
        label = "footer_offset_y"
    )

    fun submitCredentials() {
        if (isBusy) return
        focusManager.clearFocus()
        errorMessage = null
        successMessage = null

        val trimmedId = identifier.trim()
        if (isRegisterMode) {
            if (trimmedId.isEmpty()) {
                errorMessage = AppStrings.tr(language, "يرجى إدخال البريد الإلكتروني.", "Veuillez saisir votre adresse e-mail.")
                return
            }
            if (!isValidEmail(trimmedId)) {
                errorMessage = AppStrings.tr(language, "صيغة البريد الإلكتروني غير صحيحة.", "Format d'adresse e-mail invalide.")
                return
            }
            if (password.length < 6) {
                errorMessage = AppStrings.tr(language, "يجب أن تتكون كلمة المرور من 6 أحرف على الأقل.", "Le mot de passe doit contenir au moins 6 caractères.")
                return
            }
            if (password != confirmPassword) {
                errorMessage = AppStrings.tr(language, "كلمتا المرور غير متطابقتين.", "Les mots de passe ne correspondent pas.")
                return
            }
            isEmailLoading = true
            scope.launch {
                val res = registerWithEmailPassword(fullName, trimmedId, password)
                isEmailLoading = false
                res.onSuccess {
                    onSignedIn()
                }.onFailure { err ->
                    errorMessage = mapAuthErrorToMessage(err, language)
                }
            }
            return
        }

        if (trimmedId.isEmpty() || password.isEmpty()) {
            errorMessage = AppStrings.tr(
                language,
                "يرجى إدخال البريد الإلكتروني وكلمة المرور.",
                "Veuillez saisir votre e-mail et votre mot de passe."
            )
            return
        }
        if (looksLikePhoneNumber(trimmedId)) {
            errorMessage = AppStrings.tr(
                language,
                "تسجيل الدخول بكلمة المرور متاح حالياً عبر البريد الإلكتروني فقط. أدخل بريدك الإلكتروني أو استخدم حساب Google أدناه.",
                "La connexion par mot de passe nécessite actuellement une adresse e-mail. Utilisez votre e-mail ou Google ci-dessous."
            )
            return
        }
        if (!isValidEmail(trimmedId)) {
            errorMessage = AppStrings.tr(
                language,
                "صيغة البريد الإلكتروني غير صحيحة.",
                "Format d'adresse e-mail invalide."
            )
            return
        }

        isEmailLoading = true
        scope.launch {
            val res = signInWithEmailPassword(trimmedId, password)
            isEmailLoading = false
            res.onSuccess {
                onSignedIn()
            }.onFailure { err ->
                errorMessage = mapAuthErrorToMessage(err, language)
            }
        }
    }

    BlueTechnicalBackground(bgAlpha = bgAlpha, patternAlpha = patternAlpha) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val viewportHeight = maxHeight
            // Proportional full-bleed hero sizing for compact & tall Android displays
            val heroHeight: Dp = (viewportHeight * 0.34f).coerceIn(224.dp, 310.dp)
            val panelOverlap: Dp = 32.dp
            val minPanelHeight: Dp = (viewportHeight - heroHeight + panelOverlap).coerceAtLeast(0.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Full-width atmospheric hero layer with brand header & overlapping AC photography
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Photographic hero spanning full width behind the header & curving under the white panel
                    AirConditionerRepairHero(
                        language = language,
                        heroHeight = heroHeight,
                        alpha = heroAlpha,
                        scale = heroScale,
                        offsetY = heroOffsetY,
                        patternAlpha = patternAlpha
                    )

                    // Brand logo (upper-left) & compact circular back button (upper-right)
                    BrandHeader(
                        language = language,
                        alpha = brandAlpha,
                        offsetY = brandOffsetY,
                        onBack = onBack,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )

                    // Edge-to-edge rounded white panel overlapping the bottom of the hero photo
                    RoundedWhiteLoginPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = heroHeight - panelOverlap)
                            .heightIn(min = minPanelHeight),
                        alpha = panelAlpha,
                        offsetY = panelOffsetY
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 480.dp)
                                .navigationBarsPadding()
                                .padding(horizontal = 24.dp)
                                .padding(top = 28.dp, bottom = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            LoginHeading(
                                language = language,
                                isRegisterMode = isRegisterMode,
                                modifier = Modifier.graphicsLayer {
                                    alpha = headingAlpha
                                    translationY = headingOffsetY.toPx()
                                }
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            // Optional full-name field in registration mode
                            AnimatedVisibility(
                                visible = isRegisterMode,
                                enter = expandVertically(tween(220)) + fadeIn(tween(200)),
                                exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    LoginInputField(
                                        label = AppStrings.tr(language, "الاسم الكامل", "Nom complet"),
                                        placeholder = AppStrings.tr(language, "الاسم الكامل", "Nom complet"),
                                        value = fullName,
                                        onValueChange = { fullName = it; errorMessage = null },
                                        leadingIcon = Icons.Outlined.PersonOutline,
                                        autofillTypes = listOf(AutofillType.PersonFullName),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            autoCorrectEnabled = false,
                                            imeAction = ImeAction.Next
                                        ),
                                        enabled = !isBusy,
                                        testTag = "login_name_input"
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }

                            // Field 1: Email or Phone (reference clean single-surface pill)
                            Box(
                                modifier = Modifier.graphicsLayer {
                                    alpha = field1Alpha
                                    translationY = field1OffsetY.toPx()
                                }
                            ) {
                                LoginInputField(
                                    label = if (isRegisterMode) {
                                        AppStrings.tr(language, "البريد الإلكتروني", "Adresse e-mail")
                                    } else {
                                        AppStrings.tr(language, "البريد الإلكتروني أو رقم الهاتف", "E-mail ou téléphone")
                                    },
                                    placeholder = if (isRegisterMode) {
                                        AppStrings.tr(language, "البريد الإلكتروني", "Adresse e-mail")
                                    } else {
                                        AppStrings.tr(language, "البريد الإلكتروني أو رقم الهاتف", "E-mail ou téléphone")
                                    },
                                    value = identifier,
                                    onValueChange = {
                                        identifier = it
                                        errorMessage = null
                                        successMessage = null
                                    },
                                    leadingIcon = if (isRegisterMode) Icons.Outlined.MailOutline else Icons.Outlined.PersonOutline,
                                    autofillTypes = if (isRegisterMode) {
                                        listOf(AutofillType.EmailAddress)
                                    } else {
                                        listOf(AutofillType.Username, AutofillType.EmailAddress)
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        autoCorrectEnabled = false,
                                        imeAction = ImeAction.Next
                                    ),
                                    enabled = !isBusy,
                                    testTag = "login_identifier_input"
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Field 2: Password + optional confirmation + Forgot Password
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        alpha = field2Alpha
                                        translationY = field2OffsetY.toPx()
                                    }
                            ) {
                                LoginInputField(
                                    label = AppStrings.tr(language, "كلمة المرور", "Mot de passe"),
                                    placeholder = AppStrings.tr(language, "كلمة المرور", "Mot de passe"),
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        errorMessage = null
                                    },
                                    leadingIcon = Icons.Outlined.Lock,
                                    isPassword = true,
                                    passwordVisible = passwordVisible,
                                    onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                                    autofillTypes = listOf(
                                        if (isRegisterMode) AutofillType.NewPassword else AutofillType.Password
                                    ),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        autoCorrectEnabled = false,
                                        imeAction = if (isRegisterMode) ImeAction.Next else ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { if (!isRegisterMode) submitCredentials() }
                                    ),
                                    enabled = !isBusy,
                                    testTag = "login_password_input"
                                )

                                AnimatedVisibility(
                                    visible = isRegisterMode,
                                    enter = expandVertically(tween(220)) + fadeIn(tween(200)),
                                    exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        LoginInputField(
                                            label = AppStrings.tr(language, "تأكيد كلمة المرور", "Confirmer le mot de passe"),
                                            placeholder = AppStrings.tr(language, "تأكيد كلمة المرور", "Confirmer le mot de passe"),
                                            value = confirmPassword,
                                            onValueChange = {
                                                confirmPassword = it
                                                errorMessage = null
                                            },
                                            leadingIcon = Icons.Outlined.Lock,
                                            isPassword = true,
                                            passwordVisible = confirmPasswordVisible,
                                            onTogglePasswordVisible = { confirmPasswordVisible = !confirmPasswordVisible },
                                            autofillTypes = listOf(AutofillType.NewPassword),
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Password,
                                                autoCorrectEnabled = false,
                                                imeAction = ImeAction.Done
                                            ),
                                            keyboardActions = KeyboardActions(onDone = { submitCredentials() }),
                                            enabled = !isBusy,
                                            testTag = "login_confirm_password_input"
                                        )
                                    }
                                }

                                if (!isRegisterMode) {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        TextButton(
                                            onClick = {
                                                errorMessage = null
                                                successMessage = null
                                                showForgotDialog = true
                                            },
                                            enabled = !isBusy,
                                            modifier = Modifier
                                                .align(Alignment.CenterStart)
                                                .testTag("forgot_password_button")
                                        ) {
                                            Text(
                                                text = AppStrings.tr(language, "نسيت كلمة المرور؟", "Mot de passe oublié ?"),
                                                color = LoginRoyalBlue,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(18.dp))
                                }
                            }

                            // Smooth inline validation / status banner
                            AnimatedVisibility(
                                visible = errorMessage != null,
                                enter = expandVertically(tween(200)) + fadeIn(tween(200)),
                                exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
                            ) {
                                errorMessage?.let { msg ->
                                    StatusMessageBanner(
                                        text = msg,
                                        isError = true,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }
                            }
                            AnimatedVisibility(
                                visible = successMessage != null,
                                enter = expandVertically(tween(200)) + fadeIn(tween(200)),
                                exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
                            ) {
                                successMessage?.let { msg ->
                                    StatusMessageBanner(
                                        text = msg,
                                        isError = false,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }
                            }

                            // Primary royal-blue gradient button
                            GradientLoginButton(
                                text = if (isRegisterMode) {
                                    AppStrings.tr(language, "إنشاء الحساب", "Créer le compte")
                                } else {
                                    AppStrings.tr(language, "تسجيل الدخول", "Se connecter")
                                },
                                enabled = !isBusy,
                                isLoading = isEmailLoading,
                                onClick = { submitCredentials() },
                                modifier = Modifier.graphicsLayer {
                                    alpha = buttonAlpha
                                    translationY = buttonOffsetY.toPx()
                                }
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Secondary divider, real Google Sign-In, toggle & blue legal footer
                            AccountAndLegalLinks(
                                language = language,
                                isRegisterMode = isRegisterMode,
                                isBusy = isBusy,
                                isGoogleLoading = isGoogleLoading,
                                onGoogleClick = {
                                    if (isBusy) return@AccountAndLegalLinks
                                    errorMessage = null
                                    successMessage = null
                                    isGoogleLoading = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isGoogleLoading = false
                                            onSignedIn()
                                        },
                                        onAuthError = { msg ->
                                            isGoogleLoading = false
                                            errorMessage = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = { isGoogleLoading = false }
                                    )
                                },
                                onToggleMode = {
                                    isRegisterMode = !isRegisterMode
                                    errorMessage = null
                                    successMessage = null
                                    confirmPassword = ""
                                },
                                onOpenTerms = { showLegalDialog = LegalDocType.TERMS },
                                onOpenPrivacy = { showLegalDialog = LegalDocType.PRIVACY },
                                onOpenDemoVerification = onOpenDemoVerification?.let { open ->
                                    { open(identifier) }
                                },
                                modifier = Modifier.graphicsLayer {
                                    alpha = footerAlpha
                                    translationY = footerOffsetY.toPx()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            language = language,
            initialEmail = if (isValidEmail(identifier)) identifier.trim() else "",
            onDismiss = { showForgotDialog = false },
            onSent = { email ->
                showForgotDialog = false
                errorMessage = null
                successMessage = AppStrings.tr(
                    language,
                    "تم إرسال رابط إعادة تعيين كلمة المرور إلى $email.",
                    "Un lien de réinitialisation a été envoyé à $email."
                )
            }
        )
    }

    showLegalDialog?.let { doc ->
        LegalInfoDialog(
            language = language,
            docType = doc,
            onDismiss = { showLegalDialog = null }
        )
    }
}

@Composable
private fun BlueTechnicalBackground(
    bgAlpha: Float,
    patternAlpha: Float,
    content: @Composable BoxScope.() -> Unit
) {
    val deepMidnight = LoginDeepNavy
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(deepMidnight)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to deepMidnight,
                        0.40f to LoginRoyalBlue,
                        1f to deepMidnight
                    ),
                    alpha = bgAlpha
                )
                if (patternAlpha > 0f) {
                    val gridStep = 38.dp.toPx()
                    val gridLine = Color.White.copy(alpha = 0.042f * patternAlpha)
                    var y = 0f
                    while (y < size.height * 0.45f) {
                        drawLine(gridLine, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.7f)
                        y += gridStep
                    }
                    var x = 0f
                    while (x < size.width) {
                        drawLine(gridLine, Offset(x, 0f), Offset(x, size.height * 0.45f), strokeWidth = 0.7f)
                        x += gridStep
                    }
                }
            },
        content = content
    )
}

@Composable
private fun AirConditionerRepairHero(
    language: String,
    heroHeight: Dp,
    alpha: Float,
    scale: Float,
    offsetY: Dp,
    patternAlpha: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .clip(RoundedCornerShape(0.dp))
            .background(LoginDeepNavy)
    ) {
        // Photorealistic wall-mounted split AC technician image with subtle scale-in motion
        Image(
            painter = painterResource(id = R.drawable.img_login_ac_hero),
            contentDescription = AppStrings.tr(
                language,
                "فني صيانة محترف يفحص ويصلح مكيف هواء جداري",
                "Technicien professionnel inspectant et réparant un climatiseur mural"
            ),
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(horizontalBias = 0.34f, verticalBias = -0.32f),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    this.alpha = alpha
                    scaleX = scale
                    scaleY = scale
                    translationY = offsetY.toPx()
                }
        )

        // Subtle navy atmospheric separation & cool blue ambient illumination
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to LoginDeepNavy.copy(alpha = 0.88f),
                        0.32f to LoginDeepNavy.copy(alpha = 0.36f),
                        0.68f to LoginRoyalBlue.copy(alpha = 0.14f),
                        1f to LoginDeepNavy.copy(alpha = 0.56f)
                    )
                )
        )

        // Subtle horizontal left-side navy vignette so the upper-left brand header pops cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to LoginDeepNavy.copy(alpha = 0.72f),
                        0.46f to LoginDeepNavy.copy(alpha = 0.18f),
                        1f to LoginDeepNavy.copy(alpha = 0.34f)
                    )
                )
        )

        // Fine airflow-inspired engineering grid & restrained dashed gold HVAC curve
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    if (patternAlpha <= 0f) return@drawBehind
                    val step = 42.dp.toPx()
                    val fineLine = Color.White.copy(alpha = 0.055f * patternAlpha)
                    var x = -size.height * 0.2f
                    while (x < size.width + step) {
                        drawLine(
                            color = fineLine,
                            start = Offset(x, 0f),
                            end = Offset(x + size.height * 0.35f, size.height),
                            strokeWidth = 0.8f
                        )
                        x += step
                    }
                    // Subtle restrained gold airflow curve arcing behind the split-AC horizon
                    val airflowPath = Path().apply {
                        moveTo(size.width * -0.04f, size.height * 0.72f)
                        cubicTo(
                            size.width * 0.22f, size.height * 0.54f,
                            size.width * 0.38f, size.height * 0.82f,
                            size.width * 0.60f, size.height * 0.62f
                        )
                    }
                    drawPath(
                        path = airflowPath,
                        color = LoginGold.copy(alpha = 0.32f * patternAlpha),
                        style = Stroke(
                            width = 1.6.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f * patternAlpha),
                        radius = size.width * 0.32f,
                        center = Offset(size.width * 0.04f, size.height * 0.14f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
        )
    }
}

@Composable
private fun BrandHeader(
    language: String,
    alpha: Float,
    offsetY: Dp,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val backInteraction = remember { MutableInteractionSource() }

    // Reference placement: brand strictly in visual upper-left, circular back button in upper-right
    val brandAlignment = if (isRtl) Alignment.CenterEnd else Alignment.CenterStart
    val backAlignment = if (isRtl) Alignment.CenterStart else Alignment.CenterEnd

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .graphicsLayer {
                this.alpha = alpha
                translationY = offsetY.toPx()
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier
                .align(brandAlignment)
                .padding(end = if (!isRtl && onBack != null) 56.dp else 0.dp)
                .padding(start = if (isRtl && onBack != null) 56.dp else 0.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = Color.White.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, LoginGold.copy(alpha = 0.78f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.yacine_pro_icon_fg),
                        contentDescription = "YACINE LDF PRO",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.Start) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "YACINE",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        letterSpacing = 0.4.sp
                    )
                    Text(
                        text = "LDF PRO",
                        color = LoginGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        letterSpacing = 0.4.sp
                    )
                }
                Text(
                    text = AppStrings.tr(language, "خدمتكم هي سر تميزنا", "Votre confort, notre excellence"),
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 10.5.sp
                )
            }
        }

        if (onBack != null) {
            // 48.dp touch target wrapping a petite 40.dp translucent circle (exact reference proportion)
            Box(
                modifier = Modifier
                    .align(backAlignment)
                    .size(48.dp)
                    .pressScale(backInteraction, pressedScale = 0.90f)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = backInteraction,
                        indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.35f)),
                        onClick = onBack
                    )
                    .testTag("login_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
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
}

@Composable
private fun RoundedWhiteLoginPanel(
    modifier: Modifier = Modifier,
    alpha: Float,
    offsetY: Dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val panelShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    Surface(
        shape = panelShape,
        color = Color.White,
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha
                translationY = offsetY.toPx()
            }
            .shadow(
                elevation = 22.dp,
                shape = panelShape,
                ambientColor = LoginDeepNavy.copy(alpha = 0.55f),
                spotColor = LoginDeepNavy.copy(alpha = 0.55f)
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

@Composable
private fun LoginHeading(
    language: String,
    isRegisterMode: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = isRegisterMode,
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
        label = "auth_header_mode",
        modifier = modifier.fillMaxWidth()
    ) { registering ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = if (registering) {
                    AppStrings.tr(language, "إنشاء حساب جديد", "Créer un compte")
                } else {
                    AppStrings.tr(language, "مرحبًا بعودتك", "Bon retour")
                },
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = LoginTextPrimary,
                letterSpacing = (-0.2).sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (registering) {
                    AppStrings.tr(
                        language,
                        "أنشئ حسابك لمتابعة خدمات الصيانة وفواتيرك.",
                        "Créez votre compte pour suivre vos services et factures."
                    )
                } else {
                    AppStrings.tr(
                        language,
                        "سجّل الدخول لمتابعة خدمات الصيانة.",
                        "Connectez-vous pour suivre vos services de maintenance."
                    )
                },
                fontSize = 14.sp,
                color = LoginTextSecondary,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun GradientLoginButton(
    text: String,
    enabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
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
        label = "login_btn_elevation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .pressScale(interactionSource, pressedScale = 0.975f)
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(16.dp),
                ambientColor = LoginRoyalBlue.copy(alpha = 0.45f),
                spotColor = LoginRoyalBlue.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = if (enabled) {
                        listOf(LoginRoyalBlue, LoginBrightBlue)
                    } else {
                        listOf(LoginRoyalBlue.copy(alpha = 0.65f), LoginBrightBlue.copy(alpha = 0.65f))
                    }
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.3f)),
                enabled = enabled,
                onClick = onClick
            )
            .testTag("login_submit_button"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isLoading,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.9f, animationSpec = tween(180))) togetherWith
                    (fadeOut(tween(140)) + scaleOut(targetScale = 0.9f, animationSpec = tween(140)))
            },
            label = "login_btn_loading"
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
private fun AccountAndLegalLinks(
    language: String,
    isRegisterMode: Boolean,
    isBusy: Boolean,
    isGoogleLoading: Boolean,
    onGoogleClick: () -> Unit,
    onToggleMode: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenDemoVerification: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = LoginBorder)
            Text(
                text = AppStrings.tr(language, "أو", "ou"),
                color = LoginTextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = LoginBorder)
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onGoogleClick,
            enabled = !isBusy,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, LoginBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("login_google_button")
        ) {
            if (isGoogleLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(19.dp),
                    color = LoginRoyalBlue,
                    strokeWidth = 2.dp
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(LoginFieldBackground)
                        .border(1.dp, LoginBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "G",
                        color = LoginRoyalBlue,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = AppStrings.tr(language, "المتابعة بحساب Google", "Continuer avec Google"),
                    color = LoginTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isRegisterMode) {
                    AppStrings.tr(language, "لديك حساب بالفعل؟ ", "Déjà inscrit ? ")
                } else {
                    AppStrings.tr(language, "ليس لديك حساب؟ ", "Pas encore de compte ? ")
                },
                color = LoginTextSecondary,
                fontSize = 13.sp
            )
            Text(
                text = if (isRegisterMode) {
                    AppStrings.tr(language, "تسجيل الدخول", "Se connecter")
                } else {
                    AppStrings.tr(language, "إنشاء حساب جديد", "Créer un compte")
                },
                color = LoginRoyalBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !isBusy, onClick = onToggleMode)
                    .padding(horizontal = 4.dp, vertical = 12.dp)
                    .testTag("toggle_register_mode_button")
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = AppStrings.tr(language, "الشروط والأحكام", "Conditions"),
                color = LoginRoyalBlue.copy(alpha = 0.85f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenTerms)
                    .padding(horizontal = 6.dp, vertical = 12.dp)
                    .testTag("login_terms_link")
            )
            Text(
                text = "·",
                color = LoginTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = AppStrings.tr(language, "سياسة الخصوصية", "Confidentialité"),
                color = LoginRoyalBlue.copy(alpha = 0.85f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenPrivacy)
                    .padding(horizontal = 6.dp, vertical = 12.dp)
                    .testTag("login_privacy_link")
            )
        }

        if (onOpenDemoVerification != null) {
            TextButton(
                onClick = onOpenDemoVerification,
                enabled = !isBusy,
                modifier = Modifier.testTag("login_demo_otp_preview_button")
            ) {
                Text(
                    text = AppStrings.tr(
                        language,
                        "معاينة خطوات التحقق التجريبي (Demo)",
                        "Aperçu vérification OTP (Démo)"
                    ),
                    color = LoginTextSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LoginInputField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    leadingIcon: ImageVector,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisible: (() -> Unit)? = null,
    autofillTypes: List<AutofillType> = emptyList(),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true,
    testTag: String
) {
    var isFocused by remember { mutableStateOf(false) }
    val showMiniLabel = isFocused || value.isNotEmpty()

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) LoginRoyalBlue else LoginBorder,
        animationSpec = tween(180),
        label = "input_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) Color.White else LoginFieldBackground,
        animationSpec = tween(180),
        label = "input_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isFocused) LoginRoyalBlue else LoginRoyalBlue.copy(alpha = 0.78f),
        animationSpec = tween(180),
        label = "input_icon"
    )

    // Register with Compose AutofillTree so Android password managers recognize email & password
    val autofillTree = LocalAutofillTree.current
    val autofill = LocalAutofill.current
    val autofillNode = remember(autofillTypes) {
        if (autofillTypes.isEmpty()) null
        else AutofillNode(autofillTypes = autofillTypes, onFill = onValueChange)
    }
    DisposableEffect(autofillNode) {
        if (autofillNode != null) autofillTree += autofillNode
        onDispose {}
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(start = 14.dp, end = if (isPassword) 4.dp else 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedVisibility(
                    visible = showMiniLabel,
                    enter = expandVertically(tween(150)) + fadeIn(tween(150)),
                    exit = shrinkVertically(tween(120)) + fadeOut(tween(110))
                ) {
                    Text(
                        text = label,
                        color = if (isFocused) LoginRoyalBlue else LoginTextSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = LoginTextSecondary,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        enabled = enabled,
                        cursorBrush = SolidColor(LoginRoyalBlue),
                        textStyle = TextStyle(
                            color = LoginTextPrimary,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Start
                        ),
                        visualTransformation = if (isPassword && !passwordVisible) {
                            PasswordVisualTransformation()
                        } else {
                            VisualTransformation.None
                        },
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = label }
                            .onGloballyPositioned { coords ->
                                autofillNode?.boundingBox = coords.boundsInWindow()
                            }
                            .onFocusChanged { state ->
                                isFocused = state.isFocused
                                if (autofillNode != null) {
                                    if (state.isFocused) autofill?.requestAutofillForNode(autofillNode)
                                    else autofill?.cancelAutofillForNode(autofillNode)
                                }
                            }
                            .testTag(testTag)
                    )
                }
            }
            if (isPassword && onTogglePasswordVisible != null) {
                IconButton(
                    onClick = onTogglePasswordVisible,
                    enabled = enabled,
                    modifier = Modifier.testTag("${testTag}_toggle_visibility")
                ) {
                    AnimatedContent(
                        targetState = passwordVisible,
                        transitionSpec = {
                            (fadeIn(tween(150)) + scaleIn(initialScale = 0.85f, animationSpec = tween(150))) togetherWith
                                (fadeOut(tween(120)) + scaleOut(targetScale = 0.85f, animationSpec = tween(120)))
                        },
                        label = "pw_visibility_icon"
                    ) { visible ->
                        Icon(
                            imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (visible) "إخفاء كلمة المرور" else "إظهار كلمة المرور",
                            tint = if (isFocused) LoginRoyalBlue else LoginTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusMessageBanner(
    text: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isError) EmergencyRedContainer else SuccessGreenSoft
    val fg = if (isError) EmergencyRed else SuccessGreen
    val icon = if (isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle

    Surface(
        color = bg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Text(
                text = text,
                color = fg,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ForgotPasswordDialog(
    language: String,
    initialEmail: String,
    onDismiss: () -> Unit,
    onSent: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var resetEmail by rememberSaveable { mutableStateOf(initialEmail) }
    var isSending by remember { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSending) onDismiss() },
        containerColor = Color.White,
        title = {
            Text(
                text = AppStrings.tr(language, "إعادة تعيين كلمة المرور", "Réinitialiser le mot de passe"),
                color = LoginTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = AppStrings.tr(
                        language,
                        "أدخل بريدك الإلكتروني المسجل وسنرسل لك رابطاً آمناً لإعادة تعيين كلمة المرور.",
                        "Saisissez votre e-mail enregistré pour recevoir un lien de réinitialisation."
                    ),
                    color = LoginTextSecondary,
                    fontSize = 13.sp
                )
                LoginInputField(
                    label = AppStrings.tr(language, "البريد الإلكتروني", "Adresse e-mail"),
                    placeholder = "example@email.com",
                    value = resetEmail,
                    onValueChange = { resetEmail = it; dialogError = null },
                    leadingIcon = Icons.Outlined.MailOutline,
                    autofillTypes = listOf(AutofillType.EmailAddress),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done
                    ),
                    enabled = !isSending,
                    testTag = "forgot_password_email_input"
                )
                AnimatedVisibility(visible = dialogError != null) {
                    dialogError?.let {
                        Text(text = it, color = EmergencyRed, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = resetEmail.trim()
                    if (!isValidEmail(trimmed)) {
                        dialogError = AppStrings.tr(language, "يرجى إدخال بريد إلكتروني صحيح.", "Veuillez entrer un e-mail valide.")
                        return@TextButton
                    }
                    isSending = true
                    dialogError = null
                    scope.launch {
                        val res = sendPasswordResetEmailReal(trimmed)
                        isSending = false
                        res.onSuccess {
                            onSent(trimmed)
                        }.onFailure { err ->
                            dialogError = mapAuthErrorToMessage(err, language)
                        }
                    }
                },
                enabled = !isSending,
                modifier = Modifier.testTag("forgot_password_send_button")
            ) {
                if (isSending) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = LoginRoyalBlue)
                } else {
                    Text(
                        text = AppStrings.tr(language, "إرسال الرابط", "Envoyer"),
                        color = LoginRoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSending) {
                Text(
                    text = AppStrings.tr(language, "إلغاء", "Annuler"),
                    color = LoginTextSecondary
                )
            }
        }
    )
}

private enum class LegalDocType { TERMS, PRIVACY }

@Composable
private fun LegalInfoDialog(
    language: String,
    docType: LegalDocType,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = when (docType) {
                    LegalDocType.TERMS -> AppStrings.tr(language, "الشروط والأحكام", "Conditions d'utilisation")
                    LegalDocType.PRIVACY -> AppStrings.tr(language, "سياسة الخصوصية", "Politique de confidentialité")
                },
                color = LoginTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = when (docType) {
                    LegalDocType.TERMS -> AppStrings.tr(
                        language,
                        "يُستخدم تطبيق YACINE LDF PRO لطلب خدمات صيانة الأجهزة الكهرومنزلية في ولاية تندوف. يتم تأكيد الأسعار النهائية وقطع الغيار بعد المعاينة الفعلية وبموافقة الزبون المسبقة.",
                        "YACINE LDF PRO permet de commander la maintenance d'appareils électroménagers à Tindouf. Les tarifs finaux et pièces sont validés après diagnostic."
                    )
                    LegalDocType.PRIVACY -> AppStrings.tr(
                        language,
                        "تُحفظ بيانات حسابك وطلبات الصيانة بأمان عبر خدمات Firebase لمتابعة التدخلات وإصدار الفواتير الرسمية فقط، ولا تتم مشاركتها مع أي جهة خارجية. يمكنك حذف بياناتك في أي وقت من صفحة الحساب.",
                        "Vos données sont stockées de façon sécurisée sur Firebase uniquement pour le suivi des interventions et factures. Vous pouvez supprimer vos données depuis votre compte."
                    )
                },
                color = LoginTextSecondary,
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = AppStrings.tr(language, "حسناً", "Compris"),
                    color = LoginRoyalBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}
