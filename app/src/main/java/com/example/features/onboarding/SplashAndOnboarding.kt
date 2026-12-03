package com.example.features.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldLight
import com.example.ui.theme.BrandNavyDeep
import com.example.ui.theme.BrandNavyPrimary
import kotlinx.coroutines.delay

@Composable
fun NativeSplashScreen(onFinished: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "splash")
    val ringRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing)),
        label = "ring"
    )
    val pulseScale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "pulse"
    )

    LaunchedEffect(Unit) {
        delay(2200L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BrandNavyDeep, BrandNavyPrimary)))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(168.dp)) {
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .rotate(ringRotation)
                        .border(2.5.dp, Brush.sweepGradient(listOf(BrandGoldLight, Color.Transparent, BrandGold)), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .border(3.dp, BrandGold, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_yacine_tech),
                        contentDescription = "شعار YACINE LDF PRO",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "YACINE LDF PRO",
                style = MaterialTheme.typography.headlineLarge,
                color = BrandGoldLight,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "خدمتكم هي سر تميزنا",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(24.dp))
            LinearProgressIndicator(
                color = BrandGoldLight,
                trackColor = Color.White.copy(alpha = 0.18f),
                modifier = Modifier
                    .width(200.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

private data class OnboardingSlide(
    val titleAr: String,
    val titleFr: String,
    val bodyAr: String,
    val bodyFr: String,
    val quoteAr: String,
    val icon: ImageVector?,
    val showYacinePortrait: Boolean = false
)

private val onboardingSlides = listOf(
    OnboardingSlide(
        titleAr = "مرحباً بك في YACINE LDF PRO",
        titleFr = "Bienvenue sur YACINE LDF PRO",
        bodyAr = "الرفيق الأول لصيانة جميع أجهزتك المنزلية والتكييف في تندوف بسرعة واحترافية.",
        bodyFr = "Votre expert électroménager et climatisation à Tindouf avec rapidité et garantie.",
        quoteAr = "\"خدمتكم هي سر تميزنا — جودة وموثوقية تليق ببيتك في تندوف\"",
        icon = null,
        showYacinePortrait = true
    ),
    OnboardingSlide(
        titleAr = "مستويات الولاء والهدايا",
        titleFr = "Niveaux de Fidélité & Cadeaux",
        bodyAr = "اكسب 50 نقطة عن كل طلب وارتقِ من البرونزي إلى الماسي VIP مع كوبونات خصم تلقائية.",
        bodyFr = "Gagnez 50 points par intervention et débloquez des coupons cadeaux automatiques.",
        quoteAr = "كوبونات تلقائية عند 3 و5 و10 و20 طلباً مكتملاً!",
        icon = Icons.Default.EmojiEvents
    ),
    OnboardingSlide(
        titleAr = "أدوات التشخيص الذكية",
        titleFr = "Outils de Diagnostic Intelligents",
        bodyAr = "استكشف رموز الأعطال (LG, Samsung, Condor, Beko)، احسب استهلاك الكهرباء، واستشر Gemini AI بالصور.",
        bodyFr = "Codes erreur, calculateurs kWh et assistant diagnostic IA Gemini par texte ou photo.",
        quoteAr = "تشخيص فوري قبل حتى وصول الفني!",
        icon = Icons.Default.Build
    ),
    OnboardingSlide(
        titleAr = "طقس تندوف ومواقيت الصلاة",
        titleFr = "Météo Tindouf & Horaires de Prière",
        bodyAr = "متابعة حية لحرارة تندوف وتنبيهات موجات الحر لحماية المكيفات، مع مواقيت الصلاة لحظياً.",
        bodyFr = "Température Tindouf en direct avec alertes chaleur et horaires de prière.",
        quoteAr = "مصمم خصيصاً لظروف مناخ تندوف الصحراوي",
        icon = Icons.Default.WbSunny
    ),
    OnboardingSlide(
        titleAr = "أوفلاين وبدون تعقيد",
        titleFr = "Mode Hors-Ligne & Synchronisation",
        bodyAr = "يمكنك تسجيل الطلبات وإدارة أجهزتك حتى بدون إنترنت، وتتم المزامنة تلقائياً فور توفر الشبكة.",
        bodyFr = "Vos réservations hors-ligne sont enregistrées localement et synchronisées dès que possible.",
        quoteAr = "ضمان رسمي لمدة 30 يوماً مع فاتورة PDF ورمز QR",
        icon = Icons.Default.InstallMobile
    ),
    OnboardingSlide(
        titleAr = "جاهز للبدء!",
        titleFr = "Prêt à commencer !",
        bodyAr = "احجز موعدك القادم خلال ثوانٍ وتابع موقع الفني ومراحل الصيانة مباشرة من هاتفك.",
        bodyFr = "Réservez en quelques secondes et suivez l'intervention en temps réel.",
        quoteAr = "دعم مباشر بالواتساب والاتصال على 0669311364",
        icon = Icons.Default.RocketLaunch
    )
)

@Composable
fun OnboardingScreen(
    language: String,
    onComplete: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    val slide = onboardingSlides[index]
    val progress = (index + 1).toFloat() / onboardingSlides.size.toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BrandNavyDeep, BrandNavyPrimary)))
            .safeDrawingPadding()
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1} / ${onboardingSlides.size}",
                    color = BrandGoldLight,
                    style = MaterialTheme.typography.labelLarge
                )
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(AppStrings.tr(language, "تخطي", "Passer"), color = Color.White)
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = BrandGoldLight,
                trackColor = Color.White.copy(alpha = 0.2f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            AnimatedContent(targetState = slide, label = "onboarding_slide") { current ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (current.showYacinePortrait) {
                        Image(
                            painter = painterResource(id = R.drawable.img_yacine_tech),
                            contentDescription = "الفني ياسين",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(170.dp)
                                .clip(CircleShape)
                                .border(3.dp, BrandGoldLight, CircleShape)
                        )
                    } else if (current.icon != null) {
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(2.dp, BrandGoldLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = current.icon,
                                contentDescription = null,
                                tint = BrandGoldLight,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = AppStrings.tr(language, current.titleAr, current.titleFr),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = AppStrings.tr(language, current.bodyAr, current.bodyFr),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f))
                    ) {
                        Text(
                            text = current.quoteAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandGoldLight,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    onboardingSlides.indices.forEach { i ->
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (i == index) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (i == index) BrandGoldLight else Color.White.copy(alpha = 0.35f))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (index > 0) {
                        OutlinedButton(
                            onClick = { index-- },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text(AppStrings.tr(language, "السابق", "Précédent"))
                        }
                    }
                    Button(
                        onClick = {
                            if (index < onboardingSlides.lastIndex) index++ else onComplete()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandGoldLight,
                            contentColor = BrandNavyDeep
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("onboarding_next_button")
                    ) {
                        Text(
                            text = if (index < onboardingSlides.lastIndex) {
                                AppStrings.tr(language, "التالي", "Suivant")
                            } else {
                                AppStrings.tr(language, "لنبدأ!", "Commencer !")
                            },
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}
