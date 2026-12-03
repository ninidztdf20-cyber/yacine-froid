package com.example.core

import androidx.compose.ui.unit.LayoutDirection

data class LocalizedText(
    val ar: String,
    val fr: String
) {
    fun get(lang: String): String = if (lang == "fr") fr else ar
}

object AppStrings {
    fun layoutDirection(lang: String): LayoutDirection =
        if (lang == "fr") LayoutDirection.Ltr else LayoutDirection.Rtl

    fun tr(lang: String, ar: String, fr: String): String = if (lang == "fr") fr else ar

    val appName = "YACINE LDF PRO"
    val slogan = LocalizedText("خدمتكم هي سر تميزنا", "Votre service est notre excellence")
    val city = LocalizedText("تندوف، الجزائر", "Tindouf, Algérie")

    val navHome = LocalizedText("الرئيسية", "Accueil")
    val navServices = LocalizedText("الخدمات", "Services")
    val navOrders = LocalizedText("طلباتي", "Commandes")
    val navReviews = LocalizedText("التقييمات", "Avis")
    val navAccount = LocalizedText("حسابي", "Compte")

    val offlineBanner = LocalizedText(
        "أنت غير متصل بالإنترنت — يتم حفظ الطلبات محلياً ومزامنتها تلقائياً",
        "Hors ligne — les demandes sont sauvegardées et synchronisées automatiquement"
    )

    val emergencyTitle = LocalizedText(
        "طوارئ! تسرب غاز / تماس كهربائي / تسرب ماء",
        "Urgence ! Fuite gaz / Court-circuit / Fuite d'eau"
    )
    val emergencySub = LocalizedText(
        "استجابة فورية في تندوف — اضغط لإرشادات السلامة والاتصال",
        "Intervention rapide à Tindouf — consignes de sécurité & appel"
    )
}
