package com.example.features.orders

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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.PdfInvoiceGenerator
import com.example.data.local.PendingOrderEntity
import com.example.domain.OrderMessage
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceOrder
import com.example.features.auth.GoogleSignInCard
import com.example.features.home.QrMatrixView
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun OrdersScreen(
    language: String,
    isSignedIn: Boolean,
    orders: List<ServiceOrder>,
    pendingDrafts: List<PendingOrderEntity>,
    onSignedIn: () -> Unit,
    onSyncPending: () -> Unit,
    onCancelOrder: (String) -> Unit,
    onRescheduleOrder: (String, String, String, String?) -> Unit,
    onRequestWarrantyOrder: (ServiceOrder) -> Unit,
    onSubmitDetailedReview: (ServiceOrder, Long, Long, Long, Long, Long, String) -> Unit,
    observeChat: ((String, String) -> Flow<List<OrderMessage>>)?,
    onSendChat: ((String, String, String) -> Unit)?
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var chatTargetOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var rescheduleTarget by remember { mutableStateOf<ServiceOrder?>(null) }
    var reviewTarget by remember { mutableStateOf<ServiceOrder?>(null) }
    var qrInvoiceTarget by remember { mutableStateOf<ServiceOrder?>(null) }

    val filtered = remember(selectedTab, orders) {
        when (selectedTab) {
            1 -> orders.filter { it.status in listOf("pending", "accepted", "onway") }
            2 -> orders.filter { it.status == "done" }
            3 -> orders.filter { it.status == "cancelled" }
            else -> orders
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isSignedIn) {
            item {
                GoogleSignInCard(language = language, onSignedIn = onSignedIn)
            }
        }

        if (pendingDrafts.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WarningAmber.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                AppStrings.tr(language, "طلبات محفوظة محلياً (${pendingDrafts.size})", "Brouillons hors-ligne (${pendingDrafts.size})"),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                pendingDrafts.joinToString(" • ") { "${it.orderNumber} (${it.deviceType})" },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (isSignedIn) {
                            Button(onClick = onSyncPending, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("مزامنة")
                            }
                        }
                    }
                }
            }
        }

        item {
            val tabs = listOf(
                AppStrings.tr(language, "الكل", "Tous"),
                AppStrings.tr(language, "نشطة", "Actives"),
                AppStrings.tr(language, "منتهية", "Terminées"),
                AppStrings.tr(language, "ملغاة", "Annulées"),
                AppStrings.tr(language, "التقويم", "Calendrier")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs.indices.toList()) { idx ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(tabs[idx]) },
                        modifier = Modifier.testTag("orders_tab_$idx")
                    )
                }
            }
        }

        if (selectedTab == 4) {
            item {
                MonthlyOrdersCalendarCard(orders = orders)
            }
        } else if (filtered.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(AppStrings.tr(language, "لا توجد طلبات في هذا التصنيف", "Aucune commande"), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { order ->
                OrderDetailCard(
                    language = language,
                    order = order,
                    onCancel = { onCancelOrder(order.id) },
                    onReschedule = { rescheduleTarget = order },
                    onOpenChat = { chatTargetOrder = order },
                    onOpenInvoice = { qrInvoiceTarget = order },
                    onRequestWarranty = { onRequestWarrantyOrder(order) },
                    onLeaveReview = { reviewTarget = order },
                    onTrackMap = {
                        val lat = order.techLat ?: HardwareHelpers.TINDOUF_LAT
                        val lng = order.techLng ?: HardwareHelpers.TINDOUF_LNG
                        HardwareHelpers.openGoogleMapsLocation(context, lat, lng, "الفني - ${order.orderNumber}")
                    }
                )
            }
        }
    }

    if (chatTargetOrder != null && observeChat != null && onSendChat != null) {
        val target = chatTargetOrder!!
        OrderChatSheet(
            order = target,
            messagesFlow = observeChat(target.id, target.userId),
            onSend = { msg -> onSendChat(target.id, target.userId, msg) },
            onDismiss = { chatTargetOrder = null }
        )
    }

    if (rescheduleTarget != null) {
        RescheduleDialog(
            order = rescheduleTarget!!,
            onConfirm = { date, slot, notes ->
                onRescheduleOrder(rescheduleTarget!!.id, date, slot, notes)
                rescheduleTarget = null
            },
            onDismiss = { rescheduleTarget = null }
        )
    }

    if (reviewTarget != null) {
        DetailedReviewDialog(
            order = reviewTarget!!,
            onConfirm = { overall, q, s, p, c, comment ->
                onSubmitDetailedReview(reviewTarget!!, overall, q, s, p, c, comment)
                reviewTarget = null
            },
            onDismiss = { reviewTarget = null }
        )
    }

    if (qrInvoiceTarget != null) {
        InvoiceQrDialog(
            order = qrInvoiceTarget!!,
            onPrint = { PdfInvoiceGenerator.printInvoice(context, qrInvoiceTarget!!) },
            onShare = { PdfInvoiceGenerator.shareInvoiceSummary(context, qrInvoiceTarget!!) },
            onDismiss = { qrInvoiceTarget = null }
        )
    }
}

