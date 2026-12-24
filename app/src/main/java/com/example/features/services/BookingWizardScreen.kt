package com.example.features.services

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.SubcomposeAsyncImage
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.UiMappers
import com.example.core.ui.ImageErrorPlaceholder
import com.example.core.ui.applianceAccentColor
import com.example.core.ui.pressScale
import com.example.core.ui.rememberAnimationsEnabled
import com.example.data.local.PendingOrderEntity
import com.example.domain.BookedSlot
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.SubServiceItem
import com.example.domain.TechnicianProfile
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.CategoryTileBackdrop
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

private fun createWizardTempCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
    val file = File(dir, "fault_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

/**
 * Refined 6-Step Guided Booking Wizard:
 * 1. Appareil & marque
 * 2. Panne & assistant de pré-diagnostic
 * 3. Photos (aperçu local, note honnête Storage)
 * 4. Adresse & contact à Tindouf
 * 5. Date & créneau disponible (/booked_slots)
 * 6. Récapitulatif & envoi (0 DZD diagnostic gratuit)
 */
@Composable
fun BookingWizardScreen(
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
    initialDescription: String = "",
    onOpenAiDiagnostic: () -> Unit,
    onSubmitOrder: (draft: PendingOrderEntity, requestedTech: TechnicianProfile?, openWhatsApp: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val animEnabled = rememberAnimationsEnabled()

    var step by remember { mutableIntStateOf(0) } // 0..5 (6 clear visual steps)
    val totalSteps = 6
    var attemptedNext by remember { mutableStateOf(false) }

    var selectedCategory by remember { mutableStateOf(initialCategory ?: ServiceCatalog.serviceCategories.first()) }
    var faultTitle by remember { mutableStateOf(initialSubService?.titleAr ?: selectedCategory.subServices.first().titleAr) }
    var selectedBrand by remember { mutableStateOf(ServiceCatalog.brands.first()) }
    var customBrand by remember { mutableStateOf("") }
    var description by remember { mutableStateOf(initialDescription) }

    var diagPowerOn by remember { mutableStateOf<String?>(null) }
    var diagErrorCode by remember { mutableStateOf("") }
    var diagAbnormalNoiseOrLeak by remember { mutableStateOf<String?>(null) }

    var selectedPhotos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var photoNotice by remember { mutableStateOf<String?>(null) }

    var customerName by remember { mutableStateOf(defaultName) }
    var customerPhone by remember { mutableStateOf(defaultPhone) }
    val wilaya = remember { ServiceCatalog.wilayas.first() }
    var commune by remember { mutableStateOf(ServiceCatalog.tindoufCommunes.first()) }
    var address by remember { mutableStateOf(defaultAddress.ifBlank { savedAddresses.firstOrNull().orEmpty() }) }
    var gpsLat by remember { mutableStateOf<Double?>(null) }
    var gpsLng by remember { mutableStateOf<Double?>(null) }

    val dateOptions = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        (0..6).map { offset ->
            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }.let { fmt.format(it.time) }
        }
    }
    var scheduledDate by remember { mutableStateOf(dateOptions.first()) }
    var timeSlot by remember { mutableStateOf(ServiceCatalog.timeSlots.first()) }
    var urgency by remember { mutableStateOf("normal") }
    var couponCode by remember { mutableStateOf("") }
    var appliedDiscount by remember { mutableIntStateOf(0) }
    var couponNote by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris -> selectedPhotos = (selectedPhotos + uris).distinct().take(3) }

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
            val uri = createWizardTempCameraUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            photoNotice = AppStrings.tr(language, "يرجى السماح بالكاميرا لالتقاط صورة العطل", "Permission caméra requise")
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.any { it }) {
            scope.launch {
                HardwareHelpers.getCurrentLocation(context)?.let { (lat, lng) ->
                    gpsLat = lat; gpsLng = lng
                }
            }
        }
    }

    val takenSlotIds = remember(bookedSlots) { bookedSlots.map { it.id }.toSet() }
    val isCurrentSlotTaken = UiMappers.slotIdFor(scheduledDate, timeSlot) in takenSlotIds

    val stepShortLabels = listOf(
        AppStrings.tr(language, "الجهاز", "Appareil"),
        AppStrings.tr(language, "العطل", "Panne"),
        AppStrings.tr(language, "الصور", "Photos"),
        AppStrings.tr(language, "العنوان", "Adresse"),
        AppStrings.tr(language, "الموعد", "Créneau"),
        AppStrings.tr(language, "الملخص", "Envoi")
    )

    val stepTitles = listOf(
        AppStrings.tr(language, "اختر الجهاز والماركة", "Choisir l'appareil et la marque"),
        AppStrings.tr(language, "صف العطل باختصار", "Décrire la panne"),
        AppStrings.tr(language, "صور العطل (اختياري)", "Photos de la panne (optionnel)"),
        AppStrings.tr(language, "عنوان الخدمة والتواصل", "Adresse et contact à Tindouf"),
        AppStrings.tr(language, "التاريخ والفترة المتاحة", "Date et créneau disponible"),
        AppStrings.tr(language, "مراجعة وإرسال الطلب", "Récapitulatif et envoi")
    )

    val faultError = attemptedNext && step == 1 && faultTitle.isBlank()
    val nameError = attemptedNext && step == 3 && customerName.isBlank()
    val phoneError = attemptedNext && step == 3 && customerPhone.trim().length < 6

    val isStepValid = when (step) {
        1 -> faultTitle.isNotBlank()
        3 -> customerName.isNotBlank() && customerPhone.trim().length >= 6
        4 -> !isCurrentSlotTaken
        else -> true
    }

    fun composeStructuredDescription(): String {
        val parts = mutableListOf<String>()
        if (description.isNotBlank()) parts.add(description.trim())
        val qa = mutableListOf<String>()
        diagPowerOn?.let { qa.add("يشتغل؟ $it") }
        if (diagErrorCode.isNotBlank()) qa.add("رمز خطأ: ${diagErrorCode.trim()}")
        diagAbnormalNoiseOrLeak?.let { qa.add("صوت/تسرب؟ $it") }
        if (qa.isNotEmpty()) parts.add("[مساعد التشخيص الأولي: ${qa.joinToString(" | ")}]")
        return parts.joinToString("\n").take(500)
    }

    fun buildDraft(): PendingOrderEntity {
        val orderNum = "YCN-${Random.nextInt(1000, 9999)}"
        val resolvedBrand = if (selectedBrand.startsWith("أخرى") && customBrand.isNotBlank()) customBrand.trim() else selectedBrand
        return PendingOrderEntity(
            orderNumber = orderNum,
            customerName = customerName.trim().ifBlank { "عميل" },
            customerPhone = customerPhone.trim(),
            wilaya = wilaya,
            commune = commune,
            address = address.trim().ifBlank { commune },
            latitude = gpsLat,
            longitude = gpsLng,
            deviceType = selectedCategory.titleAr,
            brand = resolvedBrand,
            faultTitle = faultTitle.trim().ifBlank { selectedCategory.titleAr },
            description = composeStructuredDescription(),
            scheduledDate = scheduledDate,
            timeSlot = timeSlot,
            urgency = urgency,
            couponCode = couponCode.trim().takeIf { appliedDiscount > 0 },
            discountPercent = appliedDiscount.toLong(),
            estimatedMinDzd = 0L,
            estimatedMaxDzd = 0L,
            warrantyFromOrderId = warrantyOrderId
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val animatedCategoryAccent by animateColorAsState(
            targetValue = applianceAccentColor(selectedCategory.id),
            animationSpec = tween(durationMillis = if (animEnabled) 280 else 0, easing = FastOutSlowInEasing),
            label = "booking_cat_accent"
        )
        // Refined Header with Dynamic Category Accent + Discreet Step Progress
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(BrandBluePrimary, animatedCategoryAccent, BrandGold)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            attemptedNext = false
                            if (step > 0) step -= 1 else onBack()
                        },
                        modifier = Modifier.testTag("booking_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                    Surface(
                        shape = CircleShape,
                        color = animatedCategoryAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, animatedCategoryAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Image(
                            painter = painterResource(id = UiMappers.categoryImageRes(selectedCategory.id)),
                            contentDescription = selectedCategory.titleAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                                .clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stepTitles[step],
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            AppStrings.tr(language, "${selectedCategory.titleAr} • الخطوة ${step + 1} من $totalSteps • تشخيص 0 دج", "${selectedCategory.titleFr} • Étape ${step + 1}/$totalSteps • Diag 0 DZD"),
                            style = MaterialTheme.typography.labelSmall,
                            color = animatedCategoryAccent,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                // Compact step labels row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    stepShortLabels.forEachIndexed { idx, lbl ->
                        val active = idx == step
                        val done = idx < step
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                active -> animatedCategoryAccent
                                done -> SuccessGreen
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            },
                            fontWeight = if (active || done) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                val animatedProgress by animateFloatAsState(
                    targetValue = (step + 1).toFloat() / totalSteps.toFloat(),
                    animationSpec = tween(durationMillis = if (animEnabled) 220 else 0, easing = FastOutSlowInEasing),
                    label = "wizard_progress"
                )
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = animatedCategoryAccent,
                    trackColor = animatedCategoryAccent.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth().height(3.5.dp)
                )
            }
        }

        val rtlSign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (animEnabled) {
                    val dir = if (targetState > initialState) rtlSign else -rtlSign
                    (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(230, easing = FastOutSlowInEasing)) { w -> (w / 6) * dir }) togetherWith
                        (fadeOut(tween(140)) +
                            slideOutHorizontally(tween(190)) { w -> -(w / 8) * dir })
                } else {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "wizard_step"
        ) { currentStep ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (preselectedTechnician != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BrandBlueSoft,
                            border = BorderStroke(0.5.dp, BrandBluePrimary.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    AppStrings.tr(language, "الفني المختار: ${preselectedTechnician.displayName}", "Technicien : ${preselectedTechnician.displayName}"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrandBluePrimary
                                )
                            }
                        }
                    }
                }

                when (currentStep) {
                    0 -> item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    AppStrings.tr(language, "ما هو الجهاز الذي يحتاج صيانة؟", "Quel appareil nécessite une intervention ?"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                ServiceCatalog.serviceCategories.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        pair.forEach { cat ->
                                            val selected = selectedCategory.id == cat.id
                                            val cardInteraction = remember { MutableInteractionSource() }
                                            val bg by animateColorAsState(
                                                targetValue = if (selected) BrandBlueSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                animationSpec = tween(if (animEnabled) 180 else 0),
                                                label = "wiz_cat_bg"
                                            )
                                            val borderColor by animateColorAsState(
                                                targetValue = if (selected) BrandBluePrimary else MaterialTheme.colorScheme.outline,
                                                animationSpec = tween(if (animEnabled) 180 else 0),
                                                label = "wiz_cat_border"
                                            )
                                            val selScale by animateFloatAsState(
                                                targetValue = if (selected && animEnabled) 1.015f else 1f,
                                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                                label = "wiz_cat_scale"
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = bg,
                                                border = BorderStroke(width = if (selected) 1.8.dp else 1.dp, color = borderColor),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .graphicsLayer { scaleX = selScale; scaleY = selScale }
                                                    .pressScale(cardInteraction)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .clickable(
                                                        interactionSource = cardInteraction,
                                                        indication = androidx.compose.material3.ripple()
                                                    ) {
                                                        selectedCategory = cat
                                                        faultTitle = cat.subServices.first().titleAr
                                                    }
                                            ) {
                                                Box {
                                                    Column(
                                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Image(
                                                            painter = painterResource(id = UiMappers.categoryImageRes(cat.id)),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier
                                                                .size(62.dp)
                                                                .clip(RoundedCornerShape(12.dp))
                                                                .background(CategoryTileBackdrop)
                                                        )
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Text(
                                                            AppStrings.tr(language, cat.titleAr, cat.titleFr),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (selected) BrandBluePrimary else MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    if (selected) {
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = BrandBluePrimary,
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .padding(6.dp)
                                                                .size(20.dp)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    Icons.Default.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = BrandGold,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                HorizontalDivider()
                                Text(AppStrings.tr(language, "الماركة", "Marque"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(ServiceCatalog.brands) { b ->
                                        FilterChip(selected = selectedBrand == b, onClick = { selectedBrand = b }, label = { Text(b) })
                                    }
                                }
                                if (selectedBrand.startsWith("أخرى")) {
                                    OutlinedTextField(
                                        value = customBrand,
                                        onValueChange = { customBrand = it },
                                        label = { Text(AppStrings.tr(language, "اكتب اسم الماركة", "Nom de la marque")) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    1 -> item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(AppStrings.tr(language, "وصف العطل", "Description de la panne"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = BrandBlueSoft,
                                            modifier = Modifier.clickable(onClick = onOpenAiDiagnostic)
                                        ) {
                                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Psychology, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(AppStrings.tr(language, "مساعد ذكي", "Diag IA"), style = MaterialTheme.typography.labelSmall, color = BrandBluePrimary, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(selectedCategory.subServices) { sub ->
                                            FilterChip(
                                                selected = faultTitle == sub.titleAr,
                                                onClick = { faultTitle = sub.titleAr },
                                                label = { Text(AppStrings.tr(language, sub.titleAr, sub.titleFr)) }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = faultTitle,
                                        onValueChange = { faultTitle = it },
                                        label = { Text(AppStrings.tr(language, "عنوان العطل *", "Panne principale *")) },
                                        isError = faultError,
                                        supportingText = if (faultError) {
                                            { Text(AppStrings.tr(language, "يرجى تحديد أو كتابة نوع العطل", "Veuillez préciser la panne")) }
                                        } else null,
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = description,
                                        onValueChange = { description = it },
                                        label = { Text(AppStrings.tr(language, "تفاصيل إضافية تساعد ياسين", "Détails utiles pour Yacine")) },
                                        minLines = 3,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = BrandBlueSoft.copy(alpha = 0.65f)),
                                border = BorderStroke(1.dp, BrandBluePrimary.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.HelpOutline, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            AppStrings.tr(language, "مساعد التشخيص الأولي (اختياري)", "Pré-diagnostic rapide (optionnel)"),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = BrandBluePrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        AppStrings.tr(language, "إجاباتك تصل مباشرة لياسين لتسريع المعاينة (لا تغني عن الفحص الحقيقي).", "Prépare l'intervention sans remplacer le diagnostic sur place."),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(AppStrings.tr(language, "هل الجهاز يشتغل كهربائياً؟", "L'appareil s'allume-t-il ?"), style = MaterialTheme.typography.labelLarge)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(AppStrings.tr(language, "نعم", "Oui"), AppStrings.tr(language, "لا", "Non"), AppStrings.tr(language, "غير متأكد", "Incertain")).forEach { opt ->
                                            FilterChip(selected = diagPowerOn == opt, onClick = { diagPowerOn = opt }, label = { Text(opt) })
                                        }
                                    }
                                    Text(AppStrings.tr(language, "صوت غير طبيعي أو تسرب؟", "Bruit anormal ou fuite ?"), style = MaterialTheme.typography.labelLarge)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(AppStrings.tr(language, "تسرب ماء", "Fuite d'eau"), AppStrings.tr(language, "صوت قوي", "Bruit fort"), AppStrings.tr(language, "لا يوجد", "Aucun")).forEach { opt ->
                                            FilterChip(selected = diagAbnormalNoiseOrLeak == opt, onClick = { diagAbnormalNoiseOrLeak = opt }, label = { Text(opt) })
                                        }
                                    }
                                    OutlinedTextField(
                                        value = diagErrorCode,
                                        onValueChange = { diagErrorCode = it },
                                        label = { Text(AppStrings.tr(language, "رمز خطأ إن وجد (مثال: OE, E4)", "Code erreur éventuel (ex: OE, E4)")) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    2 -> item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(AppStrings.tr(language, "أضف حتى 3 صور للعطل أو لوحة البيانات", "Ajoutez jusqu'à 3 photos"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f).height(50.dp)
                                    ) {
                                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(AppStrings.tr(language, "المعرض", "Galerie"))
                                    }
                                    OutlinedButton(
                                        onClick = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f).height(50.dp)
                                    ) {
                                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(AppStrings.tr(language, "الكاميرا", "Caméra"))
                                    }
                                }
                                if (selectedPhotos.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(selectedPhotos) { uri ->
                                            Box {
                                                SubcomposeAsyncImage(
                                                    model = uri,
                                                    contentDescription = AppStrings.tr(language, "صورة العطل", "Photo de la panne"),
                                                    contentScale = ContentScale.Crop,
                                                    loading = {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(88.dp)
                                                                .background(MaterialTheme.colorScheme.surfaceVariant),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                                        }
                                                    },
                                                    error = {
                                                        ImageErrorPlaceholder(
                                                            label = AppStrings.tr(language, "تعذر التحميل", "Erreur"),
                                                            modifier = Modifier.size(88.dp)
                                                        )
                                                    },
                                                    modifier = Modifier.size(88.dp).clip(RoundedCornerShape(14.dp))
                                                )
                                                IconButton(
                                                    onClick = { selectedPhotos = selectedPhotos - uri },
                                                    modifier = Modifier.align(Alignment.TopEnd)
                                                ) {
                                                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(26.dp)) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(Icons.Default.Close, contentDescription = "حذف الصورة", tint = EmergencyRed, modifier = Modifier.size(15.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                Surface(shape = RoundedCornerShape(12.dp), color = WarningAmber.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        AppStrings.tr(
                                            language,
                                            "ملاحظة: الصور تُحفظ محلياً للمعاينة حالياً لأن رفع الملفات السحابي (Firebase Storage) غير مفعّل بعد على الخادم.",
                                            "Aperçu local uniquement — Firebase Storage n'est pas encore activé."
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                photoNotice?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = EmergencyRed) }
                            }
                        }
                    }

                    3 -> item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = customerName,
                                    onValueChange = { customerName = it },
                                    label = { Text(AppStrings.tr(language, "الاسم الكامل *", "Nom complet *")) },
                                    isError = nameError,
                                    supportingText = if (nameError) {
                                        { Text(AppStrings.tr(language, "الاسم الكامل مطلوب", "Nom requis")) }
                                    } else null,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("booking_name_input")
                                )
                                OutlinedTextField(
                                    value = customerPhone,
                                    onValueChange = { customerPhone = it },
                                    label = { Text(AppStrings.tr(language, "رقم الهاتف *", "Téléphone *")) },
                                    isError = phoneError,
                                    supportingText = if (phoneError) {
                                        { Text(AppStrings.tr(language, "أدخل رقم هاتف صحيح (6 أرقام على الأقل)", "Numéro invalide (min. 6 chiffres)")) }
                                    } else null,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("booking_phone_input")
                                )
                                Text(AppStrings.tr(language, "الحي / البلدية في تندوف", "Quartier / Commune"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(ServiceCatalog.tindoufCommunes) { c ->
                                        FilterChip(selected = commune == c, onClick = { commune = c }, label = { Text(c) })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = address,
                                        onValueChange = { address = it },
                                        label = { Text(AppStrings.tr(language, "العنوان الدقيق أو معلم قريب", "Adresse précise")) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            if (HardwareHelpers.hasLocationPermission(context)) {
                                                scope.launch { HardwareHelpers.getCurrentLocation(context)?.let { (la, lo) -> gpsLat = la; gpsLng = lo } }
                                            } else {
                                                locationPermLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.height(52.dp)
                                    ) { Icon(Icons.Default.LocationOn, contentDescription = "GPS") }
                                }
                                if (gpsLat != null && gpsLng != null) {
                                    Text("✓ GPS: ${"%.5f".format(gpsLat)}, ${"%.5f".format(gpsLng)}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    4 -> item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(AppStrings.tr(language, "التاريخ", "Date"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(dateOptions) { d ->
                                        FilterChip(selected = scheduledDate == d, onClick = { scheduledDate = d }, label = { Text(d) })
                                    }
                                }
                                Text(AppStrings.tr(language, "الفترة المتاحة (متحقق من الخادم)", "Créneau disponible (vérifié serveur)"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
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
                                        AppStrings.tr(language, "هذا الموعد محجوز بالفعل، اختر فترة أخرى متاحة.", "Ce créneau est déjà réservé."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmergencyRed,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(AppStrings.tr(language, "درجة الاستعجال", "Urgence"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "normal" to AppStrings.tr(language, "عادي", "Normal"),
                                        "urgent" to AppStrings.tr(language, "مستعجل", "Urgent"),
                                        "emergency" to AppStrings.tr(language, "طوارئ", "Urgence")
                                    ).forEach { (k, lbl) ->
                                        FilterChip(selected = urgency == k, onClick = { urgency = k }, label = { Text(lbl) })
                                    }
                                }
                            }
                        }
                    }

                    else -> item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, BrandBluePrimary.copy(alpha = 0.28f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Image(
                                        painter = painterResource(id = UiMappers.categoryImageRes(selectedCategory.id)),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)).background(CategoryTileBackdrop)
                                    )
                                    Column {
                                        Text(AppStrings.tr(language, selectedCategory.titleAr, selectedCategory.titleFr), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("$selectedBrand • $faultTitle", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                HorizontalDivider()
                                val structDesc = composeStructuredDescription()
                                if (structDesc.isNotBlank()) {
                                    WizardSummaryRow(AppStrings.tr(language, "التفاصيل والأعراض", "Symptômes"), structDesc)
                                }
                                WizardSummaryRow(AppStrings.tr(language, "العميل والهاتف", "Contact"), "$customerName • $customerPhone")
                                WizardSummaryRow(AppStrings.tr(language, "العنوان", "Adresse"), "$commune - ${address.ifBlank { commune }}")
                                WizardSummaryRow(AppStrings.tr(language, "الموعد", "Rendez-vous"), "$scheduledDate • $timeSlot")
                                if (selectedPhotos.isNotEmpty()) {
                                    WizardSummaryRow(AppStrings.tr(language, "صور مرفقة (محلياً)", "Photos locales"), "${selectedPhotos.size}")
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = couponCode,
                                        onValueChange = { couponCode = it },
                                        label = { Text(AppStrings.tr(language, "كود خصم (اختياري)", "Code promo")) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val res = ServiceCatalog.evaluateCoupon(couponCode)
                                            if (res != null) { appliedDiscount = res.first; couponNote = "✓ ${res.second}" }
                                            else { appliedDiscount = 0; couponNote = AppStrings.tr(language, "كود غير صالح", "Code invalide") }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.height(52.dp)
                                    ) {
                                        Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(AppStrings.tr(language, "تطبيق", "OK"))
                                    }
                                }
                                couponNote?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = if (appliedDiscount > 0) SuccessGreen else EmergencyRed) }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SuccessGreen.copy(alpha = 0.11f),
                                    border = BorderStroke(0.5.dp, SuccessGreen.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(AppStrings.tr(language, "التشخيص والمعاينة", "Diagnostic"), fontWeight = FontWeight.Bold)
                                        Text(AppStrings.tr(language, "0 دج (مجاناً)", "0 DZD (Gratuit)"), color = SuccessGreen, fontWeight = FontWeight.ExtraBold)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BrandBlueSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (isOnline && isSignedIn)
                                            AppStrings.tr(language, "سيُتحقق من الموعد ويُسجّل الطلب مباشرة على الخادم.", "Le créneau sera vérifié et verrouillé sur le serveur.")
                                        else
                                            AppStrings.tr(language, "وضع الزائر / غير متصل: يُحفظ الطلب محلياً حتى تعود الشبكة.", "Mode hors-ligne / invité : enregistré en brouillon local."),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }

                                OutlinedButton(
                                    onClick = { onSubmitOrder(buildDraft(), preselectedTechnician, true) },
                                    enabled = !isSubmitting && !isCurrentSlotTaken,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text(AppStrings.tr(language, "إرسال + فتح واتساب ياسين", "Envoyer + WhatsApp Yacine"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Primary Button
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { attemptedNext = false; step -= 1 },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.9f).height(52.dp)
                    ) {
                        Text(AppStrings.tr(language, "السابق", "Précédent"), fontWeight = FontWeight.SemiBold)
                    }
                }
                if (step < totalSteps - 1) {
                    Button(
                        onClick = {
                            attemptedNext = true
                            if (isStepValid) {
                                attemptedNext = false
                                step += 1
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.5f).height(52.dp).testTag("booking_next_step_button")
                    ) {
                        Text(AppStrings.tr(language, "التالي", "Suivant"), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSubmitOrder(buildDraft(), preselectedTechnician, false)
                        },
                        enabled = !isSubmitting && !isCurrentSlotTaken && customerName.isNotBlank() && customerPhone.trim().length >= 6,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.5f).height(52.dp).testTag("confirm_booking_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppStrings.tr(language, "تأكيد وإرسال الطلب", "Confirmer et envoyer"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardSummaryRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
