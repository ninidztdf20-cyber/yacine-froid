package com.example.features.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Roofing
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppStrings
import com.example.core.HardwareHelpers
import com.example.core.ui.rememberAnimationsEnabled
import com.example.data.remote.OpenMeteoCurrent
import com.example.domain.ServiceCatalog
import com.example.domain.ServiceCategory
import com.example.domain.ServiceOrder
import com.example.domain.UiState
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen
import java.util.concurrent.TimeUnit
import kotlin.math.cos
import kotlin.math.sin

/**
 * Spinning washer drum + splashing gold ring indicator for PullToRefreshBox.
 */
@Composable
fun MagicWasherPullRefreshBadge(
    isRefreshing: Boolean,
    pullFraction: Float,
    modifier: Modifier = Modifier
) {
    val animEnabled = rememberAnimationsEnabled()
    val inf = rememberInfiniteTransition(label = "washer_pull")
    val spin by if (isRefreshing && animEnabled) {
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(850, easing = LinearEasing)),
            label = "washer_spin"
        )
    } else {
        remember { mutableIntStateOf(0) }.let { androidx.compose.runtime.rememberUpdatedState(pullFraction * 240f) }
    }

    Surface(
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 6.dp,
        border = BorderStroke(1.5.dp, BrandGold.copy(alpha = 0.65f)),
        modifier = modifier.size(48.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(7.dp)) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            // Gold wave splash arc
            drawArc(
                color = BrandGold,
                startAngle = spin - 45f,
                sweepAngle = 110f,
                useCenter = false,
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
            )
            // Blue washer drum rim
            drawCircle(
                color = BrandBluePrimary,
                radius = radius * 0.72f,
                center = center,
                style = Stroke(width = 2.4.dp.toPx())
            )
            // Water droplets / agitator dots spinning inside
            val rad1 = Math.toRadians(spin.toDouble())
            val rad2 = Math.toRadians((spin + 120f).toDouble())
            val rad3 = Math.toRadians((spin + 240f).toDouble())
            val orbit = radius * 0.36f
            drawCircle(BrandBluePrimary, radius = 2.8.dp.toPx(), center = Offset(center.x + (cos(rad1) * orbit).toFloat(), center.y + (sin(rad1) * orbit).toFloat()))
            drawCircle(BrandGold, radius = 2.4.dp.toPx(), center = Offset(center.x + (cos(rad2) * orbit).toFloat(), center.y + (sin(rad2) * orbit).toFloat()))
            drawCircle(Color(0xFF4FC3F7), radius = 2.2.dp.toPx(), center = Offset(center.x + (cos(rad3) * orbit).toFloat(), center.y + (sin(rad3) * orbit).toFloat()))
        }
    }
}

/**
 * Weather-driven smart AC maintenance banner backed by real Open-Meteo data for Tindouf.
 */
