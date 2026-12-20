package com.example.core

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

object UiMappers {
    @DrawableRes
    fun categoryImageRes(categoryId: String): Int = when (categoryId) {
        "fridge" -> R.drawable.img_cat_fridge
        "washer" -> R.drawable.img_cat_washer
        "dishwasher" -> R.drawable.img_cat_dishwasher
        "ac" -> R.drawable.img_cat_ac
        "freezer" -> R.drawable.img_cat_freezer
        "heating" -> R.drawable.img_cat_heating
        "electric" -> R.drawable.img_cat_electric
        "preventive" -> R.drawable.img_cat_other
        else -> R.drawable.img_cat_other
    }

    @DrawableRes
    fun deviceTypeImageRes(deviceType: String): Int = when {
        deviceType.contains("صحون") || deviceType.contains("vaisselle", ignoreCase = true) || deviceType.contains("dishwasher", ignoreCase = true) -> R.drawable.img_cat_dishwasher
        deviceType.contains("مجمد") || deviceType.contains("Congél") -> R.drawable.img_cat_freezer
        deviceType.contains("ثلاجة") || deviceType.contains("Réfrig") -> R.drawable.img_cat_fridge
        deviceType.contains("غسالة") || deviceType.contains("Machine") -> R.drawable.img_cat_washer
        deviceType.contains("مكيف") || deviceType.contains("Clim") -> R.drawable.img_cat_ac
        deviceType.contains("سخان") || deviceType.contains("فرن") || deviceType.contains("Four") || deviceType.contains("Chauffe") -> R.drawable.img_cat_heating
        deviceType.contains("كهرب") || deviceType.contains("Électr") -> R.drawable.img_cat_electric
        else -> R.drawable.img_cat_other
    }

    fun statusLabel(status: String, lang: String): String = when (status) {
        "pending" -> AppStrings.tr(lang, "طلب جديد", "Nouvelle demande")
        "accepted" -> AppStrings.tr(lang, "مقبول", "Acceptée")
        "diagnosing" -> AppStrings.tr(lang, "جاري التشخيص", "Diagnostic en cours")
        "onway" -> AppStrings.tr(lang, "في الطريق", "En route")
        "quote_pending" -> AppStrings.tr(lang, "عرض سعر بانتظار الموافقة", "Devis en attente d'approbation")
        "in_progress" -> AppStrings.tr(lang, "جاري الإصلاح", "Réparation en cours")
        "done" -> AppStrings.tr(lang, "مكتملة", "Terminée")
        "rejected" -> AppStrings.tr(lang, "مرفوضة", "Refusée")
        "cancelled" -> AppStrings.tr(lang, "ملغاة", "Annulée")
        else -> status
    }

    fun statusColor(status: String): Color = when (status) {
        "done" -> SuccessGreen
        "cancelled", "rejected" -> EmergencyRed
        "quote_pending" -> WarningAmber
        "diagnosing", "onway", "in_progress", "accepted" -> BrandBluePrimary
        else -> Color(0xFF5A6B86)
    }

    fun statusIcon(status: String): ImageVector = when (status) {
        "done" -> Icons.Default.CheckCircle
        "cancelled", "rejected" -> Icons.Default.Cancel
        "quote_pending" -> Icons.Default.RequestQuote
        "diagnosing" -> Icons.Default.Search
        "onway" -> Icons.Default.DirectionsCar
        "in_progress" -> Icons.Default.Build
        "accepted" -> Icons.Default.EventAvailable
        else -> Icons.Default.HourglassTop
    }

    fun urgencyLabel(urgency: String, lang: String): String = when (urgency) {
        "urgent" -> AppStrings.tr(lang, "مستعجل", "Urgent")
        "emergency" -> AppStrings.tr(lang, "طوارئ", "Urgence")
        else -> AppStrings.tr(lang, "عادي", "Normal")
    }

    fun slotIdFor(scheduledDate: String, timeSlot: String): String {
        val cleanDate = scheduledDate.trim().replace(Regex("[^0-9\\-]"), "")
        val cleanSlot = timeSlot.trim().replace(Regex("[^a-zA-Z0-9]+"), "_").trim('_')
        return "${cleanDate}_${cleanSlot}".take(80)
    }

    fun parseHistoryLine(line: String): Triple<String, String, String> {
        val parts = line.split("|")
        return when {
            parts.size >= 3 -> Triple(parts[0], parts[1], parts[2])
            parts.size == 2 -> Triple(parts[0], parts[1], "")
            else -> Triple("pending", line, "")
        }
    }

    fun nextStepHint(order: com.example.domain.ServiceOrder, lang: String): String = when {
        order.status == "rejected" -> AppStrings.tr(lang, "تم رفض الطلب${order.rejectionReason?.takeIf { it.isNotBlank() }?.let { ": $it" }.orEmpty()}", "Demande refusée${order.rejectionReason?.takeIf { it.isNotBlank() }?.let { " : $it" }.orEmpty()}")
        order.status == "cancelled" -> AppStrings.tr(lang, "الطلب ملغى — يمكنك الحجز من جديد عند الحاجة", "Demande annulée — vous pouvez réserver à nouveau")
        !order.proposedDate.isNullOrBlank() && !order.proposedTimeSlot.isNullOrBlank() -> AppStrings.tr(lang, "اقترح ياسين موعداً بديلاً: ${order.proposedDate} (${order.proposedTimeSlot})", "Nouveau créneau proposé : ${order.proposedDate} (${order.proposedTimeSlot})")
        order.status == "done" && order.paid -> AppStrings.tr(lang, "اكتملت الخدمة وتم تأكيد الدفع ✓", "Terminée et paiement confirmé ✓")
        order.status == "done" -> AppStrings.tr(lang, "اكتملت الصيانة — بانتظار تأكيد الدفع أو إضافة تقييمك", "Terminée — paiement en attente ou avis")
        order.quoteStatus == "pending" && order.quoteAmountDzd > 0L -> AppStrings.tr(lang, "يرجى مراجعة عرض السعر والموافقة أو الرفض", "Veuillez approuver ou refuser le devis")
        order.status == "in_progress" -> AppStrings.tr(lang, "جاري الإصلاح بعد موافقتك على عرض السعر", "Réparation en cours après votre accord")
        order.status == "diagnosing" -> AppStrings.tr(lang, "ياسين يقوم بالتشخيص الأولي المجاني (0 دج)", "Diagnostic gratuit en cours (0 DZD)")
        order.status == "onway" -> AppStrings.tr(lang, "ياسين في طريقه إلى عنوانك بتندوف", "Yacine est en route vers votre adresse")
        order.status == "accepted" -> AppStrings.tr(lang, "تم تأكيد الموعد: ${order.scheduledDate} (${order.timeSlot})", "RDV confirmé : ${order.scheduledDate} (${order.timeSlot})")
        else -> AppStrings.tr(lang, "بانتظار مراجعة وقبول ياسين وتأكيد الموعد", "En attente de confirmation par Yacine")
    }

    fun billedAmountDzd(order: com.example.domain.ServiceOrder): Long = when {
        order.finalPriceDzd > 0L -> order.finalPriceDzd
        order.quoteStatus == "approved" && order.quoteAmountDzd > 0L -> order.quoteAmountDzd
        else -> 0L
    }
}
