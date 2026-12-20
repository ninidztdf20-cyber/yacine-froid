package com.example.features.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.UiMappers
import com.example.core.ui.EmptyStateCard
import com.example.core.ui.SectionHeaderRow
import com.example.core.ui.StatusBadge
import com.example.core.ui.SubtleEntranceBox
import com.example.core.ui.pressScale
import com.example.data.remote.AladhanTimings
import com.example.data.remote.OpenMeteoCurrent
import com.example.domain.AppConfig
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.ServiceOrder
import com.example.domain.ServiceReview
import com.example.domain.TechnicianProfile
import com.example.domain.UiState
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.CategoryTileBackdrop
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen

enum class QuickToolDestination {
    REWARDS, MY_DEVICES, AI_DIAGNOSTIC, ERROR_CODES, CALCULATORS, FAQ, TIPS_VIDEOS
}

/**
 * Écran 3 — Accueil Client (Premium Editorial Arabic RTL Design)
 * Clean royal-blue, deep navy, crisp white, cool pale-gray surfaces, discreet brass gold accents.
 * Each category uses its own distinct studio photograph; Yacine uses the single locked photo only.
 */
@Composable
fun HomeScreen(
    language: String,
    currentAddress: String,
    favoriteServiceIds: Set<String>,
    recentServiceIds: List<String>,
    weatherState: UiState<OpenMeteoCurrent>,
    prayerState: UiState<AladhanTimings>,
    appConfig: AppConfig?,
    technicians: List<TechnicianProfile>,
    orders: List<ServiceOrder>,
    reviews: List<ServiceReview>,
    onChangeAddress: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenEmergency: () -> Unit,
    onSelectServiceForBooking: (ServiceCategory) -> Unit,
    onOpenTechniciansList: () -> Unit,
    onOpenTechnicianProfile: (TechnicianProfile) -> Unit,
    onOpenOrderTracking: (ServiceOrder) -> Unit,
    onOpenQuickTool: (QuickToolDestination) -> Unit,
    onSeeAllReviews: () -> Unit,
    onOpenAllServices: () -> Unit = {}
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var voiceFeedback by remember { mutableStateOf<String?>(null) }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            HardwareHelpers.startVoiceRecognition(
                context = context,
                languageTag = language,
                onResult = { searchQuery = it; voiceFeedback = null },
                onError = { voiceFeedback = it }
            )
        } else {
            voiceFeedback = AppStrings.tr(language, "يرجى السماح بصلاحية الميكروفون للبحث الصوتي", "Permission micro requise")
        }
    }

    val filteredCategories = remember(searchQuery) {
        if (searchQuery.isBlank()) ServiceCatalog.serviceCategories
        else {
            val q = searchQuery.trim().lowercase()
            ServiceCatalog.serviceCategories.filter { cat ->
                cat.titleAr.lowercase().contains(q) ||
                    cat.titleFr.lowercase().contains(q) ||
                    cat.descriptionAr.lowercase().contains(q) ||
                    cat.keywords.any { it.lowercase().contains(q) } ||
                    cat.subServices.any { it.titleAr.lowercase().contains(q) || it.titleFr.lowercase().contains(q) }
            }
        }
    }

    val recentCategories = remember(recentServiceIds) {
        recentServiceIds.mapNotNull { id -> ServiceCatalog.serviceCategories.find { it.id == id } }
    }

    val nextConfirmedAppointment = remember(orders) {
        orders
            .filter { it.status in listOf("accepted", "diagnosing", "onway", "in_progress") }
            .minByOrNull { "${it.scheduledDate} ${it.timeSlot}" }
    }

    val latestActiveOrder = remember(orders) {
        orders.firstOrNull { it.status !in listOf("cancelled", "rejected") }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useTwoColumns = maxWidth >= 320.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Discreet Service Address Bar (Tindouf)
            item {
                SubtleEntranceBox {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onChangeAddress)
                            .testTag("home_address_selector")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandBlueSoft,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = BrandBluePrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(11.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    AppStrings.tr(language, "عنوان الخدمة في تندوف", "Adresse d'intervention • Tindouf"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    currentAddress,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                AppStrings.tr(language, "تغيير", "Changer"),
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandBluePrimary
                            )
                        }
                    }
                }
            }

            // 2. Refined Search Bar + Voice Search
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                AppStrings.tr(
                                    language,
                                    "ابحث عن جهاز أو خدمة...",
                                    "Rechercher un appareil ou service..."
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = BrandBluePrimary)
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.testTag("home_search_clear_button")
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = AppStrings.tr(language, "مسح البحث", "Effacer"),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            HardwareHelpers.startVoiceRecognition(
                                                context = context,
                                                languageTag = language,
                                                onResult = { searchQuery = it; voiceFeedback = null },
                                                onError = { voiceFeedback = it }
                                            )
                                        } else {
                                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    modifier = Modifier.testTag("voice_search_button")
                                ) {
                                    Icon(
                                        Icons.Default.Mic,
                                        contentDescription = "بحث صوتي",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = BrandBluePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )
                    if (voiceFeedback != null) {
                        Text(voiceFeedback!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // 3. Marketplace Photographic Hero Section (Reference Visual Match)
            item {
                SubtleEntranceBox(delayMs = 40) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(206.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_banner),
                                contentDescription = AppStrings.tr(language, "صيانة أجهزة منزلية في تندوف", "Maintenance à domicile à Tindouf"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Directional navy/royal-blue scrim for crisp Arabic RTL legibility
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                BrandBluePrimary.copy(alpha = 0.32f),
                                                BrandBlueDeep.copy(alpha = 0.84f),
                                                BrandBlueDeep.copy(alpha = 0.94f)
                                            )
                                        )
                                    )
                                    .drawBehind {
                                        drawCircle(
                                            color = BrandGold.copy(alpha = 0.22f),
                                            radius = size.minDimension * 0.72f,
                                            center = Offset(size.width * 0.06f, size.height * 0.14f),
                                            style = Stroke(width = 2.dp.toPx())
                                        )
                                    }
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = BrandGold,
                                    shadowElevation = 1.dp
                                ) {
                                    Text(
                                        AppStrings.tr(language, "التشخيص والمعاينة 0 دج", "Diagnostic gratuit • 0 DZD"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandBlueDeep,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        AppStrings.tr(
                                            language,
                                            "صيانة منزلك أصبحت أسهل",
                                            "L'entretien à domicile simplifié"
                                        ),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        AppStrings.tr(
                                            language,
                                            "خدمة موثوقة في تندوف • موافقة مسبقة قبل الإصلاح",
                                            "Service fiable à Tindouf • Devis approuvé avant travaux"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { onSelectServiceForBooking(ServiceCatalog.serviceCategories.first()) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = BrandBlueDeep
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("hero_book_now_button")
                                ) {
                                    Text(
                                        AppStrings.tr(language, "اطلب صيانة الآن", "Demander maintenant"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = BrandBluePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dynamic Owner Notice (if published via Admin)
            if (!appConfig?.ownerNotice.isNullOrBlank()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandGoldSoft),
                        border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = BrandBlueDeep, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                appConfig!!.ownerNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandBlueDeep,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 4. Next Confirmed Appointment (ONLY if one genuinely exists)
            if (nextConfirmedAppointment != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, BrandBluePrimary.copy(alpha = 0.3f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOrderTracking(nextConfirmedAppointment) }
                            .testTag("home_next_appointment_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrandBlueSoft,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.EventAvailable,
                                        contentDescription = null,
                                        tint = BrandBluePrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    AppStrings.tr(language, "التدخل المؤكد القادم", "Prochaine intervention confirmée"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandBluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${nextConfirmedAppointment.scheduledDate} • ${nextConfirmedAppointment.timeSlot}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        nextConfirmedAppointment.deviceType,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    StatusBadge(status = nextConfirmedAppointment.status, language = language)
                                }
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = AppStrings.tr(language, "التفاصيل", "Détails"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (latestActiveOrder != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOrderTracking(latestActiveOrder) }
                            .testTag("home_track_latest_order")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = UiMappers.deviceTypeImageRes(latestActiveOrder.deviceType)),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CategoryTileBackdrop)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        latestActiveOrder.orderNumber,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrandBluePrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusBadge(status = latestActiveOrder.status, language = language)
                                }
                                Text(
                                    "${latestActiveOrder.deviceType} • ${latestActiveOrder.faultTitle}",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${latestActiveOrder.scheduledDate} • ${latestActiveOrder.timeSlot}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { onOpenOrderTracking(latestActiveOrder) }) {
                                Text(AppStrings.tr(language, "تتبع", "Suivre"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 5. Distinct Illustrated Categories Grid (Responsive 2 cols / 1 col)
            item {
                SectionHeaderRow(
                    title = AppStrings.tr(language, "الأجهزة والأقسام", "Catégories d'appareils"),
                    subtitle = AppStrings.tr(language, "اختر جهازك لبدء طلب الصيانة", "Sélectionnez votre appareil"),
                    showGoldAccent = true
                )
            }

            if (filteredCategories.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Search,
                        title = AppStrings.tr(language, "لا توجد نتائج مطابقة", "Aucun service trouvé"),
                        subtitle = AppStrings.tr(language, "جرّب كلمة أخرى مثل: ثلاجة، غسالة أو مكيف.", "Essayez : réfrigérateur, lave-linge ou climatiseur."),
                        actionLabel = AppStrings.tr(language, "إظهار كل الأقسام", "Tout afficher"),
                        onAction = { searchQuery = "" }
                    )
                }
            } else if (useTwoColumns) {
                val rows = filteredCategories.chunked(2)
                items(rows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cat ->
                            IllustratedCategoryCard(
                                language = language,
                                category = cat,
                                isFavorite = cat.id in favoriteServiceIds,
                                onClick = { onSelectServiceForBooking(cat) },
                                onToggleFav = { onToggleFavorite(cat.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                items(filteredCategories, key = { it.id }) { cat ->
                    IllustratedCategoryCard(
                        language = language,
                        category = cat,
                        isFavorite = cat.id in favoriteServiceIds,
                        onClick = { onSelectServiceForBooking(cat) },
                        onToggleFav = { onToggleFavorite(cat.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 6. Featured « خدماتنا » Carousel with Clean Visuals
            if (searchQuery.isBlank()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeaderRow(
                            title = AppStrings.tr(language, "خدماتنا", "Nos services"),
                            trailingLabel = AppStrings.tr(language, "عرض الكل", "Voir tout"),
                            onTrailingClick = onOpenAllServices,
                            showGoldAccent = true
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(ServiceCatalog.serviceCategories.take(5), key = { "feat_${it.id}" }) { cat ->
                                FeaturedServicePreviewCard(
                                    language = language,
                                    category = cat,
                                    onClick = { onSelectServiceForBooking(cat) }
                                )
                            }
                        }
                    }
                }
            }

            // 7. Recently Viewed
            if (recentCategories.isNotEmpty() && searchQuery.isBlank()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                AppStrings.tr(language, "شوهدت مؤخراً", "Consultés récemment"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(recentCategories, key = { "recent_${it.id}" }) { cat ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.clickable { onSelectServiceForBooking(cat) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = UiMappers.categoryImageRes(cat.id)),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CategoryTileBackdrop)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            AppStrings.tr(language, cat.titleAr, cat.titleFr),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 8. Single Verified Technician Card — YACINE LDF PRO (single locked photo only!)
            item {
                val yacineProfile = technicians.firstOrNull { it.availabilityVerified } ?: technicians.firstOrNull()
                val realAvailable: Boolean? = appConfig?.technicianAvailable ?: yacineProfile?.takeIf { it.availabilityVerified }?.available
                val yacineReviews = reviews.filter {
                    yacineProfile == null || it.technicianUid == null || it.technicianUid == yacineProfile.userId
                }
                val avgRating = if (yacineReviews.isEmpty()) null else yacineReviews.map { it.rating }.average()

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = AppStrings.tr(language, "الفني المعتمد: ياسين", "Votre technicien : Yacine"),
                        trailingLabel = AppStrings.tr(language, "الملف", "Profil"),
                        onTrailingClick = {
                            if (yacineProfile != null) onOpenTechnicianProfile(yacineProfile)
                            else onOpenTechniciansList()
                        },
                        showGoldAccent = true
                    )

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (yacineProfile != null) onOpenTechnicianProfile(yacineProfile)
                                else onOpenTechniciansList()
                            }
                            .testTag("home_see_all_technicians")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_yacine_uniform),
                                    contentDescription = "ياسين — فني صيانة أجهزة منزلية بتندوف",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(1.5.dp, BrandGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "YACINE LDF PRO",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (yacineProfile?.availabilityVerified == true) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(Icons.Default.Verified, contentDescription = "موثق", tint = BrandBluePrimary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        AppStrings.tr(language, "صيانة أجهزة منزلية • تندوف", "Électroménager à domicile • Tindouf"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        val badgeColor = when (realAvailable) {
                                            true -> SuccessGreen
                                            false -> EmergencyRed
                                            null -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                        val badgeText = when (realAvailable) {
                                            true -> AppStrings.tr(language, "متاح الآن", "Disponible")
                                            false -> AppStrings.tr(language, "غير متاح حالياً", "Indisponible")
                                            null -> AppStrings.tr(language, "التوفر عند الاتصال", "À confirmer")
                                        }
                                        Surface(shape = RoundedCornerShape(999.dp), color = badgeColor.copy(alpha = 0.12f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(badgeColor)
                                                )
                                                Text(
                                                    badgeText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = badgeColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        if (avgRating != null) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text(
                                                    "${"%.1f".format(avgRating)} (${yacineReviews.size})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { HardwareHelpers.dialYacine(context) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("0669311364", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أحتاج صيانة جهاز منزلي بتندوف.") },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(AppStrings.tr(language, "واتساب", "WhatsApp"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 9. Emergency Safety Banner (Refined, restrained)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = EmergencyRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenEmergency)
                        .testTag("emergency_banner_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Warning, contentDescription = "طوارئ", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(AppStrings.emergencyTitle.get(language), color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(AppStrings.emergencySub.get(language), color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // 10. Smart Tools Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        AppStrings.tr(language, "أدوات مساعدة", "Outils utiles"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    val tools: List<Triple<QuickToolDestination, String, ImageVector>> = listOf(
                        Triple(QuickToolDestination.AI_DIAGNOSTIC, AppStrings.tr(language, "تشخيص ذكي", "Diag IA"), Icons.Default.Psychology),
                        Triple(QuickToolDestination.MY_DEVICES, AppStrings.tr(language, "أجهزتي", "Appareils"), Icons.Default.DevicesOther),
                        Triple(QuickToolDestination.REWARDS, AppStrings.tr(language, "مكافآتي", "Fidélité"), Icons.Default.EmojiEvents),
                        Triple(QuickToolDestination.ERROR_CODES, AppStrings.tr(language, "رموز الأعطال", "Codes"), Icons.Default.Code),
                        Triple(QuickToolDestination.CALCULATORS, AppStrings.tr(language, "الحاسبات", "Calculs"), Icons.Default.Calculate),
                        Triple(QuickToolDestination.FAQ, AppStrings.tr(language, "الأسئلة", "FAQ"), Icons.Default.HelpOutline)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(tools) { (dest, label, icon) ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .width(96.dp)
                                    .clickable { onOpenQuickTool(dest) }
                                    .testTag("quick_tool_${dest.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = BrandBlueSoft,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(icon, contentDescription = label, tint = BrandBluePrimary, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 11. Tindouf Live Weather + Prayer Times
            item {
                TindoufWeatherAndPrayersCard(language = language, weatherState = weatherState, prayerState = prayerState)
            }

            // 12. Authentic Reviews Preview
            if (reviews.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeaderRow(
                            title = AppStrings.tr(language, "آراء العملاء الموثقة", "Avis vérifiés"),
                            trailingLabel = AppStrings.tr(language, "الكل", "Tout voir"),
                            onTrailingClick = onSeeAllReviews,
                            showGoldAccent = true
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(reviews.take(5), key = { it.id }) { rev ->
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.width(240.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${rev.rating}/5 • ${rev.authorName}", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(
                                            rev.comment,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IllustratedCategoryCard(
    language: String,
    category: ServiceCategory,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFav: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val favScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "fav_pop"
    )
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple(), onClick = onClick)
            .testTag("service_card_${category.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .background(CategoryTileBackdrop)
            ) {
                Image(
                    painter = painterResource(id = UiMappers.categoryImageRes(category.id)),
                    contentDescription = AppStrings.tr(language, category.titleAr, category.titleFr),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = onToggleFav,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier
                            .size(30.dp)
                            .graphicsLayer { scaleX = favScale; scaleY = favScale }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = AppStrings.tr(language, "إضافة للمفضلة", "Favori"),
                                tint = if (isFavorite) EmergencyRed else Color(0xFF64748B),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    AppStrings.tr(language, category.titleAr, category.titleFr),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        AppStrings.tr(language, "تشخيص 0 دج", "Diag 0 DZD"),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandBluePrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = BrandBluePrimary.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedServicePreviewCard(
    language: String,
    category: ServiceCategory,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .width(216.dp)
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple(), onClick = onClick)
    ) {
        Column {
            Image(
                painter = painterResource(id = UiMappers.categoryImageRes(category.id)),
                contentDescription = AppStrings.tr(language, category.titleAr, category.titleFr),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .background(CategoryTileBackdrop)
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    AppStrings.tr(language, category.titleAr, category.titleFr),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    AppStrings.tr(language, category.descriptionAr, category.descriptionFr),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(8.dp), color = BrandBlueSoft) {
                        Text(
                            AppStrings.tr(language, "${category.subServices.size} خدمات", "${category.subServices.size} prestations"),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandBluePrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        AppStrings.tr(language, "اطلب", "Demander"),
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandBluePrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
