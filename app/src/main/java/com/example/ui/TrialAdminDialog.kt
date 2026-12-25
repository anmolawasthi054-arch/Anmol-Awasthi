package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.TrialLicenseManager
import com.example.TrialLicenseState
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ElectricGlow
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueMid
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen

@Composable
fun SellerLicenseAdminDialog(
    state: TrialLicenseState,
    onDismiss: () -> Unit,
    onStateUpdated: (TrialLicenseState) -> Unit,
    onOpenBranding: () -> Unit = {},
    onOpenFreeGuide: () -> Unit = {},
    onOpenGrowthBook: () -> Unit = {},
) {
    val context = LocalContext.current
    var unlockedAdmin by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var useRecoveryMode by remember { mutableStateOf(false) }
    var recoveryInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    var remoteUrl by remember(state.remoteLicenseUrl) { mutableStateOf(state.remoteLicenseUrl) }
    var aiProxyUrl by remember(state.aiProxyUrl) { mutableStateOf(state.aiProxyUrl) }
    var sellerWa by remember(state.sellerWhatsApp) { mutableStateOf(state.sellerWhatsApp) }
    var monthlyPrice by remember(state.monthlyPriceInr) { mutableStateOf(state.monthlyPriceInr.toString()) }
    var sixMonthPrice by remember(state.sixMonthPriceInr) { mutableStateOf(state.sixMonthPriceInr.toString()) }
    var upiId by remember(state.sellerUpiId) { mutableStateOf(state.sellerUpiId) }
    var apkDownloadUrl by remember(state.apkDownloadUrl) { mutableStateOf(state.apkDownloadUrl) }
    var clientDeviceId by remember { mutableStateOf(state.deviceId) }
    var generatedCode by remember { mutableStateOf("") }
    var generatedDays by remember { mutableStateOf(30) }
    var bookPriceInput by remember(state.growthBookPriceInr) { mutableStateOf(state.growthBookPriceInr.toString()) }
    var generatedBookCode by remember { mutableStateOf("") }
    var generatedOwnerSetupCode by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricGlow,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        cursorColor = ElectricGlow,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalNavy,
        titleContentColor = GoldPrimary,
        title = {
            Text(
                text = if (!unlockedAdmin) "Trial & Seller Control" else "Seller License Panel",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!unlockedAdmin) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalBlueMid,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Plan: ${state.planName}", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Baaki Din: ${state.remainingDays} din", color = ElectricGlow, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            Text("Expiry: ${TrialLicenseManager.formatDate(state.expiryEpochMs)}", color = TextSecondary, fontSize = 11.5.sp)
                            Text("Device ID: ${state.deviceId}", color = GoldPrimary, fontSize = 11.5.sp)
                        }
                    }

                    if (!state.isPaidPlan) {
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenBranding()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("demo_open_shop_branding_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricGlow, contentColor = RoyalDeep),
                        ) {
                            Text("🎨 Dukan ka Naam, Logo & Rang Badlein", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { onOpenFreeGuide() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("demo_open_free_guide_button"),
                            border = BorderStroke(1.dp, WhatsAppGreen),
                        ) {
                            Text("📘 FREE Setup Guide Padhein", color = WhatsAppGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(2.dp))

                    if (!useRecoveryMode) {
                        Text(
                            text = "Seller Control kholne ke liye Master Seller PIN डालें (Clients ko ye PIN kabhi na dein):",
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = {
                                if (it.length <= 8) pinInput = it.filter { ch -> ch.isDigit() }
                                pinError = null
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            placeholder = { Text("Master Seller PIN", color = TextMuted) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seller_pin_input"),
                            colors = fieldColors,
                        )
                    } else {
                        Text(
                            text = "PIN bhool gaye? Apna gupt Seller Recovery Code डालें:",
                            color = GoldPrimary,
                            fontSize = 12.sp,
                        )
                        OutlinedTextField(
                            value = recoveryInput,
                            onValueChange = {
                                if (it.length <= 40) recoveryInput = it
                                pinError = null
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            placeholder = { Text("Gupt Recovery Code", color = TextMuted) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seller_recovery_code_input"),
                            colors = fieldColors,
                        )
                    }
                    if (!pinError.isNullOrBlank()) {
                        Text(pinError.orEmpty(), color = ErrorRed, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val ok = if (!useRecoveryMode) {
                                TrialLicenseManager.verifySellerPin(context, pinInput)
                            } else {
                                TrialLicenseManager.verifySellerRecoveryCode(context, recoveryInput)
                            }
                            if (ok) {
                                unlockedAdmin = true
                                pinError = null
                                pinInput = ""
                                recoveryInput = ""
                            } else {
                                pinError = if (!useRecoveryMode) {
                                    "Galat Master Seller PIN!"
                                } else {
                                    "Galat Seller Recovery Code!"
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("seller_pin_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RoyalDeep),
                    ) {
                        Text(
                            text = if (!useRecoveryMode) "Admin Panel Kholen" else "Recovery Code se Kholen",
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    TextButton(
                        onClick = {
                            useRecoveryMode = !useRecoveryMode
                            pinError = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("seller_recovery_toggle_button"),
                    ) {
                        Text(
                            text = if (!useRecoveryMode) "PIN bhool gaye? Recovery Code dalein" else "← Wapas Master PIN par jayein",
                            color = TextSecondary,
                            fontSize = 11.5.sp,
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenBranding()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_shop_branding_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricGlow, contentColor = RoyalDeep),
                    ) {
                        Text("🎨 Dukan ka Naam, Logo & Rang Badlein", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                    Text("1. Instant Lock / Extend Control", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val next = TrialLicenseManager.setForceLocked(
                                    context,
                                    locked = true,
                                    message = "Demo Test: Payment complete hone ke baad ye app automatic dubara start ho jayega!"
                                )
                                onStateUpdated(next)
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("demo_lock_now_button"),
                            border = BorderStroke(1.dp, ErrorRed),
                        ) {
                            Text("Abhi Lock Test", color = ErrorRed, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                onStateUpdated(TrialLicenseManager.extendByDays(context, 30, "Monthly Plan"))
                                Toast.makeText(context, "+30 din unlock ho gaya!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = RoyalDeep),
                        ) {
                            Text("+30 Din Unlock", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                onStateUpdated(TrialLicenseManager.extendByDays(context, 180, "6-Monthly Plan"))
                                Toast.makeText(context, "+180 din (6 Months) unlock ho gaya!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, ElectricGlow),
                        ) {
                            Text("+6 Month Unlock", color = ElectricGlow, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                onStateUpdated(TrialLicenseManager.resetTenDayTrial(context))
                                Toast.makeText(context, "10-din demo reset ho gaya!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, GoldPrimary),
                        ) {
                            Text("Reset 10d Demo", color = GoldPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    Text("Zero-Access Client Privacy Active", color = WhatsAppGreen, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    Text(
                        "Seller ab client ka Owner PIN khud set nahi karta aur na hi Master Seller PIN se uska Owner Panel khol sakta hai. Neeche Section 3 se client ke Device ID ke liye 1-Time Owner Setup Code bhejein.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                    )

                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    Text("2. Ready Sales Demo Pitch (WhatsApp / Copy)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val pitch = TrialLicenseManager.buildSalesDemoPitch(state)
                                openSellerWhatsApp(context, "", pitch)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_sales_pitch_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = RoyalDeep),
                        ) {
                            Text("WhatsApp Share", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, "Sales Pitch", TrialLicenseManager.buildSalesDemoPitch(state))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, GoldPrimary),
                        ) {
                            Text("Copy Pitch", color = GoldPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val notice = TrialLicenseManager.buildClientDeliveryNotice(state)
                                openSellerWhatsApp(context, "", notice)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_delivery_notice_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RoyalDeep),
                        ) {
                            Text("Delivery Notice Share", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, "Delivery Notice", TrialLicenseManager.buildClientDeliveryNotice(state))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, ElectricGlow),
                        ) {
                            Text("Copy Notice", color = ElectricGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    Text("3. Client Unlock Code Generator (Cross-Phone)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        "Client ko SIRF ye Unlock Code bhejein (apna Seller PIN kabhi kisi ko na dein). Ye code kisi bhi client phone par bina internet ke 1 baar kaam karega.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                    )
                    OutlinedTextField(
                        value = clientDeviceId,
                        onValueChange = { clientDeviceId = it.uppercase() },
                        label = { Text("Client Device ID", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("client_device_id_input"),
                        colors = fieldColors,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                generatedDays = 30
                                generatedCode = TrialLicenseManager.generateUnlockCodeForDevice(context, clientDeviceId, 30)
                                copyToClipboard(context, "Unlock Code", generatedCode)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gen_30d_code_button"),
                            border = BorderStroke(1.dp, ElectricGlow),
                        ) {
                            Text("30d", color = ElectricGlow, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                generatedDays = 180
                                generatedCode = TrialLicenseManager.generateUnlockCodeForDevice(context, clientDeviceId, 180)
                                copyToClipboard(context, "Unlock Code", generatedCode)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gen_180d_code_button"),
                            border = BorderStroke(1.dp, GoldPrimary),
                        ) {
                            Text("180d", color = GoldPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                generatedDays = 365
                                generatedCode = TrialLicenseManager.generateUnlockCodeForDevice(context, clientDeviceId, 365)
                                copyToClipboard(context, "Unlock Code", generatedCode)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gen_365d_code_button"),
                            border = BorderStroke(1.dp, WhatsAppGreen),
                        ) {
                            Text("1 Yr", color = WhatsAppGreen, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (generatedCode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RoyalBlueMid,
                            border = BorderStroke(1.dp, ElectricGlow.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Unlock Code (+$generatedDays din): $generatedCode", color = ElectricGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = {
                                        val msg = TrialLicenseManager.buildUnlockCodeWhatsAppMessage(
                                            deviceId = clientDeviceId,
                                            code = generatedCode,
                                            days = generatedDays,
                                        )
                                        openSellerWhatsApp(context, "", msg)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("send_unlock_code_whatsapp_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = RoyalDeep),
                                ) {
                                    Text("WhatsApp par Unlock Code Bhejein", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            if (clientDeviceId.trim().isBlank()) {
                                Toast.makeText(context, "Pehle Client Device ID dalein.", Toast.LENGTH_SHORT).show()
                            } else {
                                generatedOwnerSetupCode = TrialLicenseManager.generateOwnerSetupCode(clientDeviceId)
                                copyToClipboard(context, "Owner Setup Code", generatedOwnerSetupCode)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gen_owner_setup_code_button"),
                        border = BorderStroke(1.dp, ElectricGlow),
                    ) {
                        Text("1-Time Owner Setup / Reset Code Banayein", color = ElectricGlow, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    if (generatedOwnerSetupCode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RoyalBlueMid,
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "Owner Setup Code: $generatedOwnerSetupCode",
                                    color = GoldPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "Client is code se apna gupt PIN khud banayega (1 baar use hote hi expire).",
                                    color = TextSecondary,
                                    fontSize = 10.5.sp,
                                )
                                Button(
                                    onClick = {
                                        val msg = TrialLicenseManager.buildOwnerSetupWhatsAppMessage(
                                            deviceId = clientDeviceId,
                                            code = generatedOwnerSetupCode,
                                        )
                                        openSellerWhatsApp(context, "", msg)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("send_owner_setup_code_whatsapp_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RoyalDeep),
                                ) {
                                    Text("WhatsApp par Owner Code Bhejein", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    Text("4. Remote License, AI Proxy & Plan", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = remoteUrl,
                        onValueChange = { remoteUrl = it },
                        label = { Text("Apps Script License URL (Optional)", color = TextMuted) },
                        supportingText = { Text("Google Sheet se ghar baithe auto lock/unlock karne ke liye.", color = TextMuted, fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                    )
                    OutlinedTextField(
                        value = aiProxyUrl,
                        onValueChange = { aiProxyUrl = it },
                        label = { Text("Secure AI Proxy URL for Demo APK (Optional)", color = TextMuted) },
                        supportingText = { Text("Pehle se set hai — bina API key Demo AI chalata hai.", color = TextMuted, fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_proxy_url_input"),
                        colors = fieldColors,
                    )
                    OutlinedTextField(
                        value = sellerWa,
                        onValueChange = { sellerWa = it },
                        label = { Text("Seller WhatsApp Number", color = TextMuted) },
                        supportingText = { Text("Payment/Unlock buttons isi number par khulenge.", color = TextMuted, fontSize = 10.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = monthlyPrice,
                            onValueChange = { monthlyPrice = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Monthly ₹", color = TextMuted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors,
                        )
                        OutlinedTextField(
                            value = sixMonthPrice,
                            onValueChange = { sixMonthPrice = it.filter { ch -> ch.isDigit() } },
                            label = { Text("6-Monthly ₹", color = TextMuted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors,
                        )
                    }
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("UPI ID (Payment ke liye)", color = TextMuted) },
                        supportingText = { Text("Lock screen par Copy UPI button ke saath dikhega.", color = TextMuted, fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                    )
                    OutlinedTextField(
                        value = apkDownloadUrl,
                        onValueChange = { apkDownloadUrl = it },
                        label = { Text("Direct APK Download Link (Optional)", color = TextMuted) },
                        supportingText = { Text("Google Drive / GitHub Releases link dalte hi WhatsApp Pitch me apne-aap jud jayega.", color = TextMuted, fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("apk_download_url_input"),
                        colors = fieldColors,
                    )
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = {
                            val next = TrialLicenseManager.saveSellerConfig(
                                context = context,
                                remoteUrl = remoteUrl,
                                aiProxyUrl = aiProxyUrl,
                                whatsAppDigits = sellerWa,
                                monthlyPrice = monthlyPrice.toIntOrNull() ?: 499,
                                sixMonthPrice = sixMonthPrice.toIntOrNull() ?: 2499,
                                upiId = upiId,
                                apkDownloadUrl = apkDownloadUrl,
                            )
                            onStateUpdated(next)
                            Toast.makeText(context, "Seller settings save ho gayin!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_seller_settings_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RoyalDeep),
                    ) {
                        Text("Settings Save Karein", fontWeight = FontWeight.ExtraBold)
                    }

                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    Text("5. Paid Growth Book & FREE Guide Control", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        "Status: ${if (state.isGrowthBookUnlocked) "UNLOCKED ✅" else "LOCKED 🔒"} • Client kharidte waqt & Owner Board mein dikhta hai.",
                        color = if (state.isGrowthBookUnlocked) WhatsAppGreen else TextSecondary,
                        fontSize = 11.sp,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = bookPriceInput,
                            onValueChange = { bookPriceInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Book Price ₹", color = TextMuted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors,
                        )
                        Button(
                            onClick = {
                                val next = TrialLicenseManager.saveGrowthBookPrice(
                                    context,
                                    bookPriceInput.toIntOrNull() ?: 299,
                                )
                                onStateUpdated(next)
                                Toast.makeText(context, "Book price ₹${next.growthBookPriceInr} save hua!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("save_book_price_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RoyalDeep),
                        ) {
                            Text("Save", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val next = TrialLicenseManager.setGrowthBookUnlocked(context, !state.isGrowthBookUnlocked)
                                onStateUpdated(next)
                                Toast.makeText(
                                    context,
                                    if (next.isGrowthBookUnlocked) "Growth Book Unlock ho gayi!" else "Growth Book Lock ho gayi!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("toggle_growth_book_lock_button"),
                            border = BorderStroke(1.dp, if (state.isGrowthBookUnlocked) ErrorRed else WhatsAppGreen),
                        ) {
                            Text(
                                text = if (state.isGrowthBookUnlocked) "Book Lock Karein" else "Book Unlock Karein",
                                color = if (state.isGrowthBookUnlocked) ErrorRed else WhatsAppGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                generatedBookCode = TrialLicenseManager.generateBookUnlockCode(clientDeviceId)
                                copyToClipboard(context, "Book Code", generatedBookCode)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("generate_book_code_button"),
                            border = BorderStroke(1.dp, ElectricGlow),
                        ) {
                            Text("Book Code Banayein", color = ElectricGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (generatedBookCode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RoyalBlueMid,
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Book Code ($clientDeviceId): $generatedBookCode", color = GoldPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = {
                                        val msg = TrialLicenseManager.buildBookUnlockWhatsAppMessage(clientDeviceId, generatedBookCode)
                                        openSellerWhatsApp(context, "", msg)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("send_book_code_whatsapp_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = RoyalDeep),
                                ) {
                                    Text("WhatsApp par Book Code Bhejein", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onOpenFreeGuide() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("seller_preview_free_guide_button"),
                            border = BorderStroke(1.dp, WhatsAppGreen),
                        ) {
                            Text("FREE Guide Padhein", color = WhatsAppGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onOpenGrowthBook() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("seller_preview_growth_book_button"),
                            border = BorderStroke(1.dp, GoldPrimary),
                        ) {
                            Text("Growth Book Padhein", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Band Karein", color = ElectricGlow, fontWeight = FontWeight.Bold)
            }
        },
    )
}
