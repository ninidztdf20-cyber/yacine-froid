package com.example.features.technician

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.UiMappers
import com.example.domain.AppConfig
import com.example.domain.BookedSlot
import com.example.domain.InventoryPart
import com.example.domain.OrderMessage
import com.example.domain.ServiceOrder
import com.example.domain.ServiceReview
import com.example.domain.TechnicianProfile
import com.example.domain.UserProfile
import com.example.features.orders.OrderChatSheet
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/**
 * Écran 11 — Espace technicien
 * Strictly scoped to verified technicians and their assigned orders.
 * Technicians CANNOT flip paid=true!
 */
@Composable
fun TechnicianWorkspaceScreen(
    language: String,
    isVerifiedTech: Boolean,
    myTechProfile: TechnicianProfile?,
    assignedOrders: List<ServiceOrder>,
    onToggleAvailability: (Boolean) -> Unit,
    onUpdateOrderTech: (
        order: ServiceOrder,
        status: String,
        diagnosisNotes: String?,
        usedParts: String?,
        quoteAmountDzd: Long?,
        quoteNotes: String?,
        etaText: String?,
        techLat: Double?,
        techLng: Double?,
        statusLabel: String
    ) -> Unit,
    observeChat: ((String, String) -> Flow<List<OrderMessage>>)?,
    onSendChat: ((String, String, String) -> Unit)?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var filterTab by remember { mutableIntStateOf(0) }
    var chatOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var pendingGpsOrder by remember { mutableStateOf<ServiceOrder?>(null) }

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val target = pendingGpsOrder
        pendingGpsOrder = null
        if (target != null && perms.values.any { it }) {
            scope.launch {
                val coords = HardwareHelpers.getCurrentLocation(context)
                if (coords != null) {
                    onUpdateOrderTech(
                        target,
                        target.status,
                        target.diagnosisNotes,
                        target.usedParts,
                        null,
                        null,
                        target.etaText,
                        coords.first,
                        coords.second,
                        "تحديث الموقع الجغرافي الحقيقي"
                    )
                }
            }
        }
    }

    val filtered = remember(filterTab, assignedOrders) {
        when (filterTab) {
            1 -> assignedOrders.filter { it.status == "pending" }
            2 -> assignedOrders.filter { it.status in listOf("accepted", "diagnosing", "onway", "in_progress") }
            3 -> assignedOrders.filter { it.status == "quote_pending" }
            4 -> assignedOrders.filter { it.status == "done" }
            else -> assignedOrders
        }
    }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("tech_workspace_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.tr(language, "رجوع", "Retour"))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        AppStrings.tr(language, "مساحة الفني", "Espace technicien"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        myTechProfile?.displayName ?: AppStrings.tr(language, "المهام المسندة إليك", "Missions assignées"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Availability Toggle Card
            if (isVerifiedTech && myTechProfile != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (myTechProfile.available) SuccessGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, if (myTechProfile.available) SuccessGreen else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (myTechProfile.available) AppStrings.tr(language, "متاح لاستقبال المهام", "Disponible pour missions")
                                    else AppStrings.tr(language, "غير متاح حالياً", "Indisponible"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (myTechProfile.availabilityVerified)
                                        AppStrings.tr(language, "ملفك موثق من الإدارة ✓", "Profil vérifié par l'administrateur ✓")
                                    else
                                        AppStrings.tr(language, "بانتظار توثيق الإدارة للظهور بالرئيسية", "En attente de validation admin"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = myTechProfile.available,
                                onCheckedChange = onToggleAvailability,
                                modifier = Modifier.testTag("tech_availability_switch")
                            )
                        }
                    }
                }
            }

            // Filter Chips
            item {
                val tabs = listOf(
                    AppStrings.tr(language, "الكل", "Tout"),
                    AppStrings.tr(language, "جديدة", "Nouvelles"),
                    AppStrings.tr(language, "جارية", "En cours"),
                    AppStrings.tr(language, "عرض سعر", "Devis"),
                    AppStrings.tr(language, "منجزة", "Terminées")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs.size) { idx ->
                        FilterChip(selected = filterTab == idx, onClick = { filterTab = idx }, label = { Text(tabs[idx]) })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Engineering, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(44.dp))
                            Text(
                                AppStrings.tr(language, "لا توجد مهام مسندة في هذا القسم", "Aucune mission dans cette section"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                AppStrings.tr(language, "ستظهر هنا الطلبات التي تسندها الإدارة إليك فوراً.", "Les demandes assignées par l'administrateur s'afficheront ici."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { order ->
                    TechMissionCard(
                        language = language,
                        order = order,
                        onUpdate = onUpdateOrderTech,
                        onShareRealGps = {
                            if (HardwareHelpers.hasLocationPermission(context)) {
                                scope.launch {
                                    val coords = HardwareHelpers.getCurrentLocation(context)
                                    if (coords != null) {
                                        onUpdateOrderTech(
                                            order,
                                            order.status,
                                            order.diagnosisNotes,
                                            order.usedParts,
                                            null,
                                            null,
                                            order.etaText,
                                            coords.first,
                                            coords.second,
                                            "تحديث الموقع الجغرافي الحقيقي"
                                        )
                                    }
                                }
                            } else {
                                pendingGpsOrder = order
                                locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                            }
                        },
                        onOpenChat = { chatOrder = order }
                    )
                }
            }
        }
    }

    chatOrder?.let { target ->
        if (observeChat != null && onSendChat != null) {
            OrderChatSheet(
                order = target,
                messagesFlow = observeChat(target.id, target.userId),
                onSend = { msg -> onSendChat(target.id, target.userId, msg) },
                onDismiss = { chatOrder = null }
            )
        }
    }
}

