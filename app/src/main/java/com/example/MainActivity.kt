package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.NotificationHelper
import com.example.core.configureAppCheck
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.ServiceOrder
import com.example.domain.SubServiceItem
import com.example.domain.UiState
import com.example.features.CloudSessionViewModel
import com.example.features.MainViewModel
import com.example.features.account.AccountScreen
import com.example.features.auth.attemptAutoSignIn
import com.example.features.auth.signOutUser
import com.example.features.devices.AiDiagnosticSheet
import com.example.features.devices.MyDevicesSheet
import com.example.features.devices.NotificationsSheet
import com.example.features.devices.RewardsAndBadgesSheet
import com.example.features.devices.ToolsHubSheet
import com.example.features.home.ConfettiOverlay
import com.example.features.home.EmergencySafetySheet
import com.example.features.home.HomeScreen
import com.example.features.home.QuickToolDestination
import com.example.features.onboarding.NativeSplashScreen
import com.example.features.onboarding.OnboardingScreen
import com.example.features.orders.OrdersScreen
import com.example.features.orders.ReviewsScreen
import com.example.features.services.BookingModalBottomSheet
import com.example.features.services.ServicesScreen
import com.example.features.technician.TechnicianAdminScreen
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.YacineLdfProTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Required Firebase App Check initialization before setContent or ViewModels
        configureAppCheck(this, intent)
        NotificationHelper.ensureChannels(this)
        enableEdgeToEdge()

        val initialAction = intent?.action
        setContent {
            YacineRootApp(initialAction = initialAction)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YacineRootApp(initialAction: String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mainVm: MainViewModel = viewModel()

    val prefs by mainVm.prefsState.collectAsState()
    val isOnline by mainVm.isOnline.collectAsState()
    val weatherState by mainVm.weatherState.collectAsState()
    val prayerState by mainVm.prayerState.collectAsState()
    val pendingDrafts by mainVm.pendingOrders.collectAsState()
    val localDevices by mainVm.localDevices.collectAsState()
    val notifications by mainVm.notifications.collectAsState()
    val unreadCount by mainVm.unreadNotificationsCount.collectAsState()
    val aiState by mainVm.aiState.collectAsState()

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        val cm = CredentialManager.create(context)
        attemptAutoSignIn(
            context = context,
            credentialManager = cm,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides AppStrings.layoutDirection(prefs.language)) {
        YacineLdfProTheme(
            themeMode = prefs.themeMode,
            accentId = prefs.accentId,
            useDynamicColor = prefs.useDynamicColor
        ) {
            when {
                showSplash -> {
                    NativeSplashScreen(onFinished = { showSplash = false })
                }
                !prefs.hasSeenOnboarding -> {
                    OnboardingScreen(
                        language = prefs.language,
                        onComplete = { mainVm.setHasSeenOnboarding(true) }
                    )
                }
                else -> {
                    val uid = currentUser?.uid
                    if (uid != null) {
                        key(uid) {
                            val cloudVm: CloudSessionViewModel = viewModel(
                                key = uid,
                                factory = viewModelFactory {
                                    initializer { CloudSessionViewModel(context.applicationContext, uid) }
                                }
                            )
                            MainAppShell(
                                initialAction = initialAction,
                                mainVm = mainVm,
                                cloudVm = cloudVm,
                                userEmail = currentUser?.email,
                                displayName = currentUser?.displayName ?: "عميل ياسين",
                                isSignedIn = true
                            )
                        }
                    } else {
                        MainAppShell(
                            initialAction = initialAction,
                            mainVm = mainVm,
                            cloudVm = null,
                            userEmail = null,
                            displayName = "زائر",
                            isSignedIn = false
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainAppShell(
    initialAction: String?,
    mainVm: MainViewModel,
    cloudVm: CloudSessionViewModel?,
    userEmail: String?,
    displayName: String,
    isSignedIn: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by mainVm.prefsState.collectAsState()
    val isOnline by mainVm.isOnline.collectAsState()
    val weatherState by mainVm.weatherState.collectAsState()
    val prayerState by mainVm.prayerState.collectAsState()
    val pendingDrafts by mainVm.pendingOrders.collectAsState()
    val localDevices by mainVm.localDevices.collectAsState()
    val notifications by mainVm.notifications.collectAsState()
    val unreadCount by mainVm.unreadNotificationsCount.collectAsState()
    val aiState by mainVm.aiState.collectAsState()

    val isAdmin by (cloudVm?.isAdmin ?: remember { kotlinx.coroutines.flow.MutableStateFlow(false) }).collectAsState()
    val profileUi by (cloudVm?.userProfileState ?: remember { kotlinx.coroutines.flow.MutableStateFlow(UiState.Idle) }).collectAsState()
    val myOrdersUi by (cloudVm?.myOrdersState ?: remember { kotlinx.coroutines.flow.MutableStateFlow(UiState.Idle) }).collectAsState()
    val reviewsUi by (cloudVm?.reviewsState ?: remember { kotlinx.coroutines.flow.MutableStateFlow(UiState.Idle) }).collectAsState()
    val cloudDevicesUi by (cloudVm?.devicesState ?: remember { kotlinx.coroutines.flow.MutableStateFlow(UiState.Idle) }).collectAsState()
    val appConfig by (cloudVm?.appConfigState ?: remember { kotlinx.coroutines.flow.MutableStateFlow(null) }).collectAsState()
    val adminOrdersUi by (cloudVm?.allOrdersAdminState ?: remember { kotlinx.coroutines.flow.MutableStateFlow(UiState.Idle) }).collectAsState()
    val adminUsersUi by (cloudVm?.allUsersAdminState ?: remember { kotlinx.coroutines.flow.MutableStateFlow(UiState.Idle) }).collectAsState()
    val inventoryUi by (cloudVm?.inventoryAdminState ?: remember { kotlinx.coroutines.flow.MutableStateFlow(UiState.Idle) }).collectAsState()
    val cloudFeedback by (cloudVm?.actionFeedback ?: remember { kotlinx.coroutines.flow.MutableStateFlow(null) }).collectAsState()

    val userProfile = (profileUi as? UiState.Success)?.data
    val myOrders = (myOrdersUi as? UiState.Success)?.data ?: emptyList()
    val reviews = (reviewsUi as? UiState.Success)?.data ?: emptyList()
    val cloudDevices = (cloudDevicesUi as? UiState.Success)?.data ?: emptyList()
    val adminOrders = (adminOrdersUi as? UiState.Success)?.data ?: emptyList()
    val adminUsers = (adminUsersUi as? UiState.Success)?.data ?: emptyList()
    val inventory = (inventoryUi as? UiState.Success)?.data ?: emptyList()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showEmergencySheet by remember { mutableStateOf(initialAction == "com.example.ACTION_OPEN_EMERGENCY") }
    var bookingInitCategory by remember { mutableStateOf<ServiceCategory?>(if (initialAction == "com.example.ACTION_OPEN_BOOKING") ServiceCatalog.serviceCategories.first() else null) }
    var bookingInitSub by remember { mutableStateOf<SubServiceItem?>(null) }
    var warrantyParentOrderId by remember { mutableStateOf<String?>(null) }
    var showBookingSheet by remember { mutableStateOf(initialAction == "com.example.ACTION_OPEN_BOOKING") }
    var activeToolSheet by remember { mutableStateOf<QuickToolDestination?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showConfetti by remember { mutableStateOf(false) }
    var emergencyCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.any { it }) {
            scope.launch { emergencyCoords = HardwareHelpers.getCurrentLocation(context) }
        }
    }

    LaunchedEffect(cloudFeedback) {
        cloudFeedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            cloudVm?.clearFeedback()
        }
    }

    if (prefs.technicianModeActive && isAdmin) {
        BackHandler { mainVm.setTechnicianMode(false) }
    } else if (selectedTab != 0) {
        BackHandler { selectedTab = 0 }
    }

    val navItems = listOf(
        AppStrings.navHome.get(prefs.language) to Icons.Default.Home,
        AppStrings.navServices.get(prefs.language) to Icons.Default.Build,
        AppStrings.navOrders.get(prefs.language) to Icons.Default.ReceiptLong,
        AppStrings.navReviews.get(prefs.language) to Icons.Default.Star,
        AppStrings.navAccount.get(prefs.language) to Icons.Default.Person
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.yacine_pro_icon_fg),
                                contentDescription = "شعار YACINE LDF PRO",
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (prefs.technicianModeActive && isAdmin) "وضع الفني • YACINE" else "YACINE LDF PRO",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    AppStrings.city.get(prefs.language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showNotificationsSheet = true },
                            modifier = Modifier.testTag("notifications_bell_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) Badge { Text(unreadCount.toString()) }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "الإشعارات")
                            }
                        }
                        IconButton(
                            onClick = {
                                val next = if (prefs.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                mainVm.setThemeMode(next)
                            },
                            modifier = Modifier.testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (prefs.themeMode == ThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "تبديل المظهر"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!(prefs.technicianModeActive && isAdmin)) {
                    NavigationBar {
                        navItems.forEachIndexed { idx, (label, icon) ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("bottom_nav_$idx")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    SmallFloatingActionButton(
                        onClick = { HardwareHelpers.dialYacine(context) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("fab_call_yacine")
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "اتصال بياسين")
                    }
                    FloatingActionButton(
                        onClick = {
                            HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أحتاج مساعدة في صيانة جهاز بتندوف.")
                        },
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("fab_whatsapp_yacine")
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = "واتساب ياسين")
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedVisibility(visible = !isOnline) {
                    Surface(
                        color = EmergencyRed,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = AppStrings.offlineBanner.get(prefs.language),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                    ) {
                        if (prefs.technicianModeActive && isAdmin && cloudVm != null) {
                            TechnicianAdminScreen(
                                orders = adminOrders,
                                inventory = inventory,
                                users = adminUsers,
                                reviews = reviews,
                                appConfig = appConfig,
                                onUpdateOrder = { id, st, tech, price, paid, eta ->
                                    cloudVm.updateOrderAdmin(id, st, tech, price, paid, eta)
                                },
                                onUpsertInventoryPart = { cloudVm.upsertInventoryPartAdmin(it) },
                                onDeleteInventoryPart = { cloudVm.deleteInventoryPartAdmin(it) },
                                onToggleUserVip = { targetUid, vip -> cloudVm.toggleUserVipAdmin(targetUid, vip) },
                                onSaveAppConfig = { cloudVm.saveAppConfigAdmin(it) },
                                onReplyReview = { rid, reply -> cloudVm.replyReviewAdmin(rid, reply) }
                            )
                        } else {
                            when (selectedTab) {
                                0 -> HomeScreen(
                                    language = prefs.language,
                                    favoriteServiceIds = prefs.favoriteServiceIds,
                                    weatherState = weatherState,
                                    prayerState = prayerState,
                                    appConfig = appConfig,
                                    reviews = reviews,
                                    referralCode = userProfile?.referralCode,
                                    onToggleFavorite = { mainVm.toggleFavoriteService(it) },
                                    onOpenEmergency = { showEmergencySheet = true },
                                    onSelectServiceForBooking = { cat ->
                                        bookingInitCategory = cat
                                        bookingInitSub = null
                                        warrantyParentOrderId = null
                                        showBookingSheet = true
                                    },
                                    onOpenQuickTool = { activeToolSheet = it },
                                    onSeeAllReviews = { selectedTab = 3 }
                                )
                                1 -> ServicesScreen(
                                    language = prefs.language,
                                    favoriteIds = prefs.favoriteServiceIds,
                                    inspectionFeeDzd = appConfig?.inspectionFeeDzd ?: 0L,
                                    onToggleFavorite = { mainVm.toggleFavoriteService(it) },
                                    onBookSubService = { cat, sub ->
                                        bookingInitCategory = cat
                                        bookingInitSub = sub
                                        warrantyParentOrderId = null
                                        showBookingSheet = true
                                    }
                                )
                                2 -> OrdersScreen(
                                    language = prefs.language,
                                    isSignedIn = isSignedIn,
                                    orders = myOrders,
                                    pendingDrafts = pendingDrafts,
                                    onSignedIn = {},
                                    onSyncPending = { cloudVm?.syncOfflineNow() },
                                    onCancelOrder = { cloudVm?.cancelOrder(it) },
                                    onRescheduleOrder = { id, d, s, n -> cloudVm?.rescheduleOrder(id, d, s, n) },
                                    onRequestWarrantyOrder = { parent ->
                                        bookingInitCategory = ServiceCatalog.serviceCategories.firstOrNull { it.titleAr == parent.deviceType }
                                            ?: ServiceCatalog.serviceCategories.first()
                                        bookingInitSub = null
                                        warrantyParentOrderId = parent.id
                                        showBookingSheet = true
                                    },
                                    onSubmitDetailedReview = { order, overall, q, s, p, c, comment ->
                                        cloudVm?.addReview(
                                            authorName = userProfile?.displayName ?: order.customerName,
                                            rating = overall,
                                            quality = q,
                                            speed = s,
                                            price = p,
                                            cleanliness = c,
                                            comment = comment,
                                            orderId = order.id
                                        )
                                    },
                                    observeChat = cloudVm?.let { vm -> { oid, owner -> vm.observeOrderChat(oid, owner) } },
                                    onSendChat = cloudVm?.let { vm -> { oid, owner, txt -> vm.sendOrderMessage(oid, owner, txt) } }
                                )
                                3 -> ReviewsScreen(
                                    language = prefs.language,
                                    isSignedIn = isSignedIn,
                                    defaultAuthorName = userProfile?.displayName ?: displayName,
                                    reviews = reviews,
                                    onSignedIn = {},
                                    onAddReview = { author, r, q, s, p, c, msg ->
                                        cloudVm?.addReview(author, r, q, s, p, c, msg, null)
                                    }
                                )
                                else -> AccountScreen(
                                    prefs = prefs,
                                    isSignedIn = isSignedIn,
                                    isAdmin = isAdmin,
                                    userEmail = userEmail,
                                    userProfile = userProfile,
                                    onSignedIn = {},
                                    onSignedOut = { mainVm.setTechnicianMode(false) },
                                    onSetLanguage = { mainVm.setLanguage(it) },
                                    onSetThemeMode = { mainVm.setThemeMode(it) },
                                    onSetAccentId = { mainVm.setAccentId(it) },
                                    onSetDynamicColor = { mainVm.setDynamicColor(it) },
                                    onSetPrayerLock = { mainVm.setPrayerLock(it) },
                                    onSetTechnicianMode = { mainVm.setTechnicianMode(it) },
                                    onReplayOnboarding = { mainVm.setHasSeenOnboarding(false) },
                                    onOpenQuickTool = { activeToolSheet = it },
                                    onDeleteAccountData = {
                                        cloudVm?.deleteMyAccountData { ok ->
                                            scope.launch {
                                                if (ok) {
                                                    signOutUser(CredentialManager.create(context), scope)
                                                    snackbarHostState.showSnackbar("تم حذف جميع بياناتك السحابية والمحلية")
                                                } else {
                                                    snackbarHostState.showSnackbar("تعذر حذف البيانات حالياً")
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showEmergencySheet) {
            EmergencySafetySheet(
                language = prefs.language,
                gpsCoords = emergencyCoords,
                onRequestLocation = {
                    if (HardwareHelpers.hasLocationPermission(context)) {
                        scope.launch { emergencyCoords = HardwareHelpers.getCurrentLocation(context) }
                    } else {
                        locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }
                },
                onCallYacine = { HardwareHelpers.dialYacine(context) },
                onWhatsAppEmergency = { msg -> HardwareHelpers.openWhatsApp(context, msg) },
                onDismiss = { showEmergencySheet = false }
            )
        }

        if (showBookingSheet) {
            BookingModalBottomSheet(
                language = prefs.language,
                initialCategory = bookingInitCategory,
                initialSubService = bookingInitSub,
                warrantyOrderId = warrantyParentOrderId,
                defaultName = userProfile?.displayName ?: (if (isSignedIn) displayName else ""),
                defaultPhone = userProfile?.phone.orEmpty(),
                savedAddresses = prefs.savedAddresses,
                existingOrders = myOrders,
                isOnline = isOnline,
                isSignedIn = isSignedIn,
                onSubmitOrder = { draft, openWhatsAppAfter ->
                    mainVm.addSavedAddress(draft.address)
                    if (cloudVm != null && isOnline) {
                        cloudVm.submitOrder(draft) { synced, msg ->
                            scope.launch {
                                showBookingSheet = false
                                showConfetti = true
                                snackbarHostState.showSnackbar(
                                    if (synced) "تم تأكيد الطلب ${draft.orderNumber} بنجاح!"
                                    else "حُفظ الطلب محلياً: $msg"
                                )
                                selectedTab = 2
                            }
                        }
                    } else {
                        scope.launch {
                            mainVm.saveOfflineDraft(draft)
                            showBookingSheet = false
                            showConfetti = true
                            snackbarHostState.showSnackbar("تم حفظ الطلب ${draft.orderNumber} محلياً للمزامنة التلقائية")
                            selectedTab = 2
                        }
                    }
                    if (openWhatsAppAfter) {
                        val waMsg = "طلب صيانة ${draft.orderNumber}\nالاسم: ${draft.customerName}\nالهاتف: ${draft.customerPhone}\nالجهاز: ${draft.deviceType} (${draft.brand})\nالعطل: ${draft.faultTitle}\nالموعد: ${draft.scheduledDate} ${draft.timeSlot}"
                        HardwareHelpers.openWhatsApp(context, waMsg)
                    }
                },
                onDismiss = { showBookingSheet = false }
            )
        }

        when (activeToolSheet) {
            QuickToolDestination.MY_DEVICES -> MyDevicesSheet(
                isSignedIn = isSignedIn,
                cloudDevices = cloudDevices,
                localDevices = localDevices,
                onAddCloudDevice = { cloudVm?.addCloudDevice(it) },
                onDeleteCloudDevice = { cloudVm?.deleteCloudDevice(it) },
                onAddLocalDevice = { mainVm.addLocalDevice(it) },
                onDeleteLocalDevice = { mainVm.deleteLocalDevice(it) },
                onDismiss = { activeToolSheet = null }
            )
            QuickToolDestination.REWARDS -> RewardsAndBadgesSheet(
                orders = myOrders,
                loyaltyPoints = userProfile?.loyaltyPoints ?: 0L,
                streakDays = prefs.streakDays,
                referralCode = userProfile?.referralCode,
                onDismiss = { activeToolSheet = null }
            )
            QuickToolDestination.AI_DIAGNOSTIC -> AiDiagnosticSheet(
                aiState = aiState,
                onLocalDiagnose = { type, text -> mainVm.runLocalRuleDiagnosis(type, text) },
                onGeminiDiagnose = { type, brand, text, bmp -> mainVm.runGeminiDiagnosis(type, brand, text, bmp) },
                onDismiss = {
                    mainVm.resetAiState()
                    activeToolSheet = null
                }
            )
            QuickToolDestination.ERROR_CODES -> ToolsHubSheet(initialTab = 0, onDismiss = { activeToolSheet = null })
            QuickToolDestination.CALCULATORS -> ToolsHubSheet(initialTab = 1, onDismiss = { activeToolSheet = null })
            QuickToolDestination.FAQ -> ToolsHubSheet(initialTab = 2, onDismiss = { activeToolSheet = null })
            QuickToolDestination.TIPS_VIDEOS -> ToolsHubSheet(initialTab = 3, onDismiss = { activeToolSheet = null })
            null -> Unit
        }

        if (showNotificationsSheet) {
            NotificationsSheet(
                notifications = notifications,
                onMarkAllRead = { mainVm.markNotificationsRead() },
                onDismiss = { showNotificationsSheet = false }
            )
        }

        ConfettiOverlay(visible = showConfetti, onFinished = { showConfetti = false })
    }
}
