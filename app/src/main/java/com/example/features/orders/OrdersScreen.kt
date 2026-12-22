package com.example.features.orders

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.RequestQuote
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.PdfInvoiceGenerator
import com.example.core.UiMappers
import com.example.data.local.PendingOrderEntity
import com.example.domain.OrderMessage
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceOrder
import com.example.features.auth.GoogleSignInCard
import com.example.features.home.QrMatrixView
import com.example.core.ui.pressScale
import com.example.core.ui.rememberAnimationsEnabled
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Écran 9 — Mes demandes
 */
@Composable
fun OrdersScreen(
    language: String,
    isSignedIn: Boolean,
    orders: List<ServiceOrder>,
    pendingDrafts: List<PendingOrderEntity>,
    reviewedOrderIds: Set<String> = emptySet(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: (() -> Unit)? = null,
    onReauth: (() -> Unit)? = null,
    onSignedIn: () -> Unit,
    onSyncPending: () -> Unit,
    onOpenTracking: (ServiceOrder) -> Unit,
    onRespondQuote: (ServiceOrder, Boolean) -> Unit,
    onConfirmProposedSlot: ((ServiceOrder) -> Unit)? = null,
    onCancelOrder: (ServiceOrder) -> Unit,
    onRescheduleOrder: (ServiceOrder, String, String, String?) -> Unit,
    onRequestWarrantyOrder: (ServiceOrder) -> Unit,
    onSubmitDetailedReview: (ServiceOrder, Long, Long, Long, Long, Long, String) -> Unit,
    observeChat: ((String, String) -> Flow<List<OrderMessage>>)?,
    onSendChat: ((String, String, String) -> Unit)?,
    onOpenLoginScreen: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var cancelTargetOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var chatTargetOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var rescheduleTarget by remember { mutableStateOf<ServiceOrder?>(null) }
    var reviewTarget by remember { mutableStateOf<ServiceOrder?>(null) }
    var qrInvoiceTarget by remember { mutableStateOf<ServiceOrder?>(null) }

    val filtered = remember(selectedTab, searchQuery, orders) {
        val byTab = when (selectedTab) {
            1 -> orders.filter { it.status == "pending" }
            2 -> orders.filter { it.status in listOf("accepted", "diagnosing", "onway", "in_progress") }
            3 -> orders.filter { it.quoteStatus == "pending" && it.quoteAmountDzd > 0L || it.status == "quote_pending" }
            4 -> orders.filter { it.status == "done" }
            5 -> orders.filter { it.status in listOf("cancelled", "rejected") }
            else -> orders
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byTab
        else byTab.filter {
            it.orderNumber.lowercase().contains(q) ||
                it.deviceType.lowercase().contains(q) ||
                it.brand.lowercase().contains(q) ||
                it.faultTitle.lowercase().contains(q) ||
                UiMappers.statusLabel(it.status, language).lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isSignedIn) {
            item {
                GoogleSignInCard(
                    language = language,
                    onSignedIn = onSignedIn,
                    onOpenLoginScreen = onOpenLoginScreen
                )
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
                                AppStrings.tr(language, "مسودات محلية بانتظار المزامنة (${pendingDrafts.size})", "Brouillons hors-ligne (${pendingDrafts.size})"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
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
                                Text(AppStrings.tr(language, "مزامنة", "Sync"))
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(AppStrings.tr(language, "بحث برقم الطلب أو الجهاز أو العطل...", "Rechercher n°, appareil ou panne...")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("orders_search_input")
            )
        }

        item {
            val quoteCount = orders.count { it.quoteStatus == "pending" && it.quoteAmountDzd > 0L || it.status == "quote_pending" }
            val tabs = listOf(
                AppStrings.tr(language, "الكل", "Toutes"),
                AppStrings.tr(language, "جديدة", "Nouvelles"),
                AppStrings.tr(language, "قيد التنفيذ", "En cours"),
                AppStrings.tr(language, "بانتظار الموافقة ($quoteCount)", "Attente devis ($quoteCount)"),
                AppStrings.tr(language, "مكتملة", "Terminées"),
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

        if (selectedTab == 6) {
            item { MonthlyOrdersCalendarCard(orders = orders) }
        } else if (isLoading && orders.isEmpty()) {
            item {
                com.example.core.ui.LoadingPlaceholderList(
                    count = 3,
                    label = AppStrings.tr(language, "جاري تحميل طلباتك من الخادم...", "Chargement de vos demandes...")
                )
            }
        } else if (!errorMessage.isNullOrBlank() && orders.isEmpty()) {
            item {
                val lowerErr = errorMessage.lowercase()
                val isSessionExpired = lowerErr.contains("unauthenticated") ||
                    lowerErr.contains("permission_denied") ||
                    lowerErr.contains("permission denied") ||
                    lowerErr.contains("expired") ||
                    lowerErr.contains("auth")
                val isOfflineErr = lowerErr.contains("unavailable") ||
                    lowerErr.contains("network") ||
                    lowerErr.contains("offline") ||
                    lowerErr.contains("host")
                if (isSessionExpired && onReauth != null) {
                    com.example.core.ui.SessionExpiredCard(
                        title = AppStrings.tr(language, "انتهت صلاحية الجلسة", "Session expirée"),
                        subtitle = AppStrings.tr(
                            language,
                            "يرجى إعادة تسجيل الدخول لعرض طلباتك وتحديث حالتها.",
                            "Veuillez vous reconnecter pour consulter vos demandes."
                        ),
                        actionLabel = AppStrings.tr(language, "تسجيل الدخول مجدداً", "Se reconnecter"),
                        onSignInAgain = onReauth
                    )
                } else {
                    com.example.core.ui.ErrorStateCard(
                        message = if (isOfflineErr) {
                            AppStrings.tr(language, "تعذر الاتصال بالخادم — تحقق من الإنترنت وحاول مجدداً.", "Connexion indisponible — vérifiez votre réseau.")
                        } else {
                            errorMessage
                        },
                        retryLabel = if (onRetry != null) AppStrings.tr(language, "إعادة المحاولة", "Réessayer") else null,
                        onRetry = onRetry,
                        isOffline = isOfflineErr
                    )
                }
            }
        } else if (filtered.isEmpty()) {
            item {
                com.example.core.ui.EmptyStateCard(
                    icon = Icons.Default.Receipt,
                    illustrationRes = com.example.R.drawable.img_empty_orders,
                    title = AppStrings.tr(language, "لا توجد طلبات في هذا القسم", "Aucune demande ici"),
                    subtitle = AppStrings.tr(
                        language,
                        "عند إرسال طلب صيانة جديد، سيظهر هنا مع رقم الطلب وتفاصيل المتابعة.",
                        "Vos demandes de maintenance apparaîtront ici avec leur suivi."
                    )
                )
            }
        } else {
            items(filtered, key = { it.id }) { order ->
                OrderSummaryCard(
                    language = language,
                    order = order,
                    alreadyReviewed = order.id in reviewedOrderIds,
                    onTrack = { onOpenTracking(order) },
                    onApproveQuote = { onRespondQuote(order, true) },
                    onRejectQuote = { onRespondQuote(order, false) },
                    onConfirmProposedSlot = onConfirmProposedSlot?.let { cb -> { cb(order) } },
                    onCancel = { cancelTargetOrder = order },
                    onReschedule = { rescheduleTarget = order },
                    onOpenChat = { chatTargetOrder = order },
                    onOpenInvoice = { qrInvoiceTarget = order },
                    onRequestWarranty = { onRequestWarrantyOrder(order) },
                    onLeaveReview = { reviewTarget = order }
                )
            }
        }
    }

    cancelTargetOrder?.let { target ->
        com.example.core.ui.ConfirmActionDialog(
            title = AppStrings.tr(language, "تأكيد إلغاء الطلب", "Confirmer l'annulation"),
            body = AppStrings.tr(
                language,
                "هل تريد بالتأكيد إلغاء الطلب ${target.orderNumber} (${target.deviceType}) وتحرير الموعد المحجوز؟",
                "Voulez-vous vraiment annuler la demande ${target.orderNumber} et libérer le créneau ?"
            ),
            confirmLabel = AppStrings.tr(language, "نعم، إلغاء الطلب", "Oui, annuler"),
            dismissLabel = AppStrings.tr(language, "تراجع", "Retour"),
            isDestructive = true,
            onConfirm = {
                val toCancel = target
                cancelTargetOrder = null
                onCancelOrder(toCancel)
            },
            onDismiss = { cancelTargetOrder = null }
        )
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
                onRescheduleOrder(rescheduleTarget!!, date, slot, notes)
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
        val target = qrInvoiceTarget!!
        InvoiceQrDialog(
            order = target,
            onPrint = { PdfInvoiceGenerator.printInvoice(context, target) },
            onShare = { PdfInvoiceGenerator.shareInvoiceSummary(context, target) },
            onPrintReport = { PdfInvoiceGenerator.printInterventionReport(context, target) },
            onShareReport = { PdfInvoiceGenerator.shareInterventionReport(context, target) },
            onDismiss = { qrInvoiceTarget = null }
        )
    }
}

/**
 * Écran 8 — Suivi de l'intervention
 * Real-time status from Firestore, step history, assigned technician info, direct contact,
 * strict owner-only quote approval, and HONEST location card (never invents technician movement).
 */
@Composable
fun InterventionTrackingScreen(
    language: String,
    order: ServiceOrder,
    observeChat: ((String, String) -> Flow<List<OrderMessage>>)?,
    onSendChat: ((String, String, String) -> Unit)?,
    onRespondQuote: (Boolean) -> Unit,
    onConfirmProposedSlot: (() -> Unit)? = null,
    onOpenInvoice: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showChat by remember { mutableStateOf(false) }

    val stages = listOf(
        "pending" to AppStrings.tr(language, "طلب جديد", "Nouvelle demande"),
        "accepted" to AppStrings.tr(language, "مقبول", "Acceptée"),
        "diagnosing" to AppStrings.tr(language, "جاري التشخيص", "Diagnostic en cours"),
        "quote_pending" to AppStrings.tr(language, "عرض سعر بانتظار الموافقة", "Devis en attente d'approbation"),
        "in_progress" to AppStrings.tr(language, "جاري الإصلاح", "Réparation en cours"),
        "done" to AppStrings.tr(language, "مكتملة", "Terminée")
    )
    val activeIdx = when (order.status) {
        "pending" -> 0
        "accepted" -> 1
        "diagnosing", "onway" -> 2
        "quote_pending" -> 3
        "in_progress" -> 4
        "done" -> 5
        else -> -1
    }

    val hasRealTechLocation = order.techLat != null && order.techLng != null && HardwareHelpers.hasLocationPermission(context)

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("tracking_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "${order.orderNumber} • ${order.deviceType}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    com.example.core.ui.StatusBadge(status = order.status, language = language)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Appliance Header Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = UiMappers.deviceTypeImageRes(order.deviceType)),
                            contentDescription = order.deviceType,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(com.example.ui.theme.CategoryTileBackdrop)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "${order.deviceType} • ${order.brand}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                order.faultTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${order.scheduledDate} • ${order.timeSlot}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandBluePrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Proposed Alternative Slot Confirmation Card (server-checked atomic lock!)
            if (!order.proposedDate.isNullOrBlank() && !order.proposedTimeSlot.isNullOrBlank() && order.status !in listOf("done", "cancelled", "rejected")) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandBlueSoft),
                        border = BorderStroke(1.5.dp, BrandBluePrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = BrandBluePrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    AppStrings.tr(language, "موعد بديل مقترح من ياسين", "Nouveau créneau proposé"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = BrandBluePrimary
                                )
                            }
                            Text(
                                "${order.proposedDate} • ${order.proposedTimeSlot}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (!order.proposedNote.isNullOrBlank()) {
                                Text(order.proposedNote!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (onConfirmProposedSlot != null) {
                                Button(
                                    onClick = onConfirmProposedSlot,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("confirm_proposed_slot_button")
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(AppStrings.tr(language, "تأكيد الموعد الجديد", "Confirmer ce créneau"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Quote Approval Card (strictly owner only, enforced by Firestore rules too!)
            if (order.quoteStatus == "pending" && order.quoteAmountDzd > 0L) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = WarningAmber.copy(alpha = 0.14f)),
                        border = BorderStroke(1.5.dp, WarningAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.RequestQuote, contentDescription = null, tint = WarningAmber)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    AppStrings.tr(language, "عرض سعر بانتظار موافقتك", "Devis en attente d'approbation"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Text(
                                "${order.quoteAmountDzd} دج",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!order.quoteNotes.isNullOrBlank()) {
                                Text(order.quoteNotes!!, style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onRespondQuote(true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("approve_quote_button")
                                ) {
                                    Text(AppStrings.tr(language, "موافقة", "Accepter"), fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onRespondQuote(false) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reject_quote_button")
                                ) {
                                    Text(AppStrings.tr(language, "رفض", "Refuser"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Connected Vertical Progress Timeline Card
            item {
                val lastUpdateTs = remember(order.statusHistory) {
                    order.statusHistory.lastOrNull()?.let { UiMappers.parseHistoryLine(it).third }.orEmpty()
                }
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                AppStrings.tr(language, "مراحل التدخل", "Étapes de l'intervention"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (lastUpdateTs.isNotBlank()) {
                                Text(
                                    lastUpdateTs,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (order.status == "cancelled" || order.status == "rejected") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmergencyRed.copy(alpha = 0.1f),
                                border = BorderStroke(0.5.dp, EmergencyRed.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        if (order.status == "rejected") {
                                            AppStrings.tr(language, "تم رفض هذا الطلب وتحرير الموعد.", "Cette demande a été refusée et le créneau libéré.")
                                        } else {
                                            AppStrings.tr(language, "تم إلغاء هذا الطلب وتحرير الموعد.", "Cette demande a été annulée.")
                                        },
                                        color = EmergencyRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (order.status == "rejected" && !order.rejectionReason.isNullOrBlank()) {
                                        Text(
                                            "${AppStrings.tr(language, "السبب", "Motif")}: ${order.rejectionReason}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        } else {
                            val animEnabled = rememberAnimationsEnabled()
                            Column {
                                stages.forEachIndexed { idx, (_, lbl) ->
                                    val reached = activeIdx >= idx
                                    val isCurrent = activeIdx == idx
                                    val isLast = idx == stages.lastIndex
                                    val dotColor by animateColorAsState(
                                        targetValue = when {
                                            isCurrent -> BrandBluePrimary
                                            reached -> SuccessGreen
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        animationSpec = tween(if (animEnabled) 260 else 0),
                                        label = "timeline_dot_$idx"
                                    )
                                    val lineColor by animateColorAsState(
                                        targetValue = if (activeIdx > idx) SuccessGreen.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline,
                                        animationSpec = tween(if (animEnabled) 260 else 0),
                                        label = "timeline_line_$idx"
                                    )
                                    Row(verticalAlignment = Alignment.Top) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isCurrent) 30.dp else 26.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (reached) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = if (isCurrent) BrandGold else Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                } else {
                                                    Text("${idx + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            if (!isLast) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(2.5.dp)
                                                        .height(22.dp)
                                                        .background(lineColor)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.padding(top = 3.dp)) {
                                            Text(
                                                lbl,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isCurrent) FontWeight.Bold else if (reached) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Honest Location / Map Card (NEVER invents movement!)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (hasRealTechLocation) Icons.Default.LocationOn else Icons.Default.LocationOff,
                                contentDescription = null,
                                tint = if (hasRealTechLocation) BrandBluePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                AppStrings.tr(language, "حالة الموقع الجغرافي", "Position du technicien"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (hasRealTechLocation) {
                            Text(
                                AppStrings.tr(
                                    language,
                                    "إحداثيات موثقة من الفني: ${"%.5f".format(order.techLat)}, ${"%.5f".format(order.techLng)}",
                                    "Coordonnées réelles : ${"%.5f".format(order.techLat)}, ${"%.5f".format(order.techLng)}"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessGreen
                            )
                            Button(
                                onClick = {
                                    HardwareHelpers.openGoogleMapsLocation(context, order.techLat!!, order.techLng!!, order.assignedTechName.ifBlank { order.orderNumber })
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.tr(language, "فتح الموقع في خرائط Google", "Ouvrir dans Google Maps"))
                            }
                        } else {
                            Text(
                                AppStrings.tr(
                                    language,
                                    "لا تتوفر بيانات موقع مباشرة حالياً (يتطلب مشاركة GPS الفعلية من الفني وتفعيل صلاحية الموقع). لا نعرض أي مسار وهمي.",
                                    "Aucune position GPS en direct disponible. Aucun déplacement fictif n'est affiché."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Assigned Technician & Direct Contact Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, com.example.ui.theme.BrandGold.copy(alpha = 0.7f)),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = com.example.R.drawable.img_yacine_uniform),
                                    contentDescription = "ياسين — YACINE LDF PRO",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    order.assignedTechName.ifBlank { AppStrings.tr(language, "YACINE LDF PRO • قيد التأكيد", "YACINE LDF PRO • En attente") },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!order.etaText.isNullOrBlank()) {
                                    Text("${AppStrings.tr(language, "الوقت المذكور", "Créneau indiqué")}: ${order.etaText}", style = MaterialTheme.typography.bodySmall, color = BrandBluePrimary)
                                } else {
                                    Text("${order.scheduledDate} • ${order.timeSlot}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { showChat = true },
                                enabled = observeChat != null && onSendChat != null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(AppStrings.tr(language, "دردشة", "Chat"))
                            }
                            OutlinedButton(onClick = { HardwareHelpers.dialYacine(context) }, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Default.Call, contentDescription = "اتصال")
                            }
                            OutlinedButton(
                                onClick = { HardwareHelpers.openWhatsApp(context, "متابعة الطلب ${order.orderNumber} (${order.deviceType})") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("واتساب", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Diagnosis & Parts (if filled by tech)
            if (!order.diagnosisNotes.isNullOrBlank() || !order.usedParts.isNullOrBlank()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.tr(language, "تقرير التشخيص والقطع", "Diagnostic & pièces"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            if (!order.diagnosisNotes.isNullOrBlank()) {
                                Text(order.diagnosisNotes!!, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (!order.usedParts.isNullOrBlank()) {
                                Text("${AppStrings.tr(language, "القطع المستبدلة", "Pièces")}: ${order.usedParts}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Real Status History Log
            if (order.statusHistory.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(AppStrings.tr(language, "سجل التحديثات", "Historique"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            order.statusHistory.reversed().forEach { raw ->
                                val (_, label, ts) = UiMappers.parseHistoryLine(raw)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("• $label", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    if (ts.isNotBlank()) {
                                        Text(ts, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onOpenInvoice,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppStrings.tr(language, "عرض فاتورة PDF / رمز QR", "Facture PDF / QR"))
                }
            }
        }
    }

    if (showChat && observeChat != null && onSendChat != null) {
        OrderChatSheet(
            order = order,
            messagesFlow = observeChat(order.id, order.userId),
            onSend = { msg -> onSendChat(order.id, order.userId, msg) },
            onDismiss = { showChat = false }
        )
    }
}

@Composable
private fun OrderSummaryCard(
    language: String,
    order: ServiceOrder,
    alreadyReviewed: Boolean,
    onTrack: () -> Unit,
    onApproveQuote: () -> Unit,
    onRejectQuote: () -> Unit,
    onConfirmProposedSlot: (() -> Unit)? = null,
    onCancel: () -> Unit,
    onReschedule: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenInvoice: () -> Unit,
    onRequestWarranty: () -> Unit,
    onLeaveReview: () -> Unit
) {
    val statusColor = UiMappers.statusColor(order.status)
    val nextStepText = remember(order, language) { UiMappers.nextStepHint(order, language) }

    val interactionSource = remember { MutableInteractionSource() }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple(), onClick = onTrack)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = UiMappers.deviceTypeImageRes(order.deviceType)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(order.orderNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BrandBluePrimary)
                        com.example.core.ui.StatusBadge(status = order.status, language = language)
                    }
                    Text("${order.deviceType} • ${order.brand}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${order.faultTitle} • ${order.scheduledDate} (${order.timeSlot})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Next Step Guidance Pill
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BrandBlueSoft.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${AppStrings.tr(language, "الخطوة التالية", "Prochaine étape")}: $nextStepText",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandBluePrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            if (!order.proposedDate.isNullOrBlank() && !order.proposedTimeSlot.isNullOrBlank() && order.status !in listOf("done", "cancelled", "rejected")) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandBlueSoft,
                    border = BorderStroke(1.dp, BrandBluePrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                AppStrings.tr(language, "موعد بديل مقترح", "Créneau proposé"),
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandBluePrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${order.proposedDate} • ${order.proposedTimeSlot}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (onConfirmProposedSlot != null) {
                            Button(
                                onClick = onConfirmProposedSlot,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(AppStrings.tr(language, "تأكيد", "Confirmer"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (order.quoteStatus == "pending" && order.quoteAmountDzd > 0L) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarningAmber.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            AppStrings.tr(language, "عرض سعر: ${order.quoteAmountDzd} دج", "Devis : ${order.quoteAmountDzd} DZD"),
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = onApproveQuote) {
                                Text(AppStrings.tr(language, "موافقة", "OK"), color = SuccessGreen, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = onRejectQuote) {
                                Text(AppStrings.tr(language, "رفض", "Non"), color = EmergencyRed)
                            }
                        }
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Button(onClick = onTrack, shape = RoundedCornerShape(10.dp)) {
                        Text(AppStrings.tr(language, "التفاصيل", "Détails"), fontWeight = FontWeight.Bold)
                    }
                }
                item {
                    OutlinedButton(onClick = onOpenChat, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.tr(language, "دردشة", "Chat"))
                    }
                }
                item {
                    OutlinedButton(onClick = onOpenInvoice, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.tr(language, "فاتورة", "Facture"))
                    }
                }
                if (order.status in listOf("pending", "accepted")) {
                    item {
                        OutlinedButton(onClick = onReschedule, shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.tr(language, "تأجيل", "Reporter"))
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onCancel,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text(AppStrings.tr(language, "إلغاء", "Annuler")) }
                    }
                }
                if (order.status == "done") {
                    item {
                        if (alreadyReviewed) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SuccessGreen.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(AppStrings.tr(language, "تم التقييم", "Avis envoyé"), style = MaterialTheme.typography.labelMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            OutlinedButton(onClick = onLeaveReview, shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(AppStrings.tr(language, "تقييم", "Avis"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyOrdersCalendarCard(orders: List<ServiceOrder>) {
    val cal = Calendar.getInstance()
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val monthPrefix = SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
    val scheduledDays = orders
        .filter { it.scheduledDate.startsWith(monthPrefix) && it.status !in listOf("cancelled", "rejected") }
        .mapNotNull { it.scheduledDate.takeLast(2).toIntOrNull() }
        .toSet()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BrandBluePrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("جدول مواعيد الشهر ($monthPrefix)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            (1..daysInMonth).chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    week.forEach { day ->
                        val hasOrder = day in scheduledDays
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (hasOrder) BrandBluePrimary else MaterialTheme.colorScheme.surfaceVariant,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderChatSheet(
    order: ServiceOrder,
    messagesFlow: Flow<List<OrderMessage>>,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val messages by messagesFlow.collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("محادثة الطلب ${order.orderNumber}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Text(
                            "لا توجد رسائل بعد. ابدأ المحادثة هنا.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(messages) { msg ->
                    val isTech = msg.senderRole == "technician"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isTech) BrandBlueSoft else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(msg.senderName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (isTech) BrandBluePrimary else MaterialTheme.colorScheme.onSurface)
                            Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("اكتب رسالتك...") },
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
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = BrandBluePrimary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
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
        confirmButton = { Button(onClick = { onConfirm(date, slot, notes.takeIf { it.isNotBlank() }) }) { Text("حفظ") } },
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
                onConfirm(avg, quality.roundToInt().toLong(), speed.roundToInt().toLong(), price.roundToInt().toLong(), clean.roundToInt().toLong(), comment.ifBlank { "خدمة احترافية ممتازة!" })
            }) { Text("إرسال") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun InvoiceQrDialog(
    order: ServiceOrder,
    onPrint: () -> Unit,
    onShare: () -> Unit,
    onPrintReport: (() -> Unit)? = null,
    onShareReport: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("فاتورة رسمية #${order.orderNumber}", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                QrMatrixView(seed = "YACINE|${order.orderNumber}|${order.customerPhone}", sizeDp = 136.dp)
                Text("الزبون: ${order.customerName}")
                Text("الجهاز: ${order.deviceType} - ${order.brand}")
                val billed = UiMappers.billedAmountDzd(order)
                val price = when {
                    order.finalPriceDzd > 0 -> "${order.finalPriceDzd} دج"
                    order.quoteStatus == "approved" && billed > 0 -> "$billed دج (موافق عليه)"
                    order.quoteAmountDzd > 0 && order.quoteStatus == "pending" -> "${order.quoteAmountDzd} دج (بانتظار الموافقة)"
                    else -> "التشخيص مجاني (0 دج)"
                }
                val payLabel = if (order.paid) "مدفوع ومؤكد" else if (order.status == "done") "بانتظار تأكيد الدفع" else "غير مدفوع بعد"
                Text("المبلغ: $price", fontWeight = FontWeight.Bold)
                Text("حالة الدفع: $payLabel", style = MaterialTheme.typography.labelLarge, color = if (order.paid) SuccessGreen else WarningAmber)
                if (onPrintReport != null || onShareReport != null) {
                    HorizontalDivider()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (onPrintReport != null) {
                            OutlinedButton(
                                onClick = onPrintReport,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تقرير PDF", maxLines = 1)
                            }
                        }
                        if (onShareReport != null) {
                            OutlinedButton(
                                onClick = onShareReport,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("مشاركة التقرير", maxLines = 1)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onPrint) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("طباعة الفاتورة")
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
