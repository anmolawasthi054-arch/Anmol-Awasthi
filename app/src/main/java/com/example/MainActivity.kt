package com.example

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.edit
import com.example.ui.LaxmiAiInAppScreen
import com.example.ui.LaxmiOtpLoginScreen
import com.example.ui.LaxmiSplashScreen
import com.example.ui.LaxmiWebViewScreen
import com.example.ui.theme.LaxmiMobileShopTheme
import com.example.ui.theme.RoyalDeep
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
                var savedMobile by remember { mutableStateOf(prefs.getString("user_mobile", "").orEmpty()) }
                var savedName by remember { mutableStateOf(prefs.getString("user_name", "Customer").orEmpty()) }
                var savedIsStudent by remember { mutableStateOf(prefs.getBoolean("is_student", true)) }
                var route by remember { mutableStateOf(AppRoute.SPLASH) }
                var aiAutoMic by remember { mutableStateOf(false) }
                var aiAutoScanner by remember { mutableStateOf(false) }
                var welcomeTtsReady by remember { mutableStateOf(false) }
                var welcomeSpoken by remember { mutableStateOf(false) }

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

                LaunchedEffect(welcomeTtsReady) {
                    if (welcomeTtsReady && !welcomeSpoken && prefs.getBoolean("welcome_sound_enabled", true)) {
                        welcomeSpoken = true
                        appOpenTts.speak(
                            "आपका हमारी दुकान के ऐप में स्वागत है।",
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

                Crossfade(targetState = route, label = "app_route") { screen ->
                    when (screen) {
                        AppRoute.SPLASH -> {
                            LaxmiSplashScreen(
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
                                autoLaunchScanner = aiAutoScanner
                            )
                        }
                    }
                }
            }
        }
    }
}
