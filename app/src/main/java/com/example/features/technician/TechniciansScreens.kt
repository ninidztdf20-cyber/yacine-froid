package com.example.features.technician

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.domain.ServiceReview
import com.example.domain.TechnicianProfile
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen

/**
 * Écran 5 — Technicien unique : YACINE LDF PRO
 * Reuses the single bundled local photo R.drawable.img_yacine_uniform.
 * Never fabricates a second technician, fake ratings, or invented experience.
 */
@Composable
fun TechniciansListScreen(
    language: String,
    technicians: List<TechnicianProfile>,
    reviews: List<ServiceReview>,
    isAdmin: Boolean,
    onSelectTechnician: (TechnicianProfile) -> Unit,
    onBookWithoutPreference: () -> Unit,
    onOpenAdminTechnicians: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val yacineProfile = remember(technicians) {
        technicians.firstOrNull { it.availabilityVerified } ?: technicians.firstOrNull()
    }
    val realReviews = remember(reviews, yacineProfile) {
        if (yacineProfile == null) reviews
        else reviews.filter { it.technicianUid == null || it.technicianUid == yacineProfile.userId }
    }
    val avgRating = if (realReviews.isEmpty()) null else realReviews.map { it.rating }.average()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("tech_list_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.tr(language, "رجوع", "Retour"))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        AppStrings.tr(language, "الفني المعتمد", "Votre technicien"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        AppStrings.tr(language, "YACINE LDF PRO • تندوف", "YACINE LDF PRO • Tindouf"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_yacine_uniform),
                            contentDescription = "ياسين — YACINE LDF PRO",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                yacineProfile?.displayName?.ifBlank { "YACINE LDF PRO" } ?: "YACINE LDF PRO",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black
                            )
                            if (yacineProfile?.availabilityVerified == true) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.Verified, contentDescription = "موثق", tint = BrandBluePrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                        Text(
                            AppStrings.tr(
                                language,
                                "خدمتكم هي سر تميزنا • صيانة الأجهزة المنزلية في تندوف",
                                "Votre service est notre excellence • Dépannage à Tindouf"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        if (yacineProfile != null) {
                            val badgeColor = if (yacineProfile.available) SuccessGreen else EmergencyRed
                            Surface(shape = RoundedCornerShape(100.dp), color = badgeColor.copy(alpha = 0.14f)) {
                                Text(
                                    if (yacineProfile.available) AppStrings.tr(language, "متاح الآن", "Disponible")
                                    else AppStrings.tr(language, "غير متاح حالياً", "Indisponible actuellement"),
                                    color = badgeColor,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        if (avgRating != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "${"%.1f".format(avgRating)} / 5 (${realReviews.size} ${AppStrings.tr(language, "تقييم حقيقي", "avis réels")})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (yacineProfile != null) onSelectTechnician(yacineProfile)
                                    else onBookWithoutPreference()
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text(
                                    if (yacineProfile != null) AppStrings.tr(language, "عرض التفاصيل والحجز", "Voir profil & réserver")
                                    else AppStrings.tr(language, "احجز صيانة الآن (0 دج تشخيص)", "Réserver (diag 0 DZD)"),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { HardwareHelpers.dialYacine(context) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("0669311364", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أود الاستفسار عن صيانة جهاز منزلي بتندوف.") },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.tr(language, "واتساب", "WhatsApp"), fontWeight = FontWeight.Bold)
                            }
                        }

                        if (isAdmin && yacineProfile == null) {
                            OutlinedButton(
                                onClick = onOpenAdminTechnicians,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(AppStrings.tr(language, "توثيق ملف ياسين من لوحة الإدارة", "Publier le profil de Yacine (Admin)"))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Écran 6 — Profil de Yacine (photo locale unique réutilisée)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TechnicianProfileScreen(
    language: String,
    tech: TechnicianProfile,
    reviews: List<ServiceReview>,
    onBookWithTech: (TechnicianProfile) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val techReviews = remember(reviews, tech.userId) {
        reviews.filter { it.technicianUid == tech.userId }
    }
    val avgRating = if (techReviews.isEmpty()) null else techReviews.map { it.rating }.average()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("tech_profile_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.tr(language, "رجوع", "Retour"))
                }
                Text(AppStrings.tr(language, "ملف ياسين", "Profil de Yacine"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(2.5.dp, BrandGold.copy(alpha = 0.65f)),
                            modifier = Modifier.size(116.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_yacine_uniform),
                                contentDescription = tech.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tech.displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                            if (tech.availabilityVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.Verified, contentDescription = "موثق", tint = BrandBluePrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (tech.availabilityVerified && tech.available) SuccessGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                when {
                                    tech.availabilityVerified && tech.available -> AppStrings.tr(language, "متاح الآن (مؤكد)", "Disponible (vérifié)")
                                    tech.availabilityVerified -> AppStrings.tr(language, "غير متاح حالياً", "Indisponible actuellement")
                                    else -> AppStrings.tr(language, "التوفر غير موثق بعد", "Disponibilité non vérifiée")
                                },
                                color = if (tech.availabilityVerified && tech.available) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        if (tech.bio.isNotBlank()) {
                            Text(
                                tech.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (tech.experienceYears > 0L) {
                                ProfileStatChip(
                                    label = AppStrings.tr(language, "الخبرة", "Expérience"),
                                    value = "${tech.experienceYears} ${AppStrings.tr(language, "سنة", "ans")}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (tech.completedCount > 0L) {
                                ProfileStatChip(
                                    label = AppStrings.tr(language, "تدخلات", "Interventions"),
                                    value = tech.completedCount.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            ProfileStatChip(
                                label = AppStrings.tr(language, "التقييم", "Note"),
                                value = if (avgRating != null) "${"%.1f".format(avgRating)} ★" else "—",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (tech.specialties.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.WorkHistory, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.tr(language, "التخصصات", "Spécialités"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                tech.specialties.forEach { sp ->
                                    Surface(shape = RoundedCornerShape(10.dp), color = BrandBlueSoft) {
                                        Text(
                                            sp,
                                            color = BrandBluePrimary,
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onBookWithTech(tech) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text(AppStrings.tr(language, "احجز مع ياسين", "Réserver"), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { HardwareHelpers.dialYacine(context) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = AppStrings.tr(language, "اتصال", "Appel"))
                    }
                    OutlinedButton(
                        onClick = { HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أود الاستفسار عن موعد صيانة بتندوف.") },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = AppStrings.tr(language, "واتساب", "WhatsApp"))
                    }
                }
            }

            item {
                Text(
                    AppStrings.tr(language, "التقييمات الموثقة (${techReviews.size})", "Avis authentiques (${techReviews.size})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (techReviews.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            AppStrings.tr(language, "لا توجد تقييمات مسجلة بعد.", "Aucun avis enregistré pour le moment."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(techReviews, key = { it.id }) { rev ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${rev.rating}/5 • ${rev.authorName}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                            Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(14.dp), color = BrandBlueSoft, modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = BrandBluePrimary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
