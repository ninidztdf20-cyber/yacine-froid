package com.example.features.updates

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.UiMappers
import com.example.core.ui.rememberAnimationsEnabled
import com.example.domain.AppConfig
import com.example.domain.ServiceOrder
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen
import com.example.widget.YacineHomeWidgetProvider

/**
 * Lightweight SharedPreferences store for update dismissal, deduplicated "onway" alerts,
 * and sharing the latest active order summary with the Android Home Screen Widget.
 */
object AppUpdateAndWidgetStore {
    private const val PREFS_NAME = "yacine_updates_widget_prefs"
    private const val KEY_DISMISSED_VERSION = "dismissed_update_version_code"
    private const val KEY_NOTIFIED_ONWAY_IDS = "notified_onway_order_ids"
    private const val KEY_WIDGET_HAS_ORDER = "widget_has_order"
    private const val KEY_WIDGET_ORDER_LINE = "widget_order_line"
    private const val KEY_WIDGET_ORDER_META = "widget_order_meta"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getDismissedVersionCode(context: Context): Long =
        prefs(context).getLong(KEY_DISMISSED_VERSION, -1L)

    fun setDismissedVersionCode(context: Context, versionCode: Long) {
        prefs(context).edit().putLong(KEY_DISMISSED_VERSION, versionCode).apply()
    }

    fun shouldNotifyOnWay(context: Context, orderId: String): Boolean {
        val current = prefs(context).getStringSet(KEY_NOTIFIED_ONWAY_IDS, emptySet()).orEmpty()
        return orderId !in current
    }

    fun markOnWayNotified(context: Context, orderId: String) {
        val next = prefs(context).getStringSet(KEY_NOTIFIED_ONWAY_IDS, emptySet()).orEmpty().toMutableSet()
        next.add(orderId)
        prefs(context).edit().putStringSet(KEY_NOTIFIED_ONWAY_IDS, next).apply()
    }

    fun saveWidgetOrderSummary(context: Context, activeOrder: ServiceOrder?, language: String) {
        val edit = prefs(context).edit()
        if (activeOrder == null) {
            edit.putBoolean(KEY_WIDGET_HAS_ORDER, false)
                .remove(KEY_WIDGET_ORDER_LINE)
                .remove(KEY_WIDGET_ORDER_META)
        } else {
            val shortId = activeOrder.id.takeLast(6).ifBlank { activeOrder.id.take(6) }.uppercase()
            val statusLabel = UiMappers.statusLabel(activeOrder.status, language)
            val eta = activeOrder.etaText?.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
            edit.putBoolean(KEY_WIDGET_HAS_ORDER, true)
                .putString(KEY_WIDGET_ORDER_LINE, "${activeOrder.deviceType} (#$shortId)")
                .putString(KEY_WIDGET_ORDER_META, "الحالة: $statusLabel$eta")
        }
        edit.apply()

        // Immediately push update to all placed Home Screen widgets
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, YacineHomeWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
            val intent = Intent(context, YacineHomeWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }
    }

    fun readWidgetOrderSummary(context: Context): Pair<String, String>? {
        val p = prefs(context)
        if (!p.getBoolean(KEY_WIDGET_HAS_ORDER, false)) return null
        val line = p.getString(KEY_WIDGET_ORDER_LINE, null)?.takeIf { it.isNotBlank() } ?: return null
        val meta = p.getString(KEY_WIDGET_ORDER_META, null).orEmpty()
        return line to meta
    }

    fun isInstalledFromGooglePlay(context: Context): Boolean {
        return try {
            val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstallerPackageName(context.packageName)
            }
            installer == "com.android.vending"
        } catch (_: Exception) {
            false
        }
    }

    fun openSafeUpdateSource(context: Context, config: AppConfig) {
        if (isInstalledFromGooglePlay(context)) {
            val marketUri = Uri.parse("market://details?id=${context.packageName}")
            val playWebUri = Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, marketUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
                context.startActivity(Intent(Intent.ACTION_VIEW, playWebUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        } else {
            val safeUrl = config.apkDownloadUrl.trim()
            if (safeUrl.startsWith("https://")) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) {
                    HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أريد رابط التحديث الأخير لتطبيق YACINE LDF PRO.")
                }
            } else {
                HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أريد رابط التحديث الرسمي لتطبيق YACINE LDF PRO (الإصدار ${config.latestVersionName}).")
            }
        }
    }
}

/**
 * Rocket-animated update dialog supporting optional ("لاحقًا") and critical forced updates.
 */
