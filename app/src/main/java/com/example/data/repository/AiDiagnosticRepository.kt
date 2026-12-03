package com.example.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiDiagnosticRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiDiagnosticRepository {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "أنت المساعد الفني الخبير لتطبيق YACINE LDF PRO لصيانة الأجهزة الكهرومنزلية في تندوف (الجزائر). " +
                        "قدّم تشخيصاً دقيقاً ومختصراً وعملية فحص آمنة للمستخدم. إذا ظهر تسرب غاز أو تماس كهربائي " +
                        "فابدأ فوراً بتحذير السلامة وإغلاق المصدر الرئيسي. اقترح الخطوات الممكنة بأسلوب واضح، واذكر متى يلزم فحص فني مختص."
                )
            }
        )
    }

    private val primaryModel by lazy {
        // gemini-4-hydrogen supports LOW/MEDIUM/HIGH (MINIMAL throws HTTP 400).
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun streamDiagnosis(
        deviceType: String,
        brand: String,
        symptomText: String,
        faultImage: Bitmap? = null,
        language: String = "ar"
    ): Flow<String> = flow {
        val langNote = if (language == "fr") "Réponds en français clair et concis." else "أجب بالعربية الواضحة والمختصرة."
        val prompt = content {
            text(
                "$langNote\nالجهاز: $deviceType\nالماركة: $brand\nوصف العطل أو الرمز الظاهر: $symptomText\n" +
                    "أعطِ: 1) الأسباب المحتملة، 2) فحص أمان أولي، 3) تقدير هل يحتاج تدخل فني ياسين في تندوف."
            )
            if (faultImage != null) {
                image(faultImage)
            }
        }
        val sb = StringBuilder()
        runWithFallback { model ->
            sb.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    emit(sb.toString())
                }
            }
        }
    }
}
