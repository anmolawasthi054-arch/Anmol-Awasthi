package com.example.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ShopBrandingConfig
import com.example.ShopBrandingManager
import com.example.ui.theme.BrandRed
import com.example.ui.theme.ElectricGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.RoyalBlueMid
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.random.Random

@Composable
fun LaxmiOtpLoginScreen(
    branding: ShopBrandingConfig = ShopBrandingConfig(),
    onVerifiedLogin: (mobile: String, name: String, isStudent: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { context.getSharedPreferences("laxmi_prefs", Context.MODE_PRIVATE) }
    val theme = branding.theme
    val customLogo = remember(branding.hasCustomLogo, branding.logoVersion) {
        if (branding.hasCustomLogo) ShopBrandingManager.loadLogoBitmap(context) else null
    }
    val nameLen = branding.shopName.trim().length
    val otpTitleSp = when {
        nameLen <= 16 -> 24.sp
        nameLen <= 26 -> 20.sp
        else -> 17.sp
    }

    var customerName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var isStudent by remember { mutableStateOf(true) }
    var otpStep by remember { mutableStateOf(false) }
    var generatedOtp by remember { mutableStateOf("") }
    var enteredOtp by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var resendSeconds by remember { mutableIntStateOf(0) }
    var ttsReady by remember { mutableStateOf(false) }

    var otpEnabled by remember { mutableStateOf(prefs.getBoolean("otp_enabled", true)) }
    var otpMode by remember { mutableStateOf(prefs.getString("otp_mode", "preview") ?: "preview") }
    var otpWebhookUrl by remember { mutableStateOf(prefs.getString("otp_webhook_url", "") ?: "") }
    var otpMasterCode by remember { mutableStateOf(prefs.getString("otp_master_code", "") ?: "") }
    var otpCooldownSec by remember { mutableIntStateOf(prefs.getInt("otp_resend_sec", 30)) }
    var otpGatewayNote by remember { mutableStateOf<String?>(null) }
    var showOtpSettingsDialog by remember { mutableStateOf(false) }

    val errMobile = stringResource(R.string.otp_error_mobile)
    val errInvalidOtp = stringResource(R.string.otp_error_invalid)

    val welcomeTts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(Locale("hi", "IN"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val fb = engine?.setLanguage(Locale.US)
                    ttsReady = fb != TextToSpeech.LANG_MISSING_DATA && fb != TextToSpeech.LANG_NOT_SUPPORTED
                } else {
                    ttsReady = true
                }
                engine?.setSpeechRate(0.95f)
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            welcomeTts.stop()
            welcomeTts.shutdown()
        }
    }

    LaunchedEffect(otpStep, resendSeconds) {
        if (otpStep && resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    fun sendNewOtp() {
        val code = if (otpMasterCode.length == 6) {
            otpMasterCode
        } else {
            Random.nextInt(100000, 999999).toString()
        }
        generatedOtp = code
        enteredOtp = ""
        errorMessage = null
        otpStep = true
        resendSeconds = otpCooldownSec.coerceIn(10, 120)

        if (otpMode == "webhook" && otpWebhookUrl.startsWith("https://")) {
            otpGatewayNote = "SMS Gateway se OTP bheja ja raha hai..."
            val targetUrl = otpWebhookUrl
            val phoneNow = mobileNumber
            val nameNow = customerName.trim().ifEmpty { "Customer" }
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        val payload = JSONObject().apply {
                            put("action", "send_otp")
                            put("phone", phoneNow)
                            put("name", nameNow)
                            put("otp", code)
                        }.toString()
                        val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                            requestMethod = "POST"
                            connectTimeout = 8_000
                            readTimeout = 8_000
                            doOutput = true
                            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                        }
                        conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                        val resp = conn.responseCode in 200..299
                        conn.disconnect()
                        resp
                    } catch (_: Exception) {
                        false
                    }
                }
                otpGatewayNote = if (ok) {
                    "OTP Webhook par bheja gaya ($phoneNow)"
                } else {
                    "Gateway offline — Demo Preview OTP: $code"
                }
            }
        } else {
            otpGatewayNote = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        theme.deepColor,
                        theme.navyColor,
                        theme.midColor,
                        theme.deepColor,
                    )
                )
            )
            .imePadding()
            .testTag("otp_login_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .size(116.dp)
                    .shadow(
                        elevation = 20.dp,
                        shape = CircleShape,
                        ambientColor = theme.accentColor,
                        spotColor = theme.accentColor
                    )
                    .clip(CircleShape)
                    .background(PureWhite)
                    .border(3.dp, theme.accentColor, CircleShape)
            ) {
                if (customLogo != null) {
                    Image(
                        bitmap = customLogo.asImageBitmap(),
                        contentDescription = branding.shopName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.laxmi_circle_logo_1797408449010),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = branding.shopName,
                fontSize = otpTitleSp,
                lineHeight = (otpTitleSp.value + 4f).sp,
                fontWeight = FontWeight.ExtraBold,
                color = PureWhite,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = stringResource(R.string.loading_subtitle),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = theme.secondaryColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = stringResource(R.string.loading_tagline),
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, theme.secondaryColor.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.shop_banner),
                    contentDescription = stringResource(R.string.cd_shop_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    theme.deepColor.copy(alpha = 0.14f),
                                    theme.deepColor.copy(alpha = 0.78f)
                                )
                            )
                        )
                )
                Text(
                    text = if (branding.isCustomShop) branding.address else stringResource(R.string.shop_location),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = theme.secondaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = theme.accentColor,
                        spotColor = theme.accentColor
                    ),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = theme.navyColor.copy(alpha = 0.98f)),
                border = BorderStroke(1.8.dp, theme.accentColor.copy(alpha = 0.8f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(theme.deepColor)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val diag = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width * 0.58f, 0f)
                            lineTo(size.width * 0.44f, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(
                            path = diag,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    theme.accentColor,
                                    theme.midColor,
                                    theme.navyColor
                                )
                            )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "स्वागत है!",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "सुरक्षित OTP लॉगिन",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                    }
                }
                AnimatedContent(targetState = otpStep, label = "otp_step") { isVerifying ->
                    if (!isVerifying) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.otp_login_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PureWhite
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = stringResource(R.string.otp_login_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldPrimary.copy(alpha = 0.92f),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = customerName,
                                onValueChange = { customerName = it },
                                label = { Text(stringResource(R.string.label_name_optional)) },
                                placeholder = { Text(stringResource(R.string.placeholder_name)) },
                                leadingIcon = {
                                    Icon(Icons.Default.Person, contentDescription = null)
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_name_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = RoyalBlueBright.copy(alpha = 0.7f),
                                    focusedLabelColor = GoldPrimary,
                                    unfocusedLabelColor = TextSecondary,
                                    focusedLeadingIconColor = GoldPrimary,
                                    unfocusedLeadingIconColor = TextSecondary,
                                    focusedTextColor = PureWhite,
                                    unfocusedTextColor = PureWhite,
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = mobileNumber,
                                onValueChange = { input ->
                                    val digits = input.filter(Char::isDigit).take(10)
                                    mobileNumber = digits
                                    errorMessage = null
                                },
                                label = { Text(stringResource(R.string.label_mobile_number)) },
                                placeholder = { Text(stringResource(R.string.placeholder_mobile)) },
                                leadingIcon = {
                                    Icon(Icons.Default.PhoneAndroid, contentDescription = null)
                                },
                                prefix = { Text("+91 ", color = GoldPrimary, fontWeight = FontWeight.Bold) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_mobile_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = RoyalBlueBright.copy(alpha = 0.7f),
                                    focusedLabelColor = GoldPrimary,
                                    unfocusedLabelColor = TextSecondary,
                                    focusedLeadingIconColor = GoldPrimary,
                                    unfocusedLeadingIconColor = TextSecondary,
                                    focusedTextColor = PureWhite,
                                    unfocusedTextColor = PureWhite,
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = isStudent,
                                    onClick = { isStudent = true },
                                    label = { Text(stringResource(R.string.account_student), fontSize = 12.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("account_student_chip"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldPrimary,
                                        selectedLabelColor = RoyalDeep,
                                        containerColor = RoyalDeep,
                                        labelColor = PureWhite
                                    )
                                )
                                FilterChip(
                                    selected = !isStudent,
                                    onClick = { isStudent = false },
                                    label = { Text(stringResource(R.string.account_regular), fontSize = 12.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("account_regular_chip"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldPrimary,
                                        selectedLabelColor = RoyalDeep,
                                        containerColor = RoyalDeep,
                                        labelColor = PureWhite
                                    )
                                )
                            }

                            if (errorMessage != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = errorMessage.orEmpty(),
                                    color = BrandRed,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (mobileNumber.length != 10) {
                                        errorMessage = errMobile
                                    } else {
                                        sendNewOtp()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("send_otp_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldPrimary,
                                    contentColor = RoyalDeep
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.action_send_otp),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                            if (!otpEnabled) {
                                TextButton(
                                    onClick = {
                                        if (mobileNumber.length != 10 || mobileNumber == branding.displayPhone) {
                                            errorMessage = "कृपया ग्राहक का सही 10 अंकों का मोबाइल नंबर लिखें"
                                        } else {
                                            val finalName = customerName.trim().ifEmpty { "ग्राहक" }
                                            onVerifiedLogin(mobileNumber, finalName, isStudent)
                                        }
                                    },
                                    modifier = Modifier.padding(top = 6.dp)
                                ) {
                                    Text(
                                        text = "OTP बंद है — सीधे दुकान में जाएं →",
                                        color = ElectricGlow,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(32.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = stringResource(R.string.otp_enter_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = stringResource(R.string.otp_sent_to, mobileNumber),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Preview OTP or Gateway status banner
                            Surface(
                                color = RoyalBlueMid,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = otpGatewayNote ?: stringResource(R.string.otp_preview_hint, generatedOtp),
                                    color = GoldPrimary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = enteredOtp,
                                onValueChange = { input ->
                                    enteredOtp = input.filter(Char::isDigit).take(6)
                                    errorMessage = null
                                },
                                label = { Text("6-Digit OTP") },
                                placeholder = { Text("• • • • • •") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_code_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = RoyalBlueBright.copy(alpha = 0.7f),
                                    focusedLabelColor = GoldPrimary,
                                    unfocusedLabelColor = TextSecondary,
                                    focusedTextColor = PureWhite,
                                    unfocusedTextColor = PureWhite,
                                )
                            )

                            if (errorMessage != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = errorMessage.orEmpty(),
                                    color = BrandRed,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    val validMaster = otpMasterCode.length == 6 && enteredOtp == otpMasterCode
                                    if ((enteredOtp == generatedOtp && generatedOtp.length == 6) || validMaster) {
                                        errorMessage = null
                                        val finalName = customerName.trim().ifEmpty { "Customer" }
                                        if (ttsReady) {
                                            val greetText = if (branding.isCustomShop) {
                                                "Welcome to ${branding.shopName}. ${branding.shopName} में आपका स्वागत है।"
                                            } else {
                                                "Welcome to Laxmi Mobile Shop. लक्ष्मी मोबाइल शॉप में आपका स्वागत है।"
                                            }
                                            welcomeTts.speak(
                                                greetText,
                                                TextToSpeech.QUEUE_FLUSH,
                                                null,
                                                "laxmi_welcome_sound"
                                            )
                                        }
                                        scope.launch {
                                            delay(260L)
                                            onVerifiedLogin(mobileNumber, finalName, isStudent)
                                        }
                                    } else {
                                        errorMessage = errInvalidOtp
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("verify_otp_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldPrimary,
                                    contentColor = RoyalDeep
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.action_verify_otp),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        otpStep = false
                                        enteredOtp = ""
                                        errorMessage = null
                                    },
                                    modifier = Modifier.testTag("change_number_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_change_number),
                                        color = TextSecondary
                                    )
                                }

                                if (resendSeconds > 0) {
                                    Text(
                                        text = stringResource(R.string.otp_resend_in, resendSeconds),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                } else {
                                    TextButton(
                                        onClick = { sendNewOtp() },
                                        modifier = Modifier.testTag("resend_otp_button")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.action_resend_otp),
                                            color = GoldPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(
                onClick = { showOtpSettingsDialog = true },
                modifier = Modifier.testTag("open_otp_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = ElectricGlow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "दुकानदार OTP सेटिंग्स",
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showOtpSettingsDialog) {
        var currentOwnerPin by remember { mutableStateOf(prefs.getString("owner_pin", "").orEmpty().trim()) }
        val hasOwnerPin = currentOwnerPin.length >= 4
        var pinInput by remember { mutableStateOf("") }
        var pinUnlocked by remember { mutableStateOf(false) }
        var pinError by remember { mutableStateOf<String?>(null) }
        var editEnabled by remember { mutableStateOf(otpEnabled) }
        var editWebhook by remember { mutableStateOf(otpWebhookUrl) }
        var editMaster by remember { mutableStateOf(otpMasterCode) }
        var editResend by remember { mutableStateOf(otpCooldownSec.toString()) }
        var editWebhookMode by remember { mutableStateOf(otpMode == "webhook") }

        AlertDialog(
            onDismissRequest = { showOtpSettingsDialog = false },
            containerColor = RoyalNavy,
            titleContentColor = GoldPrimary,
            textContentColor = PureWhite,
            title = { Text("दुकानदार OTP सेटिंग्स") },
            text = {
                if (!pinUnlocked) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (hasOwnerPin) "सेटिंग्स खोलने के लिए अपना गुप्त Owner PIN डालें:"
                            else "पहली बार उपयोग: अपना निजी 4-6 अंक का नया Owner PIN सेट करें (यह सिर्फ आपके फोन में सेव रहेगा):"
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = {
                                pinInput = it.filter(Char::isDigit).take(6)
                                pinError = null
                            },
                            label = { Text(if (hasOwnerPin) "गुप्त Owner PIN" else "नया निजी Owner PIN (4-6 अंक)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                        )
                        if (pinError != null) {
                            Text(pinError.orEmpty(), color = BrandRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("OTP लॉगिन जांच चालू रखें", fontWeight = FontWeight.Bold)
                            Switch(checked = editEnabled, onCheckedChange = { editEnabled = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("असली SMS Webhook मोड", fontWeight = FontWeight.Bold)
                            Switch(checked = editWebhookMode, onCheckedChange = { editWebhookMode = it })
                        }
                        OutlinedTextField(
                            value = editMaster,
                            onValueChange = { editMaster = it.filter(Char::isDigit).take(6) },
                            label = { Text("Master OTP (6 अंक, जरूरत हो तो)") },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = editWebhook,
                            onValueChange = { editWebhook = it },
                            label = { Text("SMS API / Apps Script Webhook लिंक") },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = editResend,
                            onValueChange = { editResend = it.filter(Char::isDigit).take(3) },
                            label = { Text("दोबारा OTP समय (सेकंड)") },
                            singleLine = true,
                        )
                    }
                }
            },
            confirmButton = {
                if (!pinUnlocked) {
                    TextButton(onClick = {
                        if (!hasOwnerPin) {
                            if (pinInput.length >= 4) {
                                prefs.edit().putString("owner_pin", pinInput).apply()
                                currentOwnerPin = pinInput
                                pinUnlocked = true
                                pinError = null
                            } else {
                                pinError = "कम से कम 4 अंकों का नया PIN डालें।"
                            }
                        } else if (pinInput == currentOwnerPin) {
                            pinUnlocked = true
                            pinError = null
                        } else {
                            pinError = "गलत PIN! कृपया सही गुप्त PIN डालें।"
                        }
                    }) { Text(if (hasOwnerPin) "खोलें" else "PIN सेट करें", color = GoldPrimary) }
                } else {
                    TextButton(onClick = {
                        val modeStr = if (editWebhookMode) "webhook" else "preview"
                        val sec = editResend.toIntOrNull()?.coerceIn(10, 120) ?: 30
                        prefs.edit()
                            .putBoolean("otp_enabled", editEnabled)
                            .putString("otp_mode", modeStr)
                            .putString("otp_webhook_url", editWebhook.trim())
                            .putString("otp_master_code", editMaster.filter(Char::isDigit).take(6))
                            .putInt("otp_resend_sec", sec)
                            .apply()
                        otpEnabled = editEnabled
                        otpMode = modeStr
                        otpWebhookUrl = editWebhook.trim()
                        otpMasterCode = editMaster.filter(Char::isDigit).take(6)
                        otpCooldownSec = sec
                        showOtpSettingsDialog = false
                    }) { Text("सेटिंग सेव करें", color = GoldPrimary) }
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtpSettingsDialog = false }) {
                    Text("बंद करें", color = TextSecondary)
                }
            }
        )
    }
}