@Composable
fun UpdateRocketDialog(
    language: String,
    config: AppConfig,
    onDismissLater: () -> Unit
) {
    val context = LocalContext.current
    val animEnabled = rememberAnimationsEnabled()
    val isForced = BuildConfig.VERSION_CODE.toLong() < config.minSupportedVersionCode
    val isPlayStore = remember { AppUpdateAndWidgetStore.isInstalledFromGooglePlay(context) }

    val highlights = remember(config.updateHighlights) {
        config.updateHighlights
            .lines()
            .map { it.trim().removePrefix("•").removePrefix("-").trim() }
            .filter { it.isNotBlank() }
            .ifEmpty {
                listOf(
                    AppStrings.tr(language, "تحسينات في سرعة واستقرار التطبيق", "Améliorations de rapidité et stabilité"),
                    AppStrings.tr(language, "إشعارات أدق لوصول الفني", "Notifications précises d'arrivée du technicien"),
                    AppStrings.tr(language, "إصلاحات أمنية ومظهر محدّث", "Correctifs de sécurité et interface améliorée")
                )
            }
    }

    val inf = rememberInfiniteTransition(label = "rocket_launch")
    val rocketOffsetY by if (animEnabled) {
        inf.animateFloat(
            initialValue = 4f,
            targetValue = -8f,
            animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "rocket_y"
        )
    } else {
        androidx.compose.runtime.rememberUpdatedState(0f)
    }
    val flameScale by if (animEnabled) {
        inf.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.25f,
            animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
            label = "flame_s"
        )
    } else {
        androidx.compose.runtime.rememberUpdatedState(1f)
    }

    Dialog(
        onDismissRequest = { if (!isForced) onDismissLater() },
        properties = DialogProperties(
            dismissOnBackPress = !isForced,
            dismissOnClickOutside = !isForced
        )
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("update_rocket_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Royal-blue + gold rocket launch hero header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(BrandBluePrimary, Color(0xFF0D47A1), Color(0xFF1A237E))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle stars + golden launch trail
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(Color.White.copy(alpha = 0.35f), 4f, Offset(size.width * 0.16f, size.height * 0.25f))
                        drawCircle(BrandGold.copy(alpha = 0.55f), 5f, Offset(size.width * 0.82f, size.height * 0.28f))
                        drawCircle(Color.White.copy(alpha = 0.28f), 3f, Offset(size.width * 0.72f, size.height * 0.72f))
                        drawCircle(BrandGold.copy(alpha = 0.35f), 4f, Offset(size.width * 0.22f, size.height * 0.68f))
                        // Glowing exhaust cone under rocket
                        val cx = size.width / 2f
                        val baseY = size.height * 0.72f
                        val flamePath = Path().apply {
                            moveTo(cx - 18f, baseY)
                            lineTo(cx, baseY + 34f * flameScale)
                            lineTo(cx + 18f, baseY)
                            close()
                        }
                        drawPath(flamePath, color = BrandGold.copy(alpha = 0.85f))
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, BrandGold.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .size(74.dp)
                            .graphicsLayer { translationY = rocketOffsetY.dp.toPx() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = "تحديث جديد",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isForced) Color(0xFFDC2626) else BrandGold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (isForced) AppStrings.tr(language, "تحديث مهم", "Critique")
                            else "v${config.latestVersionName}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isForced) {
                            AppStrings.tr(language, "يتوفر تحديث ضروري لمتابعة الاستخدام", "Mise à jour critique requise")
                        } else {
                            AppStrings.tr(language, "إصدار جديد جاهز للانطلاق!", "Nouvelle version disponible !")
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = AppStrings.tr(
                            language,
                            "الإصدار الحالي: ${BuildConfig.VERSION_NAME} ← الجديد: ${config.latestVersionName}",
                            "Actuelle : ${BuildConfig.VERSION_NAME} → Nouvelle : ${config.latestVersionName}"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = LightTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BrandBlueSoft.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = AppStrings.tr(language, "ما الجديد في هذا التحديث:", "Nouveautés :"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = BrandBluePrimary
                            )
                            highlights.forEach { line ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp).padding(top = 1.dp))
                                    Text(line, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 17.sp)
                                }
                            }
                        }
                    }

                    // Safe source badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                        Text(
                            text = if (isPlayStore) {
                                AppStrings.tr(language, "تحديث آمن عبر متجر Google Play", "Mise à jour sécurisée Google Play")
                            } else if (config.apkDownloadUrl.startsWith("https://")) {
                                AppStrings.tr(language, "رابط APK مباشر وآمن (HTTPS) من الخادم الرسمي", "Lien APK officiel sécurisé (HTTPS)")
                            } else {
                                AppStrings.tr(language, "احصل على النسخة الرسمية عبر واتساب الدعم", "Lien officiel via support WhatsApp")
                            },
                            fontSize = 10.5.sp,
                            color = LightTextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isForced) {
                            OutlinedButton(
                                onClick = onDismissLater,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("update_later_button")
                            ) {
                                Text(AppStrings.tr(language, "لاحقًا", "Plus tard"), fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = { AppUpdateAndWidgetStore.openSafeUpdateSource(context, config) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                            modifier = Modifier
                                .weight(1.35f)
                                .height(48.dp)
                                .testTag("update_now_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlayStore) AppStrings.tr(language, "تحديث الآن", "Mettre à jour")
                                else AppStrings.tr(language, "تنزيل التحديث", "Télécharger"),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Friendly full-screen maintenance mode view shown during server work (admins bypass it).
 */
@Composable
fun MaintenanceModeScreen(
    language: String,
    config: AppConfig
) {
    val context = LocalContext.current
    val animEnabled = rememberAnimationsEnabled()
    val inf = rememberInfiniteTransition(label = "maint_pulse")
    val pulse by if (animEnabled) {
        inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "maint_scale"
        )
    } else {
        androidx.compose.runtime.rememberUpdatedState(1f)
    }

    val message = config.maintenanceMessage.ifBlank {
        AppStrings.tr(
            language,
            "نقوم حالياً بأعمال صيانة وتحسين لخدمتكم بشكل أسرع في تندوف. سنعود خلال وقت قصير!",
            "Maintenance en cours pour améliorer nos services à Tindouf. Retour imminent !"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(BrandBluePrimary, Color(0xFF0A2A66)))
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = BrandGoldSoft,
                    modifier = Modifier
                        .size(84.dp)
                        .graphicsLayer { scaleX = pulse; scaleY = pulse }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Build, contentDescription = null, tint = BrandGold, modifier = Modifier.size(40.dp))
                    }
                }
                Text(
                    text = AppStrings.tr(language, "التطبيق تحت الصيانة", "Maintenance en cours"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandBluePrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LightTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
                if (config.workingHoursAr.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = BrandGold, modifier = Modifier.size(16.dp))
                        Text(config.workingHoursAr, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BrandBluePrimary)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { HardwareHelpers.dialYacine(context) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(AppStrings.tr(language, "اتصال طوارئ", "Appeler"), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { HardwareHelpers.openWhatsApp(context, "السلام عليكم ياسين، أحتاج مساعدة عاجلة أثناء صيانة التطبيق.") },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class ReleaseNoteEntry(
    val version: String,
    val dateLabel: String,
    val bullets: List<String>
)

/**
 * "ما الجديد" version history bottom sheet displaying real releases + remote latest notes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewHistorySheet(
    language: String,
    appConfig: AppConfig?,
    onCheckUpdateNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val entries = remember(appConfig, language) {
        buildList {
            if (appConfig != null && appConfig.latestVersionCode > BuildConfig.VERSION_CODE.toLong()) {
                add(
                    ReleaseNoteEntry(
                        version = "v${appConfig.latestVersionName} (جديد)",
                        dateLabel = AppStrings.tr(language, "متاح الآن", "Disponible"),
                        bullets = appConfig.updateHighlights.lines().map { it.trim().removePrefix("•").removePrefix("-").trim() }.filter { it.isNotBlank() }
                            .ifEmpty { listOf("تحسينات وأمان وإصلاحات جديدة من الخادم الرسمي.") }
                    )
                )
            }
            add(
                ReleaseNoteEntry(
                    version = "v${BuildConfig.VERSION_NAME} (الحالي)",
                    dateLabel = "2026-12",
                    bullets = listOf(
                        "نظام التحديثات الذكي (اختياري/إلزامي) ووضع الصيانة عن بُعد.",
                        "قصص يومية في أعلى الرئيسية (عروض، إصلاحات، نصائح) وثيمات رمضان والعيد والصيف.",
                        "تحديث ويدجت الشاشة الرئيسية بحالة الطلب النشط وتنبيه فوري عند انطلاق الفني.",
                        "المعلم ياسين، خريطة المنزل التفاعلية، بطاقة الضمان الذهبية، ومقياس نقاط الولاء.",
                        "دعم اللغة العربية والدارجة الجزائرية والفرنسية مع اهتزازات لمسية."
                    )
                )
            )
            add(
                ReleaseNoteEntry(
                    version = "v0.9 (التصميم الجديد)",
                    dateLabel = "2026-11",
                    bullets = listOf(
                        "تجديد واجهة الرئيسية باللونين الأزرق الملكي والذهبي مع خط Cairo.",
                        "شاشة الدخول الحديثة والوضع الزجاجي والقائمة السفلية المنحنية."
                    )
                )
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = BrandBluePrimary)
                    Text(
                        text = AppStrings.tr(language, "ما الجديد وسجل الإصدارات", "Nouveautés & versions"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandBluePrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }

            entries.forEach { entry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandBlueSoft.copy(alpha = 0.45f),
                    border = BorderStroke(0.8.dp, BrandBluePrimary.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.NewReleases, contentDescription = null, tint = BrandGold, modifier = Modifier.size(18.dp))
                                Text(entry.version, fontWeight = FontWeight.ExtraBold, color = BrandBluePrimary, fontSize = 14.sp)
                            }
                            Text(entry.dateLabel, fontSize = 11.sp, color = LightTextSecondary)
                        }
                        entry.bullets.forEach { b ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("•", color = BrandGold, fontWeight = FontWeight.ExtraBold)
                                Text(b, fontSize = 12.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onCheckUpdateNow,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("whats_new_check_update_button")
            ) {
                Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(AppStrings.tr(language, "التحقق من وجود تحديثات الآن", "Vérifier les mises à jour"), fontWeight = FontWeight.Bold)
            }
        }
    }
}
