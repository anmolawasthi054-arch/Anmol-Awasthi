package com.example.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ShopBrandingConfig
import com.example.ShopBrandingManager
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ElectricGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen

@Composable
fun ShopBrandingDialog(
    current: ShopBrandingConfig,
    onDismiss: () -> Unit,
    onSaved: (ShopBrandingConfig) -> Unit,
    onOpenFreeGuide: () -> Unit = {},
) {
    val context = LocalContext.current
    var shopName by remember(current.shopName) { mutableStateOf(current.shopName) }
    var ownerName by remember(current.ownerName) { mutableStateOf(current.ownerName) }
    var phoneDigits by remember(current.phoneDigits) { mutableStateOf(current.displayPhone) }
    var address by remember(current.address) { mutableStateOf(current.address) }
    var extraOffer by remember(current.extraOfferNote) { mutableStateOf(current.extraOfferNote) }
    var selectedThemeId by remember(current.themeId) { mutableStateOf(current.themeId) }
    var logoVer by remember(current.logoVersion) { mutableStateOf(current.logoVersion) }
    var hasLogo by remember(current.hasCustomLogo) { mutableStateOf(current.hasCustomLogo) }

    val logoBitmap = remember(hasLogo, logoVer) {
        if (hasLogo) ShopBrandingManager.loadLogoBitmap(context) else null
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            if (ShopBrandingManager.saveLogoFromUri(context, uri)) {
                val updated = ShopBrandingManager.getConfig(context)
                hasLogo = updated.hasCustomLogo
                logoVer = updated.logoVersion
                Toast.makeText(context, "Dukan ka logo lag gaya!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Logo photo read nahi ho payi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val activeTheme = ShopBrandingManager.themePresets.firstOrNull { it.id == selectedThemeId }
        ?: ShopBrandingManager.themePresets.first()

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = activeTheme.accentColor,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        cursorColor = activeTheme.accentColor,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = activeTheme.navyColor,
        titleContentColor = activeTheme.secondaryColor,
        title = {
            Text(
                text = "Apni Dukan ka Look & AI Banayein",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 470.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(
                    text = "Yahan apna naam, logo, rang aur offer dalte hi poora app aur AI Assistant turant aapki dukan ke naam se chalega!",
                    color = TextSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                )

                // Logo Picker Row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = activeTheme.deepColor.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, activeTheme.secondaryColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(activeTheme.midColor)
                                .border(1.5.dp, activeTheme.secondaryColor, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (logoBitmap != null) {
                                Image(
                                    bitmap = logoBitmap.asImageBitmap(),
                                    contentDescription = "Shop Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape),
                                )
                            } else {
                                Text(
                                    text = shopName.take(2).uppercase(),
                                    color = activeTheme.secondaryColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Button(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pick_shop_logo_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = activeTheme.secondaryColor,
                                    contentColor = RoyalDeep,
                                ),
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Apna Logo Chunein", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            if (hasLogo) {
                                TextButton(
                                    onClick = {
                                        val updated = ShopBrandingManager.clearCustomLogo(context)
                                        hasLogo = updated.hasCustomLogo
                                        logoVer = updated.logoVersion
                                    },
                                ) {
                                    Text("Default Logo wapas layein", color = TextMuted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                // 6 Branded Color Theme Swatches
                Text("Rang (Branded Theme) Chunein:", color = activeTheme.secondaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ShopBrandingManager.themePresets.forEach { preset ->
                        val isSelected = preset.id == selectedThemeId
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { selectedThemeId = preset.id }
                                .padding(horizontal = 2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(preset.accentColor)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) PureWhite else preset.secondaryColor.copy(alpha = 0.6f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = preset.deepColor,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Text(
                                text = preset.label.substringBefore(" "),
                                color = if (isSelected) PureWhite else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }

                // FREE Complete App Guide & Business Report PDF Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = activeTheme.deepColor.copy(alpha = 0.85f),
                    border = BorderStroke(1.2.dp, activeTheme.accentColor.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenFreeGuide() }
                        .testTag("open_free_business_guide_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WhatsAppGreen,
                        ) {
                            Text(
                                text = "FREE PDF",
                                color = RoyalDeep,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "लक्ष्मी मोबाइल शॉप — संपूर्ण ऐप गाइड और बिज़नेस रिपोर्ट",
                                color = PureWhite,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "क्यों यह ऐप ज़रूरी है और कैसे आपकी दुकान को grow करेगा — अभी पढ़ें!",
                                color = activeTheme.accentColor,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = shopName,
                    onValueChange = { shopName = it },
                    label = { Text("Dukan ka Naam", color = TextMuted) },
                    placeholder = { Text("Jaise: Sharma Mobile Center", color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("branding_shop_name_input"),
                    colors = fieldColors,
                )
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Owner / Mistry ka Naam", color = TextMuted) },
                    placeholder = { Text("Jaise: Amit Sharma", color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                )
                OutlinedTextField(
                    value = phoneDigits,
                    onValueChange = { phoneDigits = it.filter { ch -> ch.isDigit() }.take(10) },
                    label = { Text("Call / WhatsApp Number (10 digits)", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Location / Pata (City)", color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                )
                OutlinedTextField(
                    value = extraOffer,
                    onValueChange = { extraOffer = it },
                    label = { Text("Khas Offer / Feature (AI yahi bolega!)", color = TextMuted) },
                    placeholder = { Text("Jaise: 0% EMI, Free Tempered Glass, Home Delivery", color = TextMuted) },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("branding_extra_offer_input"),
                    colors = fieldColors,
                )

                Button(
                    onClick = {
                        val saved = ShopBrandingManager.saveConfig(
                            context = context,
                            shopName = shopName,
                            ownerName = ownerName,
                            phoneDigits = phoneDigits,
                            address = address,
                            extraOfferNote = extraOffer,
                            themeId = selectedThemeId,
                        )
                        onSaved(saved)
                        Toast.makeText(context, "App & AI ab '${saved.shopName}' ke naam se live hai!", Toast.LENGTH_LONG).show()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_shop_branding_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = RoyalDeep,
                    ),
                ) {
                    Text("Save & Turant Live Dekhein", fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = {
                        val reset = ShopBrandingManager.resetToDefault(context)
                        onSaved(reset)
                        Toast.makeText(context, "Default Laxmi Mobile Shop wapas aa gaya.", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Default Reset Karein", color = TextSecondary, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Band Karein", color = activeTheme.accentColor, fontWeight = FontWeight.Bold)
            }
        },
    )
}
