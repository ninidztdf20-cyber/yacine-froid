package com.example.core

import androidx.compose.ui.unit.LayoutDirection

data class LocalizedText(
    val ar: String,
    val fr: String,
    val dz: String = ar
) {
    fun get(lang: String): String = when (lang) {
        "fr" -> fr
        "dz" -> dz
        else -> ar
    }
}

object AppStrings {
    fun layoutDirection(lang: String): LayoutDirection =
        if (lang == "fr") LayoutDirection.Ltr else LayoutDirection.Rtl

    fun tr(lang: String, ar: String, fr: String, dz: String = ar): String = when (lang) {
        "fr" -> fr
        "dz" -> dz
        else -> ar
    }

    val appName = "YACINE LDF PRO"
    val slogan = LocalizedText("خدمتكم هي سر تميزنا", "Votre service est notre excellence", "خدمتكم هي سر تميزنا")
    val city = LocalizedText("تندوف، الجزائر", "Tindouf, Algérie", "تندوف، الدزاير")

    val navHome = LocalizedText("الرئيسية", "Accueil", "الدار")
    val navServices = LocalizedText("الخدمات", "Services", "الخدمات")
    val navOrders = LocalizedText("طلباتي", "Commandes", "لي كوموند")
    val navNotifications = LocalizedText("الإشعارات", "Alertes", "الإشعارات")
    val navReviews = LocalizedText("التقييمات", "Avis", "الآراء")
    val navAccount = LocalizedText("حسابي", "Compte", "كونتي")

    val proNavHome = LocalizedText("الرئيسية", "Tableau")
    val proNavOrders = LocalizedText("الطلبات", "Demandes")
    val proNavSchedule = LocalizedText("المواعيد", "Agenda")
    val proNavClients = LocalizedText("العملاء", "Clients")
    val proNavMore = LocalizedText("المزيد", "Plus")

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
