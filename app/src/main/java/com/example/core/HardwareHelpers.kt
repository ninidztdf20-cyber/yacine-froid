package com.example.core

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.net.URLEncoder
import kotlin.coroutines.resume

object HardwareHelpers {
    const val PHONE_DISPLAY = "0669311364"
    const val WHATSAPP_NUMBER = "213669311364"
    const val TINDOUF_LAT = 27.679686
    const val TINDOUF_LNG = -8.125457
    const val TIKTOK_URL = "https://www.tiktok.com/@yacine.froid37"

    fun dialYacine(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PHONE_DISPLAY")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun dialPhone(context: Context, phone: String) {
        val cleaned = phone.trim().replace(Regex("[^0-9+]"), "")
        if (cleaned.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openWhatsApp(context: Context, message: String) {
        openWhatsAppToPhone(context, WHATSAPP_NUMBER, message)
    }

    fun openWhatsAppToPhone(context: Context, rawPhone: String, message: String) {
        val digits = rawPhone.replace(Regex("[^0-9]"), "")
        val normalized = when {
            digits.startsWith("213") -> digits
            digits.startsWith("0") && digits.length == 10 -> "213" + digits.drop(1)
            digits.isNotBlank() -> digits
            else -> WHATSAPP_NUMBER
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/$normalized?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openGoogleMapsLocation(context: Context, lat: Double = TINDOUF_LAT, lng: Double = TINDOUF_LNG, label: String = "YACINE LDF PRO") {
        val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            val webUri = Uri.parse("https://maps.google.com/?q=$lat,$lng")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
        }
    }

    fun openUrl(context: Context, url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }

    fun shareApp(context: Context, referralCode: String?) {
        val refPart = if (!referralCode.isNullOrBlank()) "\nكود الإحالة الخاص بي: $referralCode (خصم 15%)" else ""
        val text = """
            أنصحك بتطبيق YACINE LDF PRO لصيانة جميع الأجهزة الكهرومنزلية في تندوف!
            خدمتكم هي سر تميزنا
            الهاتف: $PHONE_DISPLAY$refPart
        """.trimIndent()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة YACINE LDF PRO"))
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): Pair<Double, Double>? {
        if (!hasLocationPermission(context)) return null
        val client = LocationServices.getFusedLocationProviderClient(context)
        return suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (cont.isActive) {
                        cont.resume(if (loc != null) loc.latitude to loc.longitude else null)
                    }
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
            cont.invokeOnCancellation { cts.cancel() }
        }
    }

    fun startVoiceRecognition(
        context: Context,
        languageTag: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ): SpeechRecognizer? {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("خدمة التعرف الصوتي غير متوفرة على هذا الجهاز")
            return null
        }
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                onError("تعذر التقاط الصوت (رمز $error)")
                recognizer.destroy()
            }
            override fun onResults(results: Bundle?) {
                val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = list?.firstOrNull().orEmpty()
                if (text.isNotBlank()) onResult(text) else onError("لم يتم التعرف على كلام")
                recognizer.destroy()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (languageTag == "fr") "fr-FR" else "ar-DZ")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer.startListening(intent)
        return recognizer
    }

    fun observeNetworkConnected(context: Context): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        fun isOnline(): Boolean {
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
        trySend(isOnline())
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(true) }
            override fun onLost(network: Network) { trySend(isOnline()) }
        }
        runCatching { cm.registerDefaultNetworkCallback(callback) }
        awaitClose { runCatching { cm.unregisterNetworkCallback(callback) } }
    }
}
