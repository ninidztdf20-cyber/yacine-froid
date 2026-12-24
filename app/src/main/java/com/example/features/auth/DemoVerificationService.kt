package com.example.features.auth

import android.util.Patterns
import kotlinx.coroutines.delay

/**
 * Local DEMO-ONLY verification service.
 * Strictly separated from real Firebase Authentication:
 * - Does NOT send real emails or SMS messages.
 * - Does NOT store passwords or grant real cloud auth sessions.
 * - Uses documented demo codes so the UI flow can be previewed cleanly.
 */
object DemoVerificationService {
    const val DEMO_EMAIL_OTP: String = "123456"
    const val DEMO_PHONE_OTP: String = "654321"
    const val RESEND_COOLDOWN_SECONDS: Int = 30

    data class CountryCode(
        val code: String,
        val flag: String,
        val nameAr: String,
        val nameFr: String
    )

    val supportedCountries: List<CountryCode> = listOf(
        CountryCode("+213", "DZ", "الجزائر", "Algérie"),
        CountryCode("+216", "TN", "تونس", "Tunisie"),
        CountryCode("+212", "MA", "المغرب", "Maroc"),
        CountryCode("+33", "FR", "فرنسا", "France")
    )

    sealed class DemoResult {
        data object Success : DemoResult()
        data class Error(val messageAr: String, val messageFr: String) : DemoResult()
    }

    fun isValidEmailFormat(email: String): Boolean =
        email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    fun normalizePhoneDigits(raw: String): String =
        raw.filter { it.isDigit() }

    fun validatePhoneNumber(countryCode: String, rawNumber: String): DemoResult {
        val digits = normalizePhoneDigits(rawNumber)
        if (digits.isEmpty()) {
            return DemoResult.Error(
                messageAr = "يرجى إدخال رقم الهاتف.",
                messageFr = "Veuillez saisir votre numéro de téléphone."
            )
        }
        val minLen = if (countryCode == "+213") 9 else 8
        if (digits.length < minLen || digits.length > 11) {
            return DemoResult.Error(
                messageAr = "يرجى إدخال رقم هاتف صحيح ($minLen أرقام على الأقل).",
                messageFr = "Numéro de téléphone invalide ($minLen chiffres minimum)."
            )
        }
        return DemoResult.Success
    }

    suspend fun verifyEmailDemoCode(code: String): DemoResult {
        delay(850L)
        val clean = code.filter { it.isDigit() }
        if (clean.length != 6) {
            return DemoResult.Error(
                messageAr = "أدخل رمزاً مكوّناً من 6 أرقام.",
                messageFr = "Veuillez saisir un code à 6 chiffres."
            )
        }
        return if (clean == DEMO_EMAIL_OTP) {
            DemoResult.Success
        } else {
            DemoResult.Error(
                messageAr = "الرمز التجريبي غير صحيح. استخدم الرمز التجريبي: $DEMO_EMAIL_OTP",
                messageFr = "Code de démonstration incorrect. Utilisez : $DEMO_EMAIL_OTP"
            )
        }
    }

    suspend fun verifyPhoneDemoCode(code: String): DemoResult {
        delay(850L)
        val clean = code.filter { it.isDigit() }
        if (clean.length != 6) {
            return DemoResult.Error(
                messageAr = "أدخل رمزاً مكوّناً من 6 أرقام.",
                messageFr = "Veuillez saisir un code à 6 chiffres."
            )
        }
        return if (clean == DEMO_PHONE_OTP) {
            DemoResult.Success
        } else {
            DemoResult.Error(
                messageAr = "رمز الهاتف التجريبي غير صحيح. استخدم الرمز التجريبي: $DEMO_PHONE_OTP",
                messageFr = "Code téléphone de démo incorrect. Utilisez : $DEMO_PHONE_OTP"
            )
        }
    }

    suspend fun simulateSendDemoCode(target: String): DemoResult {
        delay(650L)
        if (target.isBlank()) {
            return DemoResult.Error(
                messageAr = "تعذر متابعة المحاكاة بدون بيانات صحيحة.",
                messageFr = "Impossible de simuler l'envoi sans donnée valide."
            )
        }
        return DemoResult.Success
    }
}
