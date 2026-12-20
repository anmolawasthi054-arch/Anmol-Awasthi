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
) {
    val context = LocalContext.current
    var unlockedAdmin by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    var remoteUrl by remember(state.remoteLicenseUrl) { mutableStateOf(state.remoteLicenseUrl) }
    var aiProxyUrl by remember(state.aiProxyUrl) { mutableStateOf(state.aiProxyUrl) }
    var sellerWa by remember(state.sellerWhatsApp) { mutableStateOf(state.sellerWhatsApp) }
    var monthlyPrice by remember(state.monthlyPriceInr) { mutableStateOf(state.monthlyPriceInr.toString()) }
    var sixMonthPrice by remember(state.sixMonthPriceInr) { mutableStateOf(state.sixMonthPriceInr.toString()) }
    var upiId by remember(state.sellerUpiId) { mutableStateOf(state.sellerUpiId) }
    var clientDeviceId by remember { mutableStateOf(state.deviceId) }
    var generatedCode by remember { mutableStateOf("") }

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
                        Text("🎨 Apni Dukan ka Naam, Logo & Rang Badlein", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }

                    Text(
                        text = if (state.hasSellerPin) {
                            "Seller Control kholne ke liye apna गुप्त PIN डालें:"
                        } else {
                            "Pehli baar Seller Control ke liye apna 4-6 अंक का नया PIN सेट करें:"
                        },
                        color = TextSecondary,
                        fontSize = 12.sp,
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 8) pinInput = it.filter { ch -> ch.isDigit() } },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        placeholder = { Text("4-6 अंक का PIN", color = TextMuted) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seller_pin_input"),
                        colors = fieldColors,
                    )
                    if (!pinError.isNullOrBlank()) {
                        Text(pinError.orEmpty(), color = ErrorRed, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (!state.hasSellerPin) {
                                if (TrialLicenseManager.setSellerPin(context, pinInput)) {
                                    onStateUpdated(TrialLicenseManager.getState(context))
                                    unlockedAdmin = true
                                    pinError = null
                                } else {
                                    pinError = "Kam se kam 4 अंकों का PIN डालें।"
                                }
                            } else if (TrialLicenseManager.verifySellerPin(context, pinInput)) {
                                unlockedAdmin = true
                                pinError = null
                            } else {
                                pinError = "Galat Seller PIN!"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("seller_pin_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RoyalDeep),
                    ) {
                        Text(
                            text = if (state.hasSellerPin) "Admin Panel Kholen" else "PIN Set Karein & Kholen",
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                } else {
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
                    Text("3. Client Unlock Code Generator", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = clientDeviceId,
                        onValueChange = { clientDeviceId = it.uppercase() },
                        label = { Text("Client Device ID", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                generatedCode = TrialLicenseManager.generateUnlockCodeForDevice(context, clientDeviceId, 30)
                                copyToClipboard(context, "Unlock Code", generatedCode)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, ElectricGlow),
                        ) {
                            Text("30d Code", color = ElectricGlow, fontSize = 11.5.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                generatedCode = TrialLicenseManager.generateUnlockCodeForDevice(context, clientDeviceId, 180)
                                copyToClipboard(context, "Unlock Code", generatedCode)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, GoldPrimary),
                        ) {
                            Text("180d Code", color = GoldPrimary, fontSize = 11.5.sp)
                        }
                    }
                    if (generatedCode.isNotBlank()) {
                        Text("Code: $generatedCode", color = ElectricGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    Text("4. Remote License, AI Proxy & Plan", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = remoteUrl,
                        onValueChange = { remoteUrl = it },
                        label = { Text("Apps Script License URL (Optional)", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                    )
                    OutlinedTextField(
                        value = aiProxyUrl,
                        onValueChange = { aiProxyUrl = it },
                        label = { Text("Secure AI Proxy URL for Demo APK (Optional)", color = TextMuted) },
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
                        label = { Text("UPI ID (Optional)", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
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
