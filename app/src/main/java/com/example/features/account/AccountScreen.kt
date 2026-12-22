package com.example.features.account

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.UserPrefsState
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceOrder
import com.example.domain.UserProfile
import com.example.features.auth.GoogleSignInCard
import com.example.features.auth.SignedInStatusRow
import com.example.features.home.QuickToolDestination
import com.example.ui.theme.AppAccentPalettes
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.WhatsAppGreen

/**
 * Écran 10 — Profil client
 */
@Composable
fun AccountScreen(
    prefs: UserPrefsState,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    isVerifiedTech: Boolean,
    userEmail: String?,
    userProfile: UserProfile?,
    orders: List<ServiceOrder>,
    onSignedIn: () -> Unit,
    onSignedOut: () -> Unit,
    onUpdateProfile: (displayName: String, phone: String?, addresses: List<String>) -> Unit,
    onAddSavedAddress: (String) -> Unit,
    onRemoveSavedAddress: (String) -> Unit,
    onSetDefaultAddress: (String) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentId: (String) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetPrayerLock: (Boolean) -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenReviews: () -> Unit,
    onOpenTechnicians: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenQuickTool: (QuickToolDestination) -> Unit,
    onOpenTechWorkspace: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onDeleteAccountData: () -> Unit,
    onOpenLoginScreen: () -> Unit = {}
) {
    val context = LocalContext.current
    val lang = prefs.language

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddAddressDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val doneOrdersCount = remember(orders) { orders.count { it.status == "done" } }
    val activeOrdersCount = remember(orders) { orders.count { it.status !in listOf("done", "cancelled", "rejected") } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Header Card (Bright Blue gradient)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(BrandBluePrimary, BrandBlueDeep)))
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.yacine_pro_icon_fg),
                        contentDescription = "شعار YACINE LDF PRO",
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isSignedIn) {
                                userProfile?.displayName?.takeIf { it.isNotBlank() } ?: "YACINE LDF PRO"
                            } else "YACINE LDF PRO",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isSignedIn) (userProfile?.phone?.takeIf { it.isNotBlank() } ?: userEmail ?: AppStrings.city.get(lang))
                            else AppStrings.slogan.get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(color = Color.White.copy(alpha = 0.18f), shape = RoundedCornerShape(999.dp)) {
                                Text(
                                    text = "$doneOrdersCount ${AppStrings.tr(lang, "إصلاح منجز", "réparations")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (activeOrdersCount > 0) {
                                Surface(color = SuccessGreen.copy(alpha = 0.85f), shape = RoundedCornerShape(999.dp)) {
                                    Text(
                                        text = "$activeOrdersCount ${AppStrings.tr(lang, "قيد المتابعة", "en cours")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (isSignedIn) {
                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = AppStrings.tr(lang, "تعديل الملف", "Modifier profil"), tint = Color.White)
                        }
                    }
                }
            }
        }

        // Auth Card
        item {
            if (isSignedIn) {
                SignedInStatusRow(
                    displayName = userProfile?.displayName ?: AppStrings.tr(lang, "حسابي", "Mon compte"),
                    email = userEmail,
                    language = lang,
                    onSignedOut = onSignedOut
                )
            } else {
                GoogleSignInCard(
                    language = lang,
                    onSignedIn = onSignedIn,
                    onOpenLoginScreen = onOpenLoginScreen
                )
            }
        }

        // Role-Gated Workspaces (Écran 11 & Écran 12)
        if (isSignedIn && (isVerifiedTech || isAdmin)) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BrandBluePrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            AppStrings.tr(lang, "مساحات العمل المهنية", "Espaces professionnels"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BrandBluePrimary
                        )
                        Button(
                            onClick = onOpenTechWorkspace,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_tech_workspace_button")
                        ) {
                            Icon(Icons.Default.Engineering, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                AppStrings.tr(lang, "مساحة الفني (المهام المسندة)", "Espace technicien (Missions)"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (isAdmin) {
                            OutlinedButton(
                                onClick = onOpenAdminDashboard,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, BrandBluePrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_admin_dashboard_button")
                            ) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    AppStrings.tr(lang, "لوحة تحكم الإدارة والمخزون والفنيين", "Tableau de bord administrateur"),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Saved Tindouf Addresses Manager
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = BrandBluePrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                AppStrings.tr(lang, "عناويني المحفوظة بتندوف", "Mes adresses à Tindouf"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = { showAddAddressDialog = true },
                            modifier = Modifier.testTag("add_saved_address_button")
                        ) {
                            Icon(Icons.Default.AddLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.tr(lang, "إضافة", "Ajouter"))
                        }
                    }

                    if (prefs.savedAddresses.isEmpty()) {
                        Text(
                            AppStrings.tr(lang, "لا توجد عناوين محفوظة بعد.", "Aucune adresse enregistrée."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        prefs.savedAddresses.forEach { addr ->
                            val isDefault = addr == prefs.defaultAddress
                            Surface(
                                color = if (isDefault) BrandBlueSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSetDefaultAddress(addr) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isDefault) Icons.Default.CheckCircle else Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = if (isDefault) BrandBluePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(addr, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        if (isDefault) {
                                            Text(
                                                AppStrings.tr(lang, "العنوان الافتراضي", "Adresse par défaut"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrandBluePrimary
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onRemoveSavedAddress(addr) }) {
                                        Icon(Icons.Default.Delete, contentDescription = AppStrings.tr(lang, "حذف العنوان", "Supprimer"), tint = EmergencyRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Account Shortcuts (Orders, Warranties, Devices, Rewards, Technicians, Notifications)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    AccountMenuRow(
                        icon = Icons.Default.ReceiptLong,
                        title = AppStrings.tr(lang, "طلباتي وسجل الصيانة", "Mes demandes & historique"),
                        subtitle = "$doneOrdersCount ${AppStrings.tr(lang, "مكتملة", "terminées")} • $activeOrdersCount ${AppStrings.tr(lang, "قيد المتابعة", "en cours")}",
                        onClick = onOpenOrders
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    AccountMenuRow(
                        icon = Icons.Default.EmojiEvents,
                        title = AppStrings.tr(lang, "تقييمات زبائن تندوف", "Avis des clients"),
                        subtitle = AppStrings.tr(lang, "تصفح الآراء الموثقة وإضافة تقييم", "Consulter les avis vérifiés"),
                        onClick = onOpenReviews
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    AccountMenuRow(
                        icon = Icons.Default.VerifiedUser,
                        title = AppStrings.tr(lang, "قائمة الفنيين الموثقين", "Techniciens vérifiés"),
                        subtitle = AppStrings.tr(lang, "عرض التخصصات والتقييمات الحقيقية", "Spécialités et avis authentiques"),
                        onClick = onOpenTechnicians
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    AccountMenuRow(
                        icon = Icons.Default.DevicesOther,
                        title = AppStrings.tr(lang, "سجل أجهزتي المنزلية", "Mes appareils"),
                        subtitle = AppStrings.tr(lang, "تذكيرات الصيانة الدورية", "Rappels d'entretien"),
                        onClick = { onOpenQuickTool(QuickToolDestination.MY_DEVICES) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    AccountMenuRow(
                        icon = Icons.Default.EmojiEvents,
                        title = AppStrings.tr(lang, "مكافآتي ونقاط الولاء", "Récompenses & fidélité"),
                        subtitle = "${userProfile?.loyaltyPoints ?: 0L} ${AppStrings.tr(lang, "نقطة", "points")}",
                        onClick = { onOpenQuickTool(QuickToolDestination.REWARDS) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    AccountMenuRow(
                        icon = Icons.Default.Notifications,
                        title = AppStrings.tr(lang, "مركز الإشعارات", "Notifications"),
                        subtitle = AppStrings.tr(lang, "تنبيهات الطلبات والمواعيد المحلية", "Alertes locales de commandes"),
                        onClick = onOpenNotifications
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    AccountMenuRow(
                        icon = Icons.Default.Replay,
                        title = AppStrings.tr(lang, "إعادة عرض الشاشة الترحيبية", "Revoir l'écran de bienvenue"),
                        subtitle = AppStrings.tr(lang, "جولة تعريفية بالتطبيق", "Présentation rapide"),
                        onClick = onReplayOnboarding
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    AccountMenuRow(
                        icon = Icons.Default.PrivacyTip,
                        title = AppStrings.tr(lang, "سياسة الخصوصية وشروط الخدمة", "Confidentialité & conditions"),
                        subtitle = AppStrings.tr(lang, "التشخيص الأولي مجاني (0 دج)", "Diagnostic gratuit (0 DZD)"),
                        onClick = { showPrivacyDialog = true }
                    )
                }
            }
        }

        // Language + Theme Mode
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(AppStrings.tr(lang, "اللغة والمظهر", "Langue & Apparence"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = lang == "ar",
                            onClick = { onSetLanguage("ar") },
                            label = { Text("العربية (RTL)") },
                            modifier = Modifier.testTag("lang_ar_chip")
                        )
                        FilterChip(
                            selected = lang == "fr",
                            onClick = { onSetLanguage("fr") },
                            label = { Text("Français (LTR)") },
                            modifier = Modifier.testTag("lang_fr_chip")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.LIGHT,
                            onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                            label = { Text(AppStrings.tr(lang, "فاتح", "Clair")) }
                        )
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.DARK,
                            onClick = { onSetThemeMode(ThemeMode.DARK) },
                            label = { Text(AppStrings.tr(lang, "ليلي", "Sombre")) }
                        )
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.AUTO,
                            onClick = { onSetThemeMode(ThemeMode.AUTO) },
                            label = { Text(AppStrings.tr(lang, "تلقائي", "Auto")) }
                        )
                    }
                    Text(AppStrings.tr(lang, "لون التمييز", "Couleur d'accent"), style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppAccentPalettes) { palette ->
                            val selected = prefs.accentId == palette.id
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary)
                                    .border(if (selected) 3.dp else 0.dp, BrandGold, CircleShape)
                                    .clickable { onSetAccentId(palette.id) }
                            )
                        }
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(AppStrings.tr(lang, "ألوان النظام Material You", "Couleurs système Material You"), style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = prefs.useDynamicColor, onCheckedChange = onSetDynamicColor)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(AppStrings.tr(lang, "مراعاة أوقات الصلاة في المواعيد", "Pause prière sur les créneaux"), style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = prefs.prayerLockEnabled, onCheckedChange = onSetPrayerLock)
                    }
                }
            }
        }

        // Honest Service Configuration Note
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = BrandBlueSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        AppStrings.tr(
                            lang,
                            "شفافية تقنية: رفع صور الأعطال إلى السحابة (Firebase Storage)، إشعارات الدفع (FCM)، والخريطة التفاعلية المدمجة (Google Maps SDK) تتطلب تفعيل مفاتيح إضافية في لوحة Firebase/Cloud Console. حالياً تعمل الصور محلياً مع المعاينة، والإشعارات محلياً، ويُفتح GPS الحقيقي عبر تطبيق Google Maps.",
                            "Transparence : le stockage cloud des photos (Firebase Storage), les notifications push (FCM) et la carte intégrée (Google Maps SDK) nécessitent une activation console supplémentaire."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandBlueDeep
                    )
                }
            }
        }

        // Direct Contact & Social
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { HardwareHelpers.dialYacine(context) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.tr(lang, "اتصال", "Appel"))
                }
                Button(
                    onClick = { HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أتواصل معك من تطبيق YACINE LDF PRO") },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.tr(lang, "واتساب", "WhatsApp"))
                }
                OutlinedButton(
                    onClick = { HardwareHelpers.openUrl(context, HardwareHelpers.TIKTOK_URL) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("TikTok")
                }
            }
        }

        if (isSignedIn) {
            item {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppStrings.tr(lang, "حذف حسابي وبياناتي السحابية", "Supprimer mon compte et mes données"))
                }
            }
        }
    }

    if (showEditProfileDialog) {
        var name by remember { mutableStateOf(userProfile?.displayName.orEmpty()) }
        var phone by remember { mutableStateOf(userProfile?.phone.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text(AppStrings.tr(lang, "تعديل المعلومات الشخصية", "Modifier mes informations")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(AppStrings.tr(lang, "الاسم الكامل", "Nom complet")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(AppStrings.tr(lang, "رقم الهاتف", "Téléphone")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onUpdateProfile(name.trim(), phone.trim().ifBlank { null }, prefs.savedAddresses)
                            showEditProfileDialog = false
                        }
                    }
                ) { Text(AppStrings.tr(lang, "حفظ", "Enregistrer")) }
            },
            dismissButton = { TextButton(onClick = { showEditProfileDialog = false }) { Text(AppStrings.tr(lang, "إلغاء", "Annuler")) } }
        )
    }

    if (showAddAddressDialog) {
        var addr by remember { mutableStateOf("") }
        var selectedCommune by remember { mutableStateOf(ServiceCatalog.tindoufCommunes.first()) }
        AlertDialog(
            onDismissRequest = { showAddAddressDialog = false },
            title = { Text(AppStrings.tr(lang, "إضافة عنوان في تندوف", "Ajouter une adresse à Tindouf")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ServiceCatalog.tindoufCommunes) { d ->
                            FilterChip(selected = selectedCommune == d, onClick = { selectedCommune = d }, label = { Text(d) })
                        }
                    }
                    OutlinedTextField(
                        value = addr,
                        onValueChange = { addr = it },
                        label = { Text(AppStrings.tr(lang, "الشارع / معلم قريب", "Rue / Repère")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val full = listOf(selectedCommune, addr.trim()).filter { it.isNotBlank() }.joinToString(" - ")
                    if (full.isNotBlank()) {
                        onAddSavedAddress(full)
                        onSetDefaultAddress(full)
                        showAddAddressDialog = false
                    }
                }) { Text(AppStrings.tr(lang, "حفظ العنوان", "Enregistrer")) }
            },
            dismissButton = { TextButton(onClick = { showAddAddressDialog = false }) { Text(AppStrings.tr(lang, "إلغاء", "Annuler")) } }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(AppStrings.tr(lang, "سياسة الخصوصية - YACINE LDF PRO", "Confidentialité - YACINE LDF PRO")) },
            text = {
                Text(
                    AppStrings.tr(
                        lang,
                        "• التشخيص الأولي مجاني دائماً (0 دج).\n• تُستخدم بيانات الاسم والهاتف والموقع لتنفيذ طلبات الصيانة فقط.\n• لا يتم جمع صور إلا عند اختيارك أو التقاطك لصورة العطل.\n• يمكنك حذف بياناتك السحابية بالكامل في أي وقت.",
                        "• Diagnostic initial gratuit (0 DZD).\n• Vos coordonnées servent uniquement au suivi des interventions.\n• Vous pouvez supprimer vos données cloud à tout moment."
                    )
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text(AppStrings.tr(lang, "حسناً", "OK")) } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(AppStrings.tr(lang, "تأكيد حذف البيانات", "Confirmer la suppression")) },
            text = { Text(AppStrings.tr(lang, "هل أنت متأكد من حذف ملفك الشخصي وسجل أجهزتك والبيانات المحلية؟ لا يمكن التراجع.", "Supprimer définitivement votre profil et vos appareils ?")) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountData()
                    }
                ) { Text(AppStrings.tr(lang, "حذف نهائي", "Supprimer")) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(AppStrings.tr(lang, "تراجع", "Annuler")) } }
        )
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = BrandBlueSoft,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
