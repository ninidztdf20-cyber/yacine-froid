package com.example.features.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.core.PdfInvoiceGenerator
import com.example.data.remote.AladhanTimings
import com.example.data.remote.OpenMeteoCurrent
import com.example.domain.UiState
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldLight
import com.example.ui.theme.BrandNavyDeep
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WhatsAppGreen
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ConfettiOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    if (!visible) return
    val animEnabled = com.example.core.ui.rememberAnimationsEnabled()
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val colors = listOf(Color(0xFFF7D47A), BrandGold, Color(0xFFD9931F), Color(0xFFFFE7A3), Color.White, BrandNavyPrimary)
        List(52) {
            Triple(
                Random.nextFloat(),
                Random.nextFloat() * 0.45f + 0.65f,
                colors[it % colors.size]
            )
        }
    }
    LaunchedEffect(visible) {
        if (!animEnabled) {
            onFinished()
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(2200, easing = LinearEasing))
        onFinished()
    }
    if (!animEnabled) return
    Canvas(modifier = Modifier.fillMaxSize()) {
        val t = progress.value
        particles.forEachIndexed { idx, (xFrac, speed, color) ->
            val x = xFrac * size.width + sin((t * 11f + idx).toDouble()).toFloat() * 20f
            val y = (-40f) + t * (size.height + 120f) * speed
            drawCircle(
                color = color.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                radius = 6f + (idx % 6),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun QrMatrixView(
    seed: String,
    sizeDp: Dp = 120.dp,
    darkColor: Color = BrandNavyDeep
) {
    val matrix = remember(seed) { PdfInvoiceGenerator.generateVerificationMatrix(seed, 15) }
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(sizeDp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            val count = matrix.size
            val cellW = size.width / count
            val cellH = size.height / count
            for (r in 0 until count) {
                for (c in 0 until count) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = darkColor,
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW + 0.5f, cellH + 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BeforeAfterComparisonCard(language: String) {
    var sliderFraction by remember { mutableFloatStateOf(0.5f) }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = AppStrings.tr(language, "قبل وبعد صيانة المكيف (اسحب للمقارنة)", "Avant / Après Climatisation (Glisser)"),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            val delta = dragAmount / size.width.toFloat().coerceAtLeast(1f)
                            sliderFraction = (sliderFraction + delta).coerceIn(0.08f, 0.92f)
                        }
                    }
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                // Clean "After" layer
                Image(
                    painter = painterResource(id = R.drawable.img_ac_maintenance),
                    contentDescription = "بعد الصيانة",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Tinted/dusty "Before" overlay clipped on left fraction
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(maxWidth * sliderFraction)
                        .clipToBounds()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_washers),
                        contentDescription = "قبل الصيانة",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(this@BoxWithConstraints.maxWidth)
                            .fillMaxHeight()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x55785A32))
                    )
                }

                // Divider line & handle
                val xDp = maxWidth * sliderFraction
                Box(
                    modifier = Modifier
                        .padding(start = (xDp - 1.5.dp).coerceAtLeast(0.dp))
                        .width(3.dp)
                        .fillMaxHeight()
                        .background(BrandGoldLight)
                )
                Surface(
                    shape = CircleShape,
                    color = BrandGoldLight,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .padding(start = (xDp - 14.dp).coerceAtLeast(0.dp))
                        .align(Alignment.CenterStart)
                        .size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("⇄", color = BrandNavyDeep, fontWeight = FontWeight.Black)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        AppStrings.tr(language, "قبل التنظيف", "Avant"),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BrandNavyPrimary.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        AppStrings.tr(language, "بعد صيانة ياسين", "Après Yacine"),
                        color = BrandGoldLight,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TindoufWeatherAndPrayersCard(
    language: String,
    weatherState: UiState<OpenMeteoCurrent>,
    prayerState: UiState<AladhanTimings>
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WbSunny, contentDescription = null, tint = BrandGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        AppStrings.tr(language, "طقس تندوف المباشر", "Météo Tindouf Direct"),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                when (weatherState) {
                    is UiState.Success -> {
                        val w = weatherState.data
                        Text(
                            text = "${w.temperature2m.toInt()}°C • ${w.windSpeed10m.toInt()} km/h",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    is UiState.Loading -> Text("...", style = MaterialTheme.typography.bodyMedium)
                    is UiState.Error -> Text("--°C", style = MaterialTheme.typography.bodyMedium)
                    else -> Unit
                }
            }

            if (weatherState is UiState.Success) {
                val w = weatherState.data
                val alert = when {
                    w.temperature2m >= 38.0 -> AppStrings.tr(
                        language,
                        "🔥 تنبيه حر مرتفع في تندوف: يُنصح بتنظيف مكثف المكيف وتخفيض الحمل نهاراً.",
                        "🔥 Forte chaleur à Tindouf : nettoyez le condenseur et évitez les surcharges."
                    )
                    w.windSpeed10m >= 28.0 -> AppStrings.tr(
                        language,
                        "💨 رياح غبارية: تفقد فلاتر المكيف بعد انتهاء الغبار.",
                        "💨 Vent de sable : vérifiez vos filtres après la tempête."
                    )
                    else -> AppStrings.tr(
                        language,
                        "☀️ أجواء مناسبة لتشغيل الأجهزة بكفاءة مثالية (رطوبة ${w.relativeHumidity2m}%).",
                        "☀️ Conditions optimales pour vos appareils (humidité ${w.relativeHumidity2m}%)."
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (w.temperature2m >= 38.0) WarningAmber.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = alert,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (prayerState is UiState.Success) {
                val p = prayerState.data
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(
                        "الفجر" to p.Fajr.take(5),
                        "الظهر" to p.Dhuhr.take(5),
                        "العصر" to p.Asr.take(5),
                        "المغرب" to p.Maghrib.take(5),
                        "العشاء" to p.Isha.take(5)
                    ).forEach { (name, time) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(time, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencySafetySheet(
    language: String,
    gpsCoords: Pair<Double, Double>?,
    onRequestLocation: () -> Unit,
    onCallYacine: () -> Unit,
    onWhatsAppEmergency: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = EmergencyRed, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    AppStrings.tr(language, "إرشادات السلامة والطوارئ الفورية", "Consignes d'urgence immédiate"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = EmergencyRed
                )
            }
            val steps = listOf(
                "1. تسرب غاز: أغلق صمام الغاز فوراً، افتح النوافذ، ولا تلمس أي مفتاح كهربائي أو ولاعة.",
                "2. ماس كهربائي: افصل القاطع الرئيسي (Disjoncteur) ولا تستخدم الماء لإطفاء شرر كهربائي.",
                "3. تسرب ماء: أغلق محبس المياه الرئيسي وافصل فيشة الغسالة أو السخان."
            )
            steps.forEach { step ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmergencyRed.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(step, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(10.dp))
                }
            }
            OutlinedButton(
                onClick = onRequestLocation,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (gpsCoords != null) {
                        "تم تحديد الموقع: ${"%.4f".format(gpsCoords.first)}, ${"%.4f".format(gpsCoords.second)}"
                    } else {
                        "تحديد موقعي GPS لإرساله مع الطوارئ"
                    }
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onCallYacine,
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("اتصال طوارئ")
                }
                Button(
                    onClick = {
                        val locPart = if (gpsCoords != null) "https://maps.google.com/?q=${gpsCoords.first},${gpsCoords.second}" else "تندوف"
                        onWhatsAppEmergency("🚨 بلاغ طوارئ عبر تطبيق YACINE LDF PRO!\nالموقع: $locPart\nأحتاج تدخلاً فورياً.")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("واتساب طوارئ")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
