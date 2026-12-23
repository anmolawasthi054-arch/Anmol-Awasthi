package com.example

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.ASSET_FREE_APP_GUIDE_PDF
import com.example.ui.ASSET_PAID_GROWTH_BOOK_PDF
import com.example.ui.GrowthBookUnlockDialog
import com.example.ui.LaxmiAiInAppScreen
import com.example.ui.LaxmiOtpLoginScreen
import com.example.ui.LaxmiSplashScreen
import com.example.ui.LaxmiTrialLockScreen
import com.example.ui.LaxmiWebViewScreen
import com.example.ui.PdfGuideReaderDialog
import com.example.ui.SellerLicenseAdminDialog
import com.example.ui.ShopBrandingDialog
import com.example.ui.TrialStatusPill
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.LaxmiMobileShopTheme
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.util.Locale

private enum class AppRoute {
    SPLASH,
    OTP_LOGIN,
    WEB_APP,
    AI_AGENT,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(RoyalDeep.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(RoyalDeep.toArgb()),
        )

        val prefs = getSharedPreferences("laxmi_prefs", Context.MODE_PRIVATE)

        setContent {
            LaxmiMobileShopTheme {
                val scope = rememberCoroutineScope()
                val lifecycleOwner = LocalLifecycleOwner.current

                var trialState by remember { mutableStateOf(TrialLicenseManager.getState(this@MainActivity)) }
                var branding by remember { mutableStateOf(ShopBrandingManager.getConfig(this@MainActivity)) }
                var showSellerDialog by remember { mutableStateOf(false) }
                var showBrandingDialog by remember { mutableStateOf(false) }
                var showFreeGuideReader by remember { mutableStateOf(false) }
                var showGrowthBookReader by remember { mutableStateOf(false) }
                var showGrowthBookUnlock by remember { mutableStateOf(false) }

                val openGrowthBook: () -> Unit = {
                    if (trialState.isGrowthBookUnlocked) {
                        showGrowthBookReader = true
                    } else {
                        showGrowthBookUnlock = true
                    }
                }

                var savedMobile by remember { mutableStateOf(prefs.getString("user_mobile", "").orEmpty()) }
                var savedName by remember { mutableStateOf(prefs.getString("user_name", "Customer").orEmpty()) }
                var savedIsStudent by remember { mutableStateOf(prefs.getBoolean("is_student", true)) }
                var route by remember { mutableStateOf(AppRoute.SPLASH) }
                var aiAutoMic by remember { mutableStateOf(false) }
                var aiAutoScanner by remember { mutableStateOf(false) }
                var welcomeTtsReady by remember { mutableStateOf(false) }
                var welcomeSpoken by remember { mutableStateOf(false) }

                // Verify real network time and optional remote Google Sheet license on launch & resume
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            trialState = TrialLicenseManager.getState(this@MainActivity)
                            scope.launch {
                                trialState = TrialLicenseManager.syncOnlineTimeAndLicense(this@MainActivity)
                            }
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                val appOpenTts = remember {
                    var engine: TextToSpeech? = null
                    engine = TextToSpeech(this@MainActivity) { status ->
                        if (status == TextToSpeech.SUCCESS) {
                            val hiRes = engine?.setLanguage(Locale("hi", "IN"))
                            welcomeTtsReady = hiRes != TextToSpeech.LANG_MISSING_DATA &&
                                hiRes != TextToSpeech.LANG_NOT_SUPPORTED
                            engine?.setSpeechRate(0.95f)
                        }
                    }
                    engine
                }

                LaunchedEffect(welcomeTtsReady, trialState.isLocked) {
                    if (!trialState.isLocked &&
                        welcomeTtsReady &&
                        !welcomeSpoken &&
                        prefs.getBoolean("welcome_sound_enabled", true)
                    ) {
                        welcomeSpoken = true
                        val activeBrand = ShopBrandingManager.getConfig(this@MainActivity)
                        appOpenTts.speak(
                            "आपका ${activeBrand.shopName} में स्वागत है।",
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "laxmi_app_open_welcome"
                        )
                    }
                }

                DisposableEffect(Unit) {
                    onDispose {
                        appOpenTts.stop()
                        appOpenTts.shutdown()
                    }
                }

                if (trialState.isLocked) {
                    LaxmiTrialLockScreen(
                        state = trialState,
                        branding = branding,
                        onStateUpdated = { trialState = it },
                        onOpenSellerAdmin = { showSellerDialog = true },
                        onOpenGrowthBook = openGrowthBook,
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(branding.theme.deepColor)
                    ) {
                        // Subtle top license bar (never overlaps WebView buttons or bottom nav)
                        if (route != AppRoute.AI_AGENT) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(branding.theme.deepColor)
                                    .statusBarsPadding()
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${branding.shopName} • Official Digital Store",
                                    color = TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                )
                                TrialStatusPill(
                                    state = trialState,
                                    onClick = { showSellerDialog = true },
                                )
                            }
                            HorizontalDivider(color = BorderSubtle.copy(alpha = 0.5f), thickness = 0.5.dp)
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            Crossfade(targetState = route, label = "app_route") { screen ->
                                when (screen) {
                                    AppRoute.SPLASH -> {
                                        LaxmiSplashScreen(
                                            branding = branding,
                                            onContinueClick = {
                                                val otpEnabled = prefs.getBoolean("otp_enabled", true)
                                                route = if (savedMobile.length == 10 || !otpEnabled) {
                                                    AppRoute.WEB_APP
                                                } else {
                                                    AppRoute.OTP_LOGIN
                                                }
                                            }
                                        )
                                    }

                                    AppRoute.OTP_LOGIN -> {
                                        LaxmiOtpLoginScreen(
                                            branding = branding,
                                            onVerifiedLogin = { mobile, name, isStudent ->
                                                prefs.edit {
                                                    putString("user_mobile", mobile)
                                                    putString("user_name", name)
                                                    putBoolean("is_student", isStudent)
                                                }
                                                savedMobile = mobile
                                                savedName = name
                                                savedIsStudent = isStudent
                                                route = AppRoute.WEB_APP
                                            }
                                        )
                                    }

                                    AppRoute.WEB_APP -> {
                                        LaxmiWebViewScreen(
                                            userMobile = savedMobile,
                                            userName = savedName,
                                            isStudent = savedIsStudent,
                                            branding = branding,
                                            isGrowthBookUnlocked = trialState.isGrowthBookUnlocked,
                                            growthBookPriceInr = trialState.growthBookPriceInr,
                                            onOpenGrowthBook = openGrowthBook,
                                            onOpenShopBranding = { showBrandingDialog = true },
                                            onOpenFreeGuide = { showFreeGuideReader = true },
                                            onLogout = {
                                                prefs.edit {
                                                    remove("user_mobile")
                                                    remove("user_name")
                                                    remove("is_student")
                                                }
                                                savedMobile = ""
                                                savedName = "Customer"
                                                savedIsStudent = true
                                                route = AppRoute.OTP_LOGIN
                                            },
                                            onOpenAiAgent = { launchMic, launchScan ->
                                                aiAutoMic = launchMic
                                                aiAutoScanner = launchScan
                                                route = AppRoute.AI_AGENT
                                            }
                                        )
                                    }

                                    AppRoute.AI_AGENT -> {
                                        LaxmiAiInAppScreen(
                                            onBackHome = {
                                                aiAutoMic = false
                                                aiAutoScanner = false
                                                route = AppRoute.WEB_APP
                                            },
                                            autoLaunchMic = aiAutoMic,
                                            autoLaunchScanner = aiAutoScanner,
                                            branding = branding,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (showSellerDialog) {
                    SellerLicenseAdminDialog(
                        state = trialState,
                        onDismiss = { showSellerDialog = false },
                        onStateUpdated = { trialState = it },
                        onOpenBranding = { showBrandingDialog = true },
                        onOpenFreeGuide = { showFreeGuideReader = true },
                        onOpenGrowthBook = { showGrowthBookReader = true },
                    )
                }

                if (showBrandingDialog) {
                    ShopBrandingDialog(
                        current = branding,
                        onDismiss = { showBrandingDialog = false },
                        onSaved = { branding = it },
                        onOpenFreeGuide = { showFreeGuideReader = true },
                    )
                }

                if (showGrowthBookUnlock) {
                    GrowthBookUnlockDialog(
                        state = trialState,
                        branding = branding,
                        onDismiss = { showGrowthBookUnlock = false },
                        onUnlocked = { updated ->
                            trialState = updated
                            showGrowthBookUnlock = false
                            showGrowthBookReader = true
                        },
                    )
                }

                if (showFreeGuideReader) {
                    PdfGuideReaderDialog(
                        assetPath = ASSET_FREE_APP_GUIDE_PDF,
                        title = "लक्ष्मी मोबाइल शॉप — संपूर्ण ऐप गाइड",
                        subtitle = "FREE Business Report & Feature Guide",
                        branding = branding,
                        allowShare = true,
                        shareFileName = "Laxmi_Mobile_Shop_Complete_App_Guide.pdf",
                        onDismiss = { showFreeGuideReader = false },
                    )
                }

                if (showGrowthBookReader) {
                    PdfGuideReaderDialog(
                        assetPath = ASSET_PAID_GROWTH_BOOK_PDF,
                        title = "Growth Hacking & Ads Management",
                        subtitle = "Complete Bilingual Guide (Hindi + English)",
                        branding = branding,
                        allowShare = false,
                        onDismiss = { showGrowthBookReader = false },
                    )
                }
            }
        }
    }
}
