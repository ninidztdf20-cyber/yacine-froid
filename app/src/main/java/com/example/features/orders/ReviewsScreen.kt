package com.example.features.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.domain.ServiceReview
import com.example.features.auth.GoogleSignInCard
import com.example.ui.theme.BrandGold
import kotlin.math.roundToInt

@Composable
fun ReviewsScreen(
    language: String,
    isSignedIn: Boolean,
    defaultAuthorName: String,
    reviews: List<ServiceReview>,
    onSignedIn: () -> Unit,
    onAddReview: (String, Long, Long, Long, Long, Long, String) -> Unit,
    onOpenLoginScreen: () -> Unit = {}
) {
    var authorName by remember(defaultAuthorName) { mutableStateOf(defaultAuthorName) }
    var comment by remember { mutableStateOf("") }
    var quality by remember { mutableFloatStateOf(5f) }
    var speed by remember { mutableFloatStateOf(5f) }
    var price by remember { mutableFloatStateOf(5f) }
    var cleanliness by remember { mutableFloatStateOf(5f) }

    val avgOverall = if (reviews.isEmpty()) null else reviews.map { it.rating }.average()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            AppStrings.tr(language, "تقييمات زبائن تندوف", "Avis des clients"),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            AppStrings.tr(language, "إجمالي التقييمات الموثقة: ${reviews.size}", "Avis vérifiés : ${reviews.size}"),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = BrandGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (avgOverall == null) "—" else "${"%.1f".format(avgOverall)} / 5",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        if (!isSignedIn) {
            item {
                GoogleSignInCard(
                    language = language,
                    titleAr = "سجّل الدخول لنشر تقييمك",
                    titleFr = "Connectez-vous pour publier un avis",
                    onSignedIn = onSignedIn,
                    onOpenLoginScreen = onOpenLoginScreen
                )
            }
        } else {
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(AppStrings.tr(language, "أضف تقييمك للخدمة", "Donner votre avis"), style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = authorName,
                            onValueChange = { authorName = it },
                            label = { Text("الاسم") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("الجودة: ${quality.roundToInt()}/5 • السرعة: ${speed.roundToInt()}/5")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Slider(value = quality, onValueChange = { quality = it }, valueRange = 1f..5f, steps = 3, modifier = Modifier.weight(1f))
                            Slider(value = speed, onValueChange = { speed = it }, valueRange = 1f..5f, steps = 3, modifier = Modifier.weight(1f))
                        }
                        Text("السعر: ${price.roundToInt()}/5 • النظافة: ${cleanliness.roundToInt()}/5")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Slider(value = price, onValueChange = { price = it }, valueRange = 1f..5f, steps = 3, modifier = Modifier.weight(1f))
                            Slider(value = cleanliness, onValueChange = { cleanliness = it }, valueRange = 1f..5f, steps = 3, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(
                            value = comment,
                            onValueChange = { comment = it },
                            label = { Text("اكتب تجربتك مع YACINE LDF PRO") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("review_comment_input")
                        )
                        Button(
                            onClick = {
                                val avg = ((quality + speed + price + cleanliness) / 4f).roundToInt().toLong().coerceIn(1L, 5L)
                                onAddReview(
                                    authorName.ifBlank { "عميل ياسين" },
                                    avg,
                                    quality.roundToInt().toLong(),
                                    speed.roundToInt().toLong(),
                                    price.roundToInt().toLong(),
                                    cleanliness.roundToInt().toLong(),
                                    comment.ifBlank { "خدمة ممتازة!" }
                                )
                                comment = ""
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_review_button")
                        ) {
                            Text("نشر التقييم", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(reviews, key = { it.id }) { rev ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rev.authorName, style = MaterialTheme.typography.titleMedium)
                        Text("${"⭐".repeat(rev.rating.toInt().coerceIn(1, 5))}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "جودة ${rev.qualityRating}/5 • سرعة ${rev.speedRating}/5 • سعر ${rev.priceRating}/5 • نظافة ${rev.cleanlinessRating}/5",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!rev.replyText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("رد ياسين: ${rev.replyText}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }
    }
}
