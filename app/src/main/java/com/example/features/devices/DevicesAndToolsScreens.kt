package com.example.features.devices

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.UiMappers
import com.example.data.local.LocalDeviceEntity
import com.example.data.local.LocalNotificationEntity
import com.example.domain.CustomerDevice
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceOrder
import com.example.domain.UiState
import com.example.features.home.QrMatrixView
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDevicesSheet(
    language: String = "ar",
    isSignedIn: Boolean,
    cloudDevices: List<CustomerDevice>,
    localDevices: List<LocalDeviceEntity>,
    orders: List<ServiceOrder> = emptyList(),
    onAddCloudDevice: (CustomerDevice) -> Unit,
    onDeleteCloudDevice: (String) -> Unit,
    onAddLocalDevice: (LocalDeviceEntity) -> Unit,
    onDeleteLocalDevice: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var deviceType by remember { mutableStateOf("مكيف سبليت") }
    var brand by remember { mutableStateOf("Condor") }
    var modelName by remember { mutableStateOf("") }
    var purchaseYear by remember { mutableStateOf("2022") }
    var intervalMonths by remember { mutableStateOf("6") }
    var annualPlan by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("سجل أجهزتي وتذكيرات الصيانة", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(value = deviceType, onValueChange = { deviceType = it }, label = { Text("نوع الجهاز") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("الماركة") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = purchaseYear, onValueChange = { purchaseYear = it }, label = { Text("سنة الشراء") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = modelName, onValueChange = { modelName = it }, label = { Text("الموديل") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = intervalMonths, onValueChange = { intervalMonths = it }, label = { Text("تذكير كل (شهر)") }, modifier = Modifier.weight(1f))
            }
            FilterChip(
                selected = annualPlan,
                onClick = { annualPlan = !annualPlan },
                label = { Text("تفعيل عقد الصيانة السنوي (4 زيارات/سنة)") }
            )
            Button(
                onClick = {
                    val year = purchaseYear.toLongOrNull()?.coerceIn(1990L, 2035L) ?: 2022L
                    val months = intervalMonths.toLongOrNull()?.coerceIn(1L, 24L) ?: 6L
                    if (isSignedIn) {
                        onAddCloudDevice(
                            CustomerDevice(
                                deviceType = deviceType.ifBlank { "مكيف" },
                                brand = brand.ifBlank { "Condor" },
                                modelName = modelName,
                                purchaseYear = year,
                                maintenanceIntervalMonths = months,
                                annualPlanActive = annualPlan,
                                annualVisitsRemaining = if (annualPlan) 4L else 0L
                            )
                        )
                    } else {
                        onAddLocalDevice(
                            LocalDeviceEntity(
                                deviceType = deviceType.ifBlank { "مكيف" },
                                brand = brand.ifBlank { "Condor" },
                                modelName = modelName,
                                serialNumber = "",
                                purchaseYear = year.toInt(),
                                maintenanceIntervalMonths = months.toInt(),
                                annualPlanActive = annualPlan,
                                annualVisitsRemaining = if (annualPlan) 4 else 0
                            )
                        )
                    }
                    modelName = ""
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("حفظ الجهاز")
            }

            if (isSignedIn) {
                cloudDevices.forEach { d ->
                    val matchingOrders = orders.filter { o ->
                        val typeMatch = o.deviceType.contains(d.deviceType, ignoreCase = true) ||
                            d.deviceType.contains(o.deviceType, ignoreCase = true)
                        val brandMatch = d.brand.isBlank() || o.brand.equals(d.brand, ignoreCase = true)
                        typeMatch && brandMatch
                    }
                    DeviceCardWithHistory(
                        language = language,
                        deviceType = d.deviceType,
                        brand = d.brand,
                        modelName = d.modelName,
                        subtitle = "شراء ${d.purchaseYear} • تذكير كل ${d.maintenanceIntervalMonths} أشهر",
                        annualInfo = if (d.annualPlanActive) "عقد سنوي نشط • زيارات متبقية: ${d.annualVisitsRemaining}" else null,
                        matchingOrders = matchingOrders,
                        onWhatsApp = {
                            val modelSuffix = if (d.modelName.isNotBlank()) " (${d.modelName})" else ""
                            HardwareHelpers.openWhatsApp(
                                context,
                                "السلام عليكم ياسين، أريد جدولة صيانة لجهازي: ${d.deviceType} ${d.brand}$modelSuffix"
                            )
                        },
                        onDelete = { onDeleteCloudDevice(d.id) }
                    )
                }
            } else {
                localDevices.forEach { d ->
                    val matchingOrders = orders.filter { o ->
                        val typeMatch = o.deviceType.contains(d.deviceType, ignoreCase = true) ||
                            d.deviceType.contains(o.deviceType, ignoreCase = true)
                        val brandMatch = d.brand.isBlank() || o.brand.equals(d.brand, ignoreCase = true)
                        typeMatch && brandMatch
                    }
                    DeviceCardWithHistory(
                        language = language,
                        deviceType = d.deviceType,
                        brand = d.brand,
                        modelName = d.modelName,
                        subtitle = "شراء ${d.purchaseYear} • تذكير كل ${d.maintenanceIntervalMonths} أشهر (محلي)",
                        annualInfo = null,
                        matchingOrders = matchingOrders,
                        onWhatsApp = {
                            val modelSuffix = if (d.modelName.isNotBlank()) " (${d.modelName})" else ""
                            HardwareHelpers.openWhatsApp(
                                context,
                                "السلام عليكم ياسين، أريد جدولة صيانة لجهازي: ${d.deviceType} ${d.brand}$modelSuffix"
                            )
                        },
                        onDelete = { onDeleteLocalDevice(d.localId) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DeviceCardWithHistory(
    language: String,
    deviceType: String,
    brand: String,
    modelName: String,
    subtitle: String,
    annualInfo: String?,
    matchingOrders: List<ServiceOrder>,
    onWhatsApp: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "$deviceType • $brand" + if (modelName.isNotBlank()) " ($modelName)" else "",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (annualInfo != null) {
                        Text(annualInfo, style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = EmergencyRed)
                }
            }
            HorizontalDivider()
            Text(
                AppStrings.tr(
                    language,
                    "سجل الصيانة لهذا الجهاز (${matchingOrders.size})",
                    "Historique d'entretien (${matchingOrders.size})"
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = BrandBluePrimary
            )
            if (matchingOrders.isEmpty()) {
                Text(
                    AppStrings.tr(
                        language,
                        "لا توجد تدخلات مسجلة لهذا الجهاز بعد.",
                        "Aucune intervention enregistrée pour cet appareil."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                matchingOrders.take(4).forEach { ord ->
                    val billed = UiMappers.billedAmountDzd(ord)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "#${ord.orderNumber} • ${ord.scheduledDate}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                UiMappers.statusLabel(ord.status, language),
                                style = MaterialTheme.typography.labelSmall,
                                color = UiMappers.statusColor(ord.status),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (!ord.diagnosisNotes.isNullOrBlank() || !ord.usedParts.isNullOrBlank() || billed > 0L) {
                            val details = listOfNotNull(
                                ord.diagnosisNotes?.takeIf { it.isNotBlank() },
                                ord.usedParts?.takeIf { it.isNotBlank() }?.let { "قطع: $it" },
                                if (billed > 0L) "$billed دج" else null
                            ).joinToString(" • ")
                            Text(details, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = onWhatsApp,
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(AppStrings.tr(language, "طلب صيانة لهذا الجهاز عبر واتساب", "Planifier via WhatsApp"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsAndBadgesSheet(
    orders: List<ServiceOrder>,
    loyaltyPoints: Long,
    streakDays: Int,
    referralCode: String?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val completedCount = orders.count { it.status == "done" }
    val level = ServiceCatalog.loyaltyLevelForOrders(completedCount)
    val giftCode = ServiceCatalog.giftCodeForMilestone(completedCount)
    val ref = referralCode ?: "YACINE-TDF37"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("مكافآتي ومستوى الولاء", style = MaterialTheme.typography.headlineMedium)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(level.badgeEmoji, style = MaterialTheme.typography.displayLarge)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("المستوى: ${level.nameAr}", style = MaterialTheme.typography.titleLarge)
                        Text("النقاط: $loyaltyPoints نقطة • السلسلة: $streakDays يوم", style = MaterialTheme.typography.bodyMedium)
                        Text(level.benefitAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (giftCode != null) {
                Surface(shape = RoundedCornerShape(14.dp), color = SuccessGreen.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "🎁 تهانينا! فتحت كوبون الهدية التلقائي: $giftCode (خصم 15%)",
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // 7-day activity Canvas Bar Chart
            Text("نشاط آخر 7 أيام", style = MaterialTheme.typography.titleMedium)
            val primaryColor = MaterialTheme.colorScheme.primary
            val bars = remember(orders.size, streakDays) {
                listOf(1, 2, (orders.size % 4) + 1, 2, 3, (streakDays % 4) + 1, 4)
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                val barW = size.width / (bars.size * 2f)
                bars.forEachIndexed { idx, v ->
                    val h = (v / 5f) * size.height
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(idx * barW * 2f + barW * 0.5f, size.height - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }

            // 10 Badges
            Text("الأوسمة (10)", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ServiceCatalog.badges) { b ->
                    val unlocked = completedCount >= b.unlockedAtOrders
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (unlocked) BrandGold.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.width(150.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(if (unlocked) "🏆 ${b.titleAr}" else "🔒 ${b.titleAr}", style = MaterialTheme.typography.labelLarge)
                            Text(b.conditionAr, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Referral & QR
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    QrMatrixView(seed = ref, sizeDp = 90.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("كود الإحالة: $ref", style = MaterialTheme.typography.titleMedium)
                        Text("شارك الكود مع أصدقائك في تندوف واحصلوا على خصم 15%.", style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { HardwareHelpers.shareApp(context, ref) }, shape = RoundedCornerShape(12.dp)) {
                            Text("مشاركة الكود")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiDiagnosticSheet(
    aiState: UiState<String>,
    onLocalDiagnose: (String, String) -> Unit,
    onGeminiDiagnose: (String, String, String, Bitmap?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var deviceType by remember { mutableStateOf("مكيف سبليت") }
    var brand by remember { mutableStateOf("Condor") }
    var symptoms by remember { mutableStateOf("") }
    var pickedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                pickedBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("مساعد تشخيص الأعطال الذكي", style = MaterialTheme.typography.headlineMedium)

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("مكيف سبليت", "ثلاجة", "غسالة أوتوماتيك", "سخان ماء", "فرن")) { t ->
                    FilterChip(selected = deviceType == t, onClick = { deviceType = t }, label = { Text(t) })
                }
            }
            OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("الماركة") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = symptoms,
                onValueChange = { symptoms = it },
                label = { Text("صف العطل أو رمز الخطأ الظاهر") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_symptom_input")
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (pickedBitmap != null) "تغيير صورة العطل" else "إرفاق صورة العطل")
                }
                pickedBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "صورة العطل",
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        if (symptoms.isNotBlank()) onLocalDiagnose(deviceType, symptoms)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تشخيص سريع أوفلاين")
                }
                Button(
                    onClick = {
                        if (symptoms.isNotBlank() || pickedBitmap != null) {
                            onGeminiDiagnose(deviceType, brand, symptoms.ifBlank { "حلل الصورة المرفقة" }, pickedBitmap)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_gemini_diagnose_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تحليل Gemini AI")
                }
            }

            when (aiState) {
                is UiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("جاري تحليل العطل...")
                    }
                }
                is UiState.Success -> {
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Text(aiState.data, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                    }
                }
                is UiState.Error -> {
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Text(aiState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(14.dp))
                    }
                }
                else -> Unit
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsHubSheet(
    initialTab: Int, // 0=ErrorCodes, 1=Calculators, 2=FAQ, 3=TipsVideosTemplates
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(initialTab) }
    var codeQuery by remember { mutableStateOf("") }
    var wattsInput by remember { mutableStateOf("1200") }
    var hoursInput by remember { mutableStateOf("6") }
    var purchaseYearInput by remember { mutableStateOf("2020") }
    var calcDevice by remember { mutableStateOf("مكيف") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("رموز الأعطال", "الحاسبات", "الأسئلة الشائعة", "نصائح وفيديو").forEachIndexed { idx, label ->
                    item {
                        FilterChip(selected = tab == idx, onClick = { tab = idx }, label = { Text(label) })
                    }
                }
            }

            when (tab) {
                0 -> {
                    OutlinedTextField(
                        value = codeQuery,
                        onValueChange = { codeQuery = it },
                        label = { Text("ابحث بالرمز أو الماركة (LG, Samsung, Condor, Beko)...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    val list = ServiceCatalog.errorCodes.filter {
                        codeQuery.isBlank() ||
                            it.code.contains(codeQuery, ignoreCase = true) ||
                            it.brand.contains(codeQuery, ignoreCase = true) ||
                            it.meaningAr.contains(codeQuery)
                    }
                    list.forEach { entry ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${entry.brand} • ${entry.deviceType} • رمز: ${entry.code}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text(entry.meaningAr, style = MaterialTheme.typography.bodyMedium)
                                Text("الحل المقترح: ${entry.actionAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                1 -> {
                    Text("حاسبة استهلاك الكهرباء الشهرية (سونلغاز)", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = wattsInput, onValueChange = { wattsInput = it }, label = { Text("القدرة (واط)") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = hoursInput, onValueChange = { hoursInput = it }, label = { Text("ساعات/يوم") }, modifier = Modifier.weight(1f))
                    }
                    val (kwh, dzd) = ServiceCatalog.estimateMonthlyElectricityDzd(
                        wattsInput.toIntOrNull() ?: 1200,
                        hoursInput.toDoubleOrNull() ?: 6.0
                    )
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                        Text("الاستهلاك الشهري: ${kwh.roundToInt()} kWh ≈ ${dzd.roundToInt()} دج/شهر", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("حاسبة العمر الافتراضي للجهاز", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = calcDevice, onValueChange = { calcDevice = it }, label = { Text("الجهاز") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = purchaseYearInput, onValueChange = { purchaseYearInput = it }, label = { Text("سنة الصنع") }, modifier = Modifier.weight(1f))
                    }
                    val rem = ServiceCatalog.estimateDeviceRemainingYears(calcDevice, purchaseYearInput.toIntOrNull() ?: 2020, true)
                    Text("العمر المتبقي التقديري مع الصيانة الدورية: ~$rem سنوات", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen)
                }
                2 -> {
                    ServiceCatalog.faqs.forEach { faq ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(faq.qAr, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(faq.aAr, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                else -> {
                    Text("دروس الفيديو (@yacine.froid37)", style = MaterialTheme.typography.titleMedium)
                    ServiceCatalog.videos.forEach { vid ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { HardwareHelpers.openUrl(context, vid.youtubeUrl) }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(vid.titleAr, style = MaterialTheme.typography.bodyMedium)
                                    Text("المدة: ${vid.duration}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("قوالب واتساب السريعة", style = MaterialTheme.typography.titleMedium)
                    ServiceCatalog.whatsappTemplates.forEach { tpl ->
                        OutlinedButton(
                            onClick = { HardwareHelpers.openWhatsApp(context, tpl.bodyAr) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tpl.titleAr)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<LocalNotificationEntity>,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مركز الإشعارات", style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = onMarkAllRead) { Text("تحديد الكل كمقروء") }
            }
            if (notifications.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("لا توجد إشعارات حالياً")
                }
            } else {
                LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(notifications, key = { it.id }) { n ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(n.title, style = MaterialTheme.typography.titleMedium)
                                    Text(n.body, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
