package com.example.features.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppStrings
import com.example.core.ui.rememberAnimationsEnabled
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.SubServiceItem
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.SuccessGreen
import java.util.Calendar

private data class SymptomSuggestion(
    val labelAr: String,
    val labelFr: String,
    val descriptionAr: String
)

private fun symptomsForCategory(categoryId: String): List<SymptomSuggestion> = when (categoryId) {
    "ac" -> listOf(
        SymptomSuggestion("لا يبرد", "Ne refroidit pas", "المكيف يشتغل لكن لا يخرج هواء بارد — يُنصح بفحص الفريون والفلاتر."),
        SymptomSuggestion("ينقط ماء", "Fuite d'eau", "تنقيط ماء من الوحدة الداخلية بسبب انسداد أنبوب التصريف."),
        SymptomSuggestion("صوت مرتفع", "Bruit anormal", "اهتزاز أو صوت مرتفع في المروحة أو الضاغط."),
        SymptomSuggestion("غسيل قبل الصيف", "Nettoyage préventif", "غسيل وتعقيم شامل قبل موسم الحر في تندوف.")
    )
    "fridge", "freezer" -> listOf(
        SymptomSuggestion("لا تبرد جيداً", "Ne refroidit plus", "انخفاض التبريد في الثلاجة أو المجمد — فحص الغاز والحساسات."),
        SymptomSuggestion("تراكم ثلج", "Formation de glace", "تراكم الجليد في نظام No-Frost أو عطل السخان."),
        SymptomSuggestion("المحرك لا يعمل", "Moteur arrêté", "عدم إقلاع الضاغط أو صوت تكتكة متكرر."),
        SymptomSuggestion("تسرب ماء", "Fuite d'eau", "تسرب ماء أسفل الثلاجة أو انسداد الصرف الخلفي.")
    )
    "washer", "dishwasher" -> listOf(
        SymptomSuggestion("لا تصرف الماء", "Ne vidange pas", "توقف الغسالة والماء بداخلها — فحص المضخة والفلتر."),
        SymptomSuggestion("لا تعصر", "N'essore pas", "عدم دوران الحلة أثناء العصر أو توقف الكارت."),
        SymptomSuggestion("اهتزاز قوي", "Forte vibration", "اهتزاز وضجيج أثناء العصر — فحص الرولمانات وممتصات الصدمات."),
        SymptomSuggestion("الباب لا يفتح", "Porte bloquée", "عطل في قفل الأمان الإلكتروني للباب.")
    )
    "heating" -> listOf(
        SymptomSuggestion("لا يشتعل", "Ne s'allume pas", "عطل في الإشعال الذاتي أو الثيرموكوبل."),
        SymptomSuggestion("لهب ضعيف", "Flamme faible", "انسداد أو ضعف في ضغط الغاز والمبادل."),
        SymptomSuggestion("رائحة غاز", "Odeur de gaz", "فحص أمان مستعجل لتسرب الغاز (أغلق الصمام فوراً!).")
    )
    "electric" -> listOf(
        SymptomSuggestion("القاطع يفصل", "Disjoncteur saute", "تماس كهربائي أو حمل زائد على الخط."),
        SymptomSuggestion("لا توجد كهرباء", "Panne courant", "انقطاع جزئي في مآخذ الكهرباء أو اللوحة."),
        SymptomSuggestion("منظم جهد", "Stabilisateur", "تركيب منظم جهد لحماية الأجهزة الحساسة.")
    )
    else -> listOf(
        SymptomSuggestion("فحص شامل", "Contrôle complet", "فحص وصيانة وقائية للجهاز داخل المنزل."),
        SymptomSuggestion("الجهاز لا يعمل", "Ne démarre pas", "انقطاع التشغيل أو خلل في البطاقة الإلكترونية."),
        SymptomSuggestion("أداء ضعيف", "Faible performance", "صيانة دورية وتنظيف من الغبار الصحراوي.")
    )
}