@Composable
fun WeatherSmartAcBanner(
    language: String,
    weatherState: UiState<OpenMeteoCurrent>,
    onBookAc: () -> Unit
) {
    val current = (weatherState as? UiState.Success)?.data ?: return
    if (current.temperature2m < 32.0) return

    val haptics = LocalHapticFeedback.current
    val tempInt = current.temperature2m.toInt()
    val feelsInt = current.apparentTemperature.toInt()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFD97706), BrandGold, Color(0xFFF59E0B))
                )
            )
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBookAc()
            }
            .testTag("weather_smart_ac_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.24f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = AppStrings.tr(
                        language,
                        "يوم حار في تندوف ($tempInt°م • المحسوسة $feelsInt°م)",
                        "Chaleur à Tindouf ($tempInt°C • ressenti $feelsInt°C)",
                        "اليوم السخانة بزاف في تندوف ($tempInt°م)"
                    ),
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = AppStrings.tr(
                        language,
                        "ننصح بتنظيف فلتر المكيف وفحص الغاز قبل الضغط",
                        "Nettoyez les filtres clim et vérifiez le gaz",
                        "ننصحك تنقي فيلتر الكليم وتشوف الغاز درك"
                    ),
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = 11.sp,
                    maxLines = 2
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.AcUnit, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(14.dp))
                    Text(
                        text = AppStrings.tr(language, "احجز", "Réserver", "ديموندي"),
                        color = BrandBluePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * Animated mascot card "المعلم ياسين" — greets, points to real offers, and celebrates completed orders.
 */
@Composable
fun MalamYacineMascotCard(
    language: String,
    greetName: String,
    completedCount: Int,
    onActionClick: () -> Unit
) {
    val animEnabled = rememberAnimationsEnabled()
    val haptics = LocalHapticFeedback.current
    var tipIndex by remember { mutableIntStateOf(0) }
    val inf = rememberInfiniteTransition(label = "mascot_float")
    val floatOffset by if (animEnabled) {
        inf.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                tween(1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascot_y"
        )
    } else {
        remember { mutableIntStateOf(0) }.let { androidx.compose.runtime.rememberUpdatedState(0f) }
    }

    val safeName = greetName.ifBlank { AppStrings.tr(language, "صديقنا", "cher client", "خويا") }
    val messages = remember(language, safeName, completedCount) {
        buildList {
            if (completedCount > 0) {
                add(
                    AppStrings.tr(
                        language,
                        "يعطيك الصحة يا $safeName! أكملت $completedCount طلبات بنجاح وضمانك محفوظ في البطاقة الذهبية.",
                        "Bravo $safeName ! $completedCount interventions terminées avec garantie active.",
                        "يعطيك الصحة يا $safeName! راك كملت $completedCount كوموند وضمانك محفوظ."
                    )
                )
            }
            add(
                AppStrings.tr(
                    language,
                    "مرحباً $safeName! أنا المعلم ياسين — المعاينة داخل تندوف مجانية قبل أي إصلاح.",
                    "Bonjour $safeName ! Diagnostic gratuit à Tindouf avant toute réparation.",
                    "مرحبا $safeName! أنا المعلم ياسين — الفحص في تندوف باطل قبل ما نصلحو."
                )
            )
            add(
                AppStrings.tr(
                    language,
                    "نصيحة المعلم: اضغط عليّ كل مرة لتعرف عروضنا ونصائح الحفاظ على أجهزتك!",
                    "Astuce : touchez-moi pour découvrir nos conseils d'entretien !",
                    "نصيحة المعلم: كليكي عليا باه تشوف النصايح والعروض تاع اليوم!"
                )
            )
        }
    }
    val currentMessage = messages[tipIndex % messages.size]

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.5.dp,
        border = BorderStroke(1.dp, BrandBluePrimary.copy(alpha = 0.14f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                tipIndex++
            }
            .testTag("mascot_yacine_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .graphicsLayer { translationY = floatOffset.dp.toPx() }
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF262B33))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_banner_tech_cartoon_1798067641396),
                    contentDescription = "المعلم ياسين",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = AppStrings.tr(language, "المعلم ياسين", "Maître Yacine", "المعلم ياسين"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandBluePrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandGoldSoft
                    ) {
                        Text(
                            text = if (completedCount > 0) AppStrings.tr(language, "مبروك", "Bravo", "برافو")
                            else AppStrings.tr(language, "جاهز", "Dispo", "واجد"),
                            color = Color(0xFF9A5B06),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                AnimatedContent(
                    targetState = currentMessage,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "mascot_speech"
                ) { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        lineHeight = 17.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandBlueSoft,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onActionClick()
                            }
                    ) {
                        Text(
                            text = AppStrings.tr(language, "اطلب معاينة مجانية", "Diagnostic gratuit", "ديموندي فحص باطل"),
                            color = BrandBluePrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

private enum class HomeRoom(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val labelDz: String,
    val icon: ImageVector,
    val categoryIds: List<String>
) {
    KITCHEN("kitchen", "المطبخ", "Cuisine", "الكوزينة", Icons.Rounded.Kitchen, listOf("fridge", "freezer", "dishwasher", "heating")),
    BATHROOM("bathroom", "الحمام", "Bain", "الدوش", Icons.Rounded.Bathtub, listOf("washer", "heating", "electric")),
    LIVING("living", "الصالون", "Salon", "الصالون", Icons.Rounded.Chair, listOf("ac", "electric", "preventive")),
    ROOF("roof", "السطح", "Toit & Clim", "السطح", Icons.Rounded.Roofing, listOf("ac", "preventive"))
}

/**
 * Illustrated 3D-style Home Room Map — tap a room to inspect and book real appliances with DZD price ranges.
 */
@Composable
fun InteractiveHomeMapCard(
    language: String,
    isDarkMode: Boolean,
    onSelectCategory: (ServiceCategory) -> Unit
) {
    var selectedRoom by remember { mutableStateOf(HomeRoom.KITCHEN) }
    val haptics = LocalHapticFeedback.current
    val roomCategories = remember(selectedRoom) {
        ServiceCatalog.serviceCategories.filter { it.id in selectedRoom.categoryIds }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.5.dp,
        border = BorderStroke(0.8.dp, if (isDarkMode) Color(0xFF233963) else Color(0xFFE7ECF3)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = CircleShape, color = BrandBlueSoft, modifier = Modifier.size(34.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Home, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(19.dp))
                    }
                }
                Column {
                    Text(
                        text = AppStrings.tr(language, "خريطة منزلك التفاعلية", "Carte interactive de la maison", "خريطة الدار تاعك"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = AppStrings.tr(language, "اضغط على الغرفة لرؤية الأجهزة ونطاق الأسعار", "Touchez une pièce pour voir les appareils", "كليكي على الشومبرة باه تشوف الأجهزة"),
                        style = MaterialTheme.typography.labelSmall,
                        color = LightTextSecondary
                    )
                }
            }

            // Isometric 3D-style house cutaway rendered with Compose Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            if (isDarkMode) listOf(Color(0xFF0E2346), Color(0xFF152E59))
                            else listOf(Color(0xFFE8F1FC), Color(0xFFF6F9FE))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Ground shadow
                    drawRoundRect(
                        color = Color(0xFF1565C0).copy(alpha = 0.09f),
                        topLeft = Offset(w * 0.12f, h * 0.85f),
                        size = Size(w * 0.76f, h * 0.10f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    // Sloped roof triangle (highlight when ROOF selected)
                    val roofColor = if (selectedRoom == HomeRoom.ROOF) BrandGold else Color(0xFF1565C0)
                    val roofPath = Path().apply {
                        moveTo(w * 0.16f, h * 0.34f)
                        lineTo(w * 0.50f, h * 0.08f)
                        lineTo(w * 0.84f, h * 0.34f)
                        close()
                    }
                    drawPath(roofPath, color = roofColor)
                    // External rooftop AC condenser box
                    drawRoundRect(
                        color = if (selectedRoom == HomeRoom.ROOF) Color.White else Color(0xFFE3ECFA),
                        topLeft = Offset(w * 0.61f, h * 0.18f),
                        size = Size(w * 0.11f, h * 0.12f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Main 3D body shell
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.20f, h * 0.34f),
                        size = Size(w * 0.60f, h * 0.52f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Top-left room: Living room
                    drawRoundRect(
                        color = if (selectedRoom == HomeRoom.LIVING) BrandBluePrimary.copy(alpha = 0.22f) else Color(0xFFF0F4FA),
                        topLeft = Offset(w * 0.22f, h * 0.37f),
                        size = Size(w * 0.27f, h * 0.21f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Top-right room: Bathroom
                    drawRoundRect(
                        color = if (selectedRoom == HomeRoom.BATHROOM) Color(0xFF0284C7).copy(alpha = 0.22f) else Color(0xFFF0F4FA),
                        topLeft = Offset(w * 0.51f, h * 0.37f),
                        size = Size(w * 0.27f, h * 0.21f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Bottom wide room: Kitchen
                    drawRoundRect(
                        color = if (selectedRoom == HomeRoom.KITCHEN) BrandGold.copy(alpha = 0.24f) else Color(0xFFF7F5EF),
                        topLeft = Offset(w * 0.22f, h * 0.60f),
                        size = Size(w * 0.56f, h * 0.23f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Center walls & golden highlights
                    drawLine(Color(0xFFCBD5E1), Offset(w * 0.50f, h * 0.37f), Offset(w * 0.50f, h * 0.58f), strokeWidth = 3f)
                    drawLine(Color(0xFFCBD5E1), Offset(w * 0.22f, h * 0.59f), Offset(w * 0.78f, h * 0.59f), strokeWidth = 3f)
                }
                // Overlay subtle room badge pill in bottom corner
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrandBluePrimary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = AppStrings.tr(language, selectedRoom.labelAr, selectedRoom.labelFr, selectedRoom.labelDz),
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // Room selector pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HomeRoom.entries.forEach { room ->
                    val active = selectedRoom == room
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) BrandBluePrimary else BrandBlueSoft.copy(alpha = 0.65f),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedRoom = room
                            }
                            .testTag("home_map_room_${room.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = room.icon,
                                contentDescription = null,
                                tint = if (active) Color.White else BrandBluePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = AppStrings.tr(language, room.labelAr, room.labelFr, room.labelDz),
                                color = if (active) Color.White else BrandBluePrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Real appliances & DZD price ranges for selected room
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(roomCategories, key = { it.id }) { cat ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDarkMode) Color(0xFF15294B) else Color(0xFFF6F8FC),
                        border = BorderStroke(0.8.dp, BrandBluePrimary.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectCategory(cat)
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = AppStrings.tr(language, cat.titleAr, cat.titleFr),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${cat.minDzd}–${cat.maxDzd} دج",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandGold
                            )
                        }
                    }
                }
            }
            Text(
                text = AppStrings.tr(
                    language,
                    "الأسعار تقديرية وتُؤكَّد نهائياً بعد التشخيص المجاني في تندوف.",
                    "Tarifs estimatifs confirmés après diagnostic gratuit.",
                    "الأسعار تقريبية وتأكد بعد الفحص الباطل."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = LightTextSecondary,
                fontSize = 10.sp
            )
        }
    }
}

/**
 * Metallic shiny gold Digital Warranty Card + real QR sticker matrix for the latest completed order.
 */
@Composable
fun DigitalWarrantyGoldCard(
    language: String,
    order: ServiceOrder,
    onOpenOrder: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val baseMillis = remember(order) {
        order.completedAt?.toDate()?.time
            ?: order.updatedAt?.toDate()?.time
            ?: order.createdAt?.toDate()?.time
            ?: System.currentTimeMillis()
    }
    val elapsedDays = TimeUnit.MILLISECONDS.toDays((System.currentTimeMillis() - baseMillis).coerceAtLeast(0L)).toInt()
    val remainingDays = (30 - elapsedDays).coerceIn(0, 30)
    val progress = remainingDays / 30f
    val ticketShort = order.id.takeLast(6).ifBlank { order.id.take(6) }.uppercase()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF9A6408), Color(0xFFD9931F), Color(0xFFF6C65B), Color(0xFFB77911))
                )
            )
            .lightSweepShimmer(enabled = true)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenOrder()
            }
            .testTag("digital_warranty_gold_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Text(
                        text = AppStrings.tr(language, "بطاقة الضمان الرقمي", "Carte garantie digitale", "كارط الضمان الرقمي"),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
                Text(
                    text = "${order.deviceType} • #$ticketShort",
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (remainingDays > 0) {
                        AppStrings.tr(
                            language,
                            "متبقي $remainingDays يوماً من أصل 30 يوماً",
                            "$remainingDays jours restants sur 30",
                            "باقي $remainingDays يوم من 30 يوم"
                        )
                    } else {
                        AppStrings.tr(language, "انتهت مدة الضمان (30 يوماً)", "Garantie de 30 jours expirée", "خلصت مدة الضمان")
                    },
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                LinearProgressIndicator(
                    progress = { progress },
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.28f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                    Text(
                        text = AppStrings.tr(language, "ملصق QR مرتبط بسجل الطلب الحقيقي", "Sticker QR lié à l'historique réel", "كود QR مربوط بسجل الكوموند"),
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 10.sp
                    )
                }
            }
            QrMatrixView(seed = "YACINE-WARRANTY-${order.id}", sizeDp = 72.dp, darkColor = Color(0xFF1A2B4C))
        }
    }
}

/**
 * Animated Loyalty Points Arc Gauge computed from real completed orders.
 */
@Composable
fun LoyaltyGaugeCard(
    language: String,
    completedCount: Int,
    onOpenRewards: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val level = remember(completedCount) { ServiceCatalog.loyaltyLevelForOrders(completedCount) }
    val nextLevel = remember(completedCount) {
        ServiceCatalog.loyaltyLevels.firstOrNull { it.minOrders > completedCount }
    }
    val animEnabled = rememberAnimationsEnabled()
    val points = completedCount * 50
    val animatedPoints by animateIntAsState(
        targetValue = points,
        animationSpec = tween(durationMillis = if (animEnabled) 650 else 0, easing = FastOutSlowInEasing),
        label = "loyalty_points_anim"
    )
    val targetFraction = if (nextLevel == null) 1f else {
        (completedCount.toFloat() / nextLevel.minOrders.coerceAtLeast(1)).coerceIn(0.06f, 1f)
    }
    val animatedSweep by animateFloatAsState(
        targetValue = targetFraction * 220f,
        animationSpec = tween(durationMillis = if (animEnabled) 700 else 0, easing = FastOutSlowInEasing),
        label = "loyalty_sweep"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(0.8.dp, BrandGold.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenRewards()
            }
            .testTag("loyalty_gauge_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    drawArc(
                        color = BrandGoldSoft,
                        startAngle = 160f,
                        sweepAngle = 220f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(BrandBluePrimary, BrandGold, Color(0xFFF6C65B))),
                        startAngle = 160f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$animatedPoints", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = BrandBluePrimary)
                    Text(text = AppStrings.tr(language, "نقطة", "pts", "نقطة"), fontSize = 9.5.sp, color = LightTextSecondary)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrandGold, modifier = Modifier.size(17.dp))
                    Text(
                        text = AppStrings.tr(language, "نقاط الولاء • ${level.nameAr}", "Fidélité • ${level.nameAr}"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = if (nextLevel != null) {
                        val rem = (nextLevel.minOrders - completedCount).coerceAtLeast(1)
                        AppStrings.tr(
                            language,
                            "متبقي $rem طلبات للوصول إلى ${nextLevel.nameAr} والحصول على كوبون هدية",
                            "$rem commandes avant le niveau ${nextLevel.nameAr}",
                            "باقي $rem كوموند باه توصل لـ ${nextLevel.nameAr}"
                        )
                    } else {
                        AppStrings.tr(language, "وصلت إلى أعلى مستوى VIP!", "Niveau VIP maximal atteint !")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = LightTextSecondary,
                    lineHeight = 16.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = BrandGold, modifier = Modifier.size(14.dp))
                    Text(
                        text = AppStrings.tr(language, "افتح المكافآت وكوبون الإحالة", "Voir récompenses & parrainage", "شوف الهدايا وكوبون الدعوة"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandBluePrimary
                    )
                }
            }
        }
    }
}

