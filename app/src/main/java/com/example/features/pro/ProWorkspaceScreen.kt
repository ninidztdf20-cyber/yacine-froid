package com.example.features.pro

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.PdfInvoiceGenerator
import com.example.core.UiMappers
import com.example.core.ui.ConfirmActionDialog
import com.example.core.ui.EmptyStateCard
import com.example.core.ui.MetricKpiTile
import com.example.core.ui.StatusBadge
import com.example.core.ui.pressScale
import com.example.core.ui.rememberAnimationsEnabled
import com.example.domain.BookedSlot
import com.example.domain.InventoryPart
import com.example.domain.OrderMessage
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceOrder
import com.example.domain.ServiceReview
import com.example.domain.TechnicianProfile
import com.example.features.orders.InvoiceQrDialog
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class AuthorizedClientSummary(
    val userId: String,
    val name: String,
    val phone: String,
    val address: String,
    val totalOrders: Int,
    val activeOrders: Int,
    val doneOrders: Int,
    val billedDzd: Long,
    val paidDzd: Long
)

/**
 * Dedicated 5-Tab Professional Workspace for Yacine (and Admin).
 * Strictly role-gated to verified technicians or admins.
 * Regular customers never see this navigation bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProWorkspaceScreen(
    language: String,
    isAdmin: Boolean,
    isVerifiedTech: Boolean,
    myTechProfile: TechnicianProfile?,
    orders: List<ServiceOrder>,
    bookedSlots: List<BookedSlot>,
    inventory: List<InventoryPart>,
    reviews: List<ServiceReview>,
    busyOrderIds: Set<String> = emptySet(),
    onToggleAvailability: (Boolean) -> Unit,
    onAcceptOrder: (ServiceOrder) -> Unit = {},
    onRefuseOrder: (ServiceOrder, String) -> Unit = { _, _ -> },
    onProposeSlot: (ServiceOrder, String, String, String) -> Unit = { _, _, _, _ -> },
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
    onAdminRescheduleOrPay: (
        order: ServiceOrder,
        newStatus: String,
        newDate: String?,
        newSlot: String?,
        paid: Boolean,
        finalPriceDzd: Long,
        label: String
    ) -> Unit,
    onReleaseSlot: (String) -> Unit,
    onOpenAdminDashboard: (initialTab: Int) -> Unit,
    observeChat: ((String, String) -> Flow<List<OrderMessage>>)?,
    onSendChat: ((String, String, String) -> Unit)?,
    onExitToClientMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (!isAdmin && !isVerifiedTech) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(AppStrings.tr(language, "الوضع المهني", "Espace pro")) },
                    navigationIcon = {
                        IconButton(onClick = onExitToClientMode) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    }
                )
            }
        ) { inner ->
            Box(
                modifier = Modifier.fillMaxSize().padding(inner).padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Default.Lock,
                    title = AppStrings.tr(language, "مساحة مخصصة لفريق العمل فقط", "Accès réservé au technicien vérifié"),
                    subtitle = AppStrings.tr(
                        language,
                        "هذا القسم محمي بصلاحيات Firestore ويظهر فقط لياسين أو الإدارة.",
                        "Cette section est protégée par les règles Firestore."
                    ),
                    actionLabel = AppStrings.tr(language, "العودة لوضع العميل", "Retour client"),
                    onAction = onExitToClientMode
                )
            }
        }
        return
    }

    var proTab by remember { mutableIntStateOf(0) }
    var ordersFilterIdx by remember { mutableIntStateOf(0) }
    var detailOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var quoteOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var refuseOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var proposeSlotOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var chatOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var invoiceOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var confirmPaidOrder by remember { mutableStateOf<ServiceOrder?>(null) }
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
                        target, target.status, target.diagnosisNotes, target.usedParts,
                        null, null, target.etaText, coords.first, coords.second,
                        "تحديث الموقع الجغرافي الحقيقي"
                    )
                }
            }
        }
    }

    val proNavItems = listOf(
        AppStrings.proNavHome.get(language) to Icons.Default.Dashboard,
        AppStrings.proNavOrders.get(language) to Icons.Default.ReceiptLong,
        AppStrings.proNavSchedule.get(language) to Icons.Default.CalendarMonth,
        AppStrings.proNavClients.get(language) to Icons.Default.People,
        AppStrings.proNavMore.get(language) to Icons.Default.MoreHoriz
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandBlueDeep,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onExitToClientMode, modifier = Modifier.testTag("pro_exit_to_client")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة لوضع العميل")
                    }
                },
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                AppStrings.tr(language, "مساحة ياسين المهنية", "Espace Pro Yacine"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black
                            )
                            Surface(color = BrandGold, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    if (isAdmin) "ADMIN" else "PRO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandBlueDeep,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            myTechProfile?.displayName ?: "YACINE LDF PRO • تندوف",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    if (isAdmin) {
                        IconButton(
                            onClick = { onOpenAdminDashboard(0) },
                            modifier = Modifier.testTag("pro_open_admin_console")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "لوحة الإدارة")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                proNavItems.forEachIndexed { idx, (label, icon) ->
                    NavigationBarItem(
                        selected = proTab == idx,
                        onClick = { proTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("pro_bottom_nav_$idx")
                    )
                }
            }
        }
    ) { innerPadding ->
        val rtlSign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
        val animEnabled = rememberAnimationsEnabled()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(
                targetState = proTab,
                transitionSpec = {
                    if (animEnabled) {
                        val dir = if (targetState > initialState) rtlSign else -rtlSign
                        (fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(tween(210, easing = FastOutSlowInEasing)) { w -> (w / 14) * dir }) togetherWith
                            (fadeOut(tween(120)) +
                                slideOutHorizontally(tween(160)) { w -> -(w / 18) * dir })
                    } else {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    }
                },
                label = "pro_tab_transition"
            ) { activeTab ->
            when (activeTab) {
                0 -> ProDashboardTab(
                    language = language,
                    isVerifiedTech = isVerifiedTech,
                    myTechProfile = myTechProfile,
                    orders = orders,
                    onToggleAvailability = onToggleAvailability,
                    onJumpToOrdersFilter = { idx ->
                        ordersFilterIdx = idx
                        proTab = 1
                    },
                    onJumpToSchedule = { proTab = 2 }
                )
                1 -> ProOrdersTab(
                    language = language,
                    isAdmin = isAdmin,
                    orders = orders,
                    busyOrderIds = busyOrderIds,
                    filterIdx = ordersFilterIdx,
                    onSelectFilter = { ordersFilterIdx = it },
                    onOpenDetail = { detailOrder = it },
                    onAccept = { o -> onAcceptOrder(o) },
                    onStartDiagnosis = { o ->
                        onUpdateOrderTech(o, "diagnosing", o.diagnosisNotes, o.usedParts, null, null, o.etaText, null, null, "بدء التشخيص المجاني")
                    },
                    onOpenQuoteBuilder = { quoteOrder = it },
                    onStartRepair = { o ->
                        onUpdateOrderTech(o, "in_progress", o.diagnosisNotes, o.usedParts, null, null, o.etaText, null, null, "بدء الإصلاح بعد الموافقة")
                    },
                    onMarkDone = { o ->
                        onUpdateOrderTech(o, "done", o.diagnosisNotes, o.usedParts, null, null, o.etaText, null, null, "إكمال الصيانة")
                    },
                    onOpenRefuse = { refuseOrder = it },
                    onOpenProposeSlot = { proposeSlotOrder = it },
                    onConfirmPaid = { confirmPaidOrder = it },
                    onShareGps = { target ->
                        if (HardwareHelpers.hasLocationPermission(context)) {
                            scope.launch {
                                val coords = HardwareHelpers.getCurrentLocation(context)
                                if (coords != null) {
                                    onUpdateOrderTech(target, target.status, target.diagnosisNotes, target.usedParts, null, null, target.etaText, coords.first, coords.second, "تحديث الموقع الجغرافي الحقيقي")
                                }
                            }
                        } else {
                            pendingGpsOrder = target
                            locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                        }
                    },
                    onOpenChat = { chatOrder = it },
                    onOpenInvoice = { invoiceOrder = it }
                )
                2 -> ProScheduleTab(
                    language = language,
                    isAdmin = isAdmin,
                    orders = orders,
                    bookedSlots = bookedSlots,
                    onProposeReschedule = { proposeSlotOrder = it },
                    onReleaseSlot = onReleaseSlot
                )
                3 -> ProClientsTab(
                    language = language,
                    orders = orders
                )
                else -> ProMoreTab(
                    language = language,
                    isAdmin = isAdmin,
                    orders = orders,
                    inventory = inventory,
                    reviews = reviews,
                    onOpenInvoice = { invoiceOrder = it },
                    onOpenAdminTab = onOpenAdminDashboard,
                    onExitToClientMode = onExitToClientMode
                )
            }
            }
        }
    }

    quoteOrder?.let { target ->
        ItemizedQuoteBuilderDialog(
            language = language,
            order = target,
            inventory = inventory,
            onSendQuote = { total, notes, usedPartsSummary ->
                onUpdateOrderTech(
                    target, "quote_pending", target.diagnosisNotes,
                    usedPartsSummary.ifBlank { target.usedParts },
                    total, notes, target.etaText, null, null,
                    "إرسال عرض سعر مفصل ($total دج) للموافقة"
                )
                quoteOrder = null
            },
            onDismiss = { quoteOrder = null }
        )
    }

    detailOrder?.let { selected ->
        val latest = orders.firstOrNull { it.id == selected.id } ?: selected
        ProOrderDetailSheet(
            language = language,
            order = latest,
            isAdmin = isAdmin,
            isBusy = latest.id in busyOrderIds,
            onCall = { HardwareHelpers.dialPhone(context, latest.customerPhone) },
            onWhatsApp = {
                HardwareHelpers.openWhatsAppToPhone(
                    context,
                    latest.customerPhone,
                    "مرحباً ${latest.customerName}، معك ياسين (YACINE LDF PRO) بخصوص طلبك #${latest.orderNumber} (${latest.deviceType})."
                )
            },
            onChat = { chatOrder = latest },
            onOpenInvoice = { invoiceOrder = latest },
            onPrintReport = { PdfInvoiceGenerator.printInterventionReport(context, latest) },
            onShareReport = { PdfInvoiceGenerator.shareInterventionReport(context, latest) },
            onAccept = { onAcceptOrder(latest) },
            onRefuse = { detailOrder = null; refuseOrder = latest },
            onProposeSlot = { detailOrder = null; proposeSlotOrder = latest },
            onStartDiagnosis = {
                onUpdateOrderTech(latest, "diagnosing", latest.diagnosisNotes, latest.usedParts, null, null, latest.etaText, null, null, "بدء التشخيص المجاني")
            },
            onOpenQuoteBuilder = { detailOrder = null; quoteOrder = latest },
            onStartRepair = {
                onUpdateOrderTech(latest, "in_progress", latest.diagnosisNotes, latest.usedParts, null, null, latest.etaText, null, null, "بدء الإصلاح بعد الموافقة")
            },
            onMarkDone = {
                onUpdateOrderTech(latest, "done", latest.diagnosisNotes, latest.usedParts, null, null, latest.etaText, null, null, "إكمال الصيانة")
            },
            onConfirmPaid = { detailOrder = null; confirmPaidOrder = latest },
            onDismiss = { detailOrder = null }
        )
    }

    refuseOrder?.let { target ->
        RefuseOrderDialog(
            language = language,
            order = target,
            onConfirmRefuse = { reason ->
                onRefuseOrder(target, reason)
                onSendChat?.invoke(target.id, target.userId, "نعتذر، تم رفض الطلب ${target.orderNumber}. السبب: $reason")
                refuseOrder = null
            },
            onDismiss = { refuseOrder = null }
        )
    }

    proposeSlotOrder?.let { target ->
        ProposeSlotDialog(
            language = language,
            order = target,
            bookedSlots = bookedSlots,
            isAdmin = isAdmin,
            onConfirm = { newDate, newSlot, note ->
                onProposeSlot(target, newDate, newSlot, note)
                val chatText = buildString {
                    append("اقتراح موعد بديل للطلب ${target.orderNumber}: $newDate ($newSlot)")
                    if (note.isNotBlank()) append(" — $note")
                }
                onSendChat?.invoke(target.id, target.userId, chatText)
                proposeSlotOrder = null
            },
            onDismiss = { proposeSlotOrder = null }
        )
    }

    confirmPaidOrder?.let { target ->
        val amount = UiMappers.billedAmountDzd(target)
        val unapprovedNote = if (target.quoteStatus != "approved" && target.finalPriceDzd == 0L)
            AppStrings.tr(language, "\nتنبيه: لا يوجد عرض سعر معتمد من العميل بعد.", "\nAttention : aucun devis approuvé par le client.")
        else ""
        ConfirmActionDialog(
            title = AppStrings.tr(language, "تأكيد استلام الدفع", "Confirmer le paiement"),
            body = AppStrings.tr(
                language,
                "هل تؤكد استلام المبلغ نقداً للطلب ${target.orderNumber} (${amount} دج)؟$unapprovedNote",
                "Confirmez-vous l'encaissement réel pour ${target.orderNumber} ($amount DZD) ?$unapprovedNote"
            ),
            confirmLabel = AppStrings.tr(language, "نعم، تم الاستلام", "Oui, payé"),
            dismissLabel = AppStrings.tr(language, "إلغاء", "Annuler"),
            onConfirm = {
                onAdminRescheduleOrPay(target, target.status, null, null, true, amount, "تأكيد استلام الدفع ($amount دج)")
                confirmPaidOrder = null
            },
            onDismiss = { confirmPaidOrder = null }
        )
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

    invoiceOrder?.let { target ->
        InvoiceQrDialog(
            order = target,
            onPrint = { PdfInvoiceGenerator.printInvoice(context, target) },
            onShare = { PdfInvoiceGenerator.shareInvoiceSummary(context, target) },
            onPrintReport = { PdfInvoiceGenerator.printInterventionReport(context, target) },
            onShareReport = { PdfInvoiceGenerator.shareInterventionReport(context, target) },
            onDismiss = { invoiceOrder = null }
        )
    }
}

@Composable
private fun ProDashboardTab(
    language: String,
    isVerifiedTech: Boolean,
    myTechProfile: TechnicianProfile?,
    orders: List<ServiceOrder>,
    onToggleAvailability: (Boolean) -> Unit,
    onJumpToOrdersFilter: (Int) -> Unit,
    onJumpToSchedule: () -> Unit
) {
    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time) }
    val newCount = remember(orders) { orders.count { it.status == "pending" } }
    val acceptedCount = remember(orders) { orders.count { it.status == "accepted" } }
    val rejectedCount = remember(orders) { orders.count { it.status == "rejected" } }
    val confirmedTodayCount = remember(orders, todayStr) { orders.count { it.scheduledDate == todayStr && it.status !in listOf("cancelled", "rejected") } }
    val quotePendingCount = remember(orders) { orders.count { it.status == "quote_pending" || (it.quoteStatus == "pending" && it.quoteAmountDzd > 0L) } }
    val inProgressCount = remember(orders) { orders.count { it.status in listOf("diagnosing", "onway", "in_progress") } }
    val doneCount = remember(orders) { orders.count { it.status == "done" } }
    val collectedDzd = remember(orders) { orders.filter { it.paid }.sumOf { UiMappers.billedAmountDzd(it) } }
    val upcoming = remember(orders) {
        orders
            .filter { it.status in listOf("pending", "accepted", "diagnosing", "onway", "in_progress", "quote_pending") }
            .sortedBy { "${it.scheduledDate} ${it.timeSlot}" }
            .take(4)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isVerifiedTech && myTechProfile != null) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (myTechProfile.available) SuccessGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (myTechProfile.available) SuccessGreen else MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (myTechProfile.available) AppStrings.tr(language, "حالتك الآن: متاح للاستقبال", "Statut : Disponible")
                                else AppStrings.tr(language, "حالتك الآن: غير متاح", "Statut : Indisponible"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                AppStrings.tr(language, "ينعكس مباشرة على صفحة العملاء", "Visible immédiatement côté client"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = myTechProfile.available, onCheckedChange = onToggleAvailability)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(colors = listOf(BrandBlueDeep, BrandBluePrimary)))
                        .drawBehind {
                            drawCircle(
                                color = BrandGold.copy(alpha = 0.16f),
                                radius = size.minDimension * 0.9f,
                                center = Offset(size.width * 0.92f, size.height * 0.18f),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_yacine_uniform),
                            contentDescription = "Yacine",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, BrandGold.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                AppStrings.tr(language, "مرحباً ياسين", "Bonjour Yacine"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                AppStrings.tr(language, "لوحة تحكم مباشرة من Firestore • تندوف", "Tableau de bord temps réel • Tindouf"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.84f)
                            )
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricKpiTile(AppStrings.tr(language, "طلبات جديدة", "Nouvelles"), "$newCount", BrandBluePrimary, Icons.Default.ReceiptLong, Modifier.weight(1f)) { onJumpToOrdersFilter(1) }
                MetricKpiTile(AppStrings.tr(language, "طلبات مقبولة", "Acceptées"), "$acceptedCount", BrandBluePrimary, Icons.Default.EventAvailable, Modifier.weight(1f)) { onJumpToOrdersFilter(2) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricKpiTile(AppStrings.tr(language, "مرفوضة", "Refusées"), "$rejectedCount", EmergencyRed, Icons.Default.Delete, Modifier.weight(1f)) { onJumpToOrdersFilter(3) }
                MetricKpiTile(AppStrings.tr(language, "مواعيد اليوم المؤكدة", "RDV aujourd'hui"), "$confirmedTodayCount", BrandGold, Icons.Default.Today, Modifier.weight(1f)) { onJumpToSchedule() }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricKpiTile(AppStrings.tr(language, "قيد التنفيذ", "En cours"), "$inProgressCount", BrandBluePrimary, Icons.Default.Build, Modifier.weight(1f)) { onJumpToOrdersFilter(4) }
                MetricKpiTile(AppStrings.tr(language, "عروض سعر معلقة", "Devis en attente"), "$quotePendingCount", WarningAmber, Icons.Default.RequestQuote, Modifier.weight(1f)) { onJumpToOrdersFilter(5) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricKpiTile(AppStrings.tr(language, "تدخلات مكتملة", "Terminées"), "$doneCount", SuccessGreen, Icons.Default.CheckCircle, Modifier.weight(1f)) { onJumpToOrdersFilter(6) }
                MetricKpiTile(AppStrings.tr(language, "السجل الكامل", "Historique"), "${orders.size}", BrandBlueDeep, Icons.Default.Payments, Modifier.weight(1f)) { onJumpToOrdersFilter(0) }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SuccessGreen.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        AppStrings.tr(language, "إجمالي المحصّل المؤكد", "Total encaissé confirmé"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "$collectedDzd دج",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = SuccessGreen
                    )
                }
            }
        }
        if (upcoming.isNotEmpty()) {
            item {
                com.example.core.ui.SectionHeaderRow(
                    title = AppStrings.tr(language, "التدخلات القادمة والمنتظرة", "Interventions à venir"),
                    trailingLabel = AppStrings.tr(language, "الكل", "Tout"),
                    onTrailingClick = { onJumpToOrdersFilter(0) },
                    showGoldAccent = true
                )
            }
            items(upcoming, key = { "dash_${it.id}" }) { ord ->
                val interactionSource = remember { MutableInteractionSource() }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(interactionSource)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple()) { onJumpToOrdersFilter(0) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = UiMappers.deviceTypeImageRes(ord.deviceType)),
                            contentDescription = ord.deviceType,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(com.example.ui.theme.CategoryTileBackdrop)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "${ord.orderNumber} • ${ord.customerName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${ord.deviceType} • ${ord.scheduledDate} (${ord.timeSlot})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        StatusBadge(status = ord.status, language = language)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { onJumpToOrdersFilter(1) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Text(AppStrings.tr(language, "معالجة الطلبات", "Gérer demandes"), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onJumpToSchedule, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Text(AppStrings.tr(language, "عرض المواعيد", "Voir agenda"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ProOrdersTab(
    language: String,
    isAdmin: Boolean,
    orders: List<ServiceOrder>,
    busyOrderIds: Set<String>,
    filterIdx: Int,
    onSelectFilter: (Int) -> Unit,
    onOpenDetail: (ServiceOrder) -> Unit,
    onAccept: (ServiceOrder) -> Unit,
    onStartDiagnosis: (ServiceOrder) -> Unit,
    onOpenQuoteBuilder: (ServiceOrder) -> Unit,
    onStartRepair: (ServiceOrder) -> Unit,
    onMarkDone: (ServiceOrder) -> Unit,
    onOpenRefuse: (ServiceOrder) -> Unit,
    onOpenProposeSlot: (ServiceOrder) -> Unit,
    onConfirmPaid: (ServiceOrder) -> Unit,
    onShareGps: (ServiceOrder) -> Unit,
    onOpenChat: (ServiceOrder) -> Unit,
    onOpenInvoice: (ServiceOrder) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(orders, filterIdx, searchQuery) {
        val byStatus = when (filterIdx) {
            1 -> orders.filter { it.status == "pending" }
            2 -> orders.filter { it.status == "accepted" }
            3 -> orders.filter { it.status == "rejected" }
            4 -> orders.filter { it.status in listOf("diagnosing", "onway", "in_progress") }
            5 -> orders.filter { it.status == "quote_pending" || it.quoteStatus == "pending" }
            6 -> orders.filter { it.status == "done" }
            7 -> orders.filter { it.status == "cancelled" }
            else -> orders
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byStatus
        else byStatus.filter {
            it.orderNumber.lowercase().contains(q) ||
                it.customerName.lowercase().contains(q) ||
                it.customerPhone.contains(q) ||
                it.deviceType.lowercase().contains(q) ||
                it.brand.lowercase().contains(q) ||
                it.faultTitle.lowercase().contains(q) ||
                it.commune.lowercase().contains(q) ||
                it.address.lowercase().contains(q) ||
                UiMappers.statusLabel(it.status, language).lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(AppStrings.tr(language, "بحث برقم الطلب أو العميل أو الهاتف أو الجهاز...", "Rechercher n°, client, tél ou appareil...")) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BrandBluePrimary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = AppStrings.tr(language, "مسح", "Effacer"))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pro_orders_search_input")
            )
        }
        item {
            val labels = listOf(
                AppStrings.tr(language, "الكل (${orders.size})", "Tout (${orders.size})"),
                AppStrings.tr(language, "جديدة", "Nouvelles"),
                AppStrings.tr(language, "مقبولة", "Acceptées"),
                AppStrings.tr(language, "مرفوضة", "Refusées"),
                AppStrings.tr(language, "قيد التنفيذ", "En cours"),
                AppStrings.tr(language, "عروض سعر", "Devis"),
                AppStrings.tr(language, "مكتملة", "Terminées"),
                AppStrings.tr(language, "ملغاة", "Annulées")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(labels.size) { idx ->
                    FilterChip(selected = filterIdx == idx, onClick = { onSelectFilter(idx) }, label = { Text(labels[idx]) })
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Engineering,
                    title = AppStrings.tr(language, "لا توجد طلبات في هذا القسم", "Aucune demande ici"),
                    subtitle = AppStrings.tr(language, "تظهر هنا الطلبات المسندة إليك مباشرة من الخادم.", "Les demandes assignées apparaîtront ici.")
                )
            }
        } else {
            items(filtered, key = { it.id }) { order ->
                val isBusy = order.id in busyOrderIds
                val cardInteraction = remember { MutableInteractionSource() }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(cardInteraction)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(interactionSource = cardInteraction, indication = androidx.compose.material3.ripple()) { onOpenDetail(order) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = UiMappers.deviceTypeImageRes(order.deviceType)),
                                contentDescription = order.deviceType,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(com.example.ui.theme.CategoryTileBackdrop)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "#${order.orderNumber} • ${order.customerName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${order.deviceType} (${order.brand}) • ${order.faultTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            StatusBadge(status = order.status, language = language)
                        }
                        if (order.description.isNotBlank()) {
                            Text(order.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${order.commune} - ${order.address}", style = MaterialTheme.typography.bodySmall)
                        Text("${order.scheduledDate} • ${order.timeSlot}", style = MaterialTheme.typography.labelLarge, color = BrandBluePrimary)

                        if (order.quoteAmountDzd > 0L) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (order.quoteStatus == "approved") SuccessGreen.copy(alpha = 0.12f) else WarningAmber.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        "${AppStrings.tr(language, "عرض السعر", "Devis")}: ${order.quoteAmountDzd} دج • ${
                                            when (order.quoteStatus) {
                                                "approved" -> AppStrings.tr(language, "موافق عليه من العميل ✓", "Approuvé ✓")
                                                "rejected" -> AppStrings.tr(language, "مرفوض", "Refusé")
                                                else -> AppStrings.tr(language, "بانتظار موافقة العميل", "En attente d'accord")
                                            }
                                        }",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!order.quoteNotes.isNullOrBlank()) {
                                        Text(order.quoteNotes!!, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        // Direct contact & GPS row
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                OutlinedButton(onClick = { HardwareHelpers.dialPhone(context, order.customerPhone) }, shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(order.customerPhone.ifBlank { "اتصال" })
                                }
                            }
                            item {
                                OutlinedButton(
                                    onClick = { HardwareHelpers.openWhatsAppToPhone(context, order.customerPhone, "مرحباً ${order.customerName}، معك ياسين (YACINE LDF PRO) بخصوص طلبك #${order.orderNumber}.") },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("واتساب") }
                            }
                            item {
                                OutlinedButton(onClick = { onOpenChat(order) }, shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(AppStrings.tr(language, "دردشة", "Chat"))
                                }
                            }
                            item {
                                OutlinedButton(onClick = { onShareGps(order) }, shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("GPS")
                                }
                            }
                            item {
                                OutlinedButton(onClick = { onOpenInvoice(order) }, shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(AppStrings.tr(language, "فاتورة", "Facture"))
                                }
                            }
                        }

                        // Workflow Actions (Strict: no paid repair before quote approval!)
                        if (order.status !in listOf("done", "cancelled", "rejected")) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (order.status == "pending") {
                                    item {
                                        Button(enabled = !isBusy, onClick = { onAccept(order) }, shape = RoundedCornerShape(10.dp)) {
                                            Text(AppStrings.tr(language, if (isBusy) "جاري..." else "قبول الطلب", if (isBusy) "..." else "Accepter"), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    item {
                                        OutlinedButton(enabled = !isBusy, onClick = { onOpenProposeSlot(order) }, shape = RoundedCornerShape(10.dp)) {
                                            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(AppStrings.tr(language, "موعد بديل", "Autre créneau"))
                                        }
                                    }
                                    item {
                                        OutlinedButton(
                                            enabled = !isBusy,
                                            onClick = { onOpenRefuse(order) },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                                            shape = RoundedCornerShape(10.dp)
                                        ) { Text(AppStrings.tr(language, "رفض بسبب", "Refuser")) }
                                    }
                                }
                                if (order.status in listOf("accepted", "onway")) {
                                    item {
                                        Button(enabled = !isBusy, onClick = { onStartDiagnosis(order) }, shape = RoundedCornerShape(10.dp)) {
                                            Text(AppStrings.tr(language, "بدء التشخيص", "Diagnostiquer"), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    item {
                                        OutlinedButton(enabled = !isBusy, onClick = { onOpenProposeSlot(order) }, shape = RoundedCornerShape(10.dp)) {
                                            Text(AppStrings.tr(language, "تعديل الموعد", "Replanifier"))
                                        }
                                    }
                                }
                                if (order.status in listOf("accepted", "diagnosing", "quote_pending")) {
                                    item {
                                        Button(
                                            enabled = !isBusy,
                                            onClick = { onOpenQuoteBuilder(order) },
                                            colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Default.RequestQuote, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(AppStrings.tr(language, "إعداد عرض سعر", "Créer devis"), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                if (order.quoteStatus == "approved" && order.status != "in_progress") {
                                    item {
                                        Button(
                                            enabled = !isBusy,
                                            onClick = { onStartRepair(order) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(AppStrings.tr(language, "بدء الإصلاح", "Réparer"), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                if (order.status == "in_progress") {
                                    item {
                                        Button(
                                            enabled = !isBusy,
                                            onClick = { onMarkDone(order) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(AppStrings.tr(language, "إنهاء المهمة", "Terminer"), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            if (order.quoteStatus != "approved" && order.status == "diagnosing") {
                                Text(
                                    AppStrings.tr(
                                        language,
                                        "ملاحظة: لا يبدأ الإصلاح المدفوع قبل موافقة العميل على عرض السعر.",
                                        "Note : aucune réparation payante avant l'accord client sur le devis."
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (order.status == "done") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (order.paid) AppStrings.tr(language, "الدفع مؤكد ✓", "Paiement confirmé ✓")
                                    else AppStrings.tr(language, "بانتظار تأكيد الدفع", "Paiement en attente"),
                                    color = if (order.paid) SuccessGreen else WarningAmber,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                if (isAdmin && !order.paid) {
                                    Button(
                                        onClick = { onConfirmPaid(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(AppStrings.tr(language, "تأكيد التحصيل", "Confirmer paiement"))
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
private fun ProScheduleTab(
    language: String,
    isAdmin: Boolean,
    orders: List<ServiceOrder>,
    bookedSlots: List<BookedSlot>,
    onProposeReschedule: (ServiceOrder) -> Unit,
    onReleaseSlot: (String) -> Unit
) {
    var weeklyMode by remember { mutableStateOf(false) }
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val weekDates = remember {
        (0..6).map { offset ->
            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }.let { fmt.format(it.time) }
        }
    }
    var selectedDate by remember { mutableStateOf(weekDates.first()) }
    val activeOrders = remember(orders) { orders.filter { it.status !in listOf("cancelled", "rejected") } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !weeklyMode, onClick = { weeklyMode = false }, label = { Text(AppStrings.tr(language, "عرض يومي", "Vue jour")) })
                FilterChip(selected = weeklyMode, onClick = { weeklyMode = true }, label = { Text(AppStrings.tr(language, "عرض أسبوعي", "Vue semaine")) })
            }
        }

        if (!weeklyMode) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(weekDates) { d ->
                        val count = activeOrders.count { it.scheduledDate == d }
                        FilterChip(
                            selected = selectedDate == d,
                            onClick = { selectedDate = d },
                            label = { Text(if (count > 0) "$d ($count)" else d) }
                        )
                    }
                }
            }
            item {
                val bookedCount = ServiceCatalog.timeSlots.count { slot ->
                    val slotId = UiMappers.slotIdFor(selectedDate, slot)
                    bookedSlots.any { it.id == slotId } ||
                        activeOrders.any { it.scheduledDate == selectedDate && it.timeSlot == slot }
                }
                val freeCount = (ServiceCatalog.timeSlots.size - bookedCount).coerceAtLeast(0)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        AppStrings.tr(language, "حالة الفترات ليوم $selectedDate", "Créneaux du $selectedDate"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(10.dp), color = SuccessGreen.copy(alpha = 0.14f)) {
                            Text(
                                AppStrings.tr(language, "متاح: $freeCount", "Libres : $freeCount"),
                                style = MaterialTheme.typography.labelMedium,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = BrandBlueSoft) {
                            Text(
                                AppStrings.tr(language, "محجوز: $bookedCount", "Réservés : $bookedCount"),
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandBluePrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            items(ServiceCatalog.timeSlots) { slot ->
                val slotId = UiMappers.slotIdFor(selectedDate, slot)
                val bookedDoc = bookedSlots.firstOrNull { it.id == slotId }
                val matchingOrder = activeOrders.firstOrNull { it.scheduledDate == selectedDate && it.timeSlot == slot }
                val isTaken = bookedDoc != null || matchingOrder != null
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isTaken) BrandBlueSoft else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isTaken) BrandBluePrimary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(slot, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, color = if (isTaken) BrandBluePrimary else MaterialTheme.colorScheme.onSurface)
                            if (matchingOrder != null) {
                                Text("${matchingOrder.customerName} • ${matchingOrder.deviceType}", style = MaterialTheme.typography.bodySmall)
                                Text(UiMappers.statusLabel(matchingOrder.status, language), style = MaterialTheme.typography.labelSmall, color = UiMappers.statusColor(matchingOrder.status))
                            } else if (bookedDoc != null) {
                                Text(AppStrings.tr(language, "محجوز على الخادم (منع الحجز المزدوج)", "Créneau verrouillé serveur"), style = MaterialTheme.typography.bodySmall, color = WarningAmber)
                            } else {
                                Text(AppStrings.tr(language, "متاح للحجز", "Disponible"), style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                            }
                        }
                        if (matchingOrder != null) {
                            TextButton(onClick = { onProposeReschedule(matchingOrder) }) {
                                Text(AppStrings.tr(language, "تعديل", "Déplacer"))
                            }
                        }
                        if (isAdmin && bookedDoc != null) {
                            IconButton(onClick = { onReleaseSlot(bookedDoc.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "تحرير الموعد", tint = EmergencyRed)
                            }
                        }
                    }
                }
            }
        } else {
            items(weekDates) { day ->
                val dayOrders = activeOrders.filter { it.scheduledDate == day }
                val dayLocks = bookedSlots.count { it.scheduledDate == day }
                val dayInteraction = remember { MutableInteractionSource() }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(dayInteraction)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(interactionSource = dayInteraction, indication = androidx.compose.material3.ripple()) {
                            selectedDate = day
                            weeklyMode = false
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(day, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                            Text(
                                "${dayOrders.size} ${AppStrings.tr(language, "موعد", "RDV")} • $dayLocks ${AppStrings.tr(language, "محجوز", "verrouillés")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandBluePrimary
                            )
                        }
                        if (dayOrders.isEmpty()) {
                            Text(AppStrings.tr(language, "لا توجد مواعيد مسجلة", "Aucun rendez-vous"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            dayOrders.forEach { o ->
                                Text("• ${o.timeSlot}: ${o.customerName} — ${o.deviceType}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProClientsTab(
    language: String,
    orders: List<ServiceOrder>
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }

    val clients = remember(orders) {
        orders.groupBy { it.userId.ifBlank { it.customerPhone } }
            .map { (key, list) ->
                val latest = list.first()
                AuthorizedClientSummary(
                    userId = key,
                    name = latest.customerName.ifBlank { "عميل" },
                    phone = latest.customerPhone,
                    address = listOf(latest.commune, latest.address).filter { it.isNotBlank() }.joinToString(" - "),
                    totalOrders = list.size,
                    activeOrders = list.count { it.status !in listOf("done", "cancelled", "rejected") },
                    doneOrders = list.count { it.status == "done" },
                    billedDzd = list.filter { it.status == "done" }.sumOf { UiMappers.billedAmountDzd(it) },
                    paidDzd = list.filter { it.paid }.sumOf { UiMappers.billedAmountDzd(it) }
                )
            }
            .sortedByDescending { it.totalOrders }
    }

    val filtered = remember(clients, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) clients
        else clients.filter { it.name.lowercase().contains(q) || it.phone.contains(q) || it.address.lowercase().contains(q) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(AppStrings.tr(language, "بحث بالاسم أو الهاتف أو الحي...", "Rechercher client...")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Text(
                AppStrings.tr(
                    language,
                    "العملاء المصرح بالوصول إليهم فقط (${filtered.size})",
                    "Clients autorisés uniquement (${filtered.size})"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.People,
                    title = AppStrings.tr(language, "لا توجد ملفات عملاء متاحة", "Aucun client"),
                    subtitle = AppStrings.tr(language, "تُبنى هذه القائمة حصرياً من الطلبات المسندة إليك.", "Liste générée uniquement depuis vos interventions autorisées.")
                )
            }
        } else {
            items(filtered, key = { it.userId }) { c ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = CircleShape, color = BrandBlueSoft, modifier = Modifier.size(40.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(c.name.take(1), fontWeight = FontWeight.Black, color = BrandBluePrimary)
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black)
                                Text(c.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Text(
                            AppStrings.tr(
                                language,
                                "${c.totalOrders} طلب • ${c.doneOrders} مكتملة • مفوتر ${c.billedDzd} دج • مدفوع ${c.paidDzd} دج",
                                "${c.totalOrders} dem. • ${c.doneOrders} term. • fact. ${c.billedDzd} • payé ${c.paidDzd} DZD"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandBluePrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { HardwareHelpers.dialPhone(context, c.phone) }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(c.phone)
                            }
                            OutlinedButton(
                                onClick = { HardwareHelpers.openWhatsAppToPhone(context, c.phone, "السلام عليكم ${c.name}، معك ياسين من YACINE LDF PRO.") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("واتساب") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProMoreTab(
    language: String,
    isAdmin: Boolean,
    orders: List<ServiceOrder>,
    inventory: List<InventoryPart>,
    reviews: List<ServiceReview>,
    onOpenInvoice: (ServiceOrder) -> Unit,
    onOpenAdminTab: (Int) -> Unit,
    onExitToClientMode: () -> Unit
) {
    val quotedOrDone = remember(orders) { orders.filter { it.quoteAmountDzd > 0L || it.status == "done" } }
    val lowStockCount = remember(inventory) { inventory.count { it.quantity <= it.minAlertQty } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ProPeriodReportsSection(language = language, orders = orders)
        }

        // Inventory Shortcut Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Inventory, contentDescription = null, tint = BrandBluePrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(AppStrings.tr(language, "مخزون قطع الغيار", "Stock pièces détachées"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        if (isAdmin) {
                            TextButton(onClick = { onOpenAdminTab(4) }) {
                                Text(AppStrings.tr(language, "إدارة", "Gérer"))
                            }
                        }
                    }
                    if (isAdmin) {
                        Text(
                            AppStrings.tr(
                                language,
                                "إجمالي القطع المسجلة: ${inventory.size} • تنبيه نفاد: $lowStockCount",
                                "Références : ${inventory.size} • Stock bas : $lowStockCount"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (lowStockCount > 0) EmergencyRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            AppStrings.tr(language, "إدارة المخزون والأسعار متاحة للإدارة فقط.", "Gestion du stock réservée à l'administrateur."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recent Quotes & Invoices
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(AppStrings.tr(language, "العروض والفواتير (${quotedOrDone.size})", "Devis & factures (${quotedOrDone.size})"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (quotedOrDone.isEmpty()) {
                        Text(AppStrings.tr(language, "لا توجد فواتير أو عروض سعر بعد.", "Aucun devis ou facture."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        quotedOrDone.take(6).forEach { o ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenInvoice(o) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("#${o.orderNumber} • ${o.customerName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text("${UiMappers.billedAmountDzd(o)} دج • ${if (o.paid) "مدفوع" else "غير مدفوع"}", style = MaterialTheme.typography.labelSmall, color = if (o.paid) SuccessGreen else WarningAmber)
                                }
                                Icon(Icons.Default.QrCode2, contentDescription = "فاتورة", tint = BrandBluePrimary)
                            }
                        }
                    }
                }
            }
        }

        // Reviews moderation shortcut
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = BrandGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(AppStrings.tr(language, "التقييمات والردود (${reviews.size})", "Avis & réponses (${reviews.size})"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(AppStrings.tr(language, "الردود الرسمية متاحة من لوحة الإدارة", "Modération depuis l'admin"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (isAdmin) {
                        TextButton(onClick = { onOpenAdminTab(6) }) {
                            Text(AppStrings.tr(language, "فتح", "Ouvrir"))
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Button(
                    onClick = { onOpenAdminTab(0) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(AppStrings.tr(language, "لوحة الإدارة الكاملة وتصدير JSON", "Console Admin complète & export JSON"), fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onExitToClientMode,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(AppStrings.tr(language, "العودة إلى واجهة العميل", "Revenir à l'interface client"), fontWeight = FontWeight.Bold)
            }
        }
    }
}
