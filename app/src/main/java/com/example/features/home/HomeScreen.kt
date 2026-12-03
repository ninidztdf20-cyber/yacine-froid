package com.example.features.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.remote.AladhanTimings
import com.example.data.remote.OpenMeteoCurrent
import com.example.domain.AppConfig
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.ServiceReview
import com.example.domain.UiState
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldLight
import com.example.ui.theme.BrandNavyDeep
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

enum class QuickToolDestination {
    REWARDS, MY_DEVICES, AI_DIAGNOSTIC, ERROR_CODES, CALCULATORS, FAQ, TIPS_VIDEOS
}

private data class HeroSlide(
    val resId: Int,
    val titleAr: String,
    val titleFr: String,
    val badgeAr: String
)

private val heroSlides = listOf(
    HeroSlide(R.drawable.img_hero_banner, "صيانة فورية لجميع الأجهزة في تندوف", "Dépannage express à Tindouf", "ضمان 30 يوماً"),
    HeroSlide(R.drawable.img_hero_washers, "ثلاجات، غسالات، مكيفات وأفران", "Froid, Lavage & Cuisson", "تشخيص مجاني 100%"),
    HeroSlide(R.drawable.img_ac_maintenance, "شحن الغاز الأصلي وتنظيف المكيفات", "Recharge gaz & nettoyage clim", "خدمة احترافية")
)