/**
 * Interactive appliance energy-saving tips tailored for Tindouf climate & electricity bills.
 */
@Composable
fun EnergySavingTipsCard(language: String) {
    val haptics = LocalHapticFeedback.current
    val items = remember(language) {
        listOf(
            Triple("مكيف", "Clim", AppStrings.tr(language, "اضبط المكيف على 24°م ونظف الفلتر كل أسبوعين لتقليل استهلاك الكهرباء بحوالي 18%.", "Réglez à 24°C et nettoyez le filtre toutes les 2 semaines (-18%).")),
            Triple("ثلاجة", "Frigo", AppStrings.tr(language, "اترك 10 سم خلف الثلاجة لتهوية المكثف صيفاً وتأكد من سلامة جوان الباب.", "Laissez 10 cm derrière le frigo pour ventiler le condenseur.")),
            Triple("غسالة", "Lave-linge", AppStrings.tr(language, "استخدم دورة الغسيل الباردة (30°م) للحمولات اليومية؛ فهي توفر حتى 60% من طاقة السخان.", "Utilisez le cycle 30°C au quotidien pour économiser la résistance.")),
            Triple("سخان", "Chauffe-eau", AppStrings.tr(language, "نظف المبادل من الكلس سنوياً واضبط منظم الماء على درجة معتدلة لأمان وتوفير أفضل.", "Détartrez l'échangeur chaque année pour plus de sécurité."))
        )
    }
    var selected by remember { mutableIntStateOf(0) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(0.6.dp, Color(0xFFE7ECF3)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = CircleShape, color = BrandGoldSoft, modifier = Modifier.size(32.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = BrandGold, modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = AppStrings.tr(language, "نصائح توفير الكهرباء في تندوف", "Économie d'énergie à Tindouf", "نصايح باه تنقص الفاتورة"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items.forEachIndexed { idx, (ar, fr, _) ->
                    val active = selected == idx
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) BrandBluePrimary else BrandBlueSoft.copy(alpha = 0.7f),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selected = idx
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = AppStrings.tr(language, ar, fr),
                                color = if (active) Color.White else BrandBluePrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Text(
                text = items[selected].third,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                lineHeight = 19.sp
            )
        }
    }
}

private data class SparePartInquiry(val nameAr: String, val nameFr: String, val categoryHintAr: String)

/**
 * Common genuine spare parts inquiry card connected to live WhatsApp confirmation.
 */
@Composable
fun SparePartsQuickInquiryCard(language: String) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val parts = remember {
        listOf(
            SparePartInquiry("غاز R410A / R32", "Gaz R410A / R32", "مكيفات"),
            SparePartInquiry("مضخة تصريف غسالة", "Pompe de vidange", "غسالات"),
            SparePartInquiry("ثيرموستات ثلاجة", "Thermostat frigo", "ثلاجات"),
            SparePartInquiry("كاباسيتور مكيف", "Condensateur clim", "مكيفات"),
            SparePartInquiry("حساس NTC أصلي", "Sonde NTC", "أجهزة التبريد")
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(0.6.dp, Color(0xFFE7ECF3)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = CircleShape, color = BrandBlueSoft, modifier = Modifier.size(32.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Build, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(17.dp))
                    }
                }
                Column {
                    Text(
                        text = AppStrings.tr(language, "قطع الغيار الشائعة", "Pièces détachées courantes", "بياس ريشونج"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = AppStrings.tr(
                            language,
                            "يُؤكَّد التوفر والسعر مباشرة عبر واتساب",
                            "Stock & prix confirmés en direct sur WhatsApp",
                            "البياس والسومة يتأكدوا مباشرة في واتساب"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = LightTextSecondary,
                        fontSize = 10.5.sp
                    )
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(parts) { part ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF6F8FC),
                        border = BorderStroke(0.6.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .width(156.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                HardwareHelpers.openWhatsApp(
                                    context,
                                    "السلام عليكم ياسين، هل تتوفر قطعة: ${part.nameAr} (${part.categoryHintAr}) وكم سعرها في تندوف؟"
                                )
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = AppStrings.tr(language, part.nameAr, part.nameFr),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = LightTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = part.categoryHintAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = LightTextSecondary
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = WhatsAppGreen.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = AppStrings.tr(language, "اسأل واتساب", "WhatsApp", "سقسي واتساب"),
                                        color = WhatsAppGreen,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dual action row: Safe checks problem library + Emergency fast request with clear gas/electric warning.
 */
@Composable
fun SafeChecksAndEmergencyRow(
    language: String,
    onOpenVideos: () -> Unit,
    onOpenEmergency: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = BrandBlueSoft,
            border = BorderStroke(0.8.dp, BrandBluePrimary.copy(alpha = 0.2f)),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 84.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenVideos()
                }
                .testTag("home_safe_checks_card")
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(22.dp))
                Text(
                    text = AppStrings.tr(language, "مكتبة الفحوص الآمنة", "Guides rapides", "فحوصات ساهلة"),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = BrandBluePrimary
                )
                Text(
                    text = AppStrings.tr(language, "خطوات بسيطة • لا تلمس الغاز", "Sans danger gaz/élec", "للأمان ما تقربش الغاز"),
                    fontSize = 10.sp,
                    color = LightTextSecondary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EmergencyRed.copy(alpha = 0.1f),
            border = BorderStroke(0.8.dp, EmergencyRed.copy(alpha = 0.35f)),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 84.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenEmergency()
                }
                .testTag("home_emergency_quick_card")
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = EmergencyRed, modifier = Modifier.size(22.dp))
                Text(
                    text = AppStrings.tr(language, "طوارئ واتصل بفني", "Urgence 24/7", "طوارئ بالزربة"),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = EmergencyRed
                )
                Text(
                    text = AppStrings.tr(language, "غاز • كهرباء • ثلاجة متوقفة", "Gaz • Élec • Frigo", "غاز • تريسيتي • فريجيدير"),
                    fontSize = 10.sp,
                    color = EmergencyRed.copy(alpha = 0.85f)
                )
            }
        }
    }
}