@Composable
private fun MonthlyOrdersCalendarCard(orders: List<ServiceOrder>) {
    val cal = Calendar.getInstance()
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val monthPrefix = SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
    val scheduledDays = orders
        .filter { it.scheduledDate.startsWith(monthPrefix) && it.status != "cancelled" }
        .mapNotNull { it.scheduledDate.takeLast(2).toIntOrNull() }
        .toSet()

    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("جدول مواعيد الشهر ($monthPrefix)", style = MaterialTheme.typography.titleMedium)
            }
            val weeks = (1..daysInMonth).chunked(7)
            weeks.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    week.forEach { day ->
                        val hasOrder = day in scheduledDays
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (hasOrder) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    day.toString(),
                                    color = if (hasOrder) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (hasOrder) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                    repeat(7 - week.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun OrderDetailCard(
    language: String,
    order: ServiceOrder,
    onCancel: () -> Unit,
    onReschedule: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenInvoice: () -> Unit,
    onRequestWarranty: () -> Unit,
    onLeaveReview: () -> Unit,
    onTrackMap: () -> Unit
) {
    val stages = listOf("pending" to "قيد الانتظار", "accepted" to "مقبول", "onway" to "في الطريق", "done" to "مكتمل")
    val stageIndex = stages.indexOfFirst { it.first == order.status }

    val warrantyDaysRemaining = remember(order) {
        if (order.status != "done") 0
        else {
            val doneMs = (order.completedAt ?: order.updatedAt)?.toDate()?.time ?: System.currentTimeMillis()
            val elapsedDays = ((System.currentTimeMillis() - doneMs) / 86_400_000L).toInt().coerceAtLeast(0)
            (30 - elapsedDays).coerceAtLeast(0)
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${order.orderNumber} • ${order.deviceType}", style = MaterialTheme.typography.titleMedium)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (order.status) {
                        "done" -> SuccessGreen.copy(alpha = 0.16f)
                        "cancelled" -> EmergencyRed.copy(alpha = 0.16f)
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = stages.firstOrNull { it.first == order.status }?.second ?: "ملغى",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text("${order.brand} • ${order.faultTitle}", style = MaterialTheme.typography.bodyMedium)
            Text("📅 ${order.scheduledDate} (${order.timeSlot}) • ${order.commune}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // 4-Stage Visual Stepper
            if (order.status != "cancelled") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    stages.forEachIndexed { i, (_, label) ->
                        val active = stageIndex >= i
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (active) SuccessGreen else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${i + 1}", color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Live Technician Tracking Card
            if (order.status in listOf("accepted", "onway")) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("الفني: ${order.assignedTechName.ifBlank { "ياسين" }}", style = MaterialTheme.typography.labelLarge)
                                Text("الوصول المتوقع: ${order.etaText ?: "20-30 دقيقة"}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        TextButton(onClick = onTrackMap) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("تتبع")
                        }
                    }
                }
            }

            // 30-day Warranty Countdown
            if (order.status == "done" && warrantyDaysRemaining > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SuccessGreen.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ضمان نشط: متبقي $warrantyDaysRemaining يوماً", style = MaterialTheme.typography.labelLarge, color = SuccessGreen)
                        }
                        TextButton(onClick = onRequestWarranty) {
                            Text("طلب ضمان")
                        }
                    }
                }
            }

            // Action Buttons
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedButton(onClick = onOpenChat, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.tr(language, "دردشة", "Chat"))
                    }
                }
                item {
                    OutlinedButton(onClick = onOpenInvoice, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.tr(language, "فاتورة PDF/QR", "Facture"))
                    }
                }
                if (order.status in listOf("pending", "accepted")) {
                    item {
                        OutlinedButton(onClick = onReschedule, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تأجيل")
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onCancel,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("إلغاء")
                        }
                    }
                }
                if (order.status == "done") {
                    item {
                        Button(onClick = onLeaveReview, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تقييم")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrderChatSheet(
    order: ServiceOrder,
    messagesFlow: Flow<List<OrderMessage>>,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val messages by messagesFlow.collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("محادثة الطلب ${order.orderNumber}", style = MaterialTheme.typography.titleLarge)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    val isTech = msg.senderRole == "technician"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isTech) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(msg.senderName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("اكتب رسالتك للفني...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (draft.isNotBlank()) {
                        onSend(draft.trim())
                        draft = ""
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun RescheduleDialog(
    order: ServiceOrder,
    onConfirm: (String, String, String?) -> Unit,
    onDismiss: () -> Unit
) {
    var date by remember { mutableStateOf(order.scheduledDate) }
    var slot by remember { mutableStateOf(order.timeSlot) }
    var notes by remember { mutableStateOf(order.customerNotes.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل موعد الطلب ${order.orderNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("التاريخ (YYYY-MM-DD)") })
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ServiceCatalog.timeSlots) { s ->
                        FilterChip(selected = slot == s, onClick = { slot = s }, label = { Text(s) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظة للفني") })
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(date, slot, notes.takeIf { it.isNotBlank() }) }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun DetailedReviewDialog(
    order: ServiceOrder,
    onConfirm: (Long, Long, Long, Long, Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    var quality by remember { mutableFloatStateOf(5f) }
    var speed by remember { mutableFloatStateOf(5f) }
    var price by remember { mutableFloatStateOf(5f) }
    var clean by remember { mutableFloatStateOf(5f) }
    var comment by remember { mutableStateOf("") }
    val avg = ((quality + speed + price + clean) / 4f).roundToInt().toLong().coerceIn(1L, 5L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تقييم الخدمة (${order.orderNumber})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("الجودة: ${quality.roundToInt()}/5")
                Slider(value = quality, onValueChange = { quality = it }, valueRange = 1f..5f, steps = 3)
                Text("السرعة: ${speed.roundToInt()}/5")
                Slider(value = speed, onValueChange = { speed = it }, valueRange = 1f..5f, steps = 3)
                Text("الأسعار: ${price.roundToInt()}/5")
                Slider(value = price, onValueChange = { price = it }, valueRange = 1f..5f, steps = 3)
                Text("النظافة: ${clean.roundToInt()}/5")
                Slider(value = clean, onValueChange = { clean = it }, valueRange = 1f..5f, steps = 3)
                OutlinedTextField(value = comment, onValueChange = { comment = it }, label = { Text("تعليقك") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(
                    avg,
                    quality.roundToInt().toLong(),
                    speed.roundToInt().toLong(),
                    price.roundToInt().toLong(),
                    clean.roundToInt().toLong(),
                    comment.ifBlank { "خدمة احترافية ممتازة!" }
                )
            }) { Text("إرسال") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun InvoiceQrDialog(
    order: ServiceOrder,
    onPrint: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("فاتورة رسمية #${order.orderNumber}") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                QrMatrixView(seed = "YACINE|${order.orderNumber}|${order.customerPhone}", sizeDp = 136.dp)
                Text("الزبون: ${order.customerName}")
                Text("الجهاز: ${order.deviceType} - ${order.brand}")
                val price = if (order.finalPriceDzd > 0) "${order.finalPriceDzd} دج" else "التشخيص مجاني"
                Text("المبلغ: $price • ضمان 30 يوماً", fontWeight = FontWeight.Bold)
            }
        },
        confirmButton = {
            Button(onClick = onPrint) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("طباعة PDF")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onShare) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("مشاركة")
            }
        }
    )
}
