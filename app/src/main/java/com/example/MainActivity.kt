package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = Color(0xFF0B2450),
          contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Color(0xFFEEF2F9))
              .padding(innerPadding)
          ) {
            YacinePwaWebView()
          }
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YacinePwaWebView() {
  val context = LocalContext.current
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
  var pendingGeoCallback by remember { mutableStateOf<Pair<String, GeolocationPermissions.Callback>?>(null) }
  var pendingAudioRequest by remember { mutableStateOf<PermissionRequest?>(null) }
  var pendingExportContent by remember { mutableStateOf<Pair<String, String>?>(null) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    pendingFileCallback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
    pendingFileCallback = null
  }

  val locationPermLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    pendingGeoCallback?.let { (origin, cb) -> cb.invoke(origin, granted, false) }
    pendingGeoCallback = null
  }

  val audioPermLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    pendingAudioRequest?.let { req ->
      if (granted) req.grant(req.resources) else req.deny()
    }
    pendingAudioRequest = null
  }

  val createDocLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/html")
  ) { uri ->
    val content = pendingExportContent?.second
    if (uri != null && content != null) {
      try {
        context.contentResolver.openOutputStream(uri)?.use { os ->
          os.write(content.toByteArray(Charsets.UTF_8))
        }
      } catch (_: Exception) {}
    }
    pendingExportContent = null
  }

  BackHandler(enabled = true) {
    val wv = webViewRef
    if (wv != null && wv.canGoBack()) {
      wv.goBack()
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      webViewRef?.destroy()
    }
  }

  AndroidView(
    modifier = Modifier.fillMaxSize(),
    factory = { ctx ->
      WebView(ctx).apply {
        settings.apply {
          javaScriptEnabled = true
          domStorageEnabled = true
          databaseEnabled = true
          allowFileAccess = true
          setGeolocationEnabled(true)
          mediaPlaybackRequiresUserGesture = false
          cacheMode = WebSettings.LOAD_DEFAULT
          useWideViewPort = true
          loadWithOverviewMode = true
        }

        addJavascriptInterface(
          AndroidBridge(
            context = ctx,
            onPrintHtml = { html ->
              post {
                val printWv = WebView(ctx)
                printWv.webViewClient = object : WebViewClient() {
                  override fun onPageFinished(view: WebView?, url: String?) {
                    val pm = ctx.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    val adapter = printWv.createPrintDocumentAdapter("YACINE_LDF_PRO_Invoice")
                    pm?.print("YACINE_LDF_PRO_Invoice", adapter, PrintAttributes.Builder().build())
                  }
                }
                printWv.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
              }
            },
            onSaveFile = { fileName, content ->
              post {
                pendingExportContent = fileName to content
                createDocLauncher.launch(fileName)
              }
            }
          ),
          "AndroidBridge"
        )

        webViewClient = object : WebViewClient() {
          override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            val url = request?.url?.toString() ?: return false
            if (url.startsWith("file:///android_asset/")) return false
            return try {
              ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
              true
            } catch (_: Exception) {
              false
            }
          }
        }

        webChromeClient = object : WebChromeClient() {
          override fun onShowFileChooser(
            webView: WebView?,
            filePathCallback: ValueCallback<Array<Uri>>?,
            fileChooserParams: FileChooserParams?
          ): Boolean {
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = filePathCallback
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
            return true
          }

          override fun onGeolocationPermissionsShowPrompt(
            origin: String?,
            callback: GeolocationPermissions.Callback?
          ) {
            if (origin == null || callback == null) return
            val hasLoc = ContextCompat.checkSelfPermission(
              ctx,
              Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (hasLoc) {
              callback.invoke(origin, true, false)
            } else {
              pendingGeoCallback = origin to callback
              locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
          }

          override fun onPermissionRequest(request: PermissionRequest?) {
            if (request == null) return
            if (request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) {
              val hasMic = ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.RECORD_AUDIO
              ) == PackageManager.PERMISSION_GRANTED
              if (hasMic) {
                request.grant(request.resources)
              } else {
                pendingAudioRequest = request
                audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
              }
            } else {
              request.deny()
            }
          }
        }

        loadUrl("file:///android_asset/index.html")
        webViewRef = this
      }
    }
  )
}

private class AndroidBridge(
  private val context: Context,
  private val onPrintHtml: (String) -> Unit,
  private val onSaveFile: (String, String) -> Unit
) {
  @JavascriptInterface
  fun printHtml(html: String) {
    onPrintHtml(html)
  }

  @JavascriptInterface
  fun saveFile(fileName: String, content: String) {
    onSaveFile(fileName, content)
  }
}
