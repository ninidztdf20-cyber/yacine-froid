package com.example.features.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppStrings
import kotlinx.coroutines.launch

/**
 * Local DEMO-ONLY phone number entry screen with country code selector (+213 default).
 * Simulates sending a verification SMS code (654321) without claiming a real SMS was sent.
 */
@Composable
fun PhoneEntryScreen(
    language: String,
    email: String,
    initialPhone: String = "",
    onCodeSent: (fullFormattedPhone: String) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var selectedCountryCode by rememberSaveable { mutableStateOf(DemoVerificationService.supportedCountries.first().code) }
    val selectedCountry = DemoVerificationService.supportedCountries.find { it.code == selectedCountryCode }
        ?: DemoVerificationService.supportedCountries.first()
    var phoneDigits by rememberSaveable { mutableStateOf(initialPhone) }
    var countryMenuExpanded by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val borderColor by animateColorAsState(
        targetValue = when {
            errorMessage != null -> AuthFlowTokens.ErrorRed
            isFocused -> AuthFlowTokens.RoyalBlue
            else -> AuthFlowTokens.InputBorder
        },
        animationSpec = tween(160),
        label = "phone_border"
    )
    val fieldBg by animateColorAsState(
        targetValue = if (isFocused) AuthFlowTokens.White else AuthFlowTokens.LightBlueBg,
        animationSpec = tween(160),
        label = "phone_bg"
    )

    fun submitPhone() {
        if (isSending) return
        focusManager.clearFocus()
        errorMessage = null

        val validation = DemoVerificationService.validatePhoneNumber(selectedCountry.code, phoneDigits)
        if (validation is DemoVerificationService.DemoResult.Error) {
            errorMessage = AppStrings.tr(language, validation.messageAr, validation.messageFr)
            return
        }

        val normalized = DemoVerificationService.normalizePhoneDigits(phoneDigits)
        val formatted = "${selectedCountry.code} $normalized"
        isSending = true
        scope.launch {
            val res = DemoVerificationService.simulateSendDemoCode(formatted)
            isSending = false
            when (res) {
                is DemoVerificationService.DemoResult.Success -> onCodeSent(formatted)
                is DemoVerificationService.DemoResult.Error -> {
                    errorMessage = AppStrings.tr(language, res.messageAr, res.messageFr)
                }
            }
        }
    }

    AuthHeroScaffold(
        language = language,
        heroArtwork = { AuthSmartphoneIllustration() },
        onBack = onBack
    ) {
        Text(
            text = AppStrings.tr(language, "أضف رقم هاتفك", "Ajoutez votre téléphone"),
            color = AuthFlowTokens.TextPrimary,
            fontSize = 23.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = AppStrings.tr(
                language,
                "أدخل رقمك لمتابعة معاينة خطوة تأكيد الهاتف.",
                "Saisissez votre numéro pour prévisualiser la vérification SMS."
            ),
            color = AuthFlowTokens.TextSecondary,
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Compact email summary row
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AuthFlowTokens.LightBlueBg,
            border = BorderStroke(1.dp, AuthFlowTokens.InputBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MailOutline,
                    contentDescription = null,
                    tint = AuthFlowTokens.SuccessGreen,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.tr(language, "البريد الإلكتروني التجريبي", "E-mail de démonstration"),
                        color = AuthFlowTokens.TextSecondary,
                        fontSize = 11.sp
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = email,
                            color = AuthFlowTokens.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AuthDemoNoticeBar(
            text = AppStrings.tr(
                language,
                "وضع معاينة تجريبي (Demo): لن تُرسل أي رسالة SMS حقيقية. الرمز التجريبي للخطوة التالية هو ${DemoVerificationService.DEMO_PHONE_OTP}.",
                "Mode démo local : aucun SMS réel ne sera envoyé. Code démo pour l'étape suivante : ${DemoVerificationService.DEMO_PHONE_OTP}."
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Country code selector + aligned phone input (forced LTR for numeric clarity)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(AuthFlowTokens.FieldRadius),
                        color = AuthFlowTokens.LightBlueBg,
                        border = BorderStroke(1.dp, AuthFlowTokens.InputBorder),
                        modifier = Modifier
                            .height(56.dp)
                            .clip(RoundedCornerShape(AuthFlowTokens.FieldRadius))
                            .clickable(enabled = !isSending) { countryMenuExpanded = true }
                            .testTag("phone_country_selector")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = selectedCountry.flag,
                                color = AuthFlowTokens.DeepNavy,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = selectedCountry.code,
                                color = AuthFlowTokens.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = AppStrings.tr(language, "اختيار رمز الدولة", "Choisir l'indicatif"),
                                tint = AuthFlowTokens.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = countryMenuExpanded,
                        onDismissRequest = { countryMenuExpanded = false }
                    ) {
                        DemoVerificationService.supportedCountries.forEach { country ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${country.flag}  ${country.code}  —  ${AppStrings.tr(language, country.nameAr, country.nameFr)}",
                                        fontWeight = if (country.code == selectedCountry.code) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedCountryCode = country.code
                                    countryMenuExpanded = false
                                    errorMessage = null
                                }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(AuthFlowTokens.FieldRadius))
                        .background(fieldBg)
                        .border(
                            width = if (isFocused || errorMessage != null) 1.6.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(AuthFlowTokens.FieldRadius)
                        )
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = null,
                            tint = if (isFocused) AuthFlowTokens.RoyalBlue else AuthFlowTokens.TextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (phoneDigits.isEmpty()) {
                                Text(
                                    text = "06 69 31 13 64",
                                    color = AuthFlowTokens.TextSecondary.copy(alpha = 0.7f),
                                    fontSize = 15.sp
                                )
                            }
                            BasicTextField(
                                value = phoneDigits,
                                onValueChange = { raw ->
                                    phoneDigits = raw.filter { it.isDigit() || it == ' ' }.take(14)
                                    errorMessage = null
                                },
                                singleLine = true,
                                enabled = !isSending,
                                cursorBrush = SolidColor(AuthFlowTokens.RoyalBlue),
                                textStyle = TextStyle(
                                    color = AuthFlowTokens.TextPrimary,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.6.sp
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submitPhone() }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { isFocused = it.isFocused }
                                    .testTag("phone_entry_input")
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AuthInlineMessage(message = errorMessage, isError = true)

        AuthGradientButton(
            text = AppStrings.tr(language, "إرسال الرمز التجريبي", "Simuler l'envoi du code"),
            enabled = phoneDigits.any { it.isDigit() },
            isLoading = isSending,
            onClick = { submitPhone() },
            testTag = "phone_entry_submit_button"
        )
    }
}
