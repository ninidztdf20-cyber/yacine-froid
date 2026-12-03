package com.example.features.services

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.data.local.PendingOrderEntity
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.ServiceOrder
import com.example.domain.SubServiceItem
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

@Composable
fun ServicesScreen(
    language: String,
    favoriteIds: Set<String>,
    inspectionFeeDzd: Long,
    onToggleFavorite: (String) -> Unit,
    onBookSubService: (ServiceCategory, SubServiceItem?) -> Unit
) {
    var onlyFavorites by remember { mutableStateOf(false) }
    val categories = remember(onlyFavorites, favoriteIds) {
        if (onlyFavorites) ServiceCatalog.serviceCategories.filter { it.id in favoriteIds }
        else ServiceCatalog.serviceCategories
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        AppStrings.tr(language, "التشخيص والمعاينة مجاناً في تندوف", "Diagnostic gratuit à Tindouf"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        AppStrings.tr(
                            language,
                            "جميع خدمات الفحص والمعاينة مجانية بالكامل — تشخيص دقيق قبل أي إصلاح وبدون التزام.",
                            "Inspection et diagnostic 100% gratuits avant toute intervention."
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !onlyFavorites,
                    onClick = { onlyFavorites = false },
                    label = { Text(AppStrings.tr(language, "كل الخدمات (6)", "Tous (6)")) }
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
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(AppStrings.tr(language, "لا توجد خدمات مفضلة بعد", "Aucun favori pour l'instant"))
                    }
                }
            }
        } else {
            items(categories, key = { it.id }) { cat ->
                val isFav = cat.id in favoriteIds
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(AppStrings.tr(language, cat.titleAr, cat.titleFr), style = MaterialTheme.typography.titleLarge)
                                Text(AppStrings.tr(language, cat.descriptionAr, cat.descriptionFr), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onToggleFavorite(cat.id) }) {
                                Icon(
                                    if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "مفضلة",
                                    tint = if (isFav) EmergencyRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        cat.subServices.forEach { sub ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onBookSubService(cat, sub) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(AppStrings.tr(language, sub.titleAr, sub.titleFr), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        Text(AppStrings.tr(language, "تشخيص مجاني • المدة: ${sub.durationLabelAr}", "Diagnostic gratuit • ${sub.durationLabelAr}"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text(AppStrings.tr(language, "احجز", "Réserver"), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingModalBottomSheet(
    language: String,
    initialCategory: ServiceCategory?,
    initialSubService: SubServiceItem?,
    warrantyOrderId: String?,
    defaultName: String,
    defaultPhone: String,
    savedAddresses: List<String>,
    existingOrders: List<ServiceOrder>,
    isOnline: Boolean,
    isSignedIn: Boolean,
    onSubmitOrder: (PendingOrderEntity, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var customerName by remember { mutableStateOf(defaultName) }
    var customerPhone by remember { mutableStateOf(defaultPhone) }
    var wilaya by remember { mutableStateOf(ServiceCatalog.wilayas.first()) }
    var commune by remember { mutableStateOf(ServiceCatalog.tindoufCommunes.first()) }
    var address by remember { mutableStateOf(savedAddresses.firstOrNull().orEmpty()) }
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
        (0..4).map { offset ->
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
    var sendViaWhatsApp by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris ->
        selectedPhotos = uris.take(3)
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

    val bookedSlotsForDate = remember(scheduledDate, existingOrders) {
        existingOrders
            .filter { it.scheduledDate == scheduledDate && it.status != "cancelled" }
            .map { it.timeSlot }
            .toSet()
    }

    val baseMin = initialSubService?.minDzd ?: selectedCategory.minDzd
    val baseMax = initialSubService?.maxDzd ?: selectedCategory.maxDzd
    val discountedMin = (baseMin * (100 - appliedDiscount)) / 100
    val discountedMax = (baseMax * (100 - appliedDiscount)) / 100

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (warrantyOrderId != null) {
                    "طلب ضمان مجاني (مرتبط بالطلب)"
                } else {
                    AppStrings.tr(language, "حجز موعد صيانة جديد", "Nouvelle réservation")
                },
                style = MaterialTheme.typography.headlineMedium
            )

            // Free Diagnosis Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(AppStrings.tr(language, "التشخيص والمعاينة", "Diagnostic & Inspection"), style = MaterialTheme.typography.labelMedium)
                        Text(AppStrings.tr(language, "مجاناً 100% (تندوف)", "100% Gratuit (Tindouf)"), style = MaterialTheme.typography.titleMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                    Text(AppStrings.tr(language, "ضمان 30 يوماً", "Garantie 30j"), style = MaterialTheme.typography.labelLarge)
                }
            }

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

            // Wilaya & Commune chips
            Text(AppStrings.tr(language, "الولاية والحي", "Wilaya & Quartier"), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ServiceCatalog.tindoufCommunes) { c ->
                    FilterChip(
                        selected = commune == c,
                        onClick = { commune = c },
                        label = { Text(c) }
                    )
                }
            }

            // Saved Addresses Chips
            if (savedAddresses.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(savedAddresses) { addr ->
                        FilterChip(
                            selected = address == addr,
                            onClick = { address = addr },
                            label = { Text(addr) }
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(AppStrings.tr(language, "العنوان الدقيق", "Adresse exacte")) },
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
            if (gpsLat != null) {
                Text(
                    "📍 GPS: ${"%.5f".format(gpsLat)}, ${"%.5f".format(gpsLng)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessGreen
                )
            }

            // Device Category & Brand
            Text(AppStrings.tr(language, "نوع الجهاز والماركة", "Appareil & Marque"), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ServiceCatalog.serviceCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory.id == cat.id,
                        onClick = {
                            selectedCategory = cat
                            faultTitle = cat.subServices.first().titleAr
                        },
                        label = { Text(AppStrings.tr(language, cat.titleAr, cat.titleFr)) }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ServiceCatalog.brands) { b ->
                    FilterChip(
                        selected = selectedBrand == b,
                        onClick = { selectedBrand = b },
                        label = { Text(b) }
                    )
                }
            }
            if (selectedBrand.startsWith("أخرى")) {
                OutlinedTextField(
                    value = customBrand,
                    onValueChange = { customBrand = it },
                    label = { Text("اكتب اسم الماركة يدوياً") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = faultTitle,
                onValueChange = { faultTitle = it },
                label = { Text(AppStrings.tr(language, "العطل المطلوب", "Panne")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(AppStrings.tr(language, "تفاصيل إضافية (اختياري)", "Détails (optionnel)")) },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Photo Picker (Zero Permission!)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("صور العطل (${selectedPhotos.size}/3)")
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(selectedPhotos) { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = "صورة العطل",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                }
            }

            // Urgency
            Text(AppStrings.tr(language, "مستوى الأولوية", "Urgence"), style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("normal" to "عادي", "urgent" to "مستعجل", "emergency" to "طوارئ").forEach { (k, label) ->
                    FilterChip(
                        selected = urgency == k,
                        onClick = { urgency = k },
                        label = { Text(label) }
                    )
                }
            }

            // Date & Slots
            Text(AppStrings.tr(language, "التاريخ والفترة الزمنية", "Date & Créneau"), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(dateOptions) { d ->
                    FilterChip(selected = scheduledDate == d, onClick = { scheduledDate = d }, label = { Text(d) })
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ServiceCatalog.timeSlots) { slot ->
                    val taken = slot in bookedSlotsForDate
                    FilterChip(
                        selected = timeSlot == slot,
                        enabled = !taken,
                        onClick = { timeSlot = slot },
                        label = { Text(if (taken) "$slot (محجوز)" else slot) }
                    )
                }
            }

            // Coupon
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = couponCode,
                    onValueChange = { couponCode = it },
                    label = { Text("كوبون خصم (مثل YACINE10)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val res = ServiceCatalog.evaluateCoupon(couponCode)
                        if (res != null) {
                            appliedDiscount = res.first
                            couponNote = "✅ ${res.second}"
                        } else {
                            appliedDiscount = 0
                            couponNote = "❌ كود غير صالح"
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تطبيق")
                }
            }
            if (couponNote != null) {
                Text(couponNote!!, style = MaterialTheme.typography.bodySmall)
            }

            if (!isOnline || !isSignedIn) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarningAmber.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (!isOnline) {
                            "أنت أوفلاين: سيُحفظ الطلب محلياً وتتم مزامنته تلقائياً عند عودة الشبكة."
                        } else {
                            "وضع الضيف: سيُحفظ الطلب محلياً ويمكنك إرساله بالواتساب فوراً أو مزامنته بعد تسجيل الدخول."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (customerName.isBlank() || customerPhone.length < 6) return@Button
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val orderNum = "YCN-${Random.nextInt(1000, 9999)}"
                        val resolvedBrand = if (selectedBrand.startsWith("أخرى") && customBrand.isNotBlank()) customBrand else selectedBrand
                        val draft = PendingOrderEntity(
                            orderNumber = orderNum,
                            customerName = customerName.trim(),
                            customerPhone = customerPhone.trim(),
                            wilaya = wilaya,
                            commune = commune,
                            address = address.trim(),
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
                        onSubmitOrder(draft, false)
                    },
                    enabled = customerName.isNotBlank() && customerPhone.length >= 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("confirm_booking_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppStrings.tr(language, "تأكيد الحجز", "Confirmer"), fontWeight = FontWeight.Bold)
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
                            address = address,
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
                        onSubmitOrder(draft, true)
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("واتساب")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
