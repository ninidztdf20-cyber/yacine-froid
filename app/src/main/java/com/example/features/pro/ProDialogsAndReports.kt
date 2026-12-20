package com.example.features.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.core.UiMappers
import com.example.core.ui.MetricKpiTile
import com.example.core.ui.StatusBadge
import com.example.domain.BookedSlot
import com.example.domain.InventoryPart
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceOrder
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WhatsAppGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class QuoteLineItem(
    val id: Long,
    val name: String,
    val qty: Int,
    val unitPriceDzd: Long
) {
    val totalDzd: Long get() = qty.coerceAtLeast(1) * unitPriceDzd.coerceAtLeast(0L)
}

@Composable
fun ItemizedQuoteBuilderDialog(
    language: String,
    order: ServiceOrder,
    inventory: List<InventoryPart>,
    onSendQuote: (totalDzd: Long, quoteNotes: String, usedPartsSummary: String) -> Unit,
    onDismiss: () -> Unit
) {
    var laborText by remember { mutableStateOf("") }
    var extraNotes by remember { mutableStateOf(order.quoteNotes.orEmpty()) }
    var newPartName by remember { mutableStateOf("") }
    var newPartQty by remember { mutableStateOf("1") }
    var newPartPrice by remember { mutableStateOf("") }
    var nextLineId by remember { mutableIntStateOf(1) }
    val lines = remember { mutableStateListOf<QuoteLineItem>() }

    val laborDzd = laborText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
    val partsTotalDzd = lines.sumOf { it.totalDzd }
    val grandTotalDzd = laborDzd + partsTotalDzd

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.RequestQuote, contentDescription = null, tint = BrandBluePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    AppStrings.tr(language, "إعداد عرض سعر مفصل", "Préparer un devis détaillé"),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "${order.orderNumber} • ${order.deviceType} (${order.brand})",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandBluePrimary
                )

                OutlinedTextField(
                    value = laborText,
                    onValueChange = { laborText = it.filter(Char::isDigit) },
                    label = { Text(AppStrings.tr(language, "أجرة اليد العاملة (دج)", "Main d'œuvre (DZD)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (inventory.isNotEmpty()) {
                    Text(
                        AppStrings.tr(language, "إضافة سريع من المخزون:", "Ajout rapide depuis le stock :"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(inventory.filter { it.quantity > 0 }, key = { it.id }) { part ->
                            val usedQty = lines.filter { it.name.equals(part.name, ignoreCase = true) }.sumOf { it.qty }
                            val remaining = (part.quantity - usedQty).coerceAtLeast(0)
                            FilterChip(
                                selected = usedQty > 0,
                                enabled = remaining > 0,
                                onClick = {
                                    lines.add(
                                        QuoteLineItem(
                                            id = (nextLineId++).toLong(),
                                            name = part.name,
                                            qty = 1,
                                            unitPriceDzd = part.sellPriceDzd
                                        )
                                    )
                                },
                                label = { Text("${part.name} (${part.sellPriceDzd} • ${AppStrings.tr(language, "متبقي $remaining", "reste $remaining")})") }
                            )
                        }
                    }
                }

                // Manual part line addition
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            AppStrings.tr(language, "إضافة قطعة غيار", "Ajouter une pièce"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = newPartName,
                            onValueChange = { newPartName = it },
                            label = { Text(AppStrings.tr(language, "اسم القطعة", "Nom de la pièce")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newPartQty,
                                onValueChange = { newPartQty = it.filter(Char::isDigit) },
                                label = { Text(AppStrings.tr(language, "الكمية", "Qté")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.7f)
                            )
                            OutlinedTextField(
                                value = newPartPrice,
                                onValueChange = { newPartPrice = it.filter(Char::isDigit) },
                                label = { Text(AppStrings.tr(language, "سعر الوحدة (دج)", "PU (DZD)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1.3f)
                            )
                            IconButton(
                                onClick = {
                                    val price = newPartPrice.toLongOrNull() ?: 0L
                                    val qty = (newPartQty.toIntOrNull() ?: 1).coerceAtLeast(1)
                                    if (newPartName.isNotBlank() && price > 0L) {
                                        lines.add(QuoteLineItem((nextLineId++).toLong(), newPartName.trim(), qty, price))
                                        newPartName = ""
                                        newPartQty = "1"
                                        newPartPrice = ""
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "إضافة", tint = BrandBluePrimary)
                            }
                        }
                    }
                }

                // Current lines
                lines.forEach { item ->
                    val matchingPart = inventory.firstOrNull { it.name.equals(item.name, ignoreCase = true) }
                    val requestedQty = lines.filter { it.name.equals(item.name, ignoreCase = true) }.sumOf { it.qty }
                    val overStock = matchingPart != null && requestedQty > matchingPart.quantity
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.name} × ${item.qty}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("${item.unitPriceDzd} دج/وحدة = ${item.totalDzd} دج", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (overStock) {
                                Text(
                                    AppStrings.tr(language, "تنبيه: الكمية المطلوبة تتجاوز المخزون المتاح (${matchingPart!!.quantity})", "Attention : stock insuffisant (${matchingPart!!.quantity})"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmergencyRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(onClick = { lines.removeAll { it.id == item.id } }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = EmergencyRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = extraNotes,
                    onValueChange = { extraNotes = it },
                    label = { Text(AppStrings.tr(language, "ملاحظات فنية للعميل", "Notes pour le client")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandBlueSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            AppStrings.tr(language, "اليد العاملة: $laborDzd دج", "Main d'œuvre : $laborDzd DZD"),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            AppStrings.tr(language, "قطع الغيار: $partsTotalDzd دج", "Pièces : $partsTotalDzd DZD"),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            AppStrings.tr(language, "المجموع التلقائي: $grandTotalDzd دج", "Total calculé : $grandTotalDzd DZD"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = BrandBluePrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = grandTotalDzd > 0L,
                onClick = {
                    val partsSummary = lines.joinToString(" | ") { "${it.name} x${it.qty} (${it.totalDzd} DZD)" }
                    val breakdown = buildString {
                        append(AppStrings.tr(language, "اليد العاملة: $laborDzd دج", "Main d'œuvre: $laborDzd DZD"))
                        if (lines.isNotEmpty()) {
                            append("\n")
                            append(AppStrings.tr(language, "القطع: $partsSummary", "Pièces: $partsSummary"))
                        }
                        if (extraNotes.isNotBlank()) {
                            append("\n")
                            append(extraNotes.trim())
                        }
                    }.take(400)
                    onSendQuote(grandTotalDzd, breakdown, partsSummary.take(400))
                }
            ) {
                Text(AppStrings.tr(language, "إرسال للموافقة", "Envoyer le devis"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.tr(language, "إلغاء", "Annuler"))
            }
        }
    )
}

@Composable
fun RefuseOrderDialog(
    language: String,
    order: ServiceOrder,
    onConfirmRefuse: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.tr(language, "رفض الطلب ${order.orderNumber}", "Refuser ${order.orderNumber}"), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    AppStrings.tr(language, "يرجى ذكر سبب واضح للعميل:", "Veuillez indiquer un motif clair au client :"),
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(AppStrings.tr(language, "سبب الرفض *", "Motif du refus *")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = reason.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                onClick = { onConfirmRefuse(reason.trim()) }
            ) {
                Text(AppStrings.tr(language, "تأكيد الرفض", "Confirmer le refus"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.tr(language, "تراجع", "Annuler")) }
        }
    )
}

@Composable
fun ProposeSlotDialog(
    language: String,
    order: ServiceOrder,
    bookedSlots: List<BookedSlot>,
    isAdmin: Boolean,
    onConfirm: (newDate: String, newSlot: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val dateOptions = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        (0..10).map { offset ->
            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }.let { fmt.format(it.time) }
        }
    }
    var selectedDate by remember { mutableStateOf(order.scheduledDate.ifBlank { dateOptions.first() }) }
    val takenIds = remember(bookedSlots, order.id) {
        bookedSlots.filter { it.orderId != order.id }.map { it.id }.toSet()
    }
    var selectedSlot by remember {
        val firstFree = ServiceCatalog.timeSlots.firstOrNull { UiMappers.slotIdFor(selectedDate, it) !in takenIds }
            ?: ServiceCatalog.timeSlots.first()
        mutableStateOf(firstFree)
    }
    val selectedSlotTaken = UiMappers.slotIdFor(selectedDate, selectedSlot) in takenIds
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = BrandBluePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    AppStrings.tr(language, "اقتراح موعد بديل متاح", "Proposer un créneau disponible"),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    AppStrings.tr(
                        language,
                        "تظهر الأوقات المحجوزة معطّلة تلقائياً لمنع الحجز المزدوج:",
                        "Les créneaux déjà réservés sont désactivés :"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(dateOptions) { d ->
                        FilterChip(
                            selected = selectedDate == d,
                            onClick = {
                                selectedDate = d
                                if (UiMappers.slotIdFor(d, selectedSlot) in takenIds) {
                                    ServiceCatalog.timeSlots.firstOrNull { UiMappers.slotIdFor(d, it) !in takenIds }?.let {
                                        selectedSlot = it
                                    }
                                }
                            },
                            label = { Text(d) }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ServiceCatalog.timeSlots) { s ->
                        val isTaken = UiMappers.slotIdFor(selectedDate, s) in takenIds
                        FilterChip(
                            selected = selectedSlot == s && !isTaken,
                            enabled = !isTaken,
                            onClick = { selectedSlot = s },
                            label = {
                                Text(if (isTaken) "$s • ${AppStrings.tr(language, "محجوز", "Pris")}" else s)
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(AppStrings.tr(language, "ملاحظة للعميل", "Message au client")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    AppStrings.tr(
                        language,
                        "سيصل الاقتراح للعميل في حسابه لتأكيد الموعد الجديد وحجزه ذرياً.",
                        "Le client verra ce créneau sur son compte pour le confirmer."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !selectedSlotTaken,
                onClick = { onConfirm(selectedDate, selectedSlot, note.trim()) }
            ) {
                Text(AppStrings.tr(language, "إرسال الاقتراح", "Envoyer"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.tr(language, "إلغاء", "Annuler")) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProOrderDetailSheet(
    language: String,
    order: ServiceOrder,
    isAdmin: Boolean,
    isBusy: Boolean,
    onCall: () -> Unit,
    onWhatsApp: (() -> Unit)? = null,
    onChat: () -> Unit,
    onOpenInvoice: () -> Unit,
    onPrintReport: (() -> Unit)? = null,
    onShareReport: (() -> Unit)? = null,
    onAccept: () -> Unit,
    onRefuse: () -> Unit,
    onProposeSlot: () -> Unit,
    onStartDiagnosis: () -> Unit,
    onOpenQuoteBuilder: () -> Unit,
    onStartRepair: () -> Unit,
    onMarkDone: () -> Unit,
    onConfirmPaid: () -> Unit,
    onDismiss: () -> Unit
) {
    val createdLabel = remember(order.createdAt) {
        order.createdAt?.toDate()?.let {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(it)
        }.orEmpty()
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "#${order.orderNumber} • ${order.deviceType}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                    if (createdLabel.isNotBlank()) {
                        Text(
                            AppStrings.tr(language, "تاريخ الطلب: $createdLabel", "Créée le : $createdLabel"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusBadge(status = order.status, language = language)
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "${order.customerName} • ${order.customerPhone}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(16.dp))
                        Text("${order.commune} — ${order.address}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "${AppStrings.tr(language, "الموعد المطلوب", "Créneau souhaité")}: ${order.scheduledDate} (${order.timeSlot})",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandBluePrimary
                    )
                    if (!order.proposedDate.isNullOrBlank()) {
                        Text(
                            AppStrings.tr(
                                language,
                                "موعد بديل مقترح بانتظار العميل: ${order.proposedDate} (${order.proposedTimeSlot})",
                                "Créneau alternatif proposé : ${order.proposedDate} (${order.proposedTimeSlot})"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarningAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Fault & description
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(AppStrings.tr(language, "تفاصيل الجهاز والعطل", "Appareil & panne"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${order.deviceType} (${order.brand}) — ${order.faultTitle}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                if (order.description.isNotBlank()) {
                    Text(order.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (!order.rejectionReason.isNullOrBlank()) {
                    Text(
                        "${AppStrings.tr(language, "سبب الرفض", "Motif du refus")}: ${order.rejectionReason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmergencyRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Photos status (honest: Storage not provisioned)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BrandBlueSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                    Text(
                        AppStrings.tr(
                            language,
                            "صور العميل: رفع الصور السحابي يتطلب تفعيل Firebase Storage. يمكنك طلب الصورة عبر واتساب أو الدردشة.",
                            "Photos : activez Firebase Storage pour le stockage cloud. Demandez-les via WhatsApp/Chat."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick contact & documents row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onCall, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.tr(language, "اتصال", "Appel"), maxLines = 1)
                }
                if (onWhatsApp != null) {
                    OutlinedButton(
                        onClick = onWhatsApp,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("واتساب", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                OutlinedButton(onClick = onChat, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.tr(language, "دردشة", "Chat"), maxLines = 1)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpenInvoice, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.tr(language, "فاتورة PDF", "Facture"), maxLines = 1)
                }
                if (onPrintReport != null) {
                    OutlinedButton(onClick = onPrintReport, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.tr(language, "تقرير PDF", "Rapport"), maxLines = 1)
                    }
                }
                if (onShareReport != null) {
                    OutlinedButton(onClick = onShareReport, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.tr(language, "مشاركة", "Partager"), maxLines = 1)
                    }
                }
            }

            // Actions gated by real status & quote approval
            if (order.status !in listOf("done", "cancelled", "rejected")) {
                HorizontalDivider()
                Text(AppStrings.tr(language, "إجراءات التحكم", "Actions"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (order.status == "pending") {
                        Button(enabled = !isBusy, onClick = onAccept, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Text(AppStrings.tr(language, "قبول", "Accepter"), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(enabled = !isBusy, onClick = onRefuse, colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Text(AppStrings.tr(language, "رفض بسبب", "Refuser"))
                        }
                    } else if (order.status in listOf("accepted", "onway")) {
                        Button(enabled = !isBusy, onClick = onStartDiagnosis, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Text(AppStrings.tr(language, "بدء التشخيص", "Diagnostiquer"), fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(enabled = !isBusy, onClick = onProposeSlot, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Text(AppStrings.tr(language, "موعد بديل", "Autre créneau"))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (order.status in listOf("accepted", "diagnosing", "quote_pending")) {
                        Button(
                            enabled = !isBusy,
                            onClick = onOpenQuoteBuilder,
                            colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.RequestQuote, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.tr(language, "إعداد عرض سعر", "Devis"), fontWeight = FontWeight.Bold)
                        }
                    }
                    if (order.quoteStatus == "approved" && order.status != "in_progress") {
                        Button(enabled = !isBusy, onClick = onStartRepair, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.tr(language, "بدء الإصلاح", "Réparer"), fontWeight = FontWeight.Bold)
                        }
                    }
                    if (order.status == "in_progress") {
                        Button(
                            enabled = !isBusy,
                            onClick = onMarkDone,
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.tr(language, "إنهاء", "Terminer"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (order.status == "done" && isAdmin && !order.paid) {
                Button(
                    enabled = !isBusy,
                    onClick = onConfirmPaid,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppStrings.tr(language, "تأكيد استلام الدفع", "Confirmer paiement"), fontWeight = FontWeight.Bold)
                }
            }

            // Full real status history
            if (order.statusHistory.isNotEmpty()) {
                HorizontalDivider()
                Text(AppStrings.tr(language, "السجل الكامل للتحديثات", "Historique complet"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                order.statusHistory.reversed().forEach { line ->
                    val (_, msg, ts) = UiMappers.parseHistoryLine(line)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("• $msg", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        if (ts.isNotBlank()) {
                            Text(ts, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProPeriodReportsSection(
    language: String,
    orders: List<ServiceOrder>
) {
    var periodIdx by remember { mutableIntStateOf(2) } // 0: Today, 1: Week, 2: Month, 3: All
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    val filteredOrders = remember(orders, periodIdx) {
        val now = Calendar.getInstance()
        val todayStr = dateFmt.format(now.time)
        val monthPrefix = todayStr.take(7)
        val weekStartMs = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }.timeInMillis

        when (periodIdx) {
            0 -> orders.filter {
                it.scheduledDate == todayStr ||
                    (it.createdAt != null && dateFmt.format(it.createdAt.toDate()) == todayStr)
            }
            1 -> orders.filter {
                val createdMs = it.createdAt?.toDate()?.time
                val schedMs = runCatching { dateFmt.parse(it.scheduledDate)?.time }.getOrNull()
                (createdMs != null && createdMs >= weekStartMs) || (schedMs != null && schedMs >= weekStartMs)
            }
            2 -> orders.filter {
                it.scheduledDate.startsWith(monthPrefix) ||
                    (it.createdAt != null && dateFmt.format(it.createdAt.toDate()).startsWith(monthPrefix))
            }
            else -> orders
        }
    }

    val doneOrders = remember(filteredOrders) { filteredOrders.filter { it.status == "done" } }
    val closedUnfulfilledCount = remember(filteredOrders) { filteredOrders.count { it.status in listOf("cancelled", "rejected") } }
    val billedTotal = remember(doneOrders) { doneOrders.sumOf { UiMappers.billedAmountDzd(it) } }
    val collectedCash = remember(doneOrders) { doneOrders.filter { it.paid }.sumOf { UiMappers.billedAmountDzd(it) } }
    val remainingDue = (billedTotal - collectedCash).coerceAtLeast(0L)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Analytics, contentDescription = null, tint = BrandBluePrimary)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                AppStrings.tr(language, "التقارير المالية الحقيقية", "Rapports financiers réels"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val labels = listOf(
                AppStrings.tr(language, "اليوم", "Aujourd'hui"),
                AppStrings.tr(language, "7 أيام", "7 jours"),
                AppStrings.tr(language, "هذا الشهر", "Ce mois"),
                AppStrings.tr(language, "الكل", "Tout")
            )
            items(labels.size) { idx ->
                FilterChip(selected = periodIdx == idx, onClick = { periodIdx = idx }, label = { Text(labels[idx]) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricKpiTile(
                label = AppStrings.tr(language, "إجمالي الطلبات", "Demandes"),
                value = filteredOrders.size.toString(),
                accentColor = BrandBluePrimary,
                icon = Icons.Default.ReceiptLong,
                modifier = Modifier.weight(1f)
            )
            MetricKpiTile(
                label = AppStrings.tr(language, "مكتملة / ملغاة أو مرفوضة", "Term. / Ann.-Ref."),
                value = "${doneOrders.size} / $closedUnfulfilledCount",
                accentColor = SuccessGreen,
                icon = Icons.Default.CheckCircle,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricKpiTile(
                label = AppStrings.tr(language, "المفوتر (إجمالي)", "Facturé"),
                value = "$billedTotal دج",
                accentColor = BrandBluePrimary,
                icon = Icons.Default.RequestQuote,
                modifier = Modifier.weight(1f)
            )
            MetricKpiTile(
                label = AppStrings.tr(language, "المحصّل فعلياً (مدفوع)", "Encaissé réel"),
                value = "$collectedCash دج",
                accentColor = SuccessGreen,
                icon = Icons.Default.Payments,
                modifier = Modifier.weight(1f)
            )
        }
        if (billedTotal > 0L) {
            val ratio = (collectedCash.toFloat() / billedTotal.toFloat()).coerceIn(0f, 1f)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            AppStrings.tr(language, "نسبة التحصيل من المفوتر", "Taux d'encaissement"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${(ratio * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SuccessGreen
                        )
                    }
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { ratio },
                        color = SuccessGreen,
                        trackColor = BrandBlueSoft,
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    if (remainingDue > 0L) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                AppStrings.tr(language, "بانتظار تأكيد التحصيل", "Reste à encaisser"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "$remainingDue دج",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = WarningAmber
                            )
                        }
                    }
                }
            }
        }
        Text(
            AppStrings.tr(
                language,
                "ملاحظة: جميع الأرقام محسوبة مباشرة من سجلات Firestore. المبلغ المفوتر لا يُعد محصّلاً إلا بعد تأكيد الدفع من الإدارة.",
                "Chiffres calculés en direct depuis Firestore : le facturé n'est compté encaissé qu'après confirmation admin."
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
