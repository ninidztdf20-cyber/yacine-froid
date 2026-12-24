package com.example.features.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Local DEMO-ONLY email verification screen (OTP code: 123456).
 * Strictly separated from real Firebase Auth and never claims a real email was sent.
 */
@Composable
fun EmailOtpScreen(
    language: String,
    email: String,
    onVerified: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var otpCode by rememberSaveable { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    var isResending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var secondsLeft by rememberSaveable { mutableIntStateOf(DemoVerificationService.RESEND_COOLDOWN_SECONDS) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    fun submitCode() {
        if (isVerifying || isResending) return
        focusManager.clearFocus()
        errorMessage = null
        infoMessage = null
        isVerifying = true
        scope.launch {
            val result = DemoVerificationService.verifyEmailDemoCode(otpCode)
            isVerifying = false
            when (result) {
                is DemoVerificationService.DemoResult.Success -> onVerified()
                is DemoVerificationService.DemoResult.Error -> {
                    errorMessage = AppStrings.tr(language, result.messageAr, result.messageFr)
                }
            }
        }
    }

    fun resendDemoCode() {
        if (secondsLeft > 0 || isVerifying || isResending) return
        errorMessage = null
        infoMessage = null
        isResending = true
        scope.launch {
            val res = DemoVerificationService.simulateSendDemoCode(email)
            isResending = false
            when (res) {
                is DemoVerificationService.DemoResult.Success -> {
                    secondsLeft = DemoVerificationService.RESEND_COOLDOWN_SECONDS
                    infoMessage = AppStrings.tr(
                        language,
                        "تمت إعادة المحاكاة محلياً. لم يُرسل بريد حقيقي (الرمز التجريبي: ${DemoVerificationService.DEMO_EMAIL_OTP}).",
                        "Simulation relancée localement. Aucun e-mail réel envoyé (code démo : ${DemoVerificationService.DEMO_EMAIL_OTP})."
                    )
                }
                is DemoVerificationService.DemoResult.Error -> {
                    errorMessage = AppStrings.tr(language, res.messageAr, res.messageFr)
                }
            }
        }
    }

    AuthHeroScaffold(
        language = language,
        heroArtwork = { AuthEnvelopeIllustration() },
        onBack = onBack
    ) {
        Text(
            text = AppStrings.tr(language, "تحقق من بريدك الإلكتروني", "Vérifiez votre e-mail"),
            color = AuthFlowTokens.TextPrimary,
            fontSize = 23.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = AppStrings.tr(
                language,
                "أدخل رمز التحقق التجريبي المكوّن من 6 أرقام للمعاينة.",
                "Saisissez le code de démonstration à 6 chiffres pour continuer."
            ),
            color = AuthFlowTokens.TextSecondary,
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Compact email chip
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AuthFlowTokens.LightBlueBg,
            border = BorderStroke(1.dp, AuthFlowTokens.InputBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MailOutline,
                    contentDescription = null,
                    tint = AuthFlowTokens.RoyalBlue,
                    modifier = Modifier.size(17.dp)
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = email,
                        color = AuthFlowTokens.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Honest demo notice bar
        AuthDemoNoticeBar(
            text = AppStrings.tr(
                language,
                "وضع معاينة تجريبي (Demo): لم يتم إرسال أي بريد حقيقي. الرمز التجريبي هو ${DemoVerificationService.DEMO_EMAIL_OTP}.",
                "Mode démo local : aucun e-mail réel n'a été envoyé. Code de démonstration : ${DemoVerificationService.DEMO_EMAIL_OTP}."
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        AuthOtpSixDigitInput(
            code = otpCode,
            isError = errorMessage != null,
            enabled = !isVerifying,
            onCodeChange = { next ->
                otpCode = next
                errorMessage = null
                infoMessage = null
            },
            testTagPrefix = "email_otp"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Quick helper to fill the documented demo code
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AuthFlowTokens.LightBlueBg,
            border = BorderStroke(1.dp, AuthFlowTokens.RoyalBlue.copy(alpha = 0.25f)),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = !isVerifying) {
                    otpCode = DemoVerificationService.DEMO_EMAIL_OTP
                    errorMessage = null
                    infoMessage = null
                }
                .testTag("email_otp_fill_demo_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = AuthFlowTokens.RoyalBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = AppStrings.tr(
                        language,
                        "ملء الرمز التجريبي (${DemoVerificationService.DEMO_EMAIL_OTP})",
                        "Remplir le code démo (${DemoVerificationService.DEMO_EMAIL_OTP})"
                    ),
                    color = AuthFlowTokens.RoyalBlue,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AuthInlineMessage(message = errorMessage, isError = true)
        AuthInlineMessage(message = infoMessage, isError = false)

        AuthGradientButton(
            text = AppStrings.tr(language, "تأكيد الرمز", "Vérifier le code"),
            enabled = otpCode.length == 6 && !isResending,
            isLoading = isVerifying,
            onClick = { submitCode() },
            testTag = "email_otp_verify_button"
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Resend countdown / action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (secondsLeft > 0) {
                Text(
                    text = AppStrings.tr(
                        language,
                        "إعادة المحاكاة بعد ${secondsLeft} ثانية",
                        "Renvoyer dans ${secondsLeft} s"
                    ),
                    color = AuthFlowTokens.TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                TextButton(
                    onClick = { resendDemoCode() },
                    enabled = !isVerifying && !isResending,
                    modifier = Modifier.testTag("email_otp_resend_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        tint = AuthFlowTokens.RoyalBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.tr(language, "إعادة محاكاة الإرسال", "Relancer la simulation"),
                        color = AuthFlowTokens.RoyalBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
