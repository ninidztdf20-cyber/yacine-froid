package com.example.features.account

import android.os.Build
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.UserPrefsState
import com.example.domain.UserProfile
import com.example.features.auth.GoogleSignInCard
import com.example.features.auth.SignedInStatusRow
import com.example.features.home.QuickToolDestination
import com.example.ui.theme.AppAccentPalettes
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.ThemeMode

@Composable
fun AccountScreen(
    prefs: UserPrefsState,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    userEmail: String?,
    userProfile: UserProfile?,
    onSignedIn: () -> Unit,
    onSignedOut: () -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentId: (String) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetPrayerLock: (Boolean) -> Unit,
    onSetTechnicianMode: (Boolean) -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenQuickTool: (QuickToolDestination) -> Unit,
    onDeleteAccountData: () -> Unit
) {
    val context = LocalContext.current
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Brand / Technician Profile Banner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_yacine_tech),
                        contentDescription = "الفني ياسين",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .border(2.dp, BrandGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("YACINE LDF PRO", style = MaterialTheme.typography.titleLarge)
                        Text(AppStrings.slogan.get(prefs.language), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        Text("تندوف، الجزائر • @yacine.froid37", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Auth Status
        item {
            if (isSignedIn) {
                SignedInStatusRow(
                    displayName = userProfile?.displayName ?: "حسابي",
                    email = userEmail,
                    language = prefs.language,
                    onSignedOut = onSignedOut
                )
            } else {
                GoogleSignInCard(language = prefs.language, onSignedIn = onSignedIn)
            }
        }

        // Technician Mode Toggle (Authorized admins only)
        if (isSignedIn && isAdmin) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Build, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("وضع الفني / المالك", style = MaterialTheme.typography.titleMedium)
                                Text("إدارة الطلبات والمخزون والعملاء والأسعار", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Switch(
                            checked = prefs.technicianModeActive,
                            onCheckedChange = onSetTechnicianMode,
                            modifier = Modifier.testTag("technician_mode_switch")
                        )
                    }
                }
            }
        }

        // Language + Theme Mode
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(AppStrings.tr(prefs.language, "اللغة والمظهر", "Langue & Apparence"), style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.language == "ar",
                            onClick = { onSetLanguage("ar") },
                            label = { Text("العربية (RTL)") },
                            modifier = Modifier.testTag("lang_ar_chip")
                        )
                        FilterChip(
                            selected = prefs.language == "fr",
                            onClick = { onSetLanguage("fr") },
                            label = { Text("Français (LTR)") },
                            modifier = Modifier.testTag("lang_fr_chip")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.AUTO,
                            onClick = { onSetThemeMode(ThemeMode.AUTO) },
                            label = { Text(AppStrings.tr(prefs.language, "تلقائي (ليلي 19-06)", "Auto")) }
                        )
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.LIGHT,
                            onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                            label = { Text(AppStrings.tr(prefs.language, "فاتح", "Clair")) }
                        )
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.DARK,
                            onClick = { onSetThemeMode(ThemeMode.DARK) },
                            label = { Text(AppStrings.tr(prefs.language, "ليلي", "Sombre")) }
                        )
                    }
                    Text(AppStrings.tr(prefs.language, "ألوان التطبيق (6)", "Couleurs d'accent (6)"), style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AppAccentPalettes) { palette ->
                            val selected = prefs.accentId == palette.id
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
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
                            Text("ألوان النظام Material You", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = prefs.useDynamicColor, onCheckedChange = onSetDynamicColor)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("إغلاق مواعيد وقت الصلاة تلقائياً", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = prefs.prayerLockEnabled, onCheckedChange = onSetPrayerLock)
                    }
                }
            }
        }

        // Quick Shortcuts & Tools
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onOpenQuickTool(QuickToolDestination.REWARDS) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مكافآتي ونقاط الولاء")
                    }
                    OutlinedButton(onClick = { onOpenQuickTool(QuickToolDestination.MY_DEVICES) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.DevicesOther, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("سجل أجهزتي")
                    }
                    OutlinedButton(onClick = onReplayOnboarding, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Replay, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إعادة عرض الشرح التعريفي")
                    }
                    OutlinedButton(onClick = { showPrivacyDialog = true }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.PrivacyTip, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("سياسة الخصوصية وشروط الخدمة")
                    }
                }
            }
        }

        // Direct Contact & Social
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { HardwareHelpers.dialYacine(context) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("اتصال")
                }
                Button(
                    onClick = { HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أتواصل معك من تطبيق YACINE LDF PRO") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("واتساب")
                }
                OutlinedButton(onClick = { HardwareHelpers.openUrl(context, HardwareHelpers.TIKTOK_URL) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Text("TikTok")
                }
            }
        }

        if (isSignedIn) {
            item {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حذف حسابي وبياناتي السحابية")
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("سياسة الخصوصية والشروط - YACINE LDF PRO") },
            text = {
                Text(
                    "نحترم خصوصيتك في تندوف:\n" +
                        "• تُستخدم بيانات الاسم والهاتف والموقع الجغرافي فقط لتنفيذ طلبات الصيانة والتواصل المباشر مع الفني.\n" +
                        "• صور الأعطال المختارة تُعالج عبر منتقي الصور الآمن دون صلاحيات قراءة شاملة للذاكرة.\n" +
                        "• يمكنك حذف بياناتك السحابية بالكامل في أي وقت من صفحة حسابي."
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("حسناً") } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("تأكيد حذف البيانات") },
            text = { Text("هل أنت متأكد من حذف ملفك الشخصي وسجل أجهزتك والبيانات المحلية؟ لا يمكن التراجع عن هذا الإجراء.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountData()
                    }
                ) { Text("حذف نهائي") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("تراجع") } }
        )
    }
}
