package com.example.features.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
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
import com.example.core.ui.ErrorStateCard
import com.example.core.ui.GlassAmbientBackdrop
import com.example.core.ui.GlassTier
import com.example.core.ui.LoadingPlaceholderList
import com.example.core.ui.SectionHeaderRow
import com.example.core.ui.StatusBadge
import com.example.core.ui.SubtleEntranceBox
import com.example.core.ui.glassSurface
import com.example.core.ui.pressScale
import com.example.core.ui.rememberAnimationsEnabled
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
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.CategoryTileBackdrop
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.LoginGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class QuickToolDestination {
    REWARDS, MY_DEVICES, AI_DIAGNOSTIC, ERROR_CODES, CALCULATORS, FAQ, TIPS_VIDEOS
}

private data class HeroSlide(
    val imageRes: Int,
    val badgeAr: String,
    val badgeFr: String,
    val titleAr: String,
    val titleFr: String,
    val subtitleAr: String,
    val subtitleFr: String,
    val ctaAr: String,
    val ctaFr: String
)

/**
 * Écran 3 — Home Screen (Master UI/UX Upgrade — Arabic RTL).
 * Features rotating smart search bar, 2-slide real-asset hero carousel (pauses on touch & reduced motion),
 * real request summary & honest empty/loading/error states, "المواعيد" shortcut,
 * uniform 2-column appliance category grid with animated favorites, Yacine's locked technician card,
 * and clean spacing for the expandable floating contact button.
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
    isOrdersLoading: Boolean = false,
    ordersErrorMessage: String? = null,
    onRetryOrders: (() -> Unit)? = null,
    onChangeAddress: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenEmergency: () -> Unit,
    onSelectServiceForBooking: (ServiceCategory) -> Unit,
    onOpenTechniciansList: () -> Unit,
    onOpenTechnicianProfile: (TechnicianProfile) -> Unit,
    onOpenOrderTracking: (ServiceOrder) -> Unit,
    onOpenQuickTool: (QuickToolDestination) -> Unit,
    onSeeAllReviews: () -> Unit,
    onOpenAllServices: () -> Unit = {},
    onOpenOrders: () -> Unit = {}
) {
    val context = LocalContext.current
    val animationsEnabled = rememberAnimationsEnabled()
    var searchQuery by remember { mutableStateOf("") }
    var searchFocused by remember { mutableStateOf(false) }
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

    // Rotate subtle Arabic search placeholders when unfocused & empty
    val searchHints = remember(language) {
        if (language == "fr") {
            listOf(
                "Rechercher un appareil ou service...",
                "Lave-linge ne vidange pas...",
                "Climatiseur ne refroidit pas..."
            )
        } else {
            listOf(
                "ابحث عن جهاز أو خدمة...",
                "الغسالة لا تعصر...",
                "المكيف لا يبرّد..."
            )
        }
    }
    var hintIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(searchFocused, searchQuery, animationsEnabled) {
        if (animationsEnabled && !searchFocused && searchQuery.isEmpty()) {
            while (true) {
                delay(3600L)
                hintIndex = (hintIndex + 1) % searchHints.size
            }
        }
    }

    // Primary 6 categories shown on Home; search spans all 8 categories
    val filteredCategories = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            ServiceCatalog.serviceCategories.take(6)
        } else {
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

    GlassAmbientBackdrop(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useTwoColumns = maxWidth >= 320.dp

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
                // Extra bottom space ensures floating glass dock & contact action never overlap last cards
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // 1. Smart Rounded Search Bar with Rotating Hints & Real Voice Search
            item {
                val searchElevation by animateDpAsState(
                    targetValue = if (searchFocused) 5.dp else 1.5.dp,
                    animationSpec = tween(180),
                    label = "search_elevation"
                )
                val searchBorder by animateColorAsState(
                    targetValue = if (searchFocused) BrandBluePrimary else MaterialTheme.colorScheme.outline,
                    animationSpec = tween(180),
                    label = "search_border"
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSurface(
                                shape = RoundedCornerShape(18.dp),
                                tier = GlassTier.REGULAR,
                                accentTint = if (searchFocused) BrandBluePrimary else null,
                                elevation = searchElevation
                            )
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                AnimatedContent(
                                    targetState = searchHints[hintIndex],
                                    transitionSpec = {
                                        if (animationsEnabled) {
                                            fadeIn(tween(320)) togetherWith fadeOut(tween(240))
                                        } else {
                                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                        }
                                    },
                                    label = "search_placeholder_rotate"
                                ) { hint ->
                                    Text(
                                        text = hint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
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
                                            contentDescription = AppStrings.tr(language, "بحث صوتي", "Recherche vocale"),
                                            tint = BrandBluePrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = searchBorder.copy(alpha = 0.65f),
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { searchFocused = it.isFocused }
                                .testTag("home_search_input")
                        )
                    }
                    if (voiceFeedback != null) {
                        Text(voiceFeedback!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // 2. Premium Hero Carousel (2 verified project images, pauses on touch & reduced motion)
            item {
                SubtleEntranceBox(delayMs = 40) {
                    HomeHeroCarousel(
                        language = language,
                        animationsEnabled = animationsEnabled,
                        onBookNow = { onSelectServiceForBooking(ServiceCatalog.serviceCategories.first()) }
                    )
                }
            }

            // Optional Dynamic Owner Notice (only when published from Admin)
            if (!appConfig?.ownerNotice.isNullOrBlank()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandGoldSoft),
                        border = BorderStroke(1.dp, LoginGold.copy(alpha = 0.55f)),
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

            // 3. Real Request Summary & Smart "المواعيد" Shortcut (zero invented orders or slots)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.tr(language, "متابعة طلباتك", "Suivi des demandes"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Box(
                            modifier = Modifier
                                .glassSurface(
                                    shape = RoundedCornerShape(999.dp),
                                    tier = GlassTier.SUBTLE,
                                    accentTint = BrandBluePrimary
                                )
                                .clickable { onSelectServiceForBooking(ServiceCatalog.serviceCategories.first()) }
                                .testTag("home_appointments_shortcut")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Default.EventAvailable,
                                    contentDescription = null,
                                    tint = BrandBluePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = AppStrings.tr(language, "المواعيد", "Rendez-vous"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandBluePrimary
                                )
                            }
                        }
                    }

                    when {
                        isOrdersLoading -> LoadingPlaceholderList(count = 1)
                        ordersErrorMessage != null -> ErrorStateCard(
                            message = ordersErrorMessage,
                            onRetry = { onRetryOrders?.invoke() }
                        )
                        nextConfirmedAppointment != null -> ConfirmedAppointmentSummaryCard(
                            language = language,
                            order = nextConfirmedAppointment,
                            onClick = { onOpenOrderTracking(nextConfirmedAppointment) }
                        )
                        latestActiveOrder != null -> ActiveOrderSummaryCard(
                            language = language,
                            order = latestActiveOrder,
                            onClick = { onOpenOrderTracking(latestActiveOrder) }
                        )
                        else -> CompactEmptyOrdersCard(
                            language = language,
                            onCreateFirstOrder = { onSelectServiceForBooking(ServiceCatalog.serviceCategories.first()) }
                        )
                    }
                }
            }

            // 4. Primary Appliance Categories Grid (Responsive 2 cols / 1 col, uniform sizing)
            item {
                SectionHeaderRow(
                    title = AppStrings.tr(language, "الأجهزة والأقسام", "Catégories d'appareils"),
                    subtitle = AppStrings.tr(language, "اختر جهازك لطلب الصيانة", "Choisissez votre appareil"),
                    trailingLabel = if (searchQuery.isBlank()) AppStrings.tr(language, "عرض الكل", "Voir tout") else null,
                    onTrailingClick = if (searchQuery.isBlank()) onOpenAllServices else null,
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
                items(rows.size) { rowIdx ->
                    val pair = rows[rowIdx]
                    SubtleEntranceBox(delayMs = (rowIdx * 45).coerceAtMost(180)) {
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

            // 5. Recently Viewed (only when populated)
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

            // 6. Single Verified Technician Card — YACINE LDF PRO (single locked photo preserved)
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
                                        .border(1.5.dp, LoginGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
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
                                                Icon(Icons.Default.Star, contentDescription = null, tint = LoginGold, modifier = Modifier.size(14.dp))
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

            // 7. Emergency Safety Banner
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

            // 8. Smart Tools Row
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

            // 9. Tindouf Live Weather + Prayer Times
            item {
                TindoufWeatherAndPrayersCard(language = language, weatherState = weatherState, prayerState = prayerState)
            }

            // 10. Authentic Reviews Preview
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
                                            Icon(Icons.Default.Star, contentDescription = null, tint = LoginGold, modifier = Modifier.size(16.dp))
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
}

@Composable
private fun HomeHeroCarousel(
    language: String,
    animationsEnabled: Boolean,
    onBookNow: () -> Unit
) {
    val slides = remember {
        listOf(
            HeroSlide(
                imageRes = R.drawable.img_hero_banner,
                badgeAr = "التشخيص والمعاينة مجانًا — 0 دج",
                badgeFr = "Diagnostic gratuit — 0 DZD",
                titleAr = "صيانة منزلك أصبحت أسهل",
                titleFr = "L'entretien à domicile simplifié",
                subtitleAr = "خدمة صيانة موثوقة في تندوف",
                subtitleFr = "Service fiable à Tindouf",
                ctaAr = "اطلب صيانة الآن",
                ctaFr = "Demander maintenant"
            ),
            HeroSlide(
                imageRes = R.drawable.img_hero_washers,
                badgeAr = "جميع الأجهزة الكهرومنزلية",
                badgeFr = "Tous vos appareils",
                titleAr = "خبرة شاملة في التبريد والغسيل",
                titleFr = "Expertise froid & lavage",
                subtitleAr = "غسالات · ثلاجات · مكيفات · مجمدات · غسالات الصحون",
                subtitleFr = "Lavage · Froid · Clim · Congélateurs",
                ctaAr = "اطلب صيانة الآن",
                ctaFr = "Réserver un diagnostic"
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    // Auto-advance softly only when animations are enabled and user is not dragging
    LaunchedEffect(animationsEnabled, pagerState.isScrollInProgress) {
        if (animationsEnabled && !pagerState.isScrollInProgress) {
            delay(6500L)
            val next = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(next, animationSpec = tween(520, easing = FastOutSlowInEasing))
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val slide = slides[page]
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, LoginGold.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(206.dp)
                ) {
                    Image(
                        painter = painterResource(id = slide.imageRes),
                        contentDescription = AppStrings.tr(language, slide.titleAr, slide.titleFr),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Strong navy/royal-blue directional overlay ensuring legible text on every photo
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        BrandBluePrimary.copy(alpha = 0.28f),
                                        BrandBlueDeep.copy(alpha = 0.84f),
                                        BrandBlueDeep.copy(alpha = 0.94f)
                                    )
                                )
                            )
                            .drawBehind {
                                drawCircle(
                                    color = LoginGold.copy(alpha = 0.20f),
                                    radius = size.minDimension * 0.72f,
                                    center = Offset(size.width * 0.05f, size.height * 0.14f),
                                    style = Stroke(width = 1.8.dp.toPx())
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
                            color = LoginGold,
                            shadowElevation = 1.dp
                        ) {
                            Text(
                                text = AppStrings.tr(language, slide.badgeAr, slide.badgeFr),
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandBlueDeep,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = AppStrings.tr(language, slide.titleAr, slide.titleFr),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = AppStrings.tr(language, slide.subtitleAr, slide.subtitleFr),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val ctaInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onBookNow,
                            interactionSource = ctaInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = BrandBlueDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .pressScale(ctaInteraction)
                                .testTag("hero_book_now_button")
                        ) {
                            Text(
                                text = AppStrings.tr(language, slide.ctaAr, slide.ctaFr),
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

        // Compact interactive dot indicators
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { index ->
                val active = pagerState.currentPage == index
                val dotWidth by animateDpAsState(
                    targetValue = if (active) 20.dp else 7.dp,
                    animationSpec = tween(220),
                    label = "hero_dot_width"
                )
                Box(
                    modifier = Modifier
                        .size(width = dotWidth, height = 6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) BrandBluePrimary else MaterialTheme.colorScheme.outline)
                        .clickable {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        }
                )
            }
        }
    }
}

@Composable
private fun ConfirmedAppointmentSummaryCard(
    language: String,
    order: ServiceOrder,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BrandBluePrimary.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
                    AppStrings.tr(language, "التدخل المؤكد القادم • ${order.orderNumber}", "Intervention confirmée • ${order.orderNumber}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandBluePrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${order.scheduledDate} • ${order.timeSlot}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        order.deviceType,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusBadge(status = order.status, language = language)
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

@Composable
private fun ActiveOrderSummaryCard(
    language: String,
    order: ServiceOrder,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("home_track_latest_order")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = UiMappers.deviceTypeImageRes(order.deviceType)),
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
                        order.orderNumber,
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandBluePrimary,
                        fontWeight = FontWeight.Bold
                    )
                    StatusBadge(status = order.status, language = language)
                }
                Text(
                    "${order.deviceType} • ${order.faultTitle}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${order.scheduledDate} • ${order.timeSlot}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onClick) {
                Text(AppStrings.tr(language, "التفاصيل", "Détails"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CompactEmptyOrdersCard(
    language: String,
    onCreateFirstOrder: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_empty_orders_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BrandBlueSoft,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = BrandBluePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = AppStrings.tr(language, "لا توجد طلبات صيانة حالياً", "Aucune demande en cours"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = AppStrings.tr(language, "ابدأ أول طلب صيانة في تندوف", "Créez votre première demande"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onCreateFirstOrder,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("home_first_request_button")
            ) {
                Text(
                    AppStrings.tr(language, "اطلب", "Commander"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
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
        targetValue = if (isFavorite) 1.18f else 1f,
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
            .clickable(interactionSource = interactionSource, indication = ripple(), onClick = onClick)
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
                // Dedicated 48.dp accessible touch target for favorite heart
                IconButton(
                    onClick = onToggleFav,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("fav_service_${category.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .graphicsLayer { scaleX = favScale; scaleY = favScale }
                            .glassSurface(
                                shape = CircleShape,
                                tier = GlassTier.PROMINENT,
                                accentTint = if (isFavorite) EmergencyRed else null,
                                elevation = 3.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                            AnimatedContent(
                                targetState = isFavorite,
                                transitionSpec = {
                                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.7f, animationSpec = tween(150))) togetherWith
                                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.7f, animationSpec = tween(120)))
                                },
                                label = "fav_icon_swap"
                            ) { fav ->
                                Icon(
                                    imageVector = if (fav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (fav) {
                                        AppStrings.tr(language, "إزالة من المفضلة", "Retirer des favoris")
                                    } else {
                                        AppStrings.tr(language, "إضافة للمفضلة", "Ajouter aux favoris")
                                    },
                                    tint = if (fav) EmergencyRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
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
                Text(
                    AppStrings.tr(language, category.descriptionAr, category.descriptionFr),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
