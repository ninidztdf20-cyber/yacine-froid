package com.example.features.notifications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.core.ui.EmptyStateCard
import com.example.data.local.LocalNotificationEntity
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    language: String,
    notifications: List<LocalNotificationEntity>,
    onMarkAllRead: () -> Unit,
    onOpenOrders: () -> Unit
) {
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val timeFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("notifications_full_page"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        AppStrings.tr(language, "الإشعارات والتنبيهات", "Notifications"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        if (unreadCount > 0)
                            AppStrings.tr(language, "$unreadCount تنبيه غير مقروء", "$unreadCount non lue(s)")
                        else
                            AppStrings.tr(language, "كل التنبيهات مقروءة", "Tout est lu"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (unreadCount > 0) {
                    TextButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("notifications_mark_all_read")
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.tr(language, "قراءة الكل", "Tout lire"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Honest note regarding local-only notifications vs unprovisioned FCM
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandBlueSoft),
                border = BorderStroke(1.dp, BrandBluePrimary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        AppStrings.tr(
                            language,
                            "تُعرض هنا التنبيهات المحلية الفعلية للطلبات والتذكيرات المسجلة على هذا الجهاز. إشعارات الدفع عن بُعد (FCM) غير مفعّلة بعد على الخادم.",
                            "Cette page affiche les alertes locales enregistrées sur cet appareil. Les notifications push distantes (FCM) ne sont pas encore configurées."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandBlueDeep
                    )
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.NotificationsNone,
                    illustrationRes = com.example.R.drawable.img_empty_orders,
                    title = AppStrings.tr(language, "لا توجد إشعارات حالياً", "Aucune notification pour l'instant"),
                    subtitle = AppStrings.tr(
                        language,
                        "ستظهر هنا تحديثات طلبات الصيانة وتذكيرات أجهزتك المسجلة محلياً.",
                        "Les mises à jour de vos demandes et rappels d'entretien apparaîtront ici."
                    ),
                    actionLabel = AppStrings.tr(language, "عرض طلباتي", "Voir mes demandes"),
                    onAction = onOpenOrders
                )
            }
        } else {
            items(notifications, key = { it.id }) { n ->
                val (icon, tint) = when (n.category) {
                    "order" -> Icons.Default.Build to BrandBluePrimary
                    "reminder" -> Icons.Default.CalendarMonth to WarningAmber
                    "offer" -> Icons.Default.LocalOffer to SuccessGreen
                    else -> Icons.Default.Notifications to BrandBluePrimary
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (n.isRead) MaterialTheme.colorScheme.surface else BrandBlueSoft.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (n.isRead) MaterialTheme.colorScheme.outline else BrandBluePrimary.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = tint.copy(alpha = 0.14f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    n.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (n.isRead) FontWeight.SemiBold else FontWeight.Black,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!n.isRead) {
                                    Surface(
                                        shape = CircleShape,
                                        color = BrandBluePrimary,
                                        modifier = Modifier.size(8.dp)
                                    ) {}
                                }
                            }
                            Text(
                                n.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                timeFormat.format(Date(n.timestampMs)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
