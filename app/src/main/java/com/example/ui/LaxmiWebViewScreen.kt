package com.example.ui

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.view.ViewGroup
import android.widget.Toast
import android.webkit.CookieManager
import android.webkit.JsResult
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.example.AppConfig
import com.example.R
import com.example.drive.LaxmiGoogleWorkspaceManager
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private sealed interface JsDialogState {
    data class Alert(val message: String, val result: JsResult) : JsDialogState
    data class Confirm(val message: String, val result: JsResult) : JsDialogState
}

private sealed interface PendingGoogleAuthTask {
    data class SyncSheet(
        val forceCreateNew: Boolean,
        val payloadJson: String,
        val silentAuto: Boolean,
    ) : PendingGoogleAuthTask

    data class UploadPdf(
        val bookId: String,
        val fileName: String,
        val base64DataUrl: String,
    ) : PendingGoogleAuthTask
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LaxmiWebViewScreen(
    userMobile: String = "",
    userName: String = "Customer",
    isStudent: Boolean = true,
    branding: com.example.ShopBrandingConfig = com.example.ShopBrandingConfig(),
    isGrowthBookUnlocked: Boolean = false,
    growthBookPriceInr: Int = 299,
    onOpenGrowthBook: (() -> Unit)? = null,
    onOpenShopBranding: (() -> Unit)? = null,
    onOpenFreeGuide: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
    onOpenAiAgent: ((launchMic: Boolean, launchScanner: Boolean) -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    LaunchedEffect(branding, webViewRef, isGrowthBookUnlocked, growthBookPriceInr) {
        val wv = webViewRef ?: return@LaunchedEffect
        val js = com.example.ShopBrandingManager.buildWebViewInjectorJs(context, branding)
        val badgeText = if (isGrowthBookUnlocked) "✅ UNLOCKED BOOK" else "🔒 PAID BOOK"
        val priceText = if (isGrowthBookUnlocked) "Ab Padhein" else "₹$growthBookPriceInr"
        val bookJs = """
            (function(){
              var b = document.getElementById('growthBookStatusBadge');
              if (b) { b.textContent = '$badgeText'; }
              var p = document.getElementById('growthBookPriceTag');
              if (p) { p.textContent = '$priceText'; }
            })();
        """.trimIndent()
        wv.post {
            wv.evaluateJavascript(js, null)
            wv.evaluateJavascript(bookJs, null)
        }
    }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(Locale("hi", "IN"))
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                engine?.setSpeechRate(0.95f)
            }
        }
        engine
    }
    var progress by remember { mutableIntStateOf(0) }
    var isInitialLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }
    var filePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var jsDialogState by remember { mutableStateOf<JsDialogState?>(null) }
    var pendingGoogleTask by remember { mutableStateOf<PendingGoogleAuthTask?>(null) }

    fun dispatchSyncResultToWebView(
        ok: Boolean,
        message: String,
        silentAuto: Boolean,
        folderUrl: String = "",
        sheetUrl: String = "",
        sheetId: String = "",
        aiSummary: String = "",
    ) {
        val payload = JSONObject().apply {
            put("ok", ok)
            put("message", message)
            put("silentAuto", silentAuto)
            put("folderUrl", folderUrl)
            put("sheetUrl", sheetUrl)
            put("sheetId", sheetId)
            put("aiSummary", aiSummary)
            put("info", LaxmiGoogleWorkspaceManager.getLinkedInfo(context))
        }.toString()
        val quoted = JSONObject.quote(payload)
        webViewRef?.post {
            webViewRef?.evaluateJavascript(
                "window.onNativeSheetSyncResult && window.onNativeSheetSyncResult($quoted);",
                null
            )
        }
    }

    fun dispatchPdfUploadResultToWebView(
        ok: Boolean,
        bookId: String,
        message: String,
        webViewLink: String = "",
        folderUrl: String = "",
    ) {
        val payload = JSONObject().apply {
            put("ok", ok)
            put("bookId", bookId)
            put("message", message)
            put("webViewLink", webViewLink)
            put("folderUrl", folderUrl)
        }.toString()
        val quoted = JSONObject.quote(payload)
        webViewRef?.post {
            webViewRef?.evaluateJavascript(
                "window.onNativePdfDriveResult && window.onNativePdfDriveResult($quoted);",
                null
            )
        }
    }

    fun executeAppsScriptFallback(action: PendingGoogleAuthTask.SyncSheet, oauthErrHint: String) {
        scope.launch {
            val customUrl = try {
                JSONObject(action.payloadJson).optJSONObject("social")?.optString("webAppUrl").orEmpty()
            } catch (_: Exception) {
                ""
            }
            val targetUrl = customUrl.ifBlank { AppConfig.WEB_APP_URL }
            val aiNote = if (!action.silentAuto) {
                LaxmiAiTools.generateSheetExecutiveNote(context, action.payloadJson)
            } else {
                ""
            }
            val fallbackRes = LaxmiGoogleWorkspaceManager.syncViaAppsScriptFallback(
                context = context,
                webAppUrl = targetUrl,
                payloadJson = action.payloadJson,
                aiSummaryNote = aiNote,
            )
            val cleanOAuthHint = if (oauthErrHint.contains("UNREGISTERED_ON_API_CONSOLE", ignoreCase = true) ||
                oauthErrHint.contains("Unknown error", ignoreCase = true)
            ) {
                "Google Drive OAuth अभी इस डिवाइस पर रजिस्टर नहीं है"
            } else {
                oauthErrHint
            }
            val msg = if (fallbackRes.ok) {
                "${fallbackRes.message} (तुरंत Sheet खोलने के लिए 'CSV / Sheet Export' भी उपयोग करें)"
            } else {
                "$cleanOAuthHint — नीचे '📥 CSV / Sheet Export' दबाकर सीधे Google Sheets / Drive में सेव करें!"
            }
            dispatchSyncResultToWebView(
                ok = fallbackRes.ok,
                message = msg,
                silentAuto = action.silentAuto,
                aiSummary = aiNote,
            )
        }
    }

    fun executeAuthorizedGoogleTask(
        accessToken: String,
        task: PendingGoogleAuthTask,
    ) {
        when (task) {
            is PendingGoogleAuthTask.SyncSheet -> {
                scope.launch {
                    val aiNote = if (!task.silentAuto) {
                        LaxmiAiTools.generateSheetExecutiveNote(context, task.payloadJson)
                    } else {
                        ""
                    }
                    val result = LaxmiGoogleWorkspaceManager.createFolderAndSyncAll(
                        context = context,
                        accessToken = accessToken,
                        payloadJson = task.payloadJson,
                        aiSummaryNote = aiNote,
                        forceCreateNew = task.forceCreateNew,
                    )
                    dispatchSyncResultToWebView(
                        ok = result.ok,
                        message = result.message,
                        silentAuto = task.silentAuto,
                        folderUrl = result.folderUrl,
                        sheetUrl = result.sheetUrl,
                        sheetId = result.sheetId,
                        aiSummary = result.aiSummary,
                    )
                }
            }

            is PendingGoogleAuthTask.UploadPdf -> {
                scope.launch {
                    val res = LaxmiGoogleWorkspaceManager.uploadPdfToDriveFolder(
                        context = context,
                        accessToken = accessToken,
                        base64DataUrl = task.base64DataUrl,
                        fileName = task.fileName,
                    )
                    dispatchPdfUploadResultToWebView(
                        ok = res.ok,
                        bookId = task.bookId,
                        message = res.message,
                        webViewLink = res.webViewLink,
                        folderUrl = res.folderUrl,
                    )
                }
            }
        }
    }

    val googleAuthLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        val task = pendingGoogleTask
        pendingGoogleTask = null
        if (task == null) return@rememberLauncherForActivityResult
        try {
            val authResult = Identity.getAuthorizationClient(context)
                .getAuthorizationResultFromIntent(activityResult.data)
            val token = authResult.accessToken
            if (!token.isNullOrBlank()) {
                executeAuthorizedGoogleTask(token, task)
            } else {
                when (task) {
                    is PendingGoogleAuthTask.SyncSheet -> dispatchSyncResultToWebView(
                        ok = false,
                        message = "Google Drive permission nahi mili — neeche CSV Export ya dubara try karein.",
                        silentAuto = task.silentAuto,
                    )
                    is PendingGoogleAuthTask.UploadPdf -> dispatchPdfUploadResultToWebView(
                        ok = false,
                        bookId = task.bookId,
                        message = "Drive upload allow nahi hua — PDF abhi bhi Phone Locker mein surakshit hai.",
                    )
                }
            }
        } catch (e: Exception) {
            when (task) {
                is PendingGoogleAuthTask.SyncSheet -> executeAppsScriptFallback(
                    task,
                    e.localizedMessage ?: "OAuth cancelled"
                )
                is PendingGoogleAuthTask.UploadPdf -> dispatchPdfUploadResultToWebView(
                    ok = false,
                    bookId = task.bookId,
                    message = e.localizedMessage ?: "Google Drive permission cancel ho gayi.",
                )
            }
        }
    }

    fun startGoogleWorkspaceAuth(task: PendingGoogleAuthTask) {
        val activity = context.findActivity()
        if (activity == null) {
            when (task) {
                is PendingGoogleAuthTask.SyncSheet -> dispatchSyncResultToWebView(
                    ok = false,
                    message = "Google Drive login ke liye screen ready nahi hai.",
                    silentAuto = task.silentAuto,
                )
                is PendingGoogleAuthTask.UploadPdf -> dispatchPdfUploadResultToWebView(
                    ok = false,
                    bookId = task.bookId,
                    message = "Google Drive login ke liye screen ready nahi hai.",
                )
            }
            return
        }
        val scopes = when (task) {
            is PendingGoogleAuthTask.SyncSheet -> listOf(
                Scope(LaxmiGoogleWorkspaceManager.SCOPE_DRIVE_FILE),
                Scope(LaxmiGoogleWorkspaceManager.SCOPE_SPREADSHEETS),
            )
            is PendingGoogleAuthTask.UploadPdf -> listOf(
                Scope(LaxmiGoogleWorkspaceManager.SCOPE_DRIVE_FILE),
            )
        }
        val authReq = AuthorizationRequest.builder()
            .setRequestedScopes(scopes)
            .build()
        Identity.getAuthorizationClient(activity)
            .authorize(authReq)
            .addOnSuccessListener { authResult ->
                val token = authResult.accessToken
                val resolutionIntent = authResult.pendingIntent
                val isSilent = (task as? PendingGoogleAuthTask.SyncSheet)?.silentAuto == true
                when {
                    !authResult.hasResolution() && !token.isNullOrBlank() -> {
                        executeAuthorizedGoogleTask(token, task)
                    }
                    resolutionIntent != null && !isSilent -> {
                        pendingGoogleTask = task
                        googleAuthLauncher.launch(
                            IntentSenderRequest.Builder(resolutionIntent.intentSender).build()
                        )
                    }
                    else -> {
                        if (!isSilent && task is PendingGoogleAuthTask.SyncSheet) {
                            dispatchSyncResultToWebView(
                                ok = false,
                                message = "Google Drive link karne ke liye 'Folder + Master Sheet Banayein' dabakar allow karein.",
                                silentAuto = true,
                            )
                        }
                    }
                }
            }
            .addOnFailureListener { err ->
                val hint = err.localizedMessage ?: "OAuth Console Check"
                when (task) {
                    is PendingGoogleAuthTask.SyncSheet -> {
                        if (!task.silentAuto) {
                            executeAppsScriptFallback(task, hint)
                        }
                    }
                    is PendingGoogleAuthTask.UploadPdf -> dispatchPdfUploadResultToWebView(
                        ok = false,
                        bookId = task.bookId,
                        message = "Drive OAuth error ($hint). Aap 'Share / Save to Drive' button se PDF seedhe Google Drive app mein bhej sakte hain!",
                    )
                }
            }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val callback = filePathCallback
        filePathCallback = null
        if (callback != null) {
            callback.onReceiveValue(if (uri != null) arrayOf(uri) else emptyArray())
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val callback = filePathCallback
        filePathCallback = null
        if (callback != null) {
            callback.onReceiveValue(if (uri != null) arrayOf(uri) else emptyArray())
        }
    }

    val genericFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        val callback = filePathCallback
        filePathCallback = null
        if (callback != null) {
            callback.onReceiveValue(if (uri != null) arrayOf(uri) else emptyArray())
        }
    }

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            filePathCallback?.onReceiveValue(emptyArray())
            filePathCallback = null
            tts.stop()
            tts.shutdown()
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(top = innerPadding.calculateTopPadding(), bottom = innerPadding.calculateBottomPadding())
        ) {
            if (!hasError) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("laxmi_webview"),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(android.graphics.Color.parseColor("#07140E"))

                            val currentWebView = this
                            CookieManager.getInstance().apply {
                                setAcceptCookie(true)
                                setAcceptThirdPartyCookies(currentWebView, true)
                            }

                            clearCache(true)
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                cacheMode = WebSettings.LOAD_NO_CACHE
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                builtInZoomControls = false
                                displayZoomControls = false
                                allowFileAccess = true
                                allowContentAccess = true
                                mediaPlaybackRequiresUserGesture = false
                                javaScriptCanOpenWindowsAutomatically = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            }

                            addJavascriptInterface(
                                LaxmiNativeBridge(
                                    context = ctx,
                                    scope = scope,
                                    webView = currentWebView,
                                    onSpeak = { message ->
                                        if (ttsReady) {
                                            val brandedMsg = com.example.ShopBrandingManager.applyBrandingToText(ctx, message)
                                            tts.speak(brandedMsg, TextToSpeech.QUEUE_FLUSH, null, "laxmi_bridge_tts")
                                        }
                                    },
                                    onLogoutRequested = {
                                        onLogout?.let { cb -> currentWebView.post { cb() } }
                                    },
                                    onOpenAiRequested = { launchMic, launchScan ->
                                        onOpenAiAgent?.let { cb ->
                                            currentWebView.post { cb(launchMic, launchScan) }
                                        }
                                    },
                                    onDriveSyncRequested = { forceCreateNew, payloadJson, silentAuto ->
                                        currentWebView.post {
                                            startGoogleWorkspaceAuth(
                                                PendingGoogleAuthTask.SyncSheet(
                                                    forceCreateNew = forceCreateNew,
                                                    payloadJson = payloadJson,
                                                    silentAuto = silentAuto,
                                                )
                                            )
                                        }
                                    },
                                    onPdfUploadRequested = { bookId, fileName, base64DataUrl ->
                                        currentWebView.post {
                                            startGoogleWorkspaceAuth(
                                                PendingGoogleAuthTask.UploadPdf(
                                                    bookId = bookId,
                                                    fileName = fileName,
                                                    base64DataUrl = base64DataUrl,
                                                )
                                            )
                                        }
                                    },
                                    onOpenGrowthBookRequested = {
                                        onOpenGrowthBook?.let { cb ->
                                            currentWebView.post { cb() }
                                        }
                                    },
                                    onOpenShopBrandingRequested = {
                                        onOpenShopBranding?.let { cb ->
                                            currentWebView.post { cb() }
                                        }
                                    },
                                    onOpenFreeGuideRequested = {
                                        onOpenFreeGuide?.let { cb ->
                                            currentWebView.post { cb() }
                                        }
                                    },
                                ),
                                "LaxmiNative"
                            )

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(
                                    view: WebView?,
                                    url: String?,
                                    favicon: Bitmap?
                                ) {
                                    hasError = false
                                    canGoBack = view?.canGoBack() == true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isInitialLoading = false
                                    progress = 100
                                    canGoBack = view?.canGoBack() == true
                                    val safeMob = org.json.JSONObject.quote(userMobile)
                                    val safeName = org.json.JSONObject.quote(userName)
                                    val script = """
                                        (function() {
                                          function skipOldLogin() {
                                            try {
                                              var style = document.getElementById('lms-hide-dup-login');
                                              if (!style) {
                                                style = document.createElement('style');
                                                style.id = 'lms-hide-dup-login';
                                                style.innerHTML = '#splashScreen { display: none !important; } #appShell { display: block !important; } #bottomNav { display: flex !important; }';
                                                (document.head || document.documentElement).appendChild(style);
                                              }
                                              if ($safeMob.length === 10) {
                                                localStorage.setItem('lms_user', JSON.stringify({ mob: $safeMob, name: $safeName, isStudent: $isStudent }));
                                                if (typeof applySession === 'function') {
                                                  applySession($safeMob, $safeName, $isStudent);
                                                }
                                              }
                                              var sp = document.getElementById('splashScreen');
                                              if (sp) sp.style.display = 'none';
                                              var shell = document.getElementById('appShell');
                                              if (shell) shell.classList.add('active');
                                              var nav = document.getElementById('bottomNav');
                                              if (nav) nav.classList.add('active');
                                              if (typeof enterAppShell === 'function' && !window.__lmsEntered) {
                                                window.__lmsEntered = true;
                                                enterAppShell();
                                              }
                                              window.showSplashAgain = function() {
                                                if (window.LaxmiNative && typeof window.LaxmiNative.requestLogout === 'function') {
                                                  window.LaxmiNative.requestLogout();
                                                }
                                              };
                                            } catch (e) {}
                                          }
                                          skipOldLogin();
                                          setTimeout(skipOldLogin, 600);
                                          setTimeout(skipOldLogin, 1500);
                                        })();
                                    """.trimIndent()
                                    view?.evaluateJavascript(script, null)
                                    val freshBrand = com.example.ShopBrandingManager.getConfig(context)
                                    val brandJs = com.example.ShopBrandingManager.buildWebViewInjectorJs(context, freshBrand)
                                    view?.evaluateJavascript(brandJs, null)
                                    view?.postDelayed({ view.evaluateJavascript(brandJs, null) }, 700L)
                                }

                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): WebResourceResponse? {
                                    val urlStr = request?.url?.toString().orEmpty()
                                    if (urlStr.startsWith(AppConfig.ASSET_BASE_URL)) {
                                        val cleanPath = request?.url?.path?.removePrefix("/assets/")
                                            ?.substringBefore('?')
                                            ?.substringBefore('#')
                                            .orEmpty()
                                        if (cleanPath.isNotEmpty() && !cleanPath.contains("..")) {
                                            return try {
                                                val stream = ctx.assets.open(cleanPath)
                                                val mime = guessAssetMimeType(cleanPath)
                                                val encoding = if (mime.startsWith("text/") || mime.contains("javascript") || mime.contains("svg")) "UTF-8" else null
                                                val headers = mapOf(
                                                    "Access-Control-Allow-Origin" to "*",
                                                    "Cache-Control" to "no-cache, no-store, must-revalidate",
                                                )
                                                WebResourceResponse(mime, encoding, 200, "OK", headers, stream)
                                            } catch (_: Exception) {
                                                null
                                            }
                                        }
                                    }
                                    return super.shouldInterceptRequest(view, request)
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    val urlStr = request?.url?.toString().orEmpty()
                                    if (request?.isForMainFrame == true && !urlStr.startsWith(AppConfig.ASSET_BASE_URL)) {
                                        hasError = true
                                        isInitialLoading = false
                                    }
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val uri = request?.url ?: return false
                                    return handleExternalUri(ctx, uri)
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                    if (newProgress >= 95) {
                                        isInitialLoading = false
                                    }
                                }

                                override fun onShowFileChooser(
                                    webView: WebView?,
                                    callback: ValueCallback<Array<Uri>>?,
                                    fileChooserParams: FileChooserParams?
                                ): Boolean {
                                    filePathCallback?.onReceiveValue(emptyArray())
                                    filePathCallback = callback

                                    val acceptTypes = fileChooserParams?.acceptTypes.orEmpty()
                                    val wantsImagesOnly = acceptTypes.any {
                                        it.startsWith("image/", ignoreCase = true)
                                    }
                                    val wantsVideosOnly = acceptTypes.any {
                                        it.startsWith("video/", ignoreCase = true)
                                    }
                                    val wantsPdfOnly = acceptTypes.any {
                                        it.contains("pdf", ignoreCase = true)
                                    }

                                    return try {
                                        when {
                                            wantsImagesOnly -> imagePickerLauncher.launch(
                                                PickVisualMediaRequest(
                                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                                )
                                            )
                                            wantsVideosOnly -> videoPickerLauncher.launch(
                                                PickVisualMediaRequest(
                                                    ActivityResultContracts.PickVisualMedia.VideoOnly
                                                )
                                            )
                                            wantsPdfOnly -> genericFileLauncher.launch("application/pdf")
                                            else -> genericFileLauncher.launch("*/*")
                                        }
                                        true
                                    } catch (_: ActivityNotFoundException) {
                                        filePathCallback?.onReceiveValue(emptyArray())
                                        filePathCallback = null
                                        false
                                    }
                                }

                                override fun onJsAlert(
                                    view: WebView?,
                                    url: String?,
                                    message: String?,
                                    result: JsResult?
                                ): Boolean {
                                    if (result == null) return false
                                    jsDialogState = JsDialogState.Alert(message.orEmpty(), result)
                                    return true
                                }

                                override fun onJsConfirm(
                                    view: WebView?,
                                    url: String?,
                                    message: String?,
                                    result: JsResult?
                                ): Boolean {
                                    if (result == null) return false
                                    jsDialogState = JsDialogState.Confirm(message.orEmpty(), result)
                                    return true
                                }
                            }

                            loadUrl(AppConfig.BUNDLED_APP_URL)
                            webViewRef = this
                        }
                    },
                    update = { webView ->
                        webViewRef = webView
                    }
                )
            }

            if (progress in 1..99 && !isInitialLoading && !hasError) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.TopCenter),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface,
                )
            }

            AnimatedVisibility(
                visible = isInitialLoading && !hasError,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                LaxmiSplashScreen(branding = branding)
            }

            AnimatedVisibility(
                visible = hasError,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                OfflineErrorScreen(
                    onRetry = {
                        if (isNetworkAvailable(context)) {
                            hasError = false
                            isInitialLoading = true
                            progress = 0
                            webViewRef?.loadUrl(AppConfig.BUNDLED_APP_URL)
                        }
                    },
                    onCall = {
                        openDialer(context, "+91${branding.displayPhone}")
                    },
                    onWhatsApp = {
                        openWhatsApp(
                            context,
                            branding.whatsappDigits,
                            "Namaste ${branding.ownerName} ji! Mujhe ${branding.shopName} se repairing / store ke baare mein jankari chahiye."
                        )
                    }
                )
            }
        }
    }

    when (val dialog = jsDialogState) {
        is JsDialogState.Alert -> {
            AlertDialog(
                onDismissRequest = {
                    dialog.result.confirm()
                    jsDialogState = null
                },
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.primary,
                textContentColor = MaterialTheme.colorScheme.onSurface,
                title = {
                    Text(
                        text = branding.shopName,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                },
                text = { Text(dialog.message) },
                confirmButton = {
                    TextButton(onClick = {
                        dialog.result.confirm()
                        jsDialogState = null
                    }) {
                        Text(stringResource(R.string.dialog_ok))
                    }
                }
            )
        }

        is JsDialogState.Confirm -> {
            AlertDialog(
                onDismissRequest = {
                    dialog.result.cancel()
                    jsDialogState = null
                },
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.primary,
                textContentColor = MaterialTheme.colorScheme.onSurface,
                title = {
                    Text(
                        text = branding.shopName,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                },
                text = { Text(dialog.message) },
                confirmButton = {
                    TextButton(onClick = {
                        dialog.result.confirm()
                        jsDialogState = null
                    }) {
                        Text(stringResource(R.string.dialog_ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        dialog.result.cancel()
                        jsDialogState = null
                    }) {
                        Text(stringResource(R.string.dialog_cancel))
                    }
                }
            )
        }

        null -> Unit
    }
}

@Composable
private fun LoadingOverlay(
    progress: Int,
    branding: com.example.ShopBrandingConfig = com.example.ShopBrandingConfig(),
) {
    val ctx = LocalContext.current
    val customLogo = remember(branding.hasCustomLogo, branding.logoVersion) {
        if (branding.hasCustomLogo) com.example.ShopBrandingManager.loadLogoBitmap(ctx) else null
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        branding.theme.navyColor,
                        branding.theme.deepColor,
                    )
                )
            )
            .testTag("loading_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (customLogo != null) {
                Image(
                    bitmap = customLogo.asImageBitmap(),
                    contentDescription = branding.shopName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .border(3.dp, branding.theme.accentColor, CircleShape)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.laxmi_circle_logo_1797408449010),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .border(3.dp, branding.theme.accentColor, CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = branding.shopName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = branding.theme.secondaryColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.loading_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = branding.address,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (progress > 0) {
                LinearProgressIndicator(
                    progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            } else {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.loading_status),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OfflineErrorScreen(
    onRetry: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
            .testTag("offline_error_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 420.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WifiOff,
                        contentDescription = stringResource(R.string.cd_offline_icon),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.error_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.error_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("retry_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.action_retry),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCall,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("call_shop_button"),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.action_call),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = onWhatsApp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("whatsapp_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.action_whatsapp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun handleExternalUri(context: Context, uri: Uri): Boolean {
    val scheme = uri.scheme?.lowercase().orEmpty()
    val host = uri.host?.lowercase().orEmpty()

    if (scheme == "tel") {
        openDialer(context, uri.schemeSpecificPart)
        return true
    }

    if (scheme == "whatsapp" || host == "wa.me" || host == "api.whatsapp.com") {
        openExternalIntent(context, uri)
        return true
    }

    if (scheme == "mailto" || scheme == "sms") {
        openExternalIntent(context, uri)
        return true
    }

    // Keep all http/https links strictly inside the app WebView (only tel/whatsapp/sms/mailto leave the app).
    return false
}

private fun openDialer(context: Context, phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // No dialer app available
    }
}

private fun openWhatsApp(context: Context, phone: String, message: String) {
    val encoded = Uri.encode(message)
    val uri = "https://wa.me/$phone?text=$encoded".toUri()
    openExternalIntent(context, uri)
}

private fun openExternalIntent(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // No handler app installed
    }
}

private class LaxmiNativeBridge(
    private val context: Context,
    private val scope: CoroutineScope,
    private val webView: WebView,
    private val onSpeak: (String) -> Unit,
    private val onLogoutRequested: () -> Unit,
    private val onOpenAiRequested: (launchMic: Boolean, launchScanner: Boolean) -> Unit,
    private val onDriveSyncRequested: (forceCreateNew: Boolean, payloadJson: String, silentAuto: Boolean) -> Unit,
    private val onPdfUploadRequested: (bookId: String, fileName: String, base64DataUrl: String) -> Unit,
    private val onOpenGrowthBookRequested: () -> Unit,
    private val onOpenShopBrandingRequested: () -> Unit,
    private val onOpenFreeGuideRequested: () -> Unit,
) {
    @android.webkit.JavascriptInterface
    fun openGrowthBook() {
        onOpenGrowthBookRequested()
    }

    @android.webkit.JavascriptInterface
    fun openShopBranding() {
        if (!ownerSessionUnlocked) return
        onOpenShopBrandingRequested()
    }

    @android.webkit.JavascriptInterface
    fun openFreeGuide() {
        if (!ownerSessionUnlocked) return
        onOpenFreeGuideRequested()
    }

    @android.webkit.JavascriptInterface
    fun requestLogout() {
        onLogoutRequested()
    }

    @android.webkit.JavascriptInterface
    fun openAiAgent() {
        onOpenAiRequested(false, false)
    }

    @android.webkit.JavascriptInterface
    fun startVoiceInput() {
        onOpenAiRequested(true, false)
    }

    @android.webkit.JavascriptInterface
    fun openScanner() {
        onOpenAiRequested(false, true)
    }

    @android.webkit.JavascriptInterface
    fun speakWelcome(message: String) {
        webView.post { onSpeak(message) }
    }

    @android.webkit.JavascriptInterface
    fun evaluateExchange(
        brand: String,
        model: String,
        condition: String,
        age: String,
        hasBill: Boolean,
        problems: String,
    ) {
        scope.launch {
            val result = LaxmiAiTools.evaluateMobileExchange(
                context = context,
                brand = brand,
                model = model,
                condition = condition,
                age = age,
                hasBill = hasBill,
                problems = problems,
            )
            val payload = result.fold(
                onSuccess = { json -> json.apply { put("ok", true) }.toString() },
                onFailure = { err ->
                    val raw = err.localizedMessage.orEmpty().lowercase()
                    val msg = when {
                        "app check" in raw || "attestation" in raw || "403" in raw ->
                            "AI सुरक्षा जांच पूरी नहीं हुई — नीचे अनुमानित दुकान रेट देखें।"
                        else -> "अभी AI सर्वर व्यस्त है — नीचे अनुमानित दुकान रेट देखें।"
                    }
                    JSONObject().apply {
                        put("ok", false)
                        put("error", msg)
                    }.toString()
                }
            )
            val quoted = JSONObject.quote(payload)
            webView.post {
                webView.evaluateJavascript(
                    "window.onNativeExchangeResult && window.onNativeExchangeResult($quoted);",
                    null
                )
            }
        }
    }

    @android.webkit.JavascriptInterface
    fun askExchangeChat(
        brand: String,
        model: String,
        condition: String,
        age: String,
        hasBill: Boolean,
        problems: String,
        minShopPrice: Int,
        maxShopPrice: Int,
        question: String,
    ) {
        scope.launch {
            val result = LaxmiAiTools.chatExchangeMarketPrice(
                context = context,
                brand = brand,
                model = model,
                condition = condition,
                age = age,
                hasBill = hasBill,
                problems = problems,
                minShopPrice = minShopPrice.coerceAtLeast(500),
                maxShopPrice = maxShopPrice.coerceAtLeast(minShopPrice.coerceAtLeast(500)),
                userQuestion = question,
            )
            val payload = result.fold(
                onSuccess = { json -> json.toString() },
                onFailure = {
                    val activeBrand = com.example.ShopBrandingManager.getConfig(context)
                    JSONObject().apply {
                        put("ok", false)
                        put(
                            "reply",
                            "Abhi live online comparison server busy hai. Hamari dukan (${activeBrand.shopName}) ka safe minimum anuman ₹$minShopPrice – ₹$maxShopPrice hai (final rate physical check ke baad). Kripya thodi der baad dubara poochein ya ${activeBrand.displayPhone} par WhatsApp karein."
                        )
                        put("grounded", false)
                    }.toString()
                }
            )
            val quoted = JSONObject.quote(payload)
            webView.post {
                webView.evaluateJavascript(
                    "window.onNativeExchangeChatResult && window.onNativeExchangeChatResult($quoted);",
                    null
                )
            }
        }
    }

    @android.webkit.JavascriptInterface
    fun verifyStudentId(dataUrl: String, name: String, college: String, roll: String) {
        scope.launch {
            val bmp = decodeDataUrlBitmap(dataUrl)
            if (bmp == null) {
                val errMsg = JSONObject.quote("Photo read nahi ho payi — kripya dubara clear Student ID photo chunein.")
                webView.post {
                    webView.evaluateJavascript(
                        "window.onNativeStudentVerifyResult && window.onNativeStudentVerifyResult('error', $errMsg);",
                        null
                    )
                }
                return@launch
            }
            val result = LaxmiAiTools.verifyStudentIdCard(context, bmp, name, college, roll)
            val (statusStr, summary) = result.fold(
                onSuccess = { (ok, hint) ->
                    (if (ok) "verified" else "rejected") to hint
                },
                onFailure = {
                    val ownerName = com.example.ShopBrandingManager.getConfig(context).ownerName
                    // If Gemini AI is offline/unreachable on device, save to Owner Student Folder for 1-tap manual review!
                    "pending_owner" to "Photo Owner Dashboard ke Student Folder mein save ho gaya hai! Abhi AI server busy tha, $ownerName ji 1 tap mein approve kar denge."
                }
            )
            val qStatus = JSONObject.quote(statusStr)
            val qSummary = JSONObject.quote(summary)
            webView.post {
                webView.evaluateJavascript(
                    "window.onNativeStudentVerifyResult && window.onNativeStudentVerifyResult($qStatus, $qSummary);",
                    null
                )
            }
        }
    }

    @android.webkit.JavascriptInterface
    fun auditAccounts(statsSummary: String) {
        scope.launch {
            val result = LaxmiAiTools.auditAccounts(context, statsSummary)
            val text = result.getOrElse { err ->
                val raw = err.localizedMessage.orEmpty().lowercase()
                when {
                    "app check" in raw || "attestation" in raw || "403" in raw ->
                        "AI सुरक्षा जांच पूरी नहीं हो पाई। Play Store से ऐप अपडेट करें या कुछ समय बाद पुनः प्रयास करें।"
                    "network" in raw || "timeout" in raw || "resolve host" in raw ->
                        "इंटरनेट कनेक्शन धीमा या बंद है। मोबाइल डेटा चालू करके फिर प्रयास करें।"
                    else ->
                        "अभी AI audit सर्वर से जुड़ने में हल्की दिक्कत आई है — कृपया कुछ सेकंड बाद दोबारा प्रयास करें।"
                }
            }
            val quoted = JSONObject.quote(text)
            webView.post {
                webView.evaluateJavascript(
                    "window.onNativeAccountAuditResult && window.onNativeAccountAuditResult($quoted);",
                    null
                )
            }
        }
    }

    @Volatile
    private var ownerSessionUnlocked: Boolean = false

    @android.webkit.JavascriptInterface
    fun hasOwnerPin(): Boolean {
        // Owner Panel is ALWAYS protected — customers can never create a new PIN on their own phone.
        return true
    }

    @android.webkit.JavascriptInterface
    fun hasCustomOwnerPin(): Boolean {
        return com.example.TrialLicenseManager.hasCustomShopOwnerPin(context)
    }

    @android.webkit.JavascriptInterface
    fun getDeviceId(): String {
        return com.example.TrialLicenseManager.getState(context).deviceId
    }

    @android.webkit.JavascriptInterface
    fun getSellerWhatsApp(): String {
        return com.example.TrialLicenseManager.getState(context).sellerWhatsApp
    }

    @android.webkit.JavascriptInterface
    fun activateOwnerWithCode(code: String, newPin: String): String {
        val result = com.example.TrialLicenseManager.redeemOwnerSetupCodeAndSetPin(context, code, newPin)
        val obj = org.json.JSONObject()
        result.onSuccess { msg ->
            ownerSessionUnlocked = true
            obj.put("ok", true)
            obj.put("msg", msg)
        }.onFailure { err ->
            obj.put("ok", false)
            obj.put("msg", err.message ?: "गलत कोड! कृपया सही 1-Time Owner Setup Code डालें।")
        }
        return obj.toString()
    }

    @android.webkit.JavascriptInterface
    fun verifyOwnerPin(pin: String): Boolean {
        val ok = com.example.TrialLicenseManager.verifyOwnerAccessPin(context, pin)
        if (ok) ownerSessionUnlocked = true
        return ok
    }

    @android.webkit.JavascriptInterface
    fun setOwnerPin(newPin: String): Boolean {
        if (!ownerSessionUnlocked) return false
        return com.example.TrialLicenseManager.setShopOwnerPin(context, newPin)
    }

    @android.webkit.JavascriptInterface
    fun setWelcomeSoundEnabled(enabled: Boolean) {
        val prefs = context.getSharedPreferences("laxmi_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("welcome_sound_enabled", enabled).apply()
    }

    @android.webkit.JavascriptInterface
    fun openWhatsAppTo(phoneDigits: String, message: String) {
        val clean = phoneDigits.filter(Char::isDigit)
        val target = when {
            clean.length == 10 -> "91$clean"
            clean.length >= 11 -> clean
            else -> AppConfig.SHOP_WHATSAPP_NUMBER
        }
        webView.post {
            openWhatsApp(context, target, message)
        }
    }

    @android.webkit.JavascriptInterface
    fun openCustomerWhatsAppTo(customerPhone: String, message: String) {
        val clean10 = customerPhone.filter(Char::isDigit).takeLast(10)
        val shop10 = AppConfig.SHOP_WHATSAPP_NUMBER.takeLast(10)
        if (clean10.length != 10 || clean10 == shop10) {
            webView.post {
                Toast.makeText(
                    context,
                    "ग्राहक का सही 10-अंकों का मोबाइल नंबर नहीं मिला — रिपेयर नंबर पर नहीं भेजा गया।",
                    Toast.LENGTH_LONG
                ).show()
            }
            return
        }
        webView.post {
            openWhatsApp(context, "91$clean10", message)
        }
    }

    @android.webkit.JavascriptInterface
    fun shareDigitalCardImageToWhatsApp(
        base64DataUrl: String,
        customerPhone: String,
        fileName: String,
    ) {
        val clean10 = customerPhone.filter(Char::isDigit).takeLast(10)
        val shop10 = AppConfig.SHOP_WHATSAPP_NUMBER.takeLast(10)
        if (clean10.length != 10 || clean10 == shop10) {
            webView.post {
                Toast.makeText(
                    context,
                    "ग्राहक का लॉगिन मोबाइल नंबर (customerPhone) सही नहीं है — रिपेयर नंबर पर कार्ड नहीं भेजा जाएगा।",
                    Toast.LENGTH_LONG
                ).show()
            }
            return
        }
        scope.launch(Dispatchers.IO) {
            try {
                val comma = base64DataUrl.indexOf(',')
                val pureB64 = if (comma >= 0) base64DataUrl.substring(comma + 1) else base64DataUrl
                val bytes = Base64.decode(pureB64, Base64.DEFAULT)
                val dir = File(context.cacheDir, "cards").apply { mkdirs() }
                val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .ifBlank { "Laxmi_Digital_Card_$clean10.png" }
                    .let { if (it.endsWith(".png", true) || it.endsWith(".jpg", true)) it else "$it.png" }
                val outFile = File(dir, safeName)
                outFile.writeBytes(bytes)
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                val jid = "91$clean10@s.whatsapp.net"

                webView.post {
                    val waIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra("jid", jid)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    val candidates = listOf("com.whatsapp", "com.whatsapp.w4b")
                    var launched = false
                    for (pkg in candidates) {
                        val targeted = Intent(waIntent).setPackage(pkg)
                        if (targeted.resolveActivity(context.packageManager) != null) {
                            try {
                                context.startActivity(targeted)
                                launched = true
                                break
                            } catch (_: ActivityNotFoundException) {}
                        }
                    }
                    if (!launched) {
                        try {
                            context.startActivity(
                                Intent.createChooser(
                                    waIntent,
                                    "ग्राहक (+91 $clean10) को Digital Card फोटो भेजें"
                                )
                            )
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(
                                context,
                                "WhatsApp ऐप नहीं मिला — कार्ड गैलरी/शेयर से भेजें।",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            } catch (_: Exception) {
                webView.post {
                    Toast.makeText(
                        context,
                        "Digital Card फोटो तैयार करने में दिक्कत आई।",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    @android.webkit.JavascriptInterface
    fun getOtpSettings(): String {
        val prefs = context.getSharedPreferences("laxmi_prefs", Context.MODE_PRIVATE)
        return JSONObject().apply {
            put("enabled", prefs.getBoolean("otp_enabled", true))
            put("mode", prefs.getString("otp_mode", "preview") ?: "preview")
            put("webhookUrl", prefs.getString("otp_webhook_url", "") ?: "")
            put("masterOtp", prefs.getString("otp_master_code", "") ?: "")
            put("resendSeconds", prefs.getInt("otp_resend_sec", 30))
        }.toString()
    }

    @android.webkit.JavascriptInterface
    fun saveOtpSettings(
        enabled: Boolean,
        mode: String,
        webhookUrl: String,
        masterOtp: String,
        resendSeconds: Int,
    ) {
        val prefs = context.getSharedPreferences("laxmi_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("otp_enabled", enabled)
            .putString("otp_mode", mode.ifBlank { "preview" })
            .putString("otp_webhook_url", webhookUrl.trim())
            .putString("otp_master_code", masterOtp.filter(Char::isDigit).take(6))
            .putInt("otp_resend_sec", resendSeconds.coerceIn(10, 120))
            .apply()
    }

    @android.webkit.JavascriptInterface
    fun getLinkedSheetInfo(): String {
        return LaxmiGoogleWorkspaceManager.getLinkedInfo(context).toString()
    }

    @android.webkit.JavascriptInterface
    fun setSheetAutoSync(enabled: Boolean) {
        LaxmiGoogleWorkspaceManager.setAutoSync(context, enabled)
    }

    @android.webkit.JavascriptInterface
    fun linkExistingSheetId(sheetIdOrUrl: String): String {
        return LaxmiGoogleWorkspaceManager.linkExistingSheet(context, sheetIdOrUrl).toString()
    }

    @android.webkit.JavascriptInterface
    fun setupDriveAndSheet(payloadJson: String) {
        onDriveSyncRequested(true, payloadJson, false)
    }

    @android.webkit.JavascriptInterface
    fun saveAllToLinkedSheet(payloadJson: String) {
        onDriveSyncRequested(false, payloadJson, false)
    }

    @android.webkit.JavascriptInterface
    fun autoSyncLinkedSheet(payloadJson: String) {
        if (LaxmiGoogleWorkspaceManager.isAutoSyncEnabled(context)) {
            onDriveSyncRequested(false, payloadJson, true)
        }
    }

    @android.webkit.JavascriptInterface
    fun openExternalUrl(url: String) {
        val clean = url.trim()
        if (clean.startsWith("https://") || clean.startsWith("http://")) {
            webView.post {
                openExternalIntent(context, clean.toUri())
            }
        }
    }

    @android.webkit.JavascriptInterface
    fun getAssetDataUri(relPath: String): String {
        val clean = relPath
            .substringBefore('?')
            .substringBefore('#')
            .removePrefix("/")
            .trim()
        if (clean.isEmpty() || clean.contains("..")) return ""
        return try {
            val bytes = context.assets.open(clean).use { it.readBytes() }
            val mime = guessAssetMimeType(clean)
            "data:$mime;base64,${Base64.encodeToString(bytes, Base64.NO_WRAP)}"
        } catch (_: Exception) {
            ""
        }
    }

    @android.webkit.JavascriptInterface
    fun uploadPdfToDrive(bookId: String, fileName: String, base64DataUrl: String) {
        onPdfUploadRequested(bookId, fileName, base64DataUrl)
    }

    @android.webkit.JavascriptInterface
    fun sharePdfFile(base64DataUrl: String, fileName: String) {
        scope.launch(Dispatchers.IO) {
            val outFile = LaxmiGoogleWorkspaceManager.saveBase64PdfToCache(context, base64DataUrl, fileName)
                ?: return@launch
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            webView.post {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, outFile.name)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    context.startActivity(Intent.createChooser(shareIntent, "Google Drive / WhatsApp par PDF bhejein"))
                } catch (_: ActivityNotFoundException) {}
            }
        }
    }

    @android.webkit.JavascriptInterface
    fun openLocalPdfBase64(base64DataUrl: String, fileName: String) {
        scope.launch(Dispatchers.IO) {
            val outFile = LaxmiGoogleWorkspaceManager.saveBase64PdfToCache(context, base64DataUrl, fileName)
                ?: return@launch
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            webView.post {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    context.startActivity(Intent.createChooser(viewIntent, "PDF Book Kholen"))
                } catch (_: ActivityNotFoundException) {}
            }
        }
    }

    @android.webkit.JavascriptInterface
    fun exportCsvSheet(payloadJson: String) {
        scope.launch(Dispatchers.IO) {
            try {
                val csvFile = LaxmiGoogleWorkspaceManager.buildMasterCsvExportFile(context, payloadJson)
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", csvFile)
                webView.post {
                    val shopName = com.example.ShopBrandingManager.getConfig(context).shopName
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, "$shopName - Master Sheet CSV")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    try {
                        context.startActivity(Intent.createChooser(shareIntent, "Google Sheets / Drive mein Save Karein"))
                    } catch (_: ActivityNotFoundException) {}
                }
            } catch (_: Exception) {}
        }
    }

    @android.webkit.JavascriptInterface
    fun syncToAppsScript(webAppUrl: String, payloadJson: String) {
        val targetUrl = webAppUrl.trim().ifEmpty { AppConfig.WEB_APP_URL }
        if (!targetUrl.startsWith("https://")) return
        scope.launch(Dispatchers.IO) {
            try {
                val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
                conn.outputStream.use { os ->
                    os.write(payloadJson.toByteArray(Charsets.UTF_8))
                }
                conn.responseCode
                conn.disconnect()
            } catch (_: Exception) {
                // Local persistence remains primary; remote sync is best-effort.
            }
        }
    }

    @android.webkit.JavascriptInterface
    fun getShopShareUrl(): String {
        val prefs = context.getSharedPreferences("laxmi_prefs", Context.MODE_PRIVATE)
        val defaultUrl = AppConfig.PUBLIC_APP_URL
        val saved = prefs.getString("shop_share_url", defaultUrl).orEmpty().trim()
        return if (saved.startsWith("http") && !saved.contains("ais-pre-") && saved != AppConfig.WEB_APP_URL) saved else defaultUrl
    }

    @android.webkit.JavascriptInterface
    fun saveShopShareUrl(url: String): Boolean {
        val clean = url.trim()
        if (!clean.startsWith("https://") && !clean.startsWith("http://")) return false
        val prefs = context.getSharedPreferences("laxmi_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("shop_share_url", clean).apply()
        return true
    }

    @android.webkit.JavascriptInterface
    fun generateQrDataUrl(text: String, sizePx: Int): String {
        val payload = text.trim().ifBlank { getShopShareUrl() }
        val size = sizePx.coerceIn(160, 1024)
        return try {
            val hints = mapOf(
                com.google.zxing.EncodeHintType.CHARACTER_SET to "UTF-8",
                com.google.zxing.EncodeHintType.ERROR_CORRECTION to com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M,
                com.google.zxing.EncodeHintType.MARGIN to 2,
            )
            val matrix = com.google.zxing.qrcode.QRCodeWriter()
                .encode(payload, com.google.zxing.BarcodeFormat.QR_CODE, size, size, hints)
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val dark = android.graphics.Color.parseColor("#07140E")
            val white = android.graphics.Color.WHITE
            val pixels = IntArray(size * size)
            for (y in 0 until size) {
                val offset = y * size
                for (x in 0 until size) {
                    pixels[offset + x] = if (matrix.get(x, y)) dark else white
                }
            }
            bmp.setPixels(pixels, 0, size, 0, 0, size, size)
            val out = java.io.ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            bmp.recycle()
            "data:image/png;base64,${Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)}"
        } catch (_: Exception) {
            ""
        }
    }

    @android.webkit.JavascriptInterface
    fun shareAppQrImage(base64DataUrl: String, caption: String) {
        scope.launch(Dispatchers.IO) {
            try {
                val comma = base64DataUrl.indexOf(',')
                val pureB64 = if (comma >= 0) base64DataUrl.substring(comma + 1) else base64DataUrl
                val bytes = Base64.decode(pureB64, Base64.DEFAULT)
                val dir = File(context.cacheDir, "cards").apply { mkdirs() }
                val shopName = com.example.ShopBrandingManager.getConfig(context).shopName
                val safeSlug = shopName.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifBlank { "Shop" }
                val outFile = File(dir, "${safeSlug}_App_QR.png")
                outFile.writeBytes(bytes)
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                webView.post {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, caption)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    try {
                        context.startActivity(
                            Intent.createChooser(shareIntent, "$shopName QR पोस्टर शेयर / प्रिंट करें")
                        )
                    } catch (_: ActivityNotFoundException) {}
                }
            } catch (_: Exception) {
                webView.post {
                    Toast.makeText(context, "QR पोस्टर शेयर करने में दिक्कत आई।", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun decodeDataUrlBitmap(dataUrl: String): Bitmap? {
        return try {
            val commaIdx = dataUrl.indexOf(',')
            val pureB64 = if (commaIdx >= 0) dataUrl.substring(commaIdx + 1) else dataUrl
            val bytes = Base64.decode(pureB64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
}

private tailrec fun Context.findActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun guessAssetMimeType(path: String): String {
    val lower = path.lowercase(Locale.ROOT)
    return when {
        lower.endsWith(".html") -> "text/html"
        lower.endsWith(".js") -> "application/javascript"
        lower.endsWith(".css") -> "text/css"
        lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
        lower.endsWith(".png") -> "image/png"
        lower.endsWith(".webp") -> "image/webp"
        lower.endsWith(".svg") -> "image/svg+xml"
        lower.endsWith(".pdf") -> "application/pdf"
        lower.endsWith(".mp4") -> "video/mp4"
        lower.endsWith(".json") -> "application/json"
        else -> "application/octet-stream"
    }
}

private fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return true
    val network = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
