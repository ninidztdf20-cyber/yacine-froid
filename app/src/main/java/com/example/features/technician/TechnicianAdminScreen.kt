package com.example.features.technician

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AppConfig
import com.example.domain.InventoryPart
import com.example.domain.ServiceOrder
import com.example.domain.ServiceReview
import com.example.domain.UserProfile
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun TechnicianAdminScreen(
    orders: List<ServiceOrder>,
    inventory: List<InventoryPart>,
    users: List<UserProfile>,
    reviews: List<ServiceReview>,
    appConfig: AppConfig?,
    onUpdateOrder: (String, String, String, Long, Boolean, String?) -> Unit,
    onUpsertInventoryPart: (InventoryPart) -> Unit,
    onDeleteInventoryPart: (String) -> Unit,
    onToggleUserVip: (String, Boolean) -> Unit,
    onSaveAppConfig: (AppConfig) -> Unit,
    onReplyReview: (String, String) -> Unit
) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) } // 0=Stats/Orders, 1=Inventory, 2=CRM, 3=Config/Reviews

    val totalRevenue = orders.filter { it.status == "done" }.sumOf { if (it.finalPriceDzd > 0) it.finalPriceDzd else it.estimatedMinDzd }
    val paidRevenue = orders.filter { it.paid }.sumOf { it.finalPriceDzd }
    val doneCount = orders.count { it.status == "done" }
    val pendingCount = orders.count { it.status in listOf("pending", "accepted", "onway") }
    val cancelCount = orders.count { it.status == "cancelled" }
    val avgRating = if (reviews.isEmpty()) 5.0 else reviews.map { it.rating }.average()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("لوحة الطلبات", "المخزون", "الزبائن CRM", "الإعدادات والردود").forEachIndexed { i, title ->
                    item {
                        FilterChip(selected = subTab == i, onClick = { subTab = i }, label = { Text(title) })
                    }
                }
            }
        }

        when (subTab) {
            0 -> {
                item {
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            val total = (doneCount + pendingCount + cancelCount).coerceAtLeast(1).toFloat()
                            Canvas(modifier = Modifier.size(90.dp)) {
                                val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                                val doneAngle = 360f * (doneCount / total)
                                val pendAngle = 360f * (pendingCount / total)
                                val cancAngle = 360f * (cancelCount / total)
                                drawArc(SuccessGreen, -90f, doneAngle, false, style = stroke)
                                drawArc(BrandGold, -90f + doneAngle, pendAngle, false, style = stroke)
                                drawArc(EmergencyRed, -90f + doneAngle + pendAngle, cancAngle, false, style = stroke)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("الإيرادات: $totalRevenue دج (المدفوع: $paidRevenue دج)", style = MaterialTheme.typography.titleMedium)
                                Text("مكتمل: $doneCount • نشط: $pendingCount • التقييم: ${"%.1f".format(avgRating)}⭐", style = MaterialTheme.typography.bodySmall)
                                OutlinedButton(
                                    onClick = {
                                        val jsonArr = JSONArray()
                                        orders.forEach { o ->
                                            jsonArr.put(JSONObject().apply {
                                                put("orderNumber", o.orderNumber)
                                                put("customer", o.customerName)
                                                put("device", o.deviceType)
                                                put("status", o.status)
                                                put("priceDzd", o.finalPriceDzd)
                                            })
                                        }
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/json"
                                            putExtra(Intent.EXTRA_TEXT, jsonArr.toString(2))
                                        }
                                        context.startActivity(Intent.createChooser(share, "تصدير التقرير JSON"))
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تصدير JSON")
                                }
                            }
                        }
                    }
                }
                items(orders, key = { it.id }) { order ->
                    AdminOrderCard(order = order, onUpdateOrder = onUpdateOrder)
                }
            }
            1 -> {
                item {
                    InventoryCreateCard(onAdd = onUpsertInventoryPart)
                }
                items(inventory, key = { it.id }) { part ->
                    val low = part.quantity <= part.minAlertQty
                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Inventory, contentDescription = null, tint = if (low) EmergencyRed else BrandNavyPrimary)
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
            2 -> {
                items(users, key = { it.userId }) { u ->
                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.People, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(u.displayName, style = MaterialTheme.typography.titleMedium)
                                    Text("${u.phone ?: "بدون هاتف"} • ${u.loyaltyPoints} نقطة", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            FilterChip(
                                selected = u.vipMember,
                                onClick = { onToggleUserVip(u.userId, !u.vipMember) },
                                label = { Text(if (u.vipMember) "VIP 👑" else "عادي") }
                            )
                        }
                    }
                }
            }
            else -> {
                item {
                    AppConfigEditorCard(appConfig = appConfig, onSave = onSaveAppConfig)
                }
                items(reviews, key = { it.id }) { r ->
                    var replyText by remember { mutableStateOf(r.replyText.orEmpty()) }
                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${r.authorName} (${r.rating}/5): ${r.comment}", style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = replyText, onValueChange = { replyText = it }, label = { Text("رد الفني") }, modifier = Modifier.weight(1f))
                                Button(onClick = { if (replyText.isNotBlank()) onReplyReview(r.id, replyText) }) { Text("رد") }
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
    order: ServiceOrder,
    onUpdateOrder: (String, String, String, Long, Boolean, String?) -> Unit
) {
    var finalPrice by remember(order.id) { mutableStateOf(order.finalPriceDzd.toString()) }
    var techName by remember(order.id) { mutableStateOf(order.assignedTechName.ifBlank { "ياسين" }) }
    var eta by remember(order.id) { mutableStateOf(order.etaText.orEmpty()) }
    var paid by remember(order.id) { mutableStateOf(order.paid) }

    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${order.orderNumber} • ${order.customerName} (${order.customerPhone})", style = MaterialTheme.typography.titleMedium)
            Text("${order.deviceType} - ${order.faultTitle} | الحالة: ${order.status}", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = finalPrice, onValueChange = { finalPrice = it }, label = { Text("السعر دج") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = techName, onValueChange = { techName = it }, label = { Text("الفني") }, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = eta, onValueChange = { eta = it }, label = { Text("ETA") }, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(selected = paid, onClick = { paid = !paid }, label = { Text(if (paid) "مدفوع" else "غير مدفوع") })
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("accepted" to "قبول", "onway" to "في الطريق", "done" to "إنجاز", "cancelled" to "إلغاء").forEach { (st, lbl) ->
                    item {
                        Button(
                            onClick = {
                                onUpdateOrder(
                                    order.id,
                                    st,
                                    techName,
                                    finalPrice.toLongOrNull() ?: order.estimatedMinDzd,
                                    paid,
                                    eta.takeIf { it.isNotBlank() }
                                )
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) { Text(lbl) }
                    }
                }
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
    var notice by remember(appConfig) { mutableStateOf(appConfig?.ownerNotice.orEmpty()) }
    var fee by remember(appConfig) { mutableStateOf((appConfig?.inspectionFeeDzd ?: 0L).toString()) }

    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("الفني متاح حالياً للطلبات", style = MaterialTheme.typography.titleMedium)
                }
                Switch(checked = available, onCheckedChange = { available = it })
            }
            OutlinedTextField(value = notice, onValueChange = { notice = it }, label = { Text("إعلان/تنبيه للزبائن بالرئيسية") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = fee, onValueChange = { fee = it }, label = { Text("رسم المعاينة (دج - 0 للمجاني)") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onSave(
                        AppConfig(
                            technicianAvailable = available,
                            ownerNotice = notice,
                            inspectionFeeDzd = fee.toLongOrNull() ?: 0L,
                            laborMinDzd = 0L
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp)
            ) { Text("نشر الإعدادات", fontWeight = FontWeight.Bold) }
        }
    }
}
