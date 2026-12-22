package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.NotificationHelper
import com.example.core.PdfInvoiceGenerator
import com.example.core.configureAppCheck
import com.example.data.local.PendingOrderEntity
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.ServiceOrder
import com.example.domain.SubServiceItem
import com.example.domain.TechnicianProfile
import com.example.domain.UiState
import com.example.features.CloudSessionViewModel
import com.example.features.MainViewModel
import com.example.features.account.AccountScreen
import com.example.features.auth.PremiumLoginScreen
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
import com.example.features.notifications.NotificationsScreen
import com.example.features.onboarding.NativeSplashScreen
import com.example.features.onboarding.OnboardingScreen
import com.example.features.orders.InterventionTrackingScreen
import com.example.features.orders.InvoiceQrDialog
import com.example.features.orders.OrdersScreen
import com.example.features.orders.ReviewsScreen
import com.example.features.pro.ProWorkspaceScreen
import com.example.features.services.BookingConfirmationScreen
import com.example.features.services.BookingWizardScreen
import com.example.features.services.ServicesScreen
import com.example.features.technician.AdminDashboardScreen
import com.example.features.technician.TechnicianProfileScreen
import com.example.features.technician.TechniciansListScreen
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.YacineAppTypography
import com.example.ui.theme.YacineLdfProTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private enum class AppRoute {
    MAIN_TABS,
    BOOKING,
    BOOKING_CONFIRMATION,
    TRACKING,
    REVIEWS,
    TECHNICIANS_LIST,
    TECHNICIAN_PROFILE,
    TECH_WORKSPACE,
    ADMIN_DASHBOARD,
    LOGIN
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Required Firebase App Check initialization before setContent or ViewModels
        configureAppCheck(this, intent)
        NotificationHelper.ensureChannels(this)
        enableEdgeToEdge()

        val initialAction = intent?.action
        setContent {
            YacineRootApp(initialAction = initialAction)
        }
    }
}