/**
 * "واش خاسر؟" Interactive Symptom Assistant Bottom Sheet.
 * Lets the customer tap an appliance + symptom, then auto-fills the real BookingScreen!
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WhatIsBrokenSheet(
    language: String,
    onDismiss: () -> Unit,
    onAutoFillBooking: (category: ServiceCategory, subService: SubServiceItem?, prefillDescription: String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(ServiceCatalog.serviceCategories.first()) }
    val symptoms = remember(selectedCategory.id) { symptomsForCategory(selectedCategory.id) }
    var selectedSymptom by remember(selectedCategory.id) { mutableStateOf(symptoms.first()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = BrandGoldSoft,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = BrandGold)
                    }
                }
                Column {
                    Text(
                        text = AppStrings.tr(language, "واش خاسر؟", "Quel est le problème ?"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandBluePrimary
                    )
                    Text(
                        text = AppStrings.tr(language, "اختر الجهاز والعطل لنملأ الطلب تلقائياً", "Choisissez l'appareil et le symptôme"),
                        style = MaterialTheme.typography.bodySmall,
                        color = LightTextSecondary
                    )
                }
            }

            Text(
                text = AppStrings.tr(language, "1. اختر الجهاز", "1. Appareil"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ServiceCatalog.serviceCategories.forEach { cat ->
                    val active = cat.id == selectedCategory.id
                    FilterChip(
                        selected = active,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                AppStrings.tr(language, cat.titleAr, cat.titleFr),
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandBluePrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Text(
                text = AppStrings.tr(language, "2. اختر العطل أو العرض", "2. Symptôme"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                symptoms.forEach { sym ->
                    val active = sym.labelAr == selectedSymptom.labelAr
                    FilterChip(
                        selected = active,
                        onClick = { selectedSymptom = sym },
                        label = {
                            Text(
                                AppStrings.tr(language, sym.labelAr, sym.labelFr),
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandGold,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandBlueSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedSymptom.descriptionAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = LightTextPrimary,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Button(
                onClick = {
                    val desc = "${selectedSymptom.labelAr}: ${selectedSymptom.descriptionAr}"
                    onAutoFillBooking(selectedCategory, selectedCategory.subServices.firstOrNull(), desc)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("what_is_broken_autofill_button")
            ) {
                Text(
                    text = AppStrings.tr(language, "املأ الطلب تلقائياً", "Pré-remplir la demande"),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

/**
 * Live Order Timeline with a smoothly moving repair van driven by real Firestore status.
 */
@Composable
fun LiveVanTimelineBar(
    status: String,
    language: String
) {
    val animEnabled = rememberAnimationsEnabled()
    val targetFraction = when (status) {
        "pending" -> 0.08f
        "accepted" -> 0.28f
        "onway" -> 0.56f
        "diagnosing", "quote_pending" -> 0.68f
        "in_progress" -> 0.84f
        "done" -> 1.0f
        else -> 0f
    }
    if (status in listOf("cancelled", "rejected")) return

    val progress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = if (animEnabled) 650 else 0, easing = FastOutSlowInEasing),
        label = "van_timeline_progress"
    )
    val trackColor = if (status == "done") SuccessGreen else BrandBluePrimary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val usableWidth = (maxWidth - 24.dp).coerceAtLeast(1.dp)
            // Track background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFE3E8F0))
            )
            // Progress fill
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.04f, 1f))
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(trackColor)
            )
            // Moving repair van indicator
            Surface(
                shape = CircleShape,
                color = if (status == "done") SuccessGreen else BrandGold,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .offset(x = usableWidth * progress.coerceIn(0f, 1f))
                    .size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.LocalShipping,
                        contentDescription = AppStrings.tr(language, "شاحنة الصيانة", "Camion de maintenance"),
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(AppStrings.tr(language, "تم الإرسال", "Reçu"), fontSize = 9.5.sp, color = LightTextSecondary)
            Text(AppStrings.tr(language, "في الطريق", "En route"), fontSize = 9.5.sp, color = LightTextSecondary)
            Text(AppStrings.tr(language, "قيد الإصلاح", "Réparation"), fontSize = 9.5.sp, color = LightTextSecondary)
            Text(AppStrings.tr(language, "مكتمل", "Terminé"), fontSize = 9.5.sp, color = LightTextSecondary)
        }
    }
}

/**
 * Smart seasonal tip card tailored for Tindouf climate (AC before summer, heaters before winter).
 */
@Composable
fun SeasonalMaintenanceTipCard(
    language: String,
    onBookSeasonalService: (ServiceCategory) -> Unit
) {
    val month = Calendar.getInstance().get(Calendar.MONTH) // 0=Jan..11=Dec
    val isSummerSeason = month in 3..8 // Apr-Sep
    val targetCatId = if (isSummerSeason) "ac" else "heating"
    val targetCat = ServiceCatalog.serviceCategories.firstOrNull { it.id == targetCatId }
        ?: ServiceCatalog.serviceCategories.first()
    val icon = if (isSummerSeason) Icons.Rounded.AcUnit else Icons.Rounded.Whatshot
    val title = if (isSummerSeason) {
        AppStrings.tr(language, "نصيحة الموسم: جهّز مكيفك قبل الحر", "Conseil saison : préparez votre clim")
    } else {
        AppStrings.tr(language, "نصيحة الموسم: فحص السخان وأمان الغاز", "Conseil saison : sécurité chauffage")
    }
    val body = ServiceCatalog.getTodayTip()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSummerSeason) BrandBlueSoft else BrandGoldSoft,
        border = BorderStroke(0.8.dp, if (isSummerSeason) BrandBluePrimary.copy(alpha = 0.22f) else BrandGold.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onBookSeasonalService(targetCat) }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSummerSeason) BrandBluePrimary else BrandGold,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = LightTextPrimary
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.labelSmall,
                    color = LightTextSecondary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