@Composable
fun HomeScreen(
    language: String,
    favoriteServiceIds: Set<String>,
    weatherState: UiState<OpenMeteoCurrent>,
    prayerState: UiState<AladhanTimings>,
    appConfig: AppConfig?,
    reviews: List<ServiceReview>,
    referralCode: String?,
    onToggleFavorite: (String) -> Unit,
    onOpenEmergency: () -> Unit,
    onSelectServiceForBooking: (ServiceCategory) -> Unit,
    onOpenQuickTool: (QuickToolDestination) -> Unit,
    onSeeAllReviews: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var voiceFeedback by remember { mutableStateOf<String?>(null) }
    var heroIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5000L)
            heroIndex = (heroIndex + 1) % heroSlides.size
        }
    }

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

    val filteredServices = remember(searchQuery) {
        if (searchQuery.isBlank()) ServiceCatalog.serviceCategories
        else {
            val q = searchQuery.trim().lowercase()
            ServiceCatalog.serviceCategories.filter { cat ->
                cat.titleAr.lowercase().contains(q) ||
                    cat.titleFr.lowercase().contains(q) ||
                    cat.descriptionAr.lowercase().contains(q) ||
                    cat.keywords.any { it.lowercase().contains(q) } ||
                    cat.subServices.any { it.titleAr.lowercase().contains(q) }
            }
        }
    }

    val openNow = ServiceCatalog.isWorkingHoursNow()
    val techAvailable = appConfig?.technicianAvailable ?: true

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Emergency Red Banner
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
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(44.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Warning, contentDescription = "طوارئ", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(AppStrings.emergencyTitle.get(language), color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Text(AppStrings.emergencySub.get(language), color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // 2. Hero Carousel (3 slides, auto-rotating every 5s)
        item {
            val slide = heroSlides[heroIndex]
            Card(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = slide.resId),
                        contentDescription = slide.titleAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, BrandNavyDeep.copy(alpha = 0.9f))))
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BrandGoldLight,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            slide.badgeAr,
                            color = BrandNavyDeep,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = AppStrings.tr(language, slide.titleAr, slide.titleFr),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            heroSlides.indices.forEach { i ->
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(if (i == heroIndex) 20.dp else 6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (i == heroIndex) BrandGoldLight else Color.White.copy(alpha = 0.45f))
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Live Working Hours + Technician Availability
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (openNow) SuccessGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (openNow) {
                            AppStrings.tr(language, "🟢 مفتوح الآن (08:00 - 19:00)", "🟢 Ouvert (08:00 - 19:00)")
                        } else {
                            AppStrings.tr(language, "🕒 مغلق الآن (السبت-الخميس)", "🕒 Fermé (Sam-Jeu)")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (openNow) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (techAvailable) BrandGoldLight.copy(alpha = 0.25f) else MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (techAvailable) {
                            AppStrings.tr(language, "🔧 الفني ياسين متاح للتدخل", "🔧 Technicien disponible")
                        } else {
                            AppStrings.tr(language, "⏳ الفني في مهمة حالياً", "⏳ Technicien occupé")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Owner dynamic notice if set
        if (!appConfig?.ownerNotice.isNullOrBlank()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(appConfig!!.ownerNotice, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // 4. Tindouf Live Weather + Prayer Times
        item {
            TindoufWeatherAndPrayersCard(language = language, weatherState = weatherState, prayerState = prayerState)
        }

        // 5. Daily Tip
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = BrandGold)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            AppStrings.tr(language, "نصيحة اليوم", "Conseil du jour"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(ServiceCatalog.getTodayTip(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // 6. Quick Tools Horizontal Carousel + AI Banner
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    AppStrings.tr(language, "أدوات سريعة وذكية", "Outils intelligents"),
                    style = MaterialTheme.typography.titleLarge
                )
                val tools: List<Triple<QuickToolDestination, String, ImageVector>> = listOf(
                    Triple(QuickToolDestination.AI_DIAGNOSTIC, AppStrings.tr(language, "تشخيص AI", "Diag IA"), Icons.Default.Psychology),
                    Triple(QuickToolDestination.MY_DEVICES, AppStrings.tr(language, "سجل أجهزتي", "Appareils"), Icons.Default.DevicesOther),
                    Triple(QuickToolDestination.REWARDS, AppStrings.tr(language, "مكافآتي", "Fidélité"), Icons.Default.EmojiEvents),
                    Triple(QuickToolDestination.ERROR_CODES, AppStrings.tr(language, "رموز الأعطال", "Codes"), Icons.Default.Code),
                    Triple(QuickToolDestination.CALCULATORS, AppStrings.tr(language, "الحاسبات", "Calculs"), Icons.Default.Calculate),
                    Triple(QuickToolDestination.FAQ, AppStrings.tr(language, "الأسئلة", "FAQ"), Icons.Default.Help),
                    Triple(QuickToolDestination.TIPS_VIDEOS, AppStrings.tr(language, "دروس الفيديو", "Vidéos"), Icons.Default.PlayCircle)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(tools) { (dest, label, icon) ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .width(102.dp)
                                .clickable { onOpenQuickTool(dest) }
                                .testTag("quick_tool_${dest.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // 7. Search & Voice Search
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(AppStrings.tr(language, "ابحث عن عطل (لا يبرد، تسريب ماء، غسالة)...", "Rechercher une panne..."))
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
                    trailingIcon = {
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
                            Icon(Icons.Default.Mic, contentDescription = "بحث صوتي", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
                if (voiceFeedback != null) {
                    Text(voiceFeedback!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // 8. Services Grid List
        item {
            Text(
                AppStrings.tr(language, "خدماتنا في تندوف (${filteredServices.size})", "Nos Services (${filteredServices.size})"),
                style = MaterialTheme.typography.titleLarge
            )
        }
        items(filteredServices, key = { it.id }) { cat ->
            val isFav = cat.id in favoriteServiceIds
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .clickable { onSelectServiceForBooking(cat) }
                    .testTag("service_card_${cat.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(AppStrings.tr(language, cat.titleAr, cat.titleFr), style = MaterialTheme.typography.titleMedium)
                        Text(
                            AppStrings.tr(language, cat.descriptionAr, cat.descriptionFr),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.tr(language, "التشخيص والمعاينة مجاناً • اضغط للحجز", "Diagnostic gratuit • Réserver"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onToggleFavorite(cat.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "مفضلة",
                            tint = if (isFav) EmergencyRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 9. Before / After Interactive Slider
        item {
            BeforeAfterComparisonCard(language = language)
        }

        // 10. Reviews Preview Strip
        if (reviews.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(AppStrings.tr(language, "آراء زبائن تندوف", "Avis Clients"), style = MaterialTheme.typography.titleLarge)
                        OutlinedButton(onClick = onSeeAllReviews, shape = RoundedCornerShape(12.dp)) {
                            Text(AppStrings.tr(language, "كل التقييمات", "Voir tout"))
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(reviews.take(5), key = { it.id }) { rev ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.width(240.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${rev.rating}/5 • ${rev.authorName}", style = MaterialTheme.typography.labelLarge)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(rev.comment, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 11. Location & Share Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        AppStrings.tr(language, "موقع الورشة ومشاركة التطبيق", "Atelier Tindouf & Partage"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "تندوف، الجزائر (27.6797, -8.1255) • هاتف: 0669311364",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { HardwareHelpers.openGoogleMapsLocation(context) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.tr(language, "خرائط Google", "Maps"))
                        }
                        OutlinedButton(
                            onClick = { HardwareHelpers.shareApp(context, referralCode) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.tr(language, "مشاركة", "Partager"))
                        }
                    }
                }
            }
        }
    }
}
