package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.AppConfig
import com.example.ShopBrandingConfig
import com.example.TrialLicenseManager
import com.example.TrialLicenseState
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ElectricGlow
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.RoyalBlueMid
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch
import java.net.URLEncoder

@Composable
fun LaxmiTrialLockScreen(
    state: TrialLicenseState,
    branding: ShopBrandingConfig = ShopBrandingConfig(),
    onStateUpdated: (TrialLicenseState) -> Unit,
    onOpenSellerAdmin: () -> Unit,
    onOpenGrowthBook: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val theme = branding.theme
    var unlockCode by remember { mutableStateOf("") }
    var feedbackMsg by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }
    var checkingOnline by remember { mutableStateOf(false) }
    var selectedPlan by remember { mutableStateOf("monthly") }

    val headline = when {
        state.isClockTampered -> "फ़ोन की तारीख बदली गई है"
        state.isForceLocked -> "ऐप अभी अस्थायी रूप से लॉक है"
        else -> "आपका 10 दिन का Free Trial पूरा हो गया"
    }
    val subText = state.lockMessage.ifBlank {
        when {
            state.isClockTampered ->
                "कृपया फ़ोन की सही तारीख/इंटरनेट चालू करें और 'Status Check करें' बटन दबाएं।"
            else ->
                "आगे लगातार इस्तेमाल करने के लिए Monthly या 6-Monthly प्लान चुनें। पेमेंट होते ही ऐप तुरंत अनलॉक हो जाएगा।"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(theme.deepColor, theme.navyColor, theme.midColor)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ErrorRed.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.6f)),
                ) {
                    Text(
                        text = "SUBSCRIPTION LOCKED",
                        color = ErrorRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                IconButton(
                    onClick = onOpenSellerAdmin,
                    modifier = Modifier.testTag("lock_seller_admin_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Seller Admin Control",
                        tint = GoldPrimary,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(78.dp)
                    .background(GoldPrimary.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "App Locked",
                    tint = GoldPrimary,
                    modifier = Modifier.size(38.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = headline,
                color = PureWhite,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = subText,
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(14.dp))

            // Zero Data Loss Guarantee
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = WhatsAppGreen.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Data Safe",
                        tint = WhatsAppGreen,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "आपका पूरा डेटा (बुकिंग, ग्राहक, कार्ड, हिसाब) 100% सुरक्षित है — कुछ भी डिलीट नहीं हुआ है!",
                        color = PureWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 17.sp,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Device ID Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalNavy),
                border = BorderStroke(1.dp, BorderSubtle),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("आपका Device ID (पेमेंट के साथ भेजें)", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = state.deviceId,
                            color = ElectricGlow,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    IconButton(
                        onClick = {
                            copyToClipboard(context, "Device ID", state.deviceId)
                        },
                        modifier = Modifier.testTag("copy_device_id_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Device ID",
                            tint = GoldPrimary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Plan Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PlanOptionCard(
                    modifier = Modifier.weight(1f),
                    title = "Monthly Plan",
                    price = "₹${state.monthlyPriceInr}",
                    sub = "30 दिन चालू",
                    selected = selectedPlan == "monthly",
                    onClick = { selectedPlan = "monthly" },
                )
                PlanOptionCard(
                    modifier = Modifier.weight(1f),
                    title = "6-Monthly (बचत)",
                    price = "₹${state.sixMonthPriceInr}",
                    sub = "180 दिन चालू",
                    selected = selectedPlan == "6month",
                    onClick = { selectedPlan = "6month" },
                )
            }

            Spacer(Modifier.height(10.dp))
            // Visible Bonus Paid Book Offer (Growth Hacking & Ads Management)
            Surface(
                onClick = onOpenGrowthBook,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lock_screen_growth_book_card"),
                shape = RoundedCornerShape(14.dp),
                color = theme.navyColor.copy(alpha = 0.92f),
                border = BorderStroke(1.2.dp, theme.secondaryColor.copy(alpha = 0.7f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.isGrowthBookUnlocked) "✅ UNLOCKED • GROWTH BOOK" else "🚀 PAID ADD-ON • ₹${state.growthBookPriceInr}",
                            color = if (state.isGrowthBookUnlocked) WhatsAppGreen else theme.secondaryColor,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Growth Hacking & Ads Management Guide",
                            color = PureWhite,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Hindi + English Playbook: App se sale 2x–3x aur Meta Ads formula",
                            color = TextSecondary,
                            fontSize = 10.5.sp,
                        )
                    }
                    Text(
                        text = if (state.isGrowthBookUnlocked) "Padhein →" else "Unlock →",
                        color = theme.accentColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            // Google Play Store Clean Build Notice (encourages client to contact developer)
            Surface(
                onClick = {
                    val msg = "Namaste ${AppConfig.DEVELOPER_NAME} ji! Demo pasand aaya. " +
                        "Mujhe apni dukan (${branding.shopName}) ke liye Google Play Store wala Clean App (AAB) banwana hai.\n" +
                        "Device ID: ${state.deviceId}\n" +
                        "Kripya final pricing aur Play Store setup batayein."
                    openSellerWhatsApp(context, state.sellerWhatsApp, msg)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("play_store_clean_build_notice_card"),
                shape = RoundedCornerShape(14.dp),
                color = theme.deepColor.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.55f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "📱 Google Play Store पर Publish कराने के लिए जरूरी सूचना",
                        color = theme.accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "इस Demo APK को सीधे Play Store पर अपलोड न करें (वरना ग्राहकों को Trial Lock दिखेगा)। फाइनल पेमेंट के बाद ${AppConfig.DEVELOPER_NAME} (${state.sellerWhatsApp.takeLast(10)}) आपके Shop Name, Logo व Theme के साथ 100% Clean Play Store App (AAB) बनाकर देंगे।",
                        color = TextSecondary,
                        fontSize = 10.5.sp,
                        lineHeight = 14.5.sp,
                    )
                    Text(
                        text = "👉 Play Store Clean Build के लिए Developer से संपर्क करें →",
                        color = theme.secondaryColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (state.sellerUpiId.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalBlueBright.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("UPI ID (Payment करें)", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(state.sellerUpiId, color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { copyToClipboard(context, "UPI ID", state.sellerUpiId) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy UPI ID", tint = GoldPrimary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Primary WhatsApp Payment Button
            Button(
                onClick = {
                    val chosen = if (selectedPlan == "6month") {
                        "6-Monthly Plan (₹${state.sixMonthPriceInr} / 180 din)"
                    } else {
                        "Monthly Plan (₹${state.monthlyPriceInr} / 30 din)"
                    }
                    val msg = "Namaste ${AppConfig.DEVELOPER_NAME} ji! Mujhe app plan renew/unlock karwana hai.\n" +
                        "Shop: ${branding.shopName}\n" +
                        "Device ID: ${state.deviceId}\n" +
                        "Selected Plan: $chosen\n" +
                        "Kripya payment confirm karke app unlock kar dein."
                    openSellerWhatsApp(context, state.sellerWhatsApp, msg)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pay_whatsapp_renew_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = RoyalDeep),
            ) {
                Text(
                    text = "Developer ${AppConfig.DEVELOPER_NAME} se Payment / Unlock (${state.sellerWhatsApp.takeLast(10)})",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(10.dp))

            // Refresh online payment status
            OutlinedButton(
                onClick = {
                    if (checkingOnline) return@OutlinedButton
                    checkingOnline = true
                    feedbackMsg = null
                    scope.launch {
                        val updated = TrialLicenseManager.syncOnlineTimeAndLicense(context)
                        onStateUpdated(updated)
                        checkingOnline = false
                        if (!updated.isLocked) {
                            Toast.makeText(context, "पेमेंट कन्फ़र्म! ऐप अनलॉक हो गया।", Toast.LENGTH_LONG).show()
                        } else {
                            feedbackIsError = true
                            feedbackMsg = "अभी पेमेंट अपडेट नहीं मिला। ${updated.lastSyncNote}"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("check_payment_status_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, ElectricGlow),
            ) {
                if (checkingOnline) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ElectricGlow, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = ElectricGlow)
                    Spacer(Modifier.width(8.dp))
                }
                Text("Payment Status Check करें (Refresh)", color = ElectricGlow, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(14.dp))

            // Manual Unlock Code Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalNavy),
                border = BorderStroke(1.dp, BorderSubtle),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Unlock Code मिला है? यहाँ डालें", color = GoldPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = unlockCode,
                        onValueChange = { unlockCode = it.uppercase() },
                        placeholder = { Text("UNLOCK-30-261220-XXXXXX", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("unlock_code_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricGlow,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            cursorColor = ElectricGlow,
                        ),
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val res = TrialLicenseManager.redeemUnlockCode(context, unlockCode)
                            res.onSuccess { okMsg ->
                                feedbackIsError = false
                                feedbackMsg = okMsg
                                onStateUpdated(TrialLicenseManager.getState(context))
                            }.onFailure { err ->
                                feedbackIsError = true
                                feedbackMsg = err.message ?: "Unlock Code मान्य नहीं है।"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("activate_unlock_code_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RoyalDeep),
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("ऐप तुरंत Unlock करें", fontWeight = FontWeight.ExtraBold)
                    }
                    if (!feedbackMsg.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = feedbackMsg.orEmpty(),
                            color = if (feedbackIsError) ErrorRed else WhatsAppGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Expired: ${TrialLicenseManager.formatDate(state.expiryEpochMs)}",
                color = TextMuted,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun PlanOptionCard(
    modifier: Modifier = Modifier,
    title: String,
    price: String,
    sub: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) RoyalBlueBright else RoyalNavy,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) GoldPrimary else BorderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, color = if (selected) GoldPrimary else TextSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(price, color = PureWhite, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(sub, color = TextMuted, fontSize = 10.5.sp)
        }
    }
}

@Composable
fun TrialStatusPill(
    state: TrialLicenseState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (state.isPaidPlan) {
        "Active • ${state.remainingDays}d"
    } else {
        "Demo: ${state.remainingDays}d"
    }
    val accent = if (state.remainingDays <= 3) ErrorRed else GoldPrimary

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("trial_status_pill")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = RoyalDeep.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.8f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = "Trial Status",
                tint = accent,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                color = accent,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

internal fun copyToClipboard(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label कॉपी हो गया!", Toast.LENGTH_SHORT).show()
}

internal fun openSellerWhatsApp(context: Context, phoneDigits: String, message: String) {
    val encoded = URLEncoder.encode(message, "UTF-8")
    val url = if (phoneDigits.isNotBlank()) {
        "https://wa.me/$phoneDigits?text=$encoded"
    } else {
        "https://wa.me/?text=$encoded"
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
        copyToClipboard(context, "Message", message)
    }
}
