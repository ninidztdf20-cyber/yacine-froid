package com.example.features.services

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.SubcomposeAsyncImage
import com.example.core.ui.ImageErrorPlaceholder
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.UiMappers
import com.example.data.local.PendingOrderEntity
import com.example.domain.BookedSlot
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.SubServiceItem
import com.example.domain.TechnicianProfile
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

private fun createTempCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
    val file = File(dir, "fault_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

@Composable
fun ServicesScreen(
    language: String,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onBookSubService: (ServiceCategory, SubServiceItem?) -> Unit
) {
    var onlyFavorites by remember { mutableStateOf(false) }
    val categories = remember(onlyFavorites, favoriteIds) {
        if (onlyFavorites) ServiceCatalog.serviceCategories.filter { it.id in favoriteIds }
        else ServiceCatalog.serviceCategories
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, com.example.ui.theme.BrandGold.copy(alpha = 0.55f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = com.example.ui.theme.BrandGoldSoft,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = com.example.ui.theme.BrandBlueDeep, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                AppStrings.tr(language, "خدماتنا • تشخيص مجاني 0 دج", "Nos services • Diagnostic 0 DZD"),
                                style = MaterialTheme.typography.titleSmall,
                                color = BrandBluePrimary,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                AppStrings.tr(
                                    language,
                                    "لا توجد رسوم تشخيص أو معاينة — نرسل عرض السعر بعد الفحص لموافقتك المسبقة.",
                                    "Diagnostic gratuit — devis détaillé soumis à votre accord avant travaux."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !onlyFavorites,
                        onClick = { onlyFavorites = false },
                        label = { Text(AppStrings.tr(language, "الكل (${ServiceCatalog.serviceCategories.size})", "Tous (${ServiceCatalog.serviceCategories.size})")) }
                    )
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = true },
                        label = { Text(AppStrings.tr(language, "المفضلة (${favoriteIds.size})", "Favoris (${favoriteIds.size})")) }
                    )
                }
            }

            if (categories.isEmpty()) {
                item {
                    com.example.core.ui.EmptyStateCard(
                        icon = Icons.Default.Bookmark,
                        illustrationRes = com.example.R.drawable.img_empty_orders,
                        title = AppStrings.tr(language, "لا توجد خدمات مفضلة بعد", "Aucun favori pour l'instant"),
                        subtitle = AppStrings.tr(language, "اضغط على رمز القلب لحفظ الخدمات التي تحتاجها كثيراً.", "Touchez le cœur pour enregistrer vos services préférés."),
                        actionLabel = AppStrings.tr(language, "عرض كل الخدمات", "Voir tous les services"),
                        onAction = { onlyFavorites = false }
                    )
                }
            } else {
                items(categories, key = { it.id }) { cat ->
                    val isFav = cat.id in favoriteIds
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    painter = painterResource(id = UiMappers.categoryImageRes(cat.id)),
                                    contentDescription = AppStrings.tr(language, cat.titleAr, cat.titleFr),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(com.example.ui.theme.CategoryTileBackdrop)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        AppStrings.tr(language, cat.titleAr, cat.titleFr),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        AppStrings.tr(language, cat.descriptionAr, cat.descriptionFr),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onToggleFavorite(cat.id) }) {
                                    Icon(
                                        if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = AppStrings.tr(language, "مفضلة", "Favori"),
                                        tint = if (isFav) EmergencyRed else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            cat.subServices.forEach { sub ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onBookSubService(cat, sub) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                AppStrings.tr(language, sub.titleAr, sub.titleFr),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                AppStrings.tr(language, "تشخيص 0 دج • ${sub.durationLabelAr}", "Diag 0 DZD • ${sub.durationLabelAr}"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrandBluePrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(shape = RoundedCornerShape(10.dp), color = BrandBluePrimary) {
                                            Text(
                                                AppStrings.tr(language, "احجز", "Réserver"),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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

/**
 * Écran 4 — Réserver une intervention (Full-screen professional booking flow)
 */
@Composable
fun BookingScreen(
    language: String,
    initialCategory: ServiceCategory?,
    initialSubService: SubServiceItem?,
    preselectedTechnician: TechnicianProfile?,
    warrantyOrderId: String?,
    defaultName: String,
    defaultPhone: String,
    defaultAddress: String,
    savedAddresses: List<String>,
    bookedSlots: List<BookedSlot>,
    isOnline: Boolean,
    isSignedIn: Boolean,
    isSubmitting: Boolean,
    onOpenAiDiagnostic: () -> Unit,
    onSubmitOrder: (draft: PendingOrderEntity, requestedTech: TechnicianProfile?, openWhatsApp: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var customerName by remember { mutableStateOf(defaultName) }
    var customerPhone by remember { mutableStateOf(defaultPhone) }
    val wilaya = remember { ServiceCatalog.wilayas.first() }
    var commune by remember { mutableStateOf(ServiceCatalog.tindoufCommunes.first()) }
    var address by remember { mutableStateOf(defaultAddress.ifBlank { savedAddresses.firstOrNull().orEmpty() }) }
    var gpsLat by remember { mutableStateOf<Double?>(null) }
    var gpsLng by remember { mutableStateOf<Double?>(null) }
    var selectedCategory by remember { mutableStateOf(initialCategory ?: ServiceCatalog.serviceCategories.first()) }
    var faultTitle by remember { mutableStateOf(initialSubService?.titleAr ?: selectedCategory.subServices.first().titleAr) }
    var selectedBrand by remember { mutableStateOf(ServiceCatalog.brands.first()) }
    var customBrand by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf("normal") }

    val dateOptions = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        (0..6).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            fmt.format(cal.time)
        }
    }
    var scheduledDate by remember { mutableStateOf(dateOptions.first()) }
    var timeSlot by remember { mutableStateOf(ServiceCatalog.timeSlots.first()) }
    var couponCode by remember { mutableStateOf("") }
    var appliedDiscount by remember { mutableIntStateOf(0) }
    var couponNote by remember { mutableStateOf<String?>(null) }
    var selectedPhotos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var photoNotice by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris ->
        selectedPhotos = (selectedPhotos + uris).distinct().take(3)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            selectedPhotos = (selectedPhotos + listOfNotNull(pendingCameraUri)).distinct().take(3)
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempCameraUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            photoNotice = AppStrings.tr(language, "يرجى السماح بصلاحية الكاميرا لالتقاط صورة العطل", "Permission caméra requise")
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.any { it }) {
            scope.launch {
                HardwareHelpers.getCurrentLocation(context)?.let { (lat, lng) ->
                    gpsLat = lat
                    gpsLng = lng
                }
            }
        }
    }

    // Real server-side slot reservation lookup from Firestore /booked_slots
    val takenSlotIds = remember(bookedSlots) {
        bookedSlots.map { it.id }.toSet()
    }
    val isCurrentSlotTaken = UiMappers.slotIdFor(scheduledDate, timeSlot) in takenSlotIds

    val canSubmit = customerName.isNotBlank() && customerPhone.length >= 6 && !isCurrentSlotTaken && !isSubmitting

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("booking_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (warrantyOrderId != null) AppStrings.tr(language, "طلب ضمان مجاني", "Demande garantie")
                        else AppStrings.tr(language, "حجز موعد صيانة", "Réserver une intervention"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        AppStrings.tr(language, "التشخيص والمعاينة مجاناً: 0 دج", "Diagnostic gratuit : 0 DZD"),
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (preselectedTechnician != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BrandBlueSoft,
                        border = BorderStroke(1.dp, BrandBluePrimary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandBluePrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                AppStrings.tr(language, "الفني المطلوب: ${preselectedTechnician.displayName}", "Technicien choisi : ${preselectedTechnician.displayName}"),
                                style = MaterialTheme.typography.titleSmall,
                                color = BrandBluePrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Section 1: Appliance Choice
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(AppStrings.tr(language, "1. اختيار الجهاز والماركة", "1. Appareil & marque"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ServiceCatalog.serviceCategories) { cat ->
                                val selected = selectedCategory.id == cat.id
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) BrandBlueSoft else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) BrandBluePrimary else Color.Transparent),
                                    modifier = Modifier
                                        .width(96.dp)
                                        .clickable {
                                            selectedCategory = cat
                                            faultTitle = cat.subServices.first().titleAr
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Image(
                                            painter = painterResource(id = UiMappers.categoryImageRes(cat.id)),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            AppStrings.tr(language, cat.titleAr, cat.titleFr),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ServiceCatalog.brands) { b ->
                                FilterChip(selected = selectedBrand == b, onClick = { selectedBrand = b }, label = { Text(b) })
                            }
                        }
                        if (selectedBrand.startsWith("أخرى")) {
                            OutlinedTextField(
                                value = customBrand,
                                onValueChange = { customBrand = it },
                                label = { Text(AppStrings.tr(language, "اسم الماركة", "Marque")) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Section 2: Fault description + Photos (Gallery + Camera)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(AppStrings.tr(language, "2. وصف العطل والصور", "2. Panne & photos"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandBlueSoft,
                                modifier = Modifier.clickable(onClick = onOpenAiDiagnostic)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Psychology, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(AppStrings.tr(language, "تشخيص AI", "Diag IA"), style = MaterialTheme.typography.labelSmall, color = BrandBluePrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = faultTitle,
                            onValueChange = { faultTitle = it },
                            label = { Text(AppStrings.tr(language, "عنوان العطل *", "Type de panne *")) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandBluePrimary),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(AppStrings.tr(language, "وصف تفصيلي للعطل (صوت، تسرب، رمز خطأ...)", "Description détaillée...")) },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandBluePrimary),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(AppStrings.tr(language, "المعرض", "Galerie"))
                            }
                            OutlinedButton(
                                onClick = {
                                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(AppStrings.tr(language, "الكاميرا", "Caméra"))
                            }
                        }
                        if (selectedPhotos.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(selectedPhotos) { uri ->
                                    SubcomposeAsyncImage(
                                        model = uri,
                                        contentDescription = AppStrings.tr(language, "صورة العطل", "Photo de la panne"),
                                        contentScale = ContentScale.Crop,
                                        loading = {
                                            Box(
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                            }
                                        },
                                        error = {
                                            ImageErrorPlaceholder(modifier = Modifier.size(64.dp))
                                        },
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                            }
                            Text(
                                AppStrings.tr(
                                    language,
                                    "تُحفظ الصور على الجهاز للمعاينة (اربط Firebase Storage لرفعها سحابياً).",
                                    "Photos locales (configurez Firebase Storage pour le téléversement cloud)."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (photoNotice != null) {
                            Text(photoNotice!!, style = MaterialTheme.typography.labelSmall, color = EmergencyRed)
                        }
                    }
                }
            }

            // Section 3: Contact & Tindouf Address
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(AppStrings.tr(language, "3. بيانات التواصل والعنوان", "3. Contact & adresse"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text(AppStrings.tr(language, "الاسم الكامل *", "Nom complet *")) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("booking_name_input")
                        )
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it },
                            label = { Text(AppStrings.tr(language, "رقم الهاتف *", "Téléphone *")) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("booking_phone_input")
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ServiceCatalog.tindoufCommunes) { c ->
                                FilterChip(selected = commune == c, onClick = { commune = c }, label = { Text(c) })
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text(AppStrings.tr(language, "العنوان الدقيق / معلم قريب", "Adresse précise")) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    if (HardwareHelpers.hasLocationPermission(context)) {
                                        scope.launch {
                                            HardwareHelpers.getCurrentLocation(context)?.let { (lat, lng) ->
                                                gpsLat = lat; gpsLng = lng
                                            }
                                        }
                                    } else {
                                        locationPermLauncher.launch(
                                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = "GPS")
                            }
                        }
                        if (gpsLat != null && gpsLng != null) {
                            Text(
                                "✓ GPS: ${"%.5f".format(gpsLat)}, ${"%.5f".format(gpsLng)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Section 4: Real-time Date & Available Slot Selection
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(AppStrings.tr(language, "4. الموعد والفترة المتاحة", "4. Date & créneau réel"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(dateOptions) { d ->
                                FilterChip(selected = scheduledDate == d, onClick = { scheduledDate = d }, label = { Text(d) })
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ServiceCatalog.timeSlots) { slot ->
                                val taken = UiMappers.slotIdFor(scheduledDate, slot) in takenSlotIds
                                FilterChip(
                                    selected = timeSlot == slot && !taken,
                                    enabled = !taken,
                                    onClick = { timeSlot = slot },
                                    label = { Text(if (taken) "$slot (${AppStrings.tr(language, "محجوز", "Pris")})" else slot) }
                                )
                            }
                        }
                        if (isCurrentSlotTaken) {
                            Text(
                                AppStrings.tr(language, "هذا الموعد محجوز بالفعل على الخادم، يرجى اختيار فترة أخرى.", "Ce créneau est déjà réservé sur le serveur."),
                                style = MaterialTheme.typography.bodySmall,
                                color = EmergencyRed
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("normal" to AppStrings.tr(language, "عادي", "Normal"), "urgent" to AppStrings.tr(language, "مستعجل", "Urgent"), "emergency" to AppStrings.tr(language, "طوارئ", "Urgence")).forEach { (k, lbl) ->
                                FilterChip(selected = urgency == k, onClick = { urgency = k }, label = { Text(lbl) })
                            }
                        }
                    }
                }
            }

            // Section 5: Coupon & 0 DZD Summary
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = couponCode,
                                onValueChange = { couponCode = it },
                                label = { Text(AppStrings.tr(language, "كوبون خصم (اختياري)", "Code promo (optionnel)")) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val res = ServiceCatalog.evaluateCoupon(couponCode)
                                    if (res != null) {
                                        appliedDiscount = res.first
                                        couponNote = "✓ ${res.second}"
                                    } else {
                                        appliedDiscount = 0
                                        couponNote = AppStrings.tr(language, "كود غير صالح", "Code invalide")
                                    }
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(AppStrings.tr(language, "تطبيق", "Appliquer"))
                            }
                        }
                        if (couponNote != null) {
                            Text(couponNote!!, style = MaterialTheme.typography.bodySmall, color = if (appliedDiscount > 0) SuccessGreen else EmergencyRed)
                        }
                        Surface(shape = RoundedCornerShape(14.dp), color = SuccessGreen.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(AppStrings.tr(language, "التشخيص والمعاينة", "Diagnostic & inspection"), fontWeight = FontWeight.Bold)
                                Text(AppStrings.tr(language, "0 دج (مجاناً)", "0 DZD (Gratuit)"), color = SuccessGreen, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            if (!isOnline || !isSignedIn) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = WarningAmber.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (!isOnline) {
                                AppStrings.tr(language, "أنت غير متصل: سيُحفظ طلبك محلياً ويُرسل عند عودة الشبكة.", "Hors ligne : demande sauvegardée localement.")
                            } else {
                                AppStrings.tr(language, "وضع الزائر: سجّل دخولك عبر Google لمزامنة الطلب والتحقق الفوري من الموعد على الخادم.", "Invité : connectez-vous avec Google pour la synchronisation serveur.")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Fixed Bottom Submit Bar
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val orderNum = "YCN-${Random.nextInt(1000, 9999)}"
                        val resolvedBrand = if (selectedBrand.startsWith("أخرى") && customBrand.isNotBlank()) customBrand else selectedBrand
                        val draft = PendingOrderEntity(
                            orderNumber = orderNum,
                            customerName = customerName.trim(),
                            customerPhone = customerPhone.trim(),
                            wilaya = wilaya,
                            commune = commune,
                            address = address.trim().ifBlank { commune },
                            latitude = gpsLat,
                            longitude = gpsLng,
                            deviceType = selectedCategory.titleAr,
                            brand = resolvedBrand,
                            faultTitle = faultTitle.ifBlank { selectedCategory.titleAr },
                            description = description.trim(),
                            scheduledDate = scheduledDate,
                            timeSlot = timeSlot,
                            urgency = urgency,
                            couponCode = couponCode.trim().takeIf { appliedDiscount > 0 },
                            discountPercent = appliedDiscount.toLong(),
                            estimatedMinDzd = 0L,
                            estimatedMaxDzd = 0L,
                            warrantyFromOrderId = warrantyOrderId
                        )
                        onSubmitOrder(draft, preselectedTechnician, false)
                    },
                    enabled = canSubmit && !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("confirm_booking_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(AppStrings.tr(language, "إرسال طلب الصيانة", "Envoyer la demande"), fontWeight = FontWeight.Black)
                    }
                }
                OutlinedButton(
                    onClick = {
                        val orderNum = "YCN-${Random.nextInt(1000, 9999)}"
                        val resolvedBrand = if (selectedBrand.startsWith("أخرى") && customBrand.isNotBlank()) customBrand else selectedBrand
                        val draft = PendingOrderEntity(
                            orderNumber = orderNum,
                            customerName = customerName.ifBlank { "عميل" },
                            customerPhone = customerPhone.ifBlank { "0660000000" },
                            wilaya = wilaya,
                            commune = commune,
                            address = address.ifBlank { commune },
                            latitude = gpsLat,
                            longitude = gpsLng,
                            deviceType = selectedCategory.titleAr,
                            brand = resolvedBrand,
                            faultTitle = faultTitle,
                            description = description,
                            scheduledDate = scheduledDate,
                            timeSlot = timeSlot,
                            urgency = urgency,
                            couponCode = couponCode.takeIf { appliedDiscount > 0 },
                            discountPercent = appliedDiscount.toLong(),
                            estimatedMinDzd = 0L,
                            estimatedMaxDzd = 0L,
                            warrantyFromOrderId = warrantyOrderId
                        )
                        onSubmitOrder(draft, preselectedTechnician, true)
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("واتساب", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Écran 7 — Confirmation de réservation
 */
@Composable
fun BookingConfirmationScreen(
    language: String,
    draft: PendingOrderEntity,
    syncedOrderId: String?,
    syncedToCloud: Boolean,
    syncMessage: String?,
    onTrackOrder: () -> Unit,
    onOpenOrders: () -> Unit,
    onGoHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = if (syncedToCloud) SuccessGreen.copy(alpha = 0.12f) else WarningAmber.copy(alpha = 0.14f),
            border = BorderStroke(
                1.5.dp,
                if (syncedToCloud) SuccessGreen.copy(alpha = 0.35f) else WarningAmber.copy(alpha = 0.35f)
            ),
            modifier = Modifier.size(84.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (syncedToCloud) Icons.Default.CloudDone else Icons.Default.CloudQueue,
                    contentDescription = null,
                    tint = if (syncedToCloud) SuccessGreen else WarningAmber,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (syncedToCloud) AppStrings.tr(language, "تم إرسال طلب الصيانة بنجاح", "Demande envoyée avec succès")
            else AppStrings.tr(language, "تم حفظ طلبك كمسودة محلية", "Demande enregistrée localement"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = syncMessage ?: if (syncedToCloud) AppStrings.tr(language, "تم حجز الموعد والتحقق منه على الخادم بانتظار تأكيد ياسين.", "Créneau verrouillé sur le serveur en attente de confirmation.")
            else AppStrings.tr(language, "ستتم مزامنته تلقائياً فور تسجيل الدخول وتوفر الاتصال.", "Synchronisation automatique dès connexion."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryRow(AppStrings.tr(language, "رقم الطلب", "N° demande"), draft.orderNumber, true)
                SummaryRow(AppStrings.tr(language, "الجهاز", "Appareil"), "${draft.deviceType} (${draft.brand})")
                SummaryRow(AppStrings.tr(language, "العطل", "Panne"), draft.faultTitle)
                SummaryRow(AppStrings.tr(language, "العنوان", "Adresse"), "${draft.commune} • ${draft.address}")
                SummaryRow(AppStrings.tr(language, "الموعد", "Rendez-vous"), "${draft.scheduledDate} (${draft.timeSlot})")
                SummaryRow(AppStrings.tr(language, "التشخيص", "Diagnostic"), AppStrings.tr(language, "0 دج (مجاناً)", "0 DZD (Gratuit)"))
                SummaryRow(
                    AppStrings.tr(language, "الحالة الحقيقية", "État réel"),
                    if (syncedToCloud) AppStrings.tr(language, "مرسل إلى الخادم (بانتظار التأكيد)", "Confirmé serveur (en attente)")
                    else AppStrings.tr(language, "مسودة محلية غير مزامنة", "Brouillon local")
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        if (syncedToCloud && !syncedOrderId.isNullOrBlank()) {
            Button(
                onClick = onTrackOrder,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirmation_track_button")
            ) {
                Text(AppStrings.tr(language, "تتبع التدخل", "Suivre l'intervention"), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        OutlinedButton(
            onClick = onOpenOrders,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(AppStrings.tr(language, "عرض طلباتي", "Mes demandes"), fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onGoHome,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(AppStrings.tr(language, "العودة للرئيسية", "Retour à l'accueil"))
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, highlight: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Black else FontWeight.Bold,
            color = if (highlight) BrandBluePrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}
