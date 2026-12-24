package com.example.features.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.example.R
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.NotificationHelper
import com.example.core.UiMappers
import com.example.core.ui.CurvedWaveDivider
import com.example.core.ui.EmptyStateCard
import com.example.core.ui.ErrorStateCard
import com.example.core.ui.GradientGoldPillButton
import com.example.core.ui.LoadingPlaceholderList
import com.example.core.ui.applianceAccentColor
import com.example.core.ui.depthLevel1
import com.example.core.ui.depthLevel2
import com.example.core.ui.depthLevel3
import com.example.core.ui.pressScale
import com.example.core.ui.rememberAnimationsEnabled
import com.example.core.ui.staggeredEntrance
import com.example.data.remote.AladhanTimings
import com.example.data.remote.OpenMeteoCurrent
import com.example.domain.FaqItem
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.ServiceOrder
import com.example.domain.UiState
import com.example.ui.theme.BannerCharcoal
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class BannerSlide(
    val titleAr: String,
    val titleFr: String,
    val subtitleAr: String,
    val subtitleFr: String,
    val ctaAr: String,
    val ctaFr: String
)

/**
 * Primary Home Dashboard matching the high-priority design direction:
 * - Tall #1565C0 royal blue header with smooth #D9931F gold-orange sweeping wave on top right
 * - Right side: menu icon, screen title, welcome line with waving-hand icon
 * - Left side: 3 round translucent buttons (notifications, help, location)
 * - Overlapping 20.dp white banner card with diagonal dark charcoal mascot panel + carousel dots
 * - Horizontal pill tabs: الخدمات • متابعة الطلبات • الفواتير • الأسئلة الشائعة
 * - 3-column appliance cut-out service grid, rich order cards with reminder/cancel/complete,
 *   real PDF invoices tab, and expandable FAQ tab.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardV2(
    language: String,
    greetName: String,
    unreadCount: Int,
    currentAddress: String,
    isDarkMode: Boolean,
    weatherState: UiState<OpenMeteoCurrent>,
    prayerState: UiState<AladhanTimings>,
    orders: List<ServiceOrder>,
    isOrdersLoading: Boolean,
    ordersErrorMessage: String?,
    onRetryOrders: (() -> Unit)?,
    onOpenNotifications: () -> Unit,
    onToggleTheme: () -> Unit,
    onChangeAddress: () -> Unit,
    onSelectServiceForBooking: (ServiceCategory) -> Unit,
    onOpenOrderTracking: (ServiceOrder) -> Unit,
    onCancelOrder: (ServiceOrder) -> Unit,
    onOpenInvoice: (ServiceOrder) -> Unit,
    onOpenTechniciansList: () -> Unit,
    onSeeAllReviews: () -> Unit,
    onOpenAccount: () -> Unit,
    onShowFeedback: (String) -> Unit,
    onAutoFillBooking: (ServiceCategory, com.example.domain.SubServiceItem?, String) -> Unit = { cat, _, _ -> onSelectServiceForBooking(cat) },
    onOpenMyDevices: () -> Unit = {},
    onOpenAiDiagnostic: () -> Unit = {},
    onOpenRewards: () -> Unit = {},
    onOpenVideos: () -> Unit = {},
    onOpenEmergency: () -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    onToggleFamilyMode: () -> Unit = { onChangeAddress() },
    appConfig: com.example.domain.AppConfig? = null,
    onOpenWhatsNew: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val animationsEnabled = rememberAnimationsEnabled()
    val scope = rememberCoroutineScope()
    var selectedSection by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showWhatIsBroken by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var pendingReminderOrder by remember { mutableStateOf<ServiceOrder?>(null) }
    var isManualRefreshing by remember { mutableStateOf(false) }
    val pullRefreshState = rememberPullToRefreshState()

    val notificationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val order = pendingReminderOrder
        pendingReminderOrder = null
        if (granted && order != null) {
            NotificationHelper.showNotification(
                context = context,
                channelId = NotificationHelper.CHANNEL_REMINDERS,
                title = AppStrings.tr(language, "تذكير بموعد الصيانة", "Rappel de rendez-vous"),
                body = AppStrings.tr(
                    language,
                    "${order.deviceType} • الموعد: ${order.scheduledDate} (${order.timeSlot})",
                    "${order.deviceType} • ${order.scheduledDate} (${order.timeSlot})"
                )
            )
            onShowFeedback(AppStrings.tr(language, "تم تفعيل تذكير الطلب بنجاح", "Rappel activé avec succès"))
        } else if (order != null) {
            onShowFeedback(
                AppStrings.tr(
                    language,
                    "موعد طلبك: ${order.scheduledDate} (${order.timeSlot})",
                    "Rendez-vous : ${order.scheduledDate} (${order.timeSlot})"
                )
            )
        }
    }

    fun triggerOrderReminder(order: ServiceOrder) {
        val hasPerm = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            NotificationHelper.showNotification(
                context = context,
                channelId = NotificationHelper.CHANNEL_REMINDERS,
                title = AppStrings.tr(language, "تذكير بموعد الصيانة", "Rappel de rendez-vous"),
                body = AppStrings.tr(
                    language,
                    "${order.deviceType} • الموعد: ${order.scheduledDate} (${order.timeSlot})",
                    "${order.deviceType} • ${order.scheduledDate} (${order.timeSlot})"
                )
            )
            onShowFeedback(AppStrings.tr(language, "تم إرسال تذكير بموعد ${order.deviceType}", "Rappel envoyé pour ${order.deviceType}"))
        } else {
            pendingReminderOrder = order
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val bannerSlides = remember(language, appConfig) {
        val remoteTitle = appConfig?.bannerTitleAr?.takeIf { it.isNotBlank() }
        val remoteOffer = appConfig?.bannerOfferAr?.takeIf { it.isNotBlank() }
        val remoteHours = appConfig?.workingHoursAr?.takeIf { it.isNotBlank() }
        listOf(
            BannerSlide(
                titleAr = remoteTitle ?: "صيانة منزلك أصبحت أسهل",
                titleFr = "L'entretien maison simplifié",
                subtitleAr = remoteOffer ?: "فنيون محترفون في تندوف • تشخيص سريع وضمان",
                subtitleFr = "Techniciens à Tindouf • Diagnostic rapide",
                ctaAr = "اطلب خدمتك",
                ctaFr = "Commander"
            ),
            BannerSlide(
                titleAr = "تشخيص مجاني داخل تندوف",
                titleFr = "Diagnostic gratuit à Tindouf",
                subtitleAr = remoteHours ?: "معاينة واضحة للأسعار وقطع غيار أصلية",
                subtitleFr = "Devis transparent et pièces d'origine",
                ctaAr = "احجز الآن",
                ctaFr = "Réserver"
            )
        )
    }

    val tabs = remember(language) {
        listOf(
            AppStrings.tr(language, "الخدمات", "Services"),
            AppStrings.tr(language, "متابعة الطلبات", "Suivi demandes"),
            AppStrings.tr(language, "الفواتير", "Factures"),
            AppStrings.tr(language, "الأسئلة الشائعة", "FAQ")
        )
    }

    val invoiceOrders = remember(orders) {
        orders.filter { UiMappers.billedAmountDzd(it) > 0L || it.quoteAmountDzd > 0L || it.status == "done" }
    }

    val completedOrders = remember(orders) { orders.filter { it.status == "done" } }
    val latestCompletedOrder = remember(completedOrders) { completedOrders.firstOrNull() }
    val bgColor = if (isDarkMode) MaterialTheme.colorScheme.background else LightBackground

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val showCollapsedHeader by remember {
        androidx.compose.runtime.derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 230
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    PullToRefreshBox(
        isRefreshing = isOrdersLoading || isManualRefreshing,
        onRefresh = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            isManualRefreshing = true
            onRetryOrders?.invoke()
            scope.launch {
                delay(700L)
                isManualRefreshing = false
            }
        },
        state = pullRefreshState,
        indicator = {
            val fraction = pullRefreshState.distanceFraction.coerceIn(0f, 1.3f)
            if (isOrdersLoading || isManualRefreshing || fraction > 0.08f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                ) {
                    MagicWasherPullRefreshBadge(
                        isRefreshing = isOrdersLoading || isManualRefreshing,
                        pullFraction = fraction
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        contentPadding = PaddingValues(bottom = 126.dp)
    ) {
        // 1. Tall royal-blue header with sweeping gold-orange wave + overlapping white banner card
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HomeWaveHeader(
                        language = language,
                        greetName = greetName,
                        unreadCount = unreadCount,
                        onMenuClick = { showMenuSheet = true },
                        onNotificationsClick = onOpenNotifications,
                        onHelpClick = { selectedSection = 3 },
                        onLocationClick = onChangeAddress
                    )
                    // White banner card overlapping the bottom edge of the blue header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 132.dp, start = 16.dp, end = 16.dp)
                            .statusBarsPadding()
                    ) {
                        val pagerState = rememberPagerState(pageCount = { bannerSlides.size })
                        LaunchedEffect(pagerState.isScrollInProgress, animationsEnabled) {
                            if (!pagerState.isScrollInProgress && animationsEnabled) {
                                delay(4800L)
                                val next = (pagerState.currentPage + 1) % bannerSlides.size
                                pagerState.animateScrollToPage(next)
                            }
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                pageSpacing = 12.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) { page ->
                                OverlappingMascotBanner(
                                    language = language,
                                    slide = bannerSlides[page],
                                    onOrderClick = {
                                        onSelectServiceForBooking(ServiceCatalog.serviceCategories.first())
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            // Carousel dots below banner
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(bannerSlides.size) { index ->
                                    val active = pagerState.currentPage == index
                                    val dotW by animateDpAsState(
                                        targetValue = if (active) 20.dp else 7.dp,
                                        animationSpec = tween(220),
                                        label = "banner_dot_w_$index"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(width = dotW, height = 7.dp)
                                            .clip(CircleShape)
                                            .background(if (active) BrandGold else Color(0xFFCFD6E0))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1b. Remote Seasonal Ribbon + Top Stories Circles (offers, finished repairs, tips, hours)
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SeasonalThemeRibbon(
                    language = language,
                    seasonalTheme = appConfig?.seasonalTheme ?: "default",
                    remoteOffer = appConfig?.bannerOfferAr.orEmpty()
                )
                HomeStoriesStrip(
                    language = language,
                    appConfig = appConfig,
                    completedCount = completedOrders.size,
                    onBookOffer = { onSelectServiceForBooking(ServiceCatalog.serviceCategories.first()) },
                    onOpenTips = onOpenVideos
                )
            }
        }

        // 2. Smart Search Bar + Quick Smart Chips ("واش خاسر؟", "أجهزتي", "تشخيص ذكي") + Pill Tabs
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    border = BorderStroke(0.8.dp, if (isDarkMode) Color(0xFF253C68) else Color(0xFFE5EAF2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    androidx.compose.material3.OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { q ->
                            searchQuery = q
                            if (q.isNotBlank() && selectedSection != 0) selectedSection = 0
                        },
                        placeholder = {
                            Text(
                                text = AppStrings.tr(language, "ابحث عن جهاز أو عطل... (مكيف، غسالة، ثلاجة)", "Rechercher un appareil ou une panne..."),
                                style = MaterialTheme.typography.bodySmall,
                                color = LightTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                androidx.compose.material3.IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = LightTextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBluePrimary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_smart_search_input")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandGoldSoft,
                        border = BorderStroke(0.8.dp, BrandGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showWhatIsBroken = true }
                            .testTag("chip_what_is_broken")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = AppStrings.tr(language, "واش خاسر؟", "Diagnostic"),
                                color = if (isDarkMode) Color(0xFF92400E) else Color(0xFF9A5B06),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandBlueSoft,
                        border = BorderStroke(0.8.dp, BrandBluePrimary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenMyDevices)
                            .testTag("chip_my_devices")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = AppStrings.tr(language, "أجهزتي", "Appareils"),
                                color = BrandBluePrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, Color(0xFFDCE3ED)),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenAiDiagnostic)
                            .testTag("chip_ai_diag")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = AppStrings.tr(language, "تشخيص ذكي", "Aide IA"),
                                color = if (isDarkMode) MaterialTheme.colorScheme.onSurface else LightTextPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Liquid sliding & stretching blue pill tabs
            androidx.compose.foundation.layout.BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val tabWidth = maxWidth / tabs.size.coerceAtLeast(1)
                val indicatorX by animateDpAsState(
                    targetValue = tabWidth * selectedSection,
                    animationSpec = if (animationsEnabled) {
                        androidx.compose.animation.core.spring(stiffness = 380f, dampingRatio = 0.78f)
                    } else {
                        tween(0)
                    },
                    label = "liquid_tab_x"
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, BrandBluePrimary.copy(alpha = 0.10f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .depthLevel1(RoundedCornerShape(999.dp))
                ) {
                    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                    Box(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                        Box(
                            modifier = Modifier
                                .width(tabWidth - 6.dp)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    translationX = (if (isRtl) -1f else 1f) * indicatorX.toPx()
                                }
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        listOf(BrandBluePrimary, Color(0xFF1E88E5))
                                    )
                                )
                        )
                        Row(modifier = Modifier.fillMaxSize()) {
                            tabs.forEachIndexed { idx, label ->
                                val active = selectedSection == idx
                                val fg by animateColorAsState(
                                    targetValue = if (active) Color.White else if (isDarkMode) MaterialTheme.colorScheme.onSurface else LightTextPrimary,
                                    animationSpec = tween(180),
                                    label = "tab_fg_$idx"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedSection = idx
                                        }
                                        .testTag("home_pill_tab_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label.substringBefore(" "),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = fg,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 3. Active Tab Content
        item {
            AnimatedContent(
                targetState = selectedSection,
                transitionSpec = {
                    if (animationsEnabled) {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                    } else {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    }
                },
                label = "home_tab_content"
            ) { section ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (section) {
                        0 -> {
                            // 3-column Services Grid (filtered live by smart search query)
                            val trimmedQuery = searchQuery.trim()
                            val filteredServices = remember(trimmedQuery) {
                                if (trimmedQuery.isBlank()) ServiceCatalog.serviceCategories
                                else ServiceCatalog.serviceCategories.filter { cat ->
                                    cat.titleAr.contains(trimmedQuery, ignoreCase = true) ||
                                        cat.titleFr.contains(trimmedQuery, ignoreCase = true) ||
                                        cat.descriptionAr.contains(trimmedQuery, ignoreCase = true) ||
                                        cat.keywords.any { it.contains(trimmedQuery, ignoreCase = true) }
                                }
                            }
                            if (filteredServices.isEmpty()) {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Build,
                                    title = AppStrings.tr(language, "لم يتم العثور على خدمة مطابقة", "Aucun service trouvé"),
                                    subtitle = AppStrings.tr(language, "جرّب كلمة بحث أخرى أو استخدم مساعد «واش خاسر؟».", "Essayez un autre mot-clé."),
                                    actionLabel = AppStrings.tr(language, "واش خاسر؟", "Diagnostic"),
                                    onAction = { showWhatIsBroken = true }
                                )
                            } else {
                                var pressedCategoryId by remember { mutableStateOf<String?>(null) }
                                val rows = filteredServices.chunked(3)
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    rows.forEachIndexed { rowIdx, rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowItems.forEachIndexed { colIdx, category ->
                                                val isSpotlighted = pressedCategoryId == category.id
                                                val isDimmed = pressedCategoryId != null && !isSpotlighted
                                                CompactServiceGridCard(
                                                    language = language,
                                                    category = category,
                                                    isSpotlighted = isSpotlighted,
                                                    isDimmed = isDimmed,
                                                    onPressedChanged = { pressed ->
                                                        if (pressed) {
                                                            pressedCategoryId = category.id
                                                        } else if (pressedCategoryId == category.id) {
                                                            pressedCategoryId = null
                                                        }
                                                    },
                                                    onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onSelectServiceForBooking(category)
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .zIndex(if (isSpotlighted) 2f else 0f)
                                                        .staggeredEntrance(rowIdx * 3 + colIdx)
                                                )
                                            }
                                            repeat(3 - rowItems.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                            CurvedWaveDivider(
                                tint = BrandGold,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            // Seasonal Tindouf maintenance tip (AC before summer / Heaters before winter)
                            SeasonalMaintenanceTipCard(
                                language = language,
                                onBookSeasonalService = onSelectServiceForBooking
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            // Subtle Tindouf Weather & Prayer Times card
                            TindoufWeatherAndPrayersCard(
                                language = language,
                                weatherState = weatherState,
                                prayerState = prayerState
                            )
                            // Smart weather-triggered AC maintenance alert (only on real hot days >= 32°C)
                            val acCategory = remember { ServiceCatalog.serviceCategories.firstOrNull { it.id == "ac" } ?: ServiceCatalog.serviceCategories.first() }
                            WeatherSmartAcBanner(
                                language = language,
                                weatherState = weatherState,
                                onBookAc = { onSelectServiceForBooking(acCategory) }
                            )
                            // Animated mascot "المعلم ياسين"
                            MalamYacineMascotCard(
                                language = language,
                                greetName = greetName,
                                completedCount = completedOrders.size,
                                onActionClick = { onSelectServiceForBooking(ServiceCatalog.serviceCategories.first()) }
                            )
                            // Illustrated 3D-style interactive house room map
                            InteractiveHomeMapCard(
                                language = language,
                                isDarkMode = isDarkMode,
                                onSelectCategory = onSelectServiceForBooking
                            )
                            CurvedWaveDivider(
                                tint = BrandGold,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            // Shiny gold digital warranty card + real QR sticker for latest completed order
                            if (latestCompletedOrder != null) {
                                DigitalWarrantyGoldCard(
                                    language = language,
                                    order = latestCompletedOrder,
                                    onOpenOrder = { onOpenOrderTracking(latestCompletedOrder) }
                                )
                            }
                            // Animated loyalty points arc gauge
                            LoyaltyGaugeCard(
                                language = language,
                                completedCount = completedOrders.size,
                                onOpenRewards = onOpenRewards
                            )
                            // Interactive energy-saving tips card
                            EnergySavingTipsCard(language = language)
                            CurvedWaveDivider(
                                tint = BrandGold,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            // Common spare parts live WhatsApp inquiry card
                            SparePartsQuickInquiryCard(language = language)
                            // Problem library (safe checks) + Emergency quick action
                            SafeChecksAndEmergencyRow(
                                language = language,
                                onOpenVideos = onOpenVideos,
                                onOpenEmergency = onOpenEmergency
                            )
                        }

                        1 -> {
                            // متابعة الطلبات (Order Tracking Cards)
                            when {
                                isOrdersLoading -> LoadingPlaceholderList(count = 2)
                                ordersErrorMessage != null -> ErrorStateCard(
                                    message = ordersErrorMessage,
                                    onRetry = onRetryOrders
                                )
                                orders.isEmpty() -> EmptyStateCard(
                                    icon = Icons.Rounded.Build,
                                    title = AppStrings.tr(language, "لا توجد طلبات حالياً", "Aucune demande"),
                                    subtitle = AppStrings.tr(
                                        language,
                                        "اختر أي خدمة منزلية من تبويب الخدمات لإرسال طلبك الأول.",
                                        "Choisissez un service dans l'onglet Services pour commencer."
                                    ),
                                    actionLabel = AppStrings.tr(language, "اطلب خدمتك", "Commander"),
                                    onAction = { onSelectServiceForBooking(ServiceCatalog.serviceCategories.first()) }
                                )
                                else -> {
                                    orders.forEach { order ->
                                        MockupOrderCard(
                                            language = language,
                                            order = order,
                                            onOpenTracking = { onOpenOrderTracking(order) },
                                            onReminderClick = { triggerOrderReminder(order) },
                                            onCancelClick = { onCancelOrder(order) },
                                            onCompleteOrTrackClick = {
                                                if (order.status == "done") onOpenInvoice(order)
                                                else onOpenOrderTracking(order)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            // الفواتير (Real Invoices backed by PdfInvoiceGenerator)
                            if (invoiceOrders.isEmpty()) {
                                EmptyStateCard(
                                    icon = Icons.Rounded.ReceiptLong,
                                    title = AppStrings.tr(language, "لا توجد فواتير صادرة بعد", "Aucune facture"),
                                    subtitle = AppStrings.tr(
                                        language,
                                        "تظهر الفواتير وعروض الأسعار المعتمدة تلقائياً هنا عند إصدارها.",
                                        "Vos factures et devis approuvés apparaîtront ici automatiquement."
                                    )
                                )
                            } else {
                                invoiceOrders.forEach { order ->
                                    InvoiceSummaryCard(
                                        language = language,
                                        order = order,
                                        onOpenInvoice = { onOpenInvoice(order) }
                                    )
                                }
                            }
                        }

                        3 -> {
                            // الأسئلة الشائعة (Real ServiceCatalog.faqs)
                            ServiceCatalog.faqs.forEachIndexed { idx, faq ->
                                ExpandableFaqCard(
                                    faq = faq,
                                    initiallyExpanded = idx == 0
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    } // end PullToRefreshBox

    // Slim Collapsing Header Bar with inline search field when scrolled past hero
    AnimatedVisibility(
        visible = showCollapsedHeader,
        enter = fadeIn(tween(180)) + expandVertically(tween(200)),
        exit = fadeOut(tween(140)) + shrinkVertically(tween(160)),
        modifier = Modifier.align(Alignment.TopCenter)
    ) {
        Surface(
            color = BrandBluePrimary.copy(alpha = 0.96f),
            modifier = Modifier
                .fillMaxWidth()
                .depthLevel2(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { showMenuSheet = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Menu, contentDescription = "القائمة", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = searchQuery,
                        onValueChange = { q ->
                            searchQuery = q
                            if (q.isNotBlank() && selectedSection != 0) selectedSection = 0
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = LightTextPrimary),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = AppStrings.tr(language, "ابحث عن خدمة أو عطل...", "Rechercher un service..."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LightTextSecondary,
                                        maxLines = 1
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
                TranslucentHeaderCircleButton(
                    contentDescription = AppStrings.tr(language, "الإشعارات", "Notifications"),
                    onClick = onOpenNotifications,
                    testTag = "collapsed_notifications_btn"
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
    } // end outer collapsing header Box

    // Quick Menu Bottom Sheet triggered by top-right Menu icon
    if (showMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.tr(language, "القائمة السريعة", "Menu rapide"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandBluePrimary
                    )
                    Surface(
                        shape = CircleShape,
                        color = BrandBlueSoft,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { showMenuSheet = false }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = BrandBluePrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Text(
                    text = currentAddress,
                    style = MaterialTheme.typography.bodySmall,
                    color = LightTextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                QuickMenuRow(Icons.Rounded.Build, AppStrings.tr(language, "فريق الفنيين", "Nos techniciens")) {
                    showMenuSheet = false; onOpenTechniciansList()
                }
                QuickMenuRow(Icons.Rounded.Star, AppStrings.tr(language, "تقييمات العملاء", "Avis clients")) {
                    showMenuSheet = false; onSeeAllReviews()
                }
                QuickMenuRow(Icons.Rounded.ReceiptLong, AppStrings.tr(language, "حسابي وملفي الشخصي", "Mon compte")) {
                    showMenuSheet = false; onOpenAccount()
                }
                QuickMenuRow(Icons.Rounded.EmojiEvents, AppStrings.tr(language, "نقاط الولاء والمكافآت", "Fidélité & cadeaux", "النقاط والهدايا")) {
                    showMenuSheet = false; onOpenRewards()
                }
                QuickMenuRow(Icons.Rounded.FamilyRestroom, AppStrings.tr(language, "وضع العائلة (منزل الوالدين)", "Mode Famille (Parents)", "دار الوالدين")) {
                    showMenuSheet = false; onToggleFamilyMode()
                }
                QuickMenuRow(Icons.Rounded.Notifications, AppStrings.tr(language, "ما الجديد وسجل الإصدارات", "Nouveautés & versions", "واش جديد")) {
                    showMenuSheet = false; onOpenWhatsNew()
                }
                QuickMenuRow(
                    if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    if (isDarkMode) AppStrings.tr(language, "التبديل إلى الوضع الفاتح", "Mode clair")
                    else AppStrings.tr(language, "التبديل إلى الوضع الداكن", "Mode sombre")
                ) {
                    showMenuSheet = false; onToggleTheme()
                }
                // Language selector: Arabic / Algerian Darija / French
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LightBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                            Text(
                                text = AppStrings.tr(language, "اللغة", "Langue", "اللغة"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = LightTextPrimary
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("ar" to "العربية", "dz" to "الدارجة", "fr" to "Français").forEach { (code, label) ->
                                val active = language == code
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (active) BrandBluePrimary else Color.White,
                                    border = if (active) null else BorderStroke(0.6.dp, Color(0xFFDCE3ED)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectLanguage(code)
                                        }
                                        .testTag("lang_chip_$code")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            color = if (active) Color.White else LightTextPrimary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BrandBluePrimary,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                showMenuSheet = false
                                HardwareHelpers.dialYacine(context)
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppStrings.tr(language, "اتصال مباشر", "Appeler"), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = WhatsAppGreen,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                showMenuSheet = false
                                HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أحتاج خدمة صيانة في تندوف.")
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppStrings.tr(language, "واتساب", "WhatsApp"), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
    // "واش خاسر؟" Interactive Symptom Assistant Sheet
    if (showWhatIsBroken) {
        WhatIsBrokenSheet(
            language = language,
            onDismiss = { showWhatIsBroken = false },
            onAutoFillBooking = { cat, sub, desc ->
                showWhatIsBroken = false
                onAutoFillBooking(cat, sub, desc)
            }
        )
    }
}

@Composable
private fun HomeWaveHeader(
    language: String,
    greetName: String,
    unreadCount: Int,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onHelpClick: () -> Unit,
    onLocationClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .background(BrandBluePrimary)
            .liquidGoldWaveBackground(waveColor = BrandGold)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // RTL Start (Visual Right): Menu icon + Screen title + Welcome line with waving hand
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onMenuClick)
                            .testTag("home_menu_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = AppStrings.tr(language, "القائمة", "Menu"),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = "YACINE LDF PRO",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WavingHand,
                        contentDescription = null,
                        tint = BrandGoldSoft,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = timeOfDayGreeting(language, greetName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.94f),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // RTL End (Visual Left): Three round translucent action buttons (notifications, help, location)
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TranslucentHeaderCircleButton(
                    contentDescription = AppStrings.tr(language, "الإشعارات", "Notifications"),
                    onClick = onNotificationsClick,
                    testTag = "notifications_bell_button"
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge(containerColor = BrandGold, contentColor = Color.White) {
                                    Text(unreadCount.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                TranslucentHeaderCircleButton(
                    contentDescription = AppStrings.tr(language, "المساعدة", "Aide"),
                    onClick = onHelpClick,
                    testTag = "header_help_button"
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                TranslucentHeaderCircleButton(
                    contentDescription = AppStrings.tr(language, "الموقع", "Adresse"),
                    onClick = onLocationClick,
                    testTag = "header_location_button"
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TranslucentHeaderCircleButton(
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    icon: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.42f)),
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.14f))
                    )
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                icon()
            }
        }
    }
}

@Composable
private fun OverlappingMascotBanner(
    language: String,
    slide: BannerSlide,
    onOrderClick: () -> Unit
) {
    val diagonalShape = remember {
        GenericShape { size, _ ->
            // Diagonal left-side charcoal panel slanting gracefully toward bottom right
            moveTo(0f, 0f)
            lineTo(size.width * 0.84f, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
    }

    // Force explicit visual LTR inside the banner so charcoal mascot panel is strictly on visual LEFT
    // while Arabic copy & logo stay neatly aligned on visual RIGHT.
    // Floating 3D Hero Card: technician breaks slightly out of the top frame
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(0.8.dp, BrandBluePrimary.copy(alpha = 0.10f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .align(Alignment.BottomCenter)
                    .depthLevel3(RoundedCornerShape(22.dp))
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left charcoal diagonal backdrop (technician image floats over it above card frame)
                    Box(
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight()
                            .clip(diagonalShape)
                            .background(BannerCharcoal)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(BrandGold, radius = 3.5.dp.toPx(), center = Offset(size.width * 0.16f, size.height * 0.20f))
                            drawCircle(BrandGold.copy(alpha = 0.7f), radius = 2.5.dp.toPx(), center = Offset(size.width * 0.25f, size.height * 0.34f))
                            drawCircle(BrandGold, radius = 2.8.dp.toPx(), center = Offset(size.width * 0.72f, size.height * 0.18f))
                        }
                    }

                    // Visual RIGHT: Logo + Arabic headline + Gradient Gold CTA pill
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                                .padding(start = 10.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = BrandBluePrimary,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Image(
                                            painter = painterResource(id = R.drawable.yacine_pro_icon_fg),
                                            contentDescription = "YACINE LDF PRO",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "YACINE PRO",
                                    color = BrandBluePrimary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.5.sp
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = AppStrings.tr(language, slide.titleAr, slide.titleFr),
                                    color = LightTextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp,
                                    lineHeight = 19.sp,
                                    maxLines = 2
                                )
                                Text(
                                    text = AppStrings.tr(language, slide.subtitleAr, slide.subtitleFr),
                                    color = LightTextSecondary,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            GradientGoldPillButton(
                                text = AppStrings.tr(language, slide.ctaAr, slide.ctaFr),
                                onClick = onOrderClick,
                                modifier = Modifier
                                    .lightSweepShimmer(enabled = true)
                                    .testTag("banner_order_cta_button")
                            )
                        }
                    }
                }
            }

            // 3D Pop-Out Technician breaking slightly above the card frame
            Image(
                painter = painterResource(id = R.drawable.img_banner_tech_cartoon_1798067641396),
                contentDescription = AppStrings.tr(
                    language,
                    "فني صيانة محترف يحمل صندوق أدوات ومفتاح ربط",
                    "Technicien cartoon avec boîte à outils et clé"
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.43f)
                    .height(170.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 22.dp, bottomEnd = 0.dp))
            )
        }
    }
}

@Composable
private fun CompactServiceGridCard(
    language: String,
    category: ServiceCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSpotlighted: Boolean = false,
    isDimmed: Boolean = false,
    onPressedChanged: (Boolean) -> Unit = {}
) {
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val animEnabled = rememberAnimationsEnabled()
    val glow = remember(category.id) { applianceAccentColor(category.id) }

    LaunchedEffect(isPressed) {
        onPressedChanged(isPressed)
    }

    val spotlightScale by animateFloatAsState(
        targetValue = when {
            isSpotlighted -> 1.045f
            isDimmed -> 0.965f
            else -> 1f
        },
        animationSpec = tween(durationMillis = if (animEnabled) 180 else 0),
        label = "spotlight_scale_${category.id}"
    )
    val spotlightAlpha by animateFloatAsState(
        targetValue = if (isDimmed) 0.58f else 1f,
        animationSpec = tween(durationMillis = if (animEnabled) 180 else 0),
        label = "spotlight_alpha_${category.id}"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSpotlighted) glow.copy(alpha = 0.72f) else glow.copy(alpha = 0.16f),
        animationSpec = tween(durationMillis = if (animEnabled) 180 else 0),
        label = "spotlight_border_${category.id}"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isSpotlighted) 1.5.dp else 0.7.dp, borderColor),
        modifier = modifier
            .graphicsLayer {
                scaleX = spotlightScale
                scaleY = spotlightScale
                alpha = spotlightAlpha
            }
            .then(
                if (isSpotlighted) Modifier.depthLevel3(RoundedCornerShape(16.dp))
                else Modifier.depthLevel1(RoundedCornerShape(16.dp))
            )
            .tiltOnTouch(interaction, pressedScale = 0.99f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = glow.copy(alpha = 0.22f)),
                onClick = onClick
            )
            .testTag("service_grid_card_${category.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Appliance Stage: circular pedestal with gentle per-category color glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.08f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(glow.copy(alpha = 0.18f), glow.copy(alpha = 0.04f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Soft elliptical pedestal shadow beneath the appliance
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawOval(
                        color = glow.copy(alpha = 0.20f),
                        topLeft = Offset(size.width * 0.18f, size.height * 0.78f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.64f, size.height * 0.16f)
                    )
                }
                Image(
                    painter = painterResource(id = UiMappers.categoryImageRes(category.id)),
                    contentDescription = AppStrings.tr(language, category.titleAr, category.titleFr),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize(0.84f)
                        .clip(CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                )
                ApplianceMicroEffectBadge(
                    categoryId = category.id,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(2.dp)
                )
            }
            Text(
                text = AppStrings.tr(language, category.titleAr, category.titleFr),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )
            Text(
                text = "${category.minDzd}–${category.maxDzd} دج",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = BrandGold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MockupOrderCard(
    language: String,
    order: ServiceOrder,
    onOpenTracking: () -> Unit,
    onReminderClick: () -> Unit,
    onCancelClick: () -> Unit,
    onCompleteOrTrackClick: () -> Unit
) {
    val statusColor = UiMappers.statusColor(order.status)
    val ticketShort = order.id.takeLast(6).ifBlank { order.id.take(6) }.uppercase()
    val canCancel = order.status in listOf("pending", "accepted", "quote_pending")

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(0.6.dp, Color(0xFFEAEEF3)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenTracking)
            .testTag("home_order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // RTL Start (Visual Right): Appliance image
                Image(
                    painter = painterResource(id = UiMappers.deviceTypeImageRes(order.deviceType)),
                    contentDescription = order.deviceType,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF2F5F9))
                )

                // Title, date, small colored status & ticket chips
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = order.deviceType,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = LightTextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${order.scheduledDate} • ${order.timeSlot}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LightTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val animEnabled = rememberAnimationsEnabled()
                        val animatedStatusColor by animateColorAsState(
                            targetValue = statusColor,
                            animationSpec = tween(durationMillis = if (animEnabled) 260 else 0),
                            label = "order_status_color_${order.id}"
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = animatedStatusColor.copy(alpha = 0.14f)
                        ) {
                            AnimatedContent(
                                targetState = order.status,
                                transitionSpec = {
                                    if (animEnabled) {
                                        fadeIn(tween(220)) togetherWith fadeOut(tween(140))
                                    } else {
                                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    }
                                },
                                label = "order_status_chip_${order.id}"
                            ) { currentStatus ->
                                Text(
                                    text = UiMappers.statusLabel(currentStatus, language),
                                    color = animatedStatusColor,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrandBlueSoft
                        ) {
                            Text(
                                text = "#$ticketShort",
                                color = BrandBluePrimary,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Live order timeline with moving repair van driven by real Firestore status
            LiveVanTimelineBar(status = order.status, language = language)

            // Gold reminder button + text actions for cancel and complete/track
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrandGold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onReminderClick)
                        .testTag("order_reminder_${order.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = AppStrings.tr(language, "تذكير", "Rappel"),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (canCancel) {
                        TextButton(
                            onClick = onCancelClick,
                            modifier = Modifier.testTag("order_cancel_${order.id}")
                        ) {
                            Text(
                                text = AppStrings.tr(language, "إلغاء", "Annuler"),
                                color = EmergencyRed,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    TextButton(
                        onClick = onCompleteOrTrackClick,
                        modifier = Modifier.testTag("order_complete_or_track_${order.id}")
                    ) {
                        Text(
                            text = if (order.status == "done") {
                                AppStrings.tr(language, "مكتمل • الفاتورة", "Facture")
                            } else {
                                AppStrings.tr(language, "إتمام / متابعة", "Suivre")
                            },
                            color = if (order.status == "done") SuccessGreen else BrandBluePrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceSummaryCard(
    language: String,
    order: ServiceOrder,
    onOpenInvoice: () -> Unit
) {
    val amount = UiMappers.billedAmountDzd(order).takeIf { it > 0L } ?: order.quoteAmountDzd
    val ticketShort = order.id.takeLast(6).ifBlank { order.id.take(6) }.uppercase()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(0.6.dp, Color(0xFFEAEEF3)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenInvoice)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandBlueSoft,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = BrandBluePrimary)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${order.deviceType} • #$ticketShort",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = order.scheduledDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = LightTextSecondary
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (amount > 0L) "$amount دج" else AppStrings.tr(language, "معاينة مجانية", "Gratuit"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandBluePrimary
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrandGoldSoft
                ) {
                    Text(
                        text = AppStrings.tr(language, "عرض الفاتورة", "Voir PDF"),
                        color = BrandGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandableFaqCard(
    faq: FaqItem,
    initiallyExpanded: Boolean
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(200),
        label = "faq_arrow"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.5.dp,
        border = BorderStroke(0.6.dp, Color(0xFFEAEEF3)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = faq.qAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = BrandBluePrimary,
                    modifier = Modifier.graphicsLayer { rotationZ = rotation }
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
            ) {
                Text(
                    text = faq.aAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = LightTextSecondary,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = LightBackground,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = LightTextPrimary)
        }
    }
}