@Composable
private fun TechMissionCard(
    language: String,
    order: ServiceOrder,
    onUpdate: (ServiceOrder, String, String?, String?, Long?, String?, String?, Double?, Double?, String) -> Unit,
    onShareRealGps: () -> Unit,
    onOpenChat: () -> Unit
) {
    val context = LocalContext.current
    var diagnosis by remember(order.id) { mutableStateOf(order.diagnosisNotes.orEmpty()) }
    var usedParts by remember(order.id) { mutableStateOf(order.usedParts.orEmpty()) }
    var eta by remember(order.id) { mutableStateOf(order.etaText.orEmpty()) }
    var quoteAmount by remember(order.id) { mutableStateOf(if (order.quoteAmountDzd > 0) order.quoteAmountDzd.toString() else "") }
    var quoteNotes by remember(order.id) { mutableStateOf(order.quoteNotes.orEmpty()) }
    var showQuoteDialog by remember { mutableStateOf(false) }

    val stColor = UiMappers.statusColor(order.status)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("#${order.orderNumber} • ${order.customerName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(color = stColor.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
                    Text(
                        UiMappers.statusLabel(order.status, language),
                        style = MaterialTheme.typography.labelSmall,
                        color = stColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text("${order.deviceType} (${order.brand}) • ${order.faultTitle}", style = MaterialTheme.typography.bodyMedium)
            if (order.description.isNotBlank()) {
                Text(order.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${order.commune} - ${order.address}", style = MaterialTheme.typography.bodySmall)
            }
            Text("${order.scheduledDate} • ${order.timeSlot}", style = MaterialTheme.typography.labelMedium, color = BrandBluePrimary)

            // Contact + Real GPS Actions
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { HardwareHelpers.dialYacine(context) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.tr(language, "اتصال", "Appel"), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenChat,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.tr(language, "دردشة", "Chat"), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onShareRealGps,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("GPS", maxLines = 1)
                }
            }

            if (order.techLat != null && order.techLng != null) {
                Text(
                    AppStrings.tr(language, "آخر موقع مرسل: ${"%.5f".format(order.techLat)}, ${"%.5f".format(order.techLng)}", "GPS envoyé : ${"%.5f".format(order.techLat)}, ${"%.5f".format(order.techLng)}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessGreen
                )
            }

            OutlinedTextField(
                value = eta,
                onValueChange = { eta = it },
                label = { Text(AppStrings.tr(language, "وقت الوصول التقديري (ETA)", "Heure estimée (ETA)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = diagnosis,
                onValueChange = { diagnosis = it },
                label = { Text(AppStrings.tr(language, "ملاحظات التشخيص", "Notes de diagnostic")) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = usedParts,
                onValueChange = { usedParts = it },
                label = { Text(AppStrings.tr(language, "القطع المستعملة", "Pièces utilisées")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Workflow transitions (Notice: NO paid=true toggle here!)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Button(
                        onClick = { onUpdate(order, "accepted", diagnosis.ifBlank { null }, usedParts.ifBlank { null }, null, null, eta.ifBlank { null }, null, null, "قبول المهمة") },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text(AppStrings.tr(language, "قبول", "Accepter")) }
                }
                item {
                    Button(
                        onClick = { onUpdate(order, "diagnosing", diagnosis.ifBlank { null }, usedParts.ifBlank { null }, null, null, eta.ifBlank { null }, null, null, "جاري التشخيص") },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text(AppStrings.tr(language, "تشخيص", "Diagnostic")) }
                }
                item {
                    Button(
                        onClick = { onUpdate(order, "onway", diagnosis.ifBlank { null }, usedParts.ifBlank { null }, null, null, eta.ifBlank { null }, null, null, "الفني في الطريق") },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text(AppStrings.tr(language, "في الطريق", "En route")) }
                }
                item {
                    Button(
                        onClick = { onUpdate(order, "in_progress", diagnosis.ifBlank { null }, usedParts.ifBlank { null }, null, null, eta.ifBlank { null }, null, null, "جاري الإصلاح") },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text(AppStrings.tr(language, "جاري الإصلاح", "Réparation")) }
                }
                item {
                    OutlinedButton(
                        onClick = { showQuoteDialog = true },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.RequestQuote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.tr(language, "إرسال عرض سعر", "Envoyer devis"))
                    }
                }
                item {
                    Button(
                        onClick = { onUpdate(order, "done", diagnosis.ifBlank { null }, usedParts.ifBlank { null }, null, null, eta.ifBlank { null }, null, null, "إغلاق التدخل (بانتظار تأكيد الدفع من الإدارة)") },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text(AppStrings.tr(language, "إغلاق التدخل", "Clôturer")) }
                }
                item {
                    OutlinedButton(
                        onClick = { onUpdate(order, "cancelled", diagnosis.ifBlank { null }, usedParts.ifBlank { null }, null, null, eta.ifBlank { null }, null, null, "اعتذار الفني عن المهمة") },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text(AppStrings.tr(language, "اعتذار", "Refuser")) }
                }
            }
            Text(
                AppStrings.tr(language, "ملاحظة: تأكيد الدفع النهائي متاح فقط للإدارة.", "Note : la confirmation de paiement est réservée à l'administrateur."),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showQuoteDialog) {
        AlertDialog(
            onDismissRequest = { showQuoteDialog = false },
            title = { Text(AppStrings.tr(language, "إرسال عرض سعر للموافقة", "Envoyer un devis au client")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        AppStrings.tr(language, "التشخيص الأولي مجاني (0 دج). يُرسل هذا العرض لموافقة العميل قبل التنفيذ.", "Le diagnostic est gratuit (0 DZD). Ce devis attend l'accord du client."),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = quoteAmount,
                        onValueChange = { quoteAmount = it.filter { ch -> ch.isDigit() } },
                        label = { Text(AppStrings.tr(language, "مبلغ عرض السعر (دج)", "Montant du devis (DZD)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = quoteNotes,
                        onValueChange = { quoteNotes = it },
                        label = { Text(AppStrings.tr(language, "تفاصيل الإصلاح والقطع", "Détails du devis")) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = quoteAmount.toLongOrNull() ?: 0L
                    if (amt > 0L) {
                        onUpdate(order, "quote_pending", diagnosis.ifBlank { null }, usedParts.ifBlank { null }, amt, quoteNotes.ifBlank { null }, eta.ifBlank { null }, null, null, "إرسال عرض سعر: $amt دج")
                        showQuoteDialog = false
                    }
                }) { Text(AppStrings.tr(language, "إرسال للموافقة", "Envoyer")) }
            },
            dismissButton = { TextButton(onClick = { showQuoteDialog = false }) { Text(AppStrings.tr(language, "إلغاء", "Annuler")) } }
        )
    }
}

/**
 * Écran 12 — Tableau de bord administrateur
 */
@Composable
fun AdminDashboardScreen(
    language: String,
    initialTab: Int = 0,
    orders: List<ServiceOrder>,
    technicians: List<TechnicianProfile>,
    bookedSlots: List<BookedSlot>,
    inventory: List<InventoryPart>,
    users: List<UserProfile>,
    reviews: List<ServiceReview>,
    appConfig: AppConfig?,
    onUpdateOrder: (
        orderId: String,
        status: String,
        assignedTechName: String,
        assignedTechUid: String?,
        finalPriceDzd: Long,
        paid: Boolean,
        etaText: String?,
        currentHistory: List<String>,
        quoteAmountDzd: Long?,
        quoteNotes: String?
    ) -> Unit,
    onUpsertTechnician: (TechnicianProfile) -> Unit,
    onDeleteTechnician: (String) -> Unit,
    onReleaseSlot: (String) -> Unit,
    onUpsertInventoryPart: (InventoryPart) -> Unit,
    onDeleteInventoryPart: (String) -> Unit,
    onToggleUserVip: (String, Boolean) -> Unit,
    onSaveAppConfig: (AppConfig) -> Unit,
    onReplyReview: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var subTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    val totalRevenue = orders.filter { it.status == "done" }.sumOf { if (it.finalPriceDzd > 0) it.finalPriceDzd else it.quoteAmountDzd }
    val paidRevenue = orders.filter { it.paid }.sumOf { it.finalPriceDzd }
    val doneCount = orders.count { it.status == "done" }
    val pendingCount = orders.count { it.status in listOf("pending", "accepted", "diagnosing", "onway", "in_progress", "quote_pending") }
    val cancelCount = orders.count { it.status == "cancelled" }
    val avgRating = if (reviews.isEmpty()) null else reviews.map { it.rating }.average()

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_dashboard_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.tr(language, "رجوع", "Retour"))
                }
                Text(
                    AppStrings.tr(language, "لوحة تحكم الإدارة", "Tableau de bord admin"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        val jsonArr = JSONArray()
                        orders.forEach { o ->
                            jsonArr.put(JSONObject().apply {
                                put("orderNumber", o.orderNumber)
                                put("customer", o.customerName)
                                put("device", o.deviceType)
                                put("status", o.status)
                                put("assignedTech", o.assignedTechName)
                                put("quoteDzd", o.quoteAmountDzd)
                                put("finalPriceDzd", o.finalPriceDzd)
                                put("paid", o.paid)
                            })
                        }
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_TEXT, jsonArr.toString(2))
                        }
                        context.startActivity(Intent.createChooser(share, "Export JSON"))
                    }
                ) {
                    Icon(Icons.Default.Download, contentDescription = "Export JSON", tint = BrandBluePrimary)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val tabNames = listOf(
                    AppStrings.tr(language, "الطلبات", "Commandes"),
                    AppStrings.tr(language, "الفنيون", "Techniciens"),
                    AppStrings.tr(language, "المواعيد", "Créneaux"),
                    AppStrings.tr(language, "المخزون", "Stock"),
                    AppStrings.tr(language, "العملاء", "Clients"),
                    AppStrings.tr(language, "الإعدادات", "Config")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabNames.size) { i ->
                        FilterChip(selected = subTab == i, onClick = { subTab = i }, label = { Text(tabNames[i]) })
                    }
                }
            }

            when (subTab) {
                0 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandBlueSoft),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                val total = (doneCount + pendingCount + cancelCount).coerceAtLeast(1).toFloat()
                                Canvas(modifier = Modifier.size(84.dp)) {
                                    val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                    val doneAngle = 360f * (doneCount / total)
                                    val pendAngle = 360f * (pendingCount / total)
                                    val cancAngle = 360f * (cancelCount / total)
                                    drawArc(SuccessGreen, -90f, doneAngle, false, style = stroke)
                                    drawArc(BrandBluePrimary, -90f + doneAngle, pendAngle, false, style = stroke)
                                    drawArc(EmergencyRed, -90f + doneAngle + pendAngle, cancAngle, false, style = stroke)
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        "${AppStrings.tr(language, "إجمالي", "Total")}: $totalRevenue دج",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandBlueDeep
                                    )
                                    Text(
                                        "${AppStrings.tr(language, "المدفوع المؤكد", "Payé confirmé")}: $paidRevenue دج",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "${AppStrings.tr(language, "منجز", "Fait")}: $doneCount • ${AppStrings.tr(language, "نشط", "Actif")}: $pendingCount • ${AppStrings.tr(language, "ملغى", "Annulé")}: $cancelCount",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Text(
                                        avgRating?.let { "${AppStrings.tr(language, "متوسط التقييم", "Note moy.")}: ${"%.1f".format(it)} ★ (${reviews.size})" }
                                            ?: AppStrings.tr(language, "لا توجد تقييمات بعد", "Aucun avis encore"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandGold
                                    )
                                }
                            }
                        }
                    }
                    items(orders, key = { it.id }) { order ->
                        AdminOrderCard(
                            language = language,
                            order = order,
                            technicians = technicians,
                            onUpdateOrder = onUpdateOrder
                        )
                    }
                }

                1 -> {
                    item {
                        TechnicianCreateCard(language = language, onSave = onUpsertTechnician)
                    }
                    if (technicians.isEmpty()) {
                        item {
                            Text(
                                AppStrings.tr(language, "لا يوجد فنيون مسجلون في /technicians بعد. أضف أول فني موثق ليظهر بالرئيسية.", "Aucun technicien dans /technicians."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(technicians, key = { it.userId }) { tech ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = if (tech.availabilityVerified) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(tech.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("UID: ${tech.userId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteTechnician(tech.userId) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = EmergencyRed)
                                    }
                                }
                                Text(tech.specialties.joinToString(" • ").ifBlank { "-" }, style = MaterialTheme.typography.bodySmall, color = BrandBluePrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = tech.availabilityVerified,
                                        onClick = { onUpsertTechnician(tech.copy(availabilityVerified = !tech.availabilityVerified)) },
                                        label = { Text(if (tech.availabilityVerified) AppStrings.tr(language, "موثق ✓", "Vérifié ✓") else AppStrings.tr(language, "غير موثق", "Non vérifié")) }
                                    )
                                    FilterChip(
                                        selected = tech.available,
                                        onClick = { onUpsertTechnician(tech.copy(available = !tech.available)) },
                                        label = { Text(if (tech.available) AppStrings.tr(language, "متاح الآن", "Disponible") else AppStrings.tr(language, "غير متاح", "Indispo.")) }
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (bookedSlots.isEmpty()) {
                        item {
                            Text(
                                AppStrings.tr(language, "لا توجد مواعيد محجوزة حالياً.", "Aucun créneau réservé actuellement."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(bookedSlots, key = { it.id }) { slot ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BrandBluePrimary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${slot.scheduledDate} • ${slot.timeSlot}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Order: ${slot.orderId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedButton(onClick = { onReleaseSlot(slot.id) }, shape = RoundedCornerShape(10.dp)) {
                                    Text(AppStrings.tr(language, "تحرير", "Libérer"))
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item { InventoryCreateCard(onAdd = onUpsertInventoryPart) }
                    items(inventory, key = { it.id }) { part ->
                        val low = part.quantity <= part.minAlertQty
                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Inventory, contentDescription = null, tint = if (low) EmergencyRed else BrandBluePrimary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${part.name} (${part.category})", style = MaterialTheme.typography.titleMedium)
                                    Text("الكمية: ${part.quantity} • بيع: ${part.sellPriceDzd} دج", style = MaterialTheme.typography.bodySmall)
                                    if (low) Text("⚠️ مخزون منخفض!", color = EmergencyRed, style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { onDeleteInventoryPart(part.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = EmergencyRed)
                                }
                            }
                        }
                    }
                }

                4 -> {
                    items(users, key = { it.userId }) { u ->
                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.People, contentDescription = null, tint = BrandBluePrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(u.displayName, style = MaterialTheme.typography.titleMedium)
                                        Text("${u.phone ?: "بدون هاتف"} • ${u.loyaltyPoints} نقطة", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                FilterChip(
                                    selected = u.vipMember,
                                    onClick = { onToggleUserVip(u.userId, !u.vipMember) },
                                    label = { Text(if (u.vipMember) "VIP" else AppStrings.tr(language, "عادي", "Standard")) }
                                )
                            }
                        }
                    }
                }

                else -> {
                    item { AppConfigEditorCard(appConfig = appConfig, onSave = onSaveAppConfig) }
                    items(reviews, key = { it.id }) { r ->
                        var replyText by remember(r.id) { mutableStateOf(r.replyText.orEmpty()) }
                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${r.authorName} (${r.rating}/5): ${r.comment}", style = MaterialTheme.typography.bodyMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(value = replyText, onValueChange = { replyText = it }, label = { Text("رد الإدارة") }, modifier = Modifier.weight(1f))
                                    Button(onClick = { if (replyText.isNotBlank()) onReplyReview(r.id, replyText) }) { Text("رد") }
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
private fun AdminOrderCard(
    language: String,
    order: ServiceOrder,
    technicians: List<TechnicianProfile>,
    onUpdateOrder: (String, String, String, String?, Long, Boolean, String?, List<String>, Long?, String?) -> Unit
) {
    var finalPrice by remember(order.id) { mutableStateOf(order.finalPriceDzd.toString()) }
    var quotePrice by remember(order.id) { mutableStateOf(order.quoteAmountDzd.toString()) }
    var selectedTechUid by remember(order.id) { mutableStateOf(order.assignedTechUid) }
    var selectedTechName by remember(order.id) { mutableStateOf(order.assignedTechName.ifBlank { "ياسين" }) }
    var eta by remember(order.id) { mutableStateOf(order.etaText.orEmpty()) }
    var paid by remember(order.id) { mutableStateOf(order.paid) }
    var confirmPaidDialog by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("#${order.orderNumber} • ${order.customerName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    UiMappers.statusLabel(order.status, language),
                    style = MaterialTheme.typography.labelSmall,
                    color = UiMappers.statusColor(order.status),
                    fontWeight = FontWeight.Bold
                )
            }
            Text("${order.deviceType} - ${order.faultTitle} | ${order.customerPhone}", style = MaterialTheme.typography.bodySmall)
            Text("${order.scheduledDate} • ${order.timeSlot} | ${order.commune}", style = MaterialTheme.typography.labelSmall, color = BrandBluePrimary)

            if (technicians.isNotEmpty()) {
                Text(AppStrings.tr(language, "إسناد إلى فني:", "Assigner au technicien :"), style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(technicians, key = { it.userId }) { tech ->
                        FilterChip(
                            selected = selectedTechUid == tech.userId,
                            onClick = {
                                selectedTechUid = tech.userId
                                selectedTechName = tech.displayName
                            },
                            label = { Text(tech.displayName) }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = quotePrice,
                    onValueChange = { quotePrice = it.filter { ch -> ch.isDigit() } },
                    label = { Text("عرض سعر دج") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = finalPrice,
                    onValueChange = { finalPrice = it.filter { ch -> ch.isDigit() } },
                    label = { Text("السعر النهائي دج") },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = eta, onValueChange = { eta = it }, label = { Text("ETA") }, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    selected = paid,
                    onClick = {
                        if (!paid) confirmPaidDialog = true else paid = false
                    },
                    label = { Text(if (paid) "مدفوع ✓" else "غير مدفوع") }
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "accepted" to AppStrings.tr(language, "مقبول", "Accepter"),
                    "diagnosing" to AppStrings.tr(language, "تشخيص", "Diagnostic"),
                    "quote_pending" to AppStrings.tr(language, "إرسال عرض", "Devis"),
                    "in_progress" to AppStrings.tr(language, "إصلاح", "Réparation"),
                    "done" to AppStrings.tr(language, "إنجاز", "Terminer"),
                    "cancelled" to AppStrings.tr(language, "إلغاء", "Annuler")
                ).forEach { (st, lbl) ->
                    item {
                        Button(
                            onClick = {
                                onUpdateOrder(
                                    order.id,
                                    st,
                                    selectedTechName,
                                    selectedTechUid,
                                    finalPrice.toLongOrNull() ?: 0L,
                                    paid,
                                    eta.takeIf { it.isNotBlank() },
                                    order.statusHistory,
                                    quotePrice.toLongOrNull()?.takeIf { it > 0L },
                                    order.quoteNotes
                                )
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) { Text(lbl) }
                    }
                }
            }
        }
    }

    if (confirmPaidDialog) {
        AlertDialog(
            onDismissRequest = { confirmPaidDialog = false },
            title = { Text(AppStrings.tr(language, "تأكيد استلام الدفع", "Confirmer le paiement")) },
            text = {
                val amt = finalPrice.toLongOrNull() ?: order.finalPriceDzd
                val warn = if (amt > 0L && order.quoteStatus != "approved") {
                    "\n\n⚠️ " + AppStrings.tr(
                        language,
                        "تنبيه: لم تتم الموافقة على عرض السعر بعد من العميل.",
                        "Attention : le devis n'est pas encore approuvé par le client."
                    )
                } else ""
                Text(
                    AppStrings.tr(
                        language,
                        "هل استلمت مبلغ $amt دج فعلياً للطلب #${order.orderNumber}؟$warn",
                        "Confirmez-vous avoir encaissé $amt DZD pour #${order.orderNumber} ?$warn"
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    paid = true
                    confirmPaidDialog = false
                }) { Text(AppStrings.tr(language, "تأكيد الدفع", "Confirmer")) }
            },
            dismissButton = {
                TextButton(onClick = { confirmPaidDialog = false }) { Text(AppStrings.tr(language, "إلغاء", "Annuler")) }
            }
        )
    }
}

@Composable
private fun TechnicianCreateCard(language: String, onSave: (TechnicianProfile) -> Unit) {
    var uid by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var specialtiesCsv by remember { mutableStateOf("ثلاجات, غسالات, مكيفات") }
    var bio by remember { mutableStateOf("") }
    var exp by remember { mutableStateOf("5") }
    var verified by remember { mutableStateOf(true) }
    var available by remember { mutableStateOf(true) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(AppStrings.tr(language, "إضافة أو تحديث فني موثق", "Ajouter / modifier un technicien"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = uid, onValueChange = { uid = it.trim() }, label = { Text("Firebase Auth UID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(AppStrings.tr(language, "الاسم", "Nom")) }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(AppStrings.tr(language, "الهاتف", "Tél.")) }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = specialtiesCsv, onValueChange = { specialtiesCsv = it }, label = { Text(AppStrings.tr(language, "التخصصات (مفصولة بفاصلة)", "Spécialités (virgules)")) }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text(AppStrings.tr(language, "نبذة قصيرة", "Biographie")) }, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = exp, onValueChange = { exp = it.filter { ch -> ch.isDigit() } }, label = { Text(AppStrings.tr(language, "سنوات الخبرة", "Exp. (ans)")) }, modifier = Modifier.weight(1f))
                FilterChip(selected = verified, onClick = { verified = !verified }, label = { Text(AppStrings.tr(language, "موثق", "Vérifié")) })
                FilterChip(selected = available, onClick = { available = !available }, label = { Text(AppStrings.tr(language, "متاح", "Dispo.")) })
            }
            Button(
                onClick = {
                    if (uid.isNotBlank() && name.isNotBlank()) {
                        onSave(
                            TechnicianProfile(
                                userId = uid,
                                displayName = name.trim(),
                                phone = phone.trim().ifBlank { null },
                                specialties = specialtiesCsv.split(",", "،").map { it.trim() }.filter { it.isNotBlank() },
                                bio = bio.trim(),
                                experienceYears = exp.toLongOrNull() ?: 0L,
                                completedCount = 0L,
                                available = available,
                                availabilityVerified = verified
                            )
                        )
                        uid = ""; name = ""; phone = ""; bio = ""
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(AppStrings.tr(language, "حفظ الفني", "Enregistrer technicien"))
            }
        }
    }
}

@Composable
private fun InventoryCreateCard(onAdd: (InventoryPart) -> Unit) {
    var name by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("تبريد") }
    var qty by remember { mutableStateOf("5") }
    var sell by remember { mutableStateOf("1800") }

    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("إضافة قطعة غيار جديدة", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم القطعة") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("الفئة") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("الكمية") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = sell, onValueChange = { sell = it }, label = { Text("سعر البيع دج") }, modifier = Modifier.weight(1f))
            }
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(
                            InventoryPart(
                                name = name,
                                category = cat,
                                quantity = qty.toLongOrNull() ?: 1L,
                                minAlertQty = 3L,
                                buyPriceDzd = ((sell.toLongOrNull() ?: 1000L) * 0.7).toLong(),
                                sellPriceDzd = sell.toLongOrNull() ?: 1000L
                            )
                        )
                        name = ""
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("حفظ بالمخزون")
            }
        }
    }
}

@Composable
private fun AppConfigEditorCard(appConfig: AppConfig?, onSave: (AppConfig) -> Unit) {
    var available by remember(appConfig) { mutableStateOf(appConfig?.technicianAvailable ?: true) }
    var maintenance by remember(appConfig) { mutableStateOf(appConfig?.maintenanceMode ?: false) }
    var maintenanceMsg by remember(appConfig) { mutableStateOf(appConfig?.maintenanceMessage.orEmpty()) }
    var theme by remember(appConfig) { mutableStateOf(appConfig?.seasonalTheme?.ifBlank { "default" } ?: "default") }
    var bannerTitle by remember(appConfig) { mutableStateOf(appConfig?.bannerTitleAr.orEmpty()) }
    var bannerOffer by remember(appConfig) { mutableStateOf(appConfig?.bannerOfferAr.orEmpty()) }
    var workingHours by remember(appConfig) { mutableStateOf(appConfig?.workingHoursAr.orEmpty()) }
    var notice by remember(appConfig) { mutableStateOf(appConfig?.ownerNotice.orEmpty()) }
    var fee by remember(appConfig) { mutableStateOf((appConfig?.inspectionFeeDzd ?: 0L).toString()) }
    var laborMin by remember(appConfig) { mutableStateOf((appConfig?.laborMinDzd ?: 0L).toString()) }
    var latestCode by remember(appConfig) { mutableStateOf((appConfig?.latestVersionCode ?: 1L).toString()) }
    var latestName by remember(appConfig) { mutableStateOf(appConfig?.latestVersionName?.ifBlank { "1.0" } ?: "1.0") }
    var minCode by remember(appConfig) { mutableStateOf((appConfig?.minSupportedVersionCode ?: 1L).toString()) }
    var highlights by remember(appConfig) { mutableStateOf(appConfig?.updateHighlights.orEmpty()) }
    var apkUrl by remember(appConfig) { mutableStateOf(appConfig?.apkDownloadUrl.orEmpty()) }

    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("التطبيق متاح لاستقبال الطلبات", style = MaterialTheme.typography.titleMedium)
                }
                Switch(checked = available, onCheckedChange = { available = it })
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("وضع الصيانة (إغلاق مؤقت للعملاء)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Switch(checked = maintenance, onCheckedChange = { maintenance = it })
            }
            if (maintenance) {
                OutlinedTextField(value = maintenanceMsg, onValueChange = { maintenanceMsg = it }, label = { Text("رسالة شاشة الصيانة") }, modifier = Modifier.fillMaxWidth())
            }

            Text("ثيم موسمي عن بُعد:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("default" to "عادي", "ramadan" to "رمضان", "eid" to "العيد", "summer" to "صيف").forEach { (id, label) ->
                    FilterChip(
                        selected = theme == id,
                        onClick = { theme = id },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(value = bannerTitle, onValueChange = { bannerTitle = it }, label = { Text("عنوان البانر الرئيسي (عن بُعد)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bannerOffer, onValueChange = { bannerOffer = it }, label = { Text("نص العرض الترويجي / الستوري") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = workingHours, onValueChange = { workingHours = it }, label = { Text("أوقات العمل (مثال: السبت-الخميس 08-19)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = notice, onValueChange = { notice = it }, label = { Text("إعلان/تنبيه للزبائن بالرئيسية") }, modifier = Modifier.fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fee, onValueChange = { fee = it }, label = { Text("المعاينة (دج)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = laborMin, onValueChange = { laborMin = it }, label = { Text("أدنى يد عاملة") }, modifier = Modifier.weight(1f))
            }

            androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text("إدارة التحديثات (عن بُعد)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = latestCode, onValueChange = { latestCode = it }, label = { Text("رقم الإصدار") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = latestName, onValueChange = { latestName = it }, label = { Text("اسم الإصدار") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = minCode, onValueChange = { minCode = it }, label = { Text("أدنى مدعوم") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = highlights, onValueChange = { highlights = it }, label = { Text("ما الجديد (سطر لكل ميزة)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = apkUrl, onValueChange = { apkUrl = it }, label = { Text("رابط APK الرسمي (HTTPS فقط)") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    onSave(
                        AppConfig(
                            technicianAvailable = available,
                            ownerNotice = notice,
                            inspectionFeeDzd = fee.toLongOrNull() ?: 0L,
                            laborMinDzd = laborMin.toLongOrNull() ?: 0L,
                            latestVersionCode = latestCode.toLongOrNull() ?: 1L,
                            latestVersionName = latestName.ifBlank { "1.0" },
                            minSupportedVersionCode = minCode.toLongOrNull() ?: 1L,
                            updateHighlights = highlights,
                            apkDownloadUrl = apkUrl,
                            maintenanceMode = maintenance,
                            maintenanceMessage = maintenanceMsg,
                            seasonalTheme = theme,
                            bannerTitleAr = bannerTitle,
                            bannerOfferAr = bannerOffer,
                            workingHoursAr = workingHours
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) { Text("نشر التغييرات فوراً بدون تحديث التطبيق", fontWeight = FontWeight.Bold) }
        }
    }
}