@Composable
fun YacineRootApp(initialAction: String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mainVm: MainViewModel = viewModel()

    val prefs by mainVm.prefsState.collectAsState()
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
                showSplash -> NativeSplashScreen(onFinished = { showSplash = false })
                !prefs.hasSeenOnboarding -> OnboardingScreen(
                    language = prefs.language,
                    onComplete = { mainVm.setHasSeenOnboarding(true) }
                )
                else -> {
                    androidx.compose.material3.MaterialTheme(
                        colorScheme = androidx.compose.material3.MaterialTheme.colorScheme,
                        typography = YacineAppTypography,
                        shapes = androidx.compose.material3.MaterialTheme.shapes
                    ) {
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
                                    currentUid = uid,
                                    mainVm = mainVm,
                                    cloudVm = cloudVm,
                                    userEmail = currentUser?.email,
                                    displayName = currentUser?.displayName ?: AppStrings.tr(prefs.language, "عميل ياسين", "Client Yacine"),
                                    isSignedIn = true
                                )
                            }
                        } else {
                            MainAppShell(
                                initialAction = initialAction,
                                currentUid = null,
                                mainVm = mainVm,
                                cloudVm = null,
                                userEmail = null,
                                displayName = AppStrings.tr(prefs.language, "زائر", "Invité"),
                                isSignedIn = false
                            )
                        }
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
    currentUid: String?,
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

    val isAdmin by (cloudVm?.isAdmin ?: remember { MutableStateFlow(false) }).collectAsState()
    val isVerifiedTech by (cloudVm?.isVerifiedTech ?: remember { MutableStateFlow(false) }).collectAsState()
    val profileUi by (cloudVm?.userProfileState ?: remember { MutableStateFlow(UiState.Idle) }).collectAsState()
    val myOrdersUi by (cloudVm?.myOrdersState ?: remember { MutableStateFlow(UiState.Idle) }).collectAsState()
    val techniciansUi by (cloudVm?.techniciansState ?: remember { MutableStateFlow(UiState.Idle) }).collectAsState()
    val bookedSlots by (cloudVm?.bookedSlotsState ?: remember { MutableStateFlow(emptyList()) }).collectAsState()
    val techOrdersUi by (cloudVm?.techOrdersState ?: remember { MutableStateFlow(UiState.Idle) }).collectAsState()
    val reviewsUi by (cloudVm?.reviewsState ?: remember { MutableStateFlow(UiState.Idle) }).collectAsState()
    val cloudDevicesUi by (cloudVm?.devicesState ?: remember { MutableStateFlow(UiState.Idle) }).collectAsState()
    val appConfig by (cloudVm?.appConfigState ?: remember { MutableStateFlow(null) }).collectAsState()
    val adminOrdersUi by (cloudVm?.allOrdersAdminState ?: remember { MutableStateFlow(UiState.Idle) }).collectAsState()
    val adminUsersUi by (cloudVm?.allUsersAdminState ?: remember { MutableStateFlow(UiState.Idle) }).collectAsState()
    val inventoryUi by (cloudVm?.inventoryAdminState ?: remember { MutableStateFlow(UiState.Idle) }).collectAsState()
    val busyOrderIds by (cloudVm?.busyOrderIds ?: remember { MutableStateFlow(emptySet()) }).collectAsState()
    val cloudFeedback by (cloudVm?.actionFeedback ?: remember { MutableStateFlow(null) }).collectAsState()

    val userProfile = (profileUi as? UiState.Success)?.data
    val myOrders = (myOrdersUi as? UiState.Success)?.data ?: emptyList()
    val technicians = (techniciansUi as? UiState.Success)?.data ?: emptyList()
    val techOrders = (techOrdersUi as? UiState.Success)?.data ?: emptyList()
    val reviews = (reviewsUi as? UiState.Success)?.data ?: emptyList()
    val cloudDevices = (cloudDevicesUi as? UiState.Success)?.data ?: emptyList()
    val adminOrders = (adminOrdersUi as? UiState.Success)?.data ?: emptyList()
    val adminUsers = (adminUsersUi as? UiState.Success)?.data ?: emptyList()
    val inventory = (inventoryUi as? UiState.Success)?.data ?: emptyList()

    var route by remember {
        mutableStateOf(if (initialAction == "com.example.ACTION_OPEN_BOOKING") AppRoute.BOOKING else AppRoute.MAIN_TABS)
    }
    var previousRouteBeforeLogin by remember { mutableStateOf(AppRoute.MAIN_TABS) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var adminInitialTab by remember { mutableIntStateOf(0) }

    fun openLoginScreen() {
        previousRouteBeforeLogin = route
        route = AppRoute.LOGIN
    }

    var showEmergencySheet by remember { mutableStateOf(initialAction == "com.example.ACTION_OPEN_EMERGENCY") }
    var showAddressPickerDialog by remember { mutableStateOf(false) }
    var showContactMenu by remember { mutableStateOf(false) }
    var activeToolSheet by remember { mutableStateOf<QuickToolDestination?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showConfetti by remember { mutableStateOf(false) }
    var emergencyCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    var bookingInitCategory by remember { mutableStateOf<ServiceCategory?>(if (initialAction == "com.example.ACTION_OPEN_BOOKING") ServiceCatalog.serviceCategories.first() else null) }
    var bookingInitSub by remember { mutableStateOf<SubServiceItem?>(null) }
    var bookingPreselectedTech by remember { mutableStateOf<TechnicianProfile?>(null) }
    var warrantyParentOrderId by remember { mutableStateOf<String?>(null) }
    var isSubmittingOrder by remember { mutableStateOf(false) }

    var confirmedDraft by remember { mutableStateOf<PendingOrderEntity?>(null) }
    var confirmedOrderId by remember { mutableStateOf<String?>(null) }
    var confirmedSynced by remember { mutableStateOf(false) }
    var confirmedMsg by remember { mutableStateOf<String?>(null) }

    var selectedTechProfile by remember { mutableStateOf<TechnicianProfile?>(null) }
    var trackingOrderId by remember { mutableStateOf<String?>(null) }
    var trackingOrderFallback by remember { mutableStateOf<ServiceOrder?>(null) }
    var invoiceTargetOrder by remember { mutableStateOf<ServiceOrder?>(null) }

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

    val openBooking: (ServiceCategory?, SubServiceItem?, TechnicianProfile?, String?) -> Unit = { cat, sub, tech, warrantyId ->
        if (cat != null) mainVm.recordRecentService(cat.id)
        bookingInitCategory = cat
        bookingInitSub = sub
        bookingPreselectedTech = tech
        warrantyParentOrderId = warrantyId
        route = AppRoute.BOOKING
    }

    val activeTrackingOrder = remember(trackingOrderId, myOrders, techOrders, adminOrders, trackingOrderFallback) {
        val id = trackingOrderId
        if (id == null) trackingOrderFallback
        else myOrders.firstOrNull { it.id == id }
            ?: techOrders.firstOrNull { it.id == id }
            ?: adminOrders.firstOrNull { it.id == id }
            ?: trackingOrderFallback
    }

    if (route != AppRoute.MAIN_TABS) {
        BackHandler {
            route = when (route) {
                AppRoute.TECHNICIAN_PROFILE -> AppRoute.TECHNICIANS_LIST
                AppRoute.BOOKING_CONFIRMATION -> AppRoute.MAIN_TABS
                AppRoute.LOGIN -> previousRouteBeforeLogin
                else -> AppRoute.MAIN_TABS
            }
        }
    } else if (selectedTab != 0) {
        BackHandler { selectedTab = 0 }
    }

    val reviewedOrderIds = remember(reviews, currentUid) {
        reviews
            .filter { !it.orderId.isNullOrBlank() && (currentUid == null || it.userId == currentUid) }
            .mapNotNull { it.orderId }
            .toSet()
    }

    val navItems = listOf(
        AppStrings.navHome.get(prefs.language) to Icons.Default.Home,
        AppStrings.navServices.get(prefs.language) to Icons.Default.Build,
        AppStrings.navOrders.get(prefs.language) to Icons.Default.ReceiptLong,
        AppStrings.navNotifications.get(prefs.language) to Icons.Default.Notifications,
        AppStrings.navAccount.get(prefs.language) to Icons.Default.Person
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (route == AppRoute.MAIN_TABS) {
                    val currentLocationText = prefs.defaultAddress
                        .ifBlank { prefs.savedAddresses.firstOrNull().orEmpty() }
                        .ifBlank { AppStrings.tr(prefs.language, "تندوف، الجزائر", "Tindouf, Algérie") }
                    val greetName = (userProfile?.displayName ?: displayName).trim().substringBefore(" ")
                    val subtitle = if (isSignedIn && greetName.isNotBlank()) {
                        AppStrings.tr(prefs.language, "مرحباً، $greetName • خدمتكم هي سر تميزنا", "Bonjour, $greetName • Votre confort")
                    } else {
                        AppStrings.tr(prefs.language, "خدمتكم هي سر تميزنا", "Votre confort, notre excellence")
                    }
                    com.example.core.ui.CurvedBrandHeader(
                        title = "YACINE LDF PRO",
                        subtitle = subtitle,
                        logoRes = R.drawable.yacine_pro_icon_fg,
                        showBottomCurve = selectedTab == 0,
                        locationLabel = if (selectedTab == 0) currentLocationText else null,
                        locationActionLabel = if (selectedTab == 0) AppStrings.tr(prefs.language, "تعديل", "Modifier") else null,
                        onLocationClick = if (selectedTab == 0) {
                            { showAddressPickerDialog = true }
                        } else null
                    ) {
                        IconButton(
                            onClick = { selectedTab = 3 },
                            modifier = Modifier.testTag("notifications_bell_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(containerColor = BrandGold, contentColor = BrandBlueDeep) {
                                            Text(unreadCount.toString(), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "الإشعارات", tint = Color.White)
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
                                contentDescription = "تبديل المظهر",
                                tint = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        IconButton(
                            onClick = { selectedTab = 4 },
                            modifier = Modifier.testTag("header_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = AppStrings.tr(prefs.language, "الملف الشخصي", "Profil"),
                                tint = BrandGold
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (route == AppRoute.MAIN_TABS) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            androidx.compose.material3.HorizontalDivider(
                                thickness = 0.6.dp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                navItems.forEachIndexed { idx, (label, icon) ->
                                    val selected = selectedTab == idx
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            showContactMenu = false
                                            selectedTab = idx
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = BrandBluePrimary,
                                            selectedTextColor = BrandBluePrimary,
                                            indicatorColor = BrandBlueSoft,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        icon = {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                // Restrained gold active indicator pill above selected destination
                                                androidx.compose.animation.AnimatedVisibility(
                                                    visible = selected,
                                                    enter = androidx.compose.animation.scaleIn(tween(180)) + fadeIn(tween(160)),
                                                    exit = androidx.compose.animation.scaleOut(tween(140)) + fadeOut(tween(120))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(bottom = 3.dp)
                                                            .size(width = 18.dp, height = 2.5.dp)
                                                            .clip(RoundedCornerShape(999.dp))
                                                            .background(com.example.ui.theme.LoginGold)
                                                    )
                                                }
                                                if (idx == 3 && unreadCount > 0) {
                                                    BadgedBox(
                                                        badge = {
                                                            Badge(containerColor = BrandGold, contentColor = BrandBlueDeep) {
                                                                Text(unreadCount.toString(), fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                    ) {
                                                        Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
                                                    }
                                                } else {
                                                    Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
                                                }
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        modifier = Modifier.testTag("bottom_nav_$idx")
                                    )
                                }
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                if (route == AppRoute.MAIN_TABS && selectedTab == 0) {
                    val animEnabled = com.example.core.ui.rememberAnimationsEnabled()
                    val fabRotation by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (showContactMenu) 90f else 0f,
                        animationSpec = tween(durationMillis = if (animEnabled) 220 else 0, easing = FastOutSlowInEasing),
                        label = "contact_fab_rotate"
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        AnimatedVisibility(
                            visible = showContactMenu,
                            enter = fadeIn(tween(180)) + androidx.compose.animation.slideInVertically(tween(220)) { it / 3 },
                            exit = fadeOut(tween(140)) + androidx.compose.animation.slideOutVertically(tween(160)) { it / 3 }
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = BrandBluePrimary,
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable {
                                            showContactMenu = false
                                            HardwareHelpers.dialYacine(context)
                                        }
                                        .testTag("fab_call_yacine")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Call,
                                            contentDescription = AppStrings.tr(prefs.language, "اتصال مباشر", "Appeler"),
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = AppStrings.tr(prefs.language, "اتصال: 0669311364", "Appeler"),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = WhatsAppGreen,
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable {
                                            showContactMenu = false
                                            HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أحتاج مساعدة في صيانة جهاز بتندوف.")
                                        }
                                        .testTag("fab_whatsapp_yacine")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Chat,
                                            contentDescription = AppStrings.tr(prefs.language, "واتساب", "WhatsApp"),
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = AppStrings.tr(prefs.language, "واتساب", "WhatsApp"),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        FloatingActionButton(
                            onClick = { showContactMenu = !showContactMenu },
                            containerColor = if (showContactMenu) BrandBlueDeep else BrandBluePrimary,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .border(1.dp, com.example.ui.theme.LoginGold.copy(alpha = 0.55f), CircleShape)
                                .testTag("fab_contact_menu")
                        ) {
                            Icon(
                                imageVector = if (showContactMenu) Icons.Default.Close else Icons.Default.SupportAgent,
                                contentDescription = AppStrings.tr(prefs.language, "خيارات التواصل السريع", "Contacter"),
                                modifier = Modifier.graphicsLayer { rotationZ = fabRotation }
                            )
                        }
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
                    Surface(color = EmergencyRed, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = AppStrings.offlineBanner.get(prefs.language),
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                val layoutDir = LocalLayoutDirection.current
                val rtlSign = if (layoutDir == androidx.compose.ui.unit.LayoutDirection.Rtl) -1 else 1
                val animationsEnabled = com.example.core.ui.rememberAnimationsEnabled()
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
                        when (route) {
                            AppRoute.MAIN_TABS -> AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    if (animationsEnabled) {
                                        val dir = if (targetState > initialState) rtlSign else -rtlSign
                                        (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                            slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { w -> (w / 14) * dir }) togetherWith
                                            (fadeOut(tween(140)) +
                                                slideOutHorizontally(tween(180)) { w -> -(w / 18) * dir })
                                    } else {
                                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    }
                                },
                                label = "main_tab_transition"
                            ) { activeTab ->
                                when (activeTab) {
                                0 -> HomeScreen(
                                    language = prefs.language,
                                    currentAddress = prefs.defaultAddress.ifBlank { prefs.savedAddresses.firstOrNull().orEmpty().ifBlank { ServiceCatalog.tindoufCommunes.first() } },
                                    favoriteServiceIds = prefs.favoriteServiceIds,
                                    recentServiceIds = prefs.recentServiceIds,
                                    weatherState = weatherState,
                                    prayerState = prayerState,
                                    appConfig = appConfig,
                                    technicians = technicians,
                                    orders = myOrders,
                                    reviews = reviews,
                                    isOrdersLoading = myOrdersUi is UiState.Loading,
                                    ordersErrorMessage = (myOrdersUi as? UiState.Error)?.message,
                                    onRetryOrders = { cloudVm?.syncOfflineNow() },
                                    onChangeAddress = { showAddressPickerDialog = true },
                                    onToggleFavorite = { mainVm.toggleFavoriteService(it) },
                                    onOpenEmergency = { showEmergencySheet = true },
                                    onSelectServiceForBooking = { cat -> openBooking(cat, null, null, null) },
                                    onOpenTechniciansList = { route = AppRoute.TECHNICIANS_LIST },
                                    onOpenTechnicianProfile = { tech ->
                                        selectedTechProfile = tech
                                        route = AppRoute.TECHNICIAN_PROFILE
                                    },
                                    onOpenOrderTracking = { order ->
                                        trackingOrderId = order.id
                                        trackingOrderFallback = order
                                        route = AppRoute.TRACKING
                                    },
                                    onOpenQuickTool = { activeToolSheet = it },
                                    onSeeAllReviews = { route = AppRoute.REVIEWS },
                                    onOpenAllServices = { selectedTab = 1 },
                                    onOpenOrders = { selectedTab = 2 }
                                )

                                1 -> ServicesScreen(
                                    language = prefs.language,
                                    favoriteIds = prefs.favoriteServiceIds,
                                    onToggleFavorite = { mainVm.toggleFavoriteService(it) },
                                    onBookSubService = { cat, sub -> openBooking(cat, sub, null, null) }
                                )

                                2 -> OrdersScreen(
                                    language = prefs.language,
                                    isSignedIn = isSignedIn,
                                    orders = myOrders,
                                    pendingDrafts = pendingDrafts,
                                    reviewedOrderIds = reviewedOrderIds,
                                    isLoading = myOrdersUi is UiState.Loading,
                                    errorMessage = (myOrdersUi as? UiState.Error)?.message,
                                    onRetry = { cloudVm?.syncOfflineNow() },
                                    onReauth = { openLoginScreen() },
                                    onSignedIn = {},
                                    onOpenLoginScreen = { openLoginScreen() },
                                    onSyncPending = { cloudVm?.syncOfflineNow() },
                                    onOpenTracking = { order ->
                                        trackingOrderId = order.id
                                        trackingOrderFallback = order
                                        route = AppRoute.TRACKING
                                    },
                                    onRespondQuote = { order, approved -> cloudVm?.respondToQuote(order, approved) },
                                    onConfirmProposedSlot = { order -> cloudVm?.confirmProposedSlot(order) },
                                    onCancelOrder = { cloudVm?.cancelOrder(it) },
                                    onRescheduleOrder = { order, d, s, n -> cloudVm?.rescheduleOrder(order, d, s, n) },
                                    onRequestWarrantyOrder = { parent ->
                                        val cat = ServiceCatalog.serviceCategories.firstOrNull { it.titleAr == parent.deviceType }
                                            ?: ServiceCatalog.serviceCategories.first()
                                        openBooking(cat, null, null, parent.id)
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
                                            orderId = order.id,
                                            technicianUid = order.assignedTechUid
                                        )
                                    },
                                    observeChat = cloudVm?.let { vm -> { oid, owner -> vm.observeOrderChat(oid, owner) } },
                                    onSendChat = cloudVm?.let { vm -> { oid, owner, txt -> vm.sendOrderMessage(oid, owner, txt) } }
                                )

                                3 -> NotificationsScreen(
                                    language = prefs.language,
                                    notifications = notifications,
                                    onMarkAllRead = { mainVm.markNotificationsRead() },
                                    onOpenOrders = { selectedTab = 2 }
                                )

                                else -> AccountScreen(
                                    prefs = prefs,
                                    isSignedIn = isSignedIn,
                                    isAdmin = isAdmin,
                                    isVerifiedTech = isVerifiedTech,
                                    userEmail = userEmail,
                                    userProfile = userProfile,
                                    orders = myOrders,
                                    onSignedIn = {},
                                    onSignedOut = { mainVm.setTechnicianMode(false) },
                                    onUpdateProfile = { n, ph, addrs -> cloudVm?.updateMyProfile(n, ph, addrs) },
                                    onAddSavedAddress = { mainVm.addSavedAddress(it) },
                                    onRemoveSavedAddress = { mainVm.removeSavedAddress(it) },
                                    onSetDefaultAddress = { mainVm.setDefaultAddress(it) },
                                    onSetLanguage = { mainVm.setLanguage(it) },
                                    onSetThemeMode = { mainVm.setThemeMode(it) },
                                    onSetAccentId = { mainVm.setAccentId(it) },
                                    onSetDynamicColor = { mainVm.setDynamicColor(it) },
                                    onSetPrayerLock = { mainVm.setPrayerLock(it) },
                                    onReplayOnboarding = { mainVm.setHasSeenOnboarding(false) },
                                    onOpenOrders = { selectedTab = 2 },
                                    onOpenReviews = { route = AppRoute.REVIEWS },
                                    onOpenTechnicians = { route = AppRoute.TECHNICIANS_LIST },
                                    onOpenNotifications = { selectedTab = 3 },
                                    onOpenQuickTool = { activeToolSheet = it },
                                    onOpenTechWorkspace = { route = AppRoute.TECH_WORKSPACE },
                                    onOpenAdminDashboard = {
                                        adminInitialTab = 0
                                        route = AppRoute.ADMIN_DASHBOARD
                                    },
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
                                    },
                                    onOpenLoginScreen = { openLoginScreen() }
                                )
                                }
                            }

                            AppRoute.BOOKING -> BookingWizardScreen(
                                language = prefs.language,
                                initialCategory = bookingInitCategory,
                                initialSubService = bookingInitSub,
                                preselectedTechnician = bookingPreselectedTech,
                                warrantyOrderId = warrantyParentOrderId,
                                defaultName = userProfile?.displayName ?: (if (isSignedIn) displayName else ""),
                                defaultPhone = userProfile?.phone.orEmpty(),
                                defaultAddress = prefs.defaultAddress,
                                savedAddresses = prefs.savedAddresses,
                                bookedSlots = bookedSlots,
                                isOnline = isOnline,
                                isSignedIn = isSignedIn,
                                isSubmitting = isSubmittingOrder,
                                onOpenAiDiagnostic = { activeToolSheet = QuickToolDestination.AI_DIAGNOSTIC },
                                onSubmitOrder = { draft, reqTech, openWhatsAppAfter ->
                                    isSubmittingOrder = true
                                    val fullAddr = listOf(draft.commune, draft.address).filter { it.isNotBlank() }.joinToString(" - ")
                                    if (fullAddr.isNotBlank()) {
                                        mainVm.addSavedAddress(fullAddr)
                                        mainVm.setDefaultAddress(fullAddr)
                                    }
                                    if (cloudVm != null && isOnline) {
                                        cloudVm.submitOrder(
                                            draft = draft,
                                            requestedTechUid = reqTech?.userId,
                                            requestedTechName = reqTech?.displayName
                                        ) { synced, orderIdOrMsg ->
                                            scope.launch {
                                                isSubmittingOrder = false
                                                if (!synced && orderIdOrMsg.contains("محجوز")) {
                                                    snackbarHostState.showSnackbar(orderIdOrMsg)
                                                } else {
                                                    confirmedDraft = draft
                                                    confirmedOrderId = if (synced) orderIdOrMsg else null
                                                    confirmedSynced = synced
                                                    confirmedMsg = if (synced) null else orderIdOrMsg
                                                    if (synced) showConfetti = true
                                                    route = AppRoute.BOOKING_CONFIRMATION
                                                }
                                            }
                                        }
                                    } else {
                                        scope.launch {
                                            mainVm.saveOfflineDraft(draft)
                                            isSubmittingOrder = false
                                            confirmedDraft = draft
                                            confirmedOrderId = null
                                            confirmedSynced = false
                                            confirmedMsg = AppStrings.tr(prefs.language, "حُفظ الطلب محلياً وسيتم رفعه عند عودة الإنترنت.", "Enregistré localement en attente de connexion.")
                                            route = AppRoute.BOOKING_CONFIRMATION
                                        }
                                    }
                                    if (openWhatsAppAfter) {
                                        val waMsg = "طلب صيانة ${draft.orderNumber}\nالاسم: ${draft.customerName}\nالهاتف: ${draft.customerPhone}\nالجهاز: ${draft.deviceType} (${draft.brand})\nالعطل: ${draft.faultTitle}\nالموعد: ${draft.scheduledDate} ${draft.timeSlot}"
                                        HardwareHelpers.openWhatsApp(context, waMsg)
                                    }
                                },
                                onBack = { route = AppRoute.MAIN_TABS }
                            )

                            AppRoute.BOOKING_CONFIRMATION -> {
                                val draft = confirmedDraft
                                if (draft == null) {
                                    route = AppRoute.MAIN_TABS
                                } else {
                                    BookingConfirmationScreen(
                                        language = prefs.language,
                                        draft = draft,
                                        syncedOrderId = confirmedOrderId,
                                        syncedToCloud = confirmedSynced,
                                        syncMessage = confirmedMsg,
                                        onTrackOrder = {
                                            val id = confirmedOrderId
                                            if (id != null) {
                                                trackingOrderId = id
                                                trackingOrderFallback = myOrders.firstOrNull { it.id == id }
                                                route = AppRoute.TRACKING
                                            } else {
                                                selectedTab = 2
                                                route = AppRoute.MAIN_TABS
                                            }
                                        },
                                        onOpenOrders = {
                                            selectedTab = 2
                                            route = AppRoute.MAIN_TABS
                                        },
                                        onGoHome = {
                                            selectedTab = 0
                                            route = AppRoute.MAIN_TABS
                                        }
                                    )
                                }
                            }

                            AppRoute.TRACKING -> {
                                val order = activeTrackingOrder
                                if (order == null) {
                                    route = AppRoute.MAIN_TABS
                                } else {
                                    InterventionTrackingScreen(
                                        language = prefs.language,
                                        order = order,
                                        observeChat = cloudVm?.let { vm -> { oid, owner -> vm.observeOrderChat(oid, owner) } },
                                        onSendChat = cloudVm?.let { vm -> { oid, owner, txt -> vm.sendOrderMessage(oid, owner, txt) } },
                                        onRespondQuote = { approved -> cloudVm?.respondToQuote(order, approved) },
                                        onConfirmProposedSlot = { cloudVm?.confirmProposedSlot(order) },
                                        onOpenInvoice = { invoiceTargetOrder = order },
                                        onBack = { route = AppRoute.MAIN_TABS }
                                    )
                                }
                            }

                            AppRoute.TECHNICIANS_LIST -> TechniciansListScreen(
                                language = prefs.language,
                                technicians = technicians,
                                reviews = reviews,
                                isAdmin = isAdmin,
                                onSelectTechnician = { tech ->
                                    selectedTechProfile = tech
                                    route = AppRoute.TECHNICIAN_PROFILE
                                },
                                onBookWithoutPreference = { openBooking(null, null, null, null) },
                                onOpenAdminTechnicians = {
                                    adminInitialTab = 1
                                    route = AppRoute.ADMIN_DASHBOARD
                                },
                                onBack = { route = AppRoute.MAIN_TABS }
                            )

                            AppRoute.TECHNICIAN_PROFILE -> {
                                val tech = selectedTechProfile
                                if (tech == null) {
                                    route = AppRoute.TECHNICIANS_LIST
                                } else {
                                    TechnicianProfileScreen(
                                        language = prefs.language,
                                        tech = tech,
                                        reviews = reviews,
                                        onBookWithTech = { selected -> openBooking(null, null, selected, null) },
                                        onBack = { route = AppRoute.TECHNICIANS_LIST }
                                    )
                                }
                            }

                            AppRoute.REVIEWS -> Column(modifier = Modifier.fillMaxSize()) {
                                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = { route = AppRoute.MAIN_TABS }) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                                        }
                                        Text(
                                            AppStrings.tr(prefs.language, "آراء وتقييمات العملاء", "Avis des clients"),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                                ReviewsScreen(
                                    language = prefs.language,
                                    isSignedIn = isSignedIn,
                                    defaultAuthorName = userProfile?.displayName ?: displayName,
                                    reviews = reviews,
                                    onSignedIn = {},
                                    onAddReview = { author, r, q, s, p, c, msg ->
                                        cloudVm?.addReview(author, r, q, s, p, c, msg, null, null)
                                    },
                                    onOpenLoginScreen = { openLoginScreen() }
                                )
                            }

                            AppRoute.TECH_WORKSPACE -> ProWorkspaceScreen(
                                language = prefs.language,
                                isAdmin = isAdmin,
                                isVerifiedTech = isVerifiedTech,
                                myTechProfile = technicians.firstOrNull { it.userId == currentUid },
                                orders = if (isAdmin) adminOrders else techOrders,
                                bookedSlots = bookedSlots,
                                inventory = inventory,
                                reviews = reviews,
                                busyOrderIds = busyOrderIds,
                                onToggleAvailability = { avail -> cloudVm?.toggleMyAvailability(avail) },
                                onAcceptOrder = { o ->
                                    val techName = technicians.firstOrNull { it.userId == currentUid }?.displayName ?: "Yacine — YACINE LDF PRO"
                                    cloudVm?.acceptOrderAtomically(o, techName, isAdmin)
                                },
                                onRefuseOrder = { o, reason ->
                                    cloudVm?.refuseOrderAtomically(o, reason)
                                },
                                onProposeSlot = { o, d, s, n ->
                                    cloudVm?.proposeAlternativeSlot(o, d, s, n)
                                },
                                onUpdateOrderTech = { o, st, diag, parts, qAmt, qNotes, eta, lat, lng, label ->
                                    cloudVm?.updateOrderTechnician(o, st, diag, parts, qAmt, qNotes, eta, lat, lng, label)
                                },
                                onAdminRescheduleOrPay = { o, newSt, newDate, newSlot, paid, price, _ ->
                                    cloudVm?.updateOrderAdmin(
                                        orderId = o.id,
                                        status = newSt,
                                        assignedTechName = o.assignedTechName,
                                        assignedTechUid = o.assignedTechUid,
                                        finalPriceDzd = price,
                                        paid = paid,
                                        etaText = o.etaText,
                                        currentHistory = o.statusHistory,
                                        scheduledDate = newDate,
                                        timeSlot = newSlot
                                    )
                                },
                                onReleaseSlot = { slotId -> cloudVm?.releaseBookedSlotAdmin(slotId) },
                                onOpenAdminDashboard = { tabIdx ->
                                    adminInitialTab = tabIdx
                                    route = AppRoute.ADMIN_DASHBOARD
                                },
                                observeChat = cloudVm?.let { vm -> { oid, owner -> vm.observeOrderChat(oid, owner) } },
                                onSendChat = cloudVm?.let { vm -> { oid, owner, txt -> vm.sendOrderMessage(oid, owner, txt) } },
                                onExitToClientMode = { route = AppRoute.MAIN_TABS }
                            )

                            AppRoute.ADMIN_DASHBOARD -> AdminDashboardScreen(
                                language = prefs.language,
                                initialTab = adminInitialTab,
                                orders = adminOrders,
                                technicians = technicians,
                                bookedSlots = bookedSlots,
                                inventory = inventory,
                                users = adminUsers,
                                reviews = reviews,
                                appConfig = appConfig,
                                onUpdateOrder = { id, st, techName, techUid, price, paid, eta, hist, qAmt, qNotes ->
                                    cloudVm?.updateOrderAdmin(id, st, techName, techUid, price, paid, eta, hist, qAmt, qNotes)
                                },
                                onUpsertTechnician = { tech -> cloudVm?.upsertTechnicianAdmin(tech) },
                                onDeleteTechnician = { uid -> cloudVm?.deleteTechnicianAdmin(uid) },
                                onReleaseSlot = { slotId -> cloudVm?.releaseBookedSlotAdmin(slotId) },
                                onUpsertInventoryPart = { cloudVm?.upsertInventoryPartAdmin(it) },
                                onDeleteInventoryPart = { cloudVm?.deleteInventoryPartAdmin(it) },
                                onToggleUserVip = { targetUid, vip -> cloudVm?.toggleUserVipAdmin(targetUid, vip) },
                                onSaveAppConfig = { cloudVm?.saveAppConfigAdmin(it) },
                                onReplyReview = { rid, reply -> cloudVm?.replyReviewAdmin(rid, reply) },
                                onBack = { route = AppRoute.MAIN_TABS }
                            )

                            AppRoute.LOGIN -> PremiumLoginScreen(
                                language = prefs.language,
                                onSignedIn = {
                                    route = previousRouteBeforeLogin
                                },
                                onBack = {
                                    route = previousRouteBeforeLogin
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showAddressPickerDialog) {
            var customAddr by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showAddressPickerDialog = false },
                title = { Text(AppStrings.tr(prefs.language, "عنوان الخدمة في تندوف", "Adresse d'intervention")) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ServiceCatalog.tindoufCommunes) { d ->
                                FilterChip(
                                    selected = prefs.defaultAddress == d,
                                    onClick = {
                                        mainVm.addSavedAddress(d)
                                        mainVm.setDefaultAddress(d)
                                        showAddressPickerDialog = false
                                    },
                                    label = { Text(d) }
                                )
                            }
                        }
                        if (prefs.savedAddresses.isNotEmpty()) {
                            prefs.savedAddresses.forEach { addr ->
                                Surface(
                                    color = if (addr == prefs.defaultAddress) BrandBlueSoft else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            mainVm.setDefaultAddress(addr)
                                            showAddressPickerDialog = false
                                        }
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            if (addr == prefs.defaultAddress) Icons.Default.CheckCircle else Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = BrandBluePrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(addr, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = customAddr,
                            onValueChange = { customAddr = it },
                            label = { Text(AppStrings.tr(prefs.language, "عنوان مخصص جديد", "Nouvelle adresse")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (customAddr.isNotBlank()) {
                            mainVm.addSavedAddress(customAddr.trim())
                            mainVm.setDefaultAddress(customAddr.trim())
                        }
                        showAddressPickerDialog = false
                    }) { Text(AppStrings.tr(prefs.language, "حفظ", "Enregistrer")) }
                },
                dismissButton = { TextButton(onClick = { showAddressPickerDialog = false }) { Text(AppStrings.tr(prefs.language, "إغلاق", "Fermer")) } }
            )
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

        invoiceTargetOrder?.let { invOrder ->
            InvoiceQrDialog(
                order = invOrder,
                onPrint = { PdfInvoiceGenerator.printInvoice(context, invOrder) },
                onShare = { PdfInvoiceGenerator.shareInvoiceSummary(context, invOrder) },
                onPrintReport = { PdfInvoiceGenerator.printInterventionReport(context, invOrder) },
                onShareReport = { PdfInvoiceGenerator.shareInterventionReport(context, invOrder) },
                onDismiss = { invoiceTargetOrder = null }
            )
        }

        when (activeToolSheet) {
            QuickToolDestination.MY_DEVICES -> MyDevicesSheet(
                language = prefs.language,
                isSignedIn = isSignedIn,
                cloudDevices = cloudDevices,
                localDevices = localDevices,
                orders = myOrders,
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
