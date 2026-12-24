package com.example.features.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.core.AppStrings
import com.example.domain.AppConfig
import com.example.domain.ServiceCatalog
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandGold
import kotlinx.coroutines.delay

/**
 * Remote seasonal ribbon for Ramadan, Eid, or Summer switched directly from the admin panel.
 */
@Composable
fun SeasonalThemeRibbon(
    language: String,
    seasonalTheme: String,
    remoteOffer: String
) {
    val (bg, icon, text) = when (seasonalTheme.lowercase()) {
        "ramadan" -> Triple(
            Brush.linearGradient(listOf(Color(0xFF0F4C5C), Color(0xFF1B7A78))),
            Icons.Rounded.NightsStay,
            remoteOffer.ifBlank { AppStrings.tr(language, "رمضان كريم من فريق YACINE LDF PRO • مواعيد مرنة", "Ramadan Mubarak • Horaires flexibles") }
        )
        "eid" -> Triple(
            Brush.linearGradient(listOf(Color(0xFF0D6E5E), Color(0xFFD9931F))),
            Icons.Rounded.Celebration,
            remoteOffer.ifBlank { AppStrings.tr(language, "عيد مبارك سعيد! تقبل الله طاعاتكم", "Aïd Moubarak ! Meilleurs vœux") }
        )
        "summer" -> Triple(
            Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFFF59E0B))),
            Icons.Rounded.WbSunny,
            remoteOffer.ifBlank { AppStrings.tr(language, "موسم صيف تندوف • أولوية لصيانة المكيفات والثلاجات", "Saison été Tindouf • Priorité clim & frigo") }
        )
        else -> return
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .testTag("seasonal_theme_ribbon_$seasonalTheme")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Text(
                text = text,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
        }
    }
}

private data class HomeStory(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val headlineAr: String,
    val bodyAr: String,
    val ctaAr: String,
    val imageRes: Int,
    val icon: ImageVector,
    val ringColors: List<Color>,
    val actionType: String
)

/**
 * Instagram-style Stories circles at the top of Home: offers, completed repairs, maintenance tips, and mascot news.
 */
@Composable
fun HomeStoriesStrip(
    language: String,
    appConfig: AppConfig?,
    completedCount: Int,
    onBookOffer: () -> Unit,
    onOpenTips: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val remoteOffer = appConfig?.bannerOfferAr?.takeIf { it.isNotBlank() }
        ?: "المعاينة والتشخيص داخل تندوف مجاني بالكامل (0 دج) مع ضمان 30 يوماً."
    val stories = remember(language, remoteOffer, completedCount) {
        listOf(
            HomeStory(
                id = "offers",
                titleAr = "عروضنا",
                titleFr = "Offres",
                headlineAr = "عروض YACINE LDF PRO",
                bodyAr = remoteOffer,
                ctaAr = "احجز بالعرض",
                imageRes = R.drawable.img_banner_tech_cartoon_1798067641396,
                icon = Icons.Rounded.LocalOffer,
                ringColors = listOf(BrandGold, Color(0xFFF59E0B), BrandBluePrimary),
                actionType = "book"
            ),
            HomeStory(
                id = "done",
                titleAr = "إصلاحات",
                titleFr = "Réalisés",
                headlineAr = "سجل الإنجاز والضمان",
                bodyAr = if (completedCount > 0) "لديك $completedCount طلبات مكتملة بضمان رقمي وملصق QR محفوظ في التطبيق."
                else "كل إصلاح ننجزه في تندوف يحصل على بطاقة ضمان رقمية لمدة 30 يوماً مع رمز QR.",
                ctaAr = "اطلب خدمتك",
                imageRes = R.drawable.img_ac_maintenance,
                icon = Icons.Rounded.Verified,
                ringColors = listOf(Color(0xFF10B981), BrandBluePrimary),
                actionType = "book"
            ),
            HomeStory(
                id = "tips",
                titleAr = "نصائح",
                titleFr = "Astuces",
                headlineAr = "نصيحة اليوم في تندوف",
                bodyAr = ServiceCatalog.getTodayTip(),
                ctaAr = "مكتبة النصائح",
                imageRes = R.drawable.img_yacine_uniform,
                icon = Icons.Rounded.Lightbulb,
                ringColors = listOf(BrandBluePrimary, Color(0xFF38BDF8)),
                actionType = "tips"
            ),
            HomeStory(
                id = "hours",
                titleAr = "الدوام",
                titleFr = "Horaires",
                headlineAr = "أوقات العمل والتوفر",
                bodyAr = appConfig?.workingHoursAr?.takeIf { it.isNotBlank() }
                    ?: "السبت إلى الخميس: 08:00 - 19:00 • الجمعة مغلق • الطوارئ 24/7.",
                ctaAr = "حجز موعد",
                imageRes = R.drawable.img_banner_tech_cartoon_1798067641396,
                icon = Icons.Rounded.AutoAwesome,
                ringColors = listOf(Color(0xFF6366F1), BrandGold),
                actionType = "book"
            )
        )
    }

    var activeStoryIdx by remember { mutableStateOf<Int?>(null) }

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(stories, key = { _, s -> s.id }) { idx, story ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .width(68.dp)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        activeStoryIdx = idx
                    }
                    .testTag("home_story_circle_${story.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, Brush.linearGradient(story.ringColors), CircleShape)
                        .padding(3.5.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Image(
                        painter = painterResource(id = story.imageRes),
                        contentDescription = story.titleAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(19.dp)
                            .clip(CircleShape)
                            .background(BrandBluePrimary)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(story.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                    }
                }
                Text(
                    text = AppStrings.tr(language, story.titleAr, story.titleFr),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    activeStoryIdx?.let { startIndex ->
        StoryViewerDialog(
            stories = stories,
            startIndex = startIndex,
            onAction = { story ->
                activeStoryIdx = null
                if (story.actionType == "tips") onOpenTips() else onBookOffer()
            },
            onDismiss = { activeStoryIdx = null }
        )
    }
}

@Composable
private fun StoryViewerDialog(
    stories: List<HomeStory>,
    startIndex: Int,
    onAction: (HomeStory) -> Unit,
    onDismiss: () -> Unit
) {
    var currentIdx by remember { mutableIntStateOf(startIndex) }
    val story = stories[currentIdx]
    var progressTarget by remember(currentIdx) { mutableStateOf(0f) }
    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 4500, easing = LinearEasing),
        label = "story_prog"
    )

    LaunchedEffect(currentIdx) {
        progressTarget = 1f
        delay(4500L)
        if (currentIdx < stories.lastIndex) {
            currentIdx++
        } else {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF061024))
                .clickable {
                    if (currentIdx < stories.lastIndex) currentIdx++ else onDismiss()
                }
        ) {
            Image(
                painter = painterResource(id = story.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().padding(bottom = 140.dp),
                alpha = 0.35f
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent, Color(0xFF061024))
                        )
                    )
            )
            // Top progress segments + close button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 44.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val p = when {
                            idx < currentIdx -> 1f
                            idx == currentIdx -> progress
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { p },
                            color = BrandGold,
                            trackColor = Color.White.copy(alpha = 0.3f),
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(story.icon, contentDescription = null, tint = BrandGold, modifier = Modifier.size(20.dp))
                        Text(story.headlineAr, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }
            }

            // Story body + CTA button at bottom
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = story.bodyAr,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 25.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(18.dp)
                    )
                }
                Button(
                    onClick = { onAction(story) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGold),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(story.ctaAr, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        }
    }
}
