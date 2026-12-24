package com.example.features.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.core.AppStrings
import com.example.core.ui.rememberAnimationsEnabled

enum class AuthFlowStep {
    LOGIN,
    EMAIL_OTP,
    EMAIL_SUCCESS,
    PHONE_ENTRY,
    PHONE_OTP,
    PHONE_SUCCESS
}

/**
 * Orchestrates the real Firebase Login screen alongside the clearly labeled DEMO-ONLY
 * email & phone verification preview flow.
 * - Real Firebase Auth (Email/Password + Google Sign-In) remains primary and untouched.
 * - Completing the demo OTP flow returns cleanly to LOGIN and NEVER bypasses real auth.
 */
@Composable
fun AuthFlowHost(
    language: String = "ar",
    initialRegisterMode: Boolean = false,
    onSignedIn: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    var step by rememberSaveable { mutableStateOf(AuthFlowStep.LOGIN) }
    var demoEmail by rememberSaveable { mutableStateOf("demo@yacine-ldf.dz") }
    var demoPhone by rememberSaveable { mutableStateOf("") }

    fun goBack() {
        step = when (step) {
            AuthFlowStep.LOGIN -> {
                onBack?.invoke()
                return
            }
            AuthFlowStep.EMAIL_OTP -> AuthFlowStep.LOGIN
            AuthFlowStep.EMAIL_SUCCESS -> AuthFlowStep.EMAIL_OTP
            AuthFlowStep.PHONE_ENTRY -> AuthFlowStep.EMAIL_SUCCESS
            AuthFlowStep.PHONE_OTP -> AuthFlowStep.PHONE_ENTRY
            AuthFlowStep.PHONE_SUCCESS -> AuthFlowStep.LOGIN
        }
    }

    // Intercept hardware/gesture back on secondary verification steps so users step back cleanly
    BackHandler(enabled = step != AuthFlowStep.LOGIN) {
        goBack()
    }

    AnimatedContent(
        targetState = step,
        transitionSpec = {
            if (!animationsEnabled) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                val forward = targetState.ordinal >= initialState.ordinal
                val dir = if (isRtl) -1 else 1
                val enterSign = if (forward) dir else -dir
                val exitSign = -enterSign
                (fadeIn(tween(300)) + slideInHorizontally(tween(320, easing = AuthFlowTokens.EaseOut)) { it / 5 * enterSign }) togetherWith
                    (fadeOut(tween(220)) + slideOutHorizontally(tween(260)) { it / 6 * exitSign })
            }
        },
        label = "auth_flow_step"
    ) { currentStep ->
        when (currentStep) {
            AuthFlowStep.LOGIN -> {
                PremiumLoginScreen(
                    language = language,
                    initialRegisterMode = initialRegisterMode,
                    onSignedIn = onSignedIn,
                    onBack = onBack,
                    onOpenDemoVerification = { typedIdentifier ->
                        val cleaned = typedIdentifier.trim()
                        demoEmail = if (DemoVerificationService.isValidEmailFormat(cleaned)) {
                            cleaned
                        } else {
                            "demo@yacine-ldf.dz"
                        }
                        step = AuthFlowStep.EMAIL_OTP
                    }
                )
            }

            AuthFlowStep.EMAIL_OTP -> {
                EmailOtpScreen(
                    language = language,
                    email = demoEmail,
                    onVerified = { step = AuthFlowStep.EMAIL_SUCCESS },
                    onBack = { goBack() }
                )
            }

            AuthFlowStep.EMAIL_SUCCESS -> {
                VerificationResultScreen(
                    language = language,
                    title = AppStrings.tr(language, "تم التحقق بنجاح", "E-mail vérifié (Démo)"),
                    subtitle = AppStrings.tr(
                        language,
                        "أصبح بإمكانك متابعة معاينة خطوة رقم الهاتف.",
                        "Vous pouvez poursuivre la prévisualisation avec le numéro de téléphone."
                    ),
                    noticeText = AppStrings.tr(
                        language,
                        "اكتملت محاكاة رمز البريد محلياً فقط. لم يتم إنشاء حساب حقيقي أو تسجيل دخول.",
                        "Simulation locale terminée. Aucun compte réel n'a été créé ni authentifié."
                    ),
                    primaryButtonText = AppStrings.tr(language, "متابعة إلى رقم الهاتف", "Continuer vers le téléphone"),
                    primaryButtonTestTag = "email_success_continue_button",
                    onContinue = { step = AuthFlowStep.PHONE_ENTRY },
                    onBack = { goBack() }
                )
            }

            AuthFlowStep.PHONE_ENTRY -> {
                PhoneEntryScreen(
                    language = language,
                    email = demoEmail,
                    initialPhone = demoPhone.substringAfter(" ", ""),
                    onCodeSent = { formatted ->
                        demoPhone = formatted
                        step = AuthFlowStep.PHONE_OTP
                    },
                    onBack = { goBack() }
                )
            }

            AuthFlowStep.PHONE_OTP -> {
                PhoneOtpScreen(
                    language = language,
                    phoneDisplay = demoPhone.ifBlank { "+213 0669311364" },
                    onVerified = { step = AuthFlowStep.PHONE_SUCCESS },
                    onBack = { goBack() }
                )
            }

            AuthFlowStep.PHONE_SUCCESS -> {
                VerificationResultScreen(
                    language = language,
                    title = AppStrings.tr(language, "تمت المعاينة بنجاح", "Vérification terminée (Démo)"),
                    subtitle = AppStrings.tr(
                        language,
                        "اكتملت جميع خطوات التحقق التجريبي. يمكنك الآن تسجيل الدخول بحسابك الحقيقي.",
                        "Toutes les étapes de démonstration sont terminées. Vous pouvez vous connecter avec un vrai compte."
                    ),
                    noticeText = AppStrings.tr(
                        language,
                        "لم يتم إرسال رسائل حقيقية ولم يتم تسجيل الدخول تلقائياً. استخدم تسجيل الدخول الحقيقي أو Google للوصول لحسابك.",
                        "Aucun message réel n'a été envoyé et aucune session n'a été ouverte. Utilisez la connexion réelle ou Google."
                    ),
                    primaryButtonText = AppStrings.tr(language, "العودة لتسجيل الدخول", "Retour à la connexion"),
                    primaryButtonTestTag = "phone_success_finish_button",
                    onContinue = { step = AuthFlowStep.LOGIN },
                    onBack = { step = AuthFlowStep.LOGIN }
                )
            }
        }
    }
}
