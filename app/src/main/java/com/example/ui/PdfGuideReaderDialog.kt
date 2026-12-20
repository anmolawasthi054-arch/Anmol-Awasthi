package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.AppConfig
import com.example.ShopBrandingConfig
import com.example.TrialLicenseManager
import com.example.TrialLicenseState
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

const val ASSET_FREE_APP_GUIDE_PDF = "guides/laxmi_complete_app_guide.pdf"
const val ASSET_PAID_GROWTH_BOOK_PDF = "guides/growth_hacking_ads_guide.pdf"

@Composable
fun PdfGuideReaderDialog(
    assetPath: String,
    title: String,
    subtitle: String,
    branding: ShopBrandingConfig,
    allowShare: Boolean,
    shareFileName: String = "Guide.pdf",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val theme = branding.theme
    var pages by remember(assetPath) { mutableStateOf<List<Bitmap>>(emptyList()) }
    var loading by remember(assetPath) { mutableStateOf(true) }
    var errorMsg by remember(assetPath) { mutableStateOf<String?>(null) }

    LaunchedEffect(assetPath) {
        loading = true
        errorMsg = null
        val loaded = withContext(Dispatchers.IO) {
            renderPdfPagesFromAssets(context, assetPath)
        }
        loaded.onSuccess {
            pages = it
            loading = false
        }.onFailure { err ->
            errorMsg = err.message ?: "PDF load nahi ho paya."
            loading = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pages.forEach { if (!it.isRecycled) it.recycle() }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = theme.deepColor,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Branded Header Bar
                Surface(
                    color = theme.navyColor,
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = theme.secondaryColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                            )
                            Text(
                                text = if (pages.isNotEmpty()) "$subtitle • ${pages.size} Pages" else subtitle,
                                color = theme.accentColor,
                                fontSize = 11.sp,
                                maxLines = 1,
                            )
                        }
                        if (allowShare) {
                            IconButton(
                                onClick = { shareAssetPdf(context, assetPath, shareFileName, title) },
                                modifier = Modifier.testTag("share_guide_pdf_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share PDF",
                                    tint = theme.secondaryColor,
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_pdf_reader_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = PureWhite,
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        loading -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = theme.accentColor)
                            Spacer(Modifier.height(10.dp))
                            Text("Guide khul rahi hai...", color = TextSecondary, fontSize = 12.5.sp)
                        }
                        errorMsg != null -> Text(
                            text = errorMsg.orEmpty(),
                            color = ErrorRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        else -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            itemsIndexed(pages) { idx, bmp ->
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, theme.secondaryColor.copy(alpha = 0.45f)),
                                        shadowElevation = 6.dp,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Page ${idx + 1}",
                                            contentScale = ContentScale.FillWidth,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Page ${idx + 1} / ${pages.size}",
                                        color = TextMuted,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            item { Spacer(Modifier.height(16.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GrowthBookUnlockDialog(
    state: TrialLicenseState,
    branding: ShopBrandingConfig,
    onDismiss: () -> Unit,
    onUnlocked: (TrialLicenseState) -> Unit,
) {
    val context = LocalContext.current
    val theme = branding.theme
    var bookCode by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.navyColor,
        titleContentColor = theme.secondaryColor,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = theme.secondaryColor)
                Text("Paid Growth Hacking Book", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(
                    text = "Growth Hacking & Ads Management — Complete Bilingual Guide (Hindi + English)",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = theme.deepColor.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Is Book mein kya milega:", color = theme.accentColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        Text("• 10 Practical App Growth Hacks (Sale 2x–3x formula)", color = TextSecondary, fontSize = 11.sp)
                        Text("• City (3km) vs Rural (8–12km) Meta Ads Strategy", color = TextSecondary, fontSize = 11.sp)
                        Text("• 2 Ready Hinglish Ad Scripts + 4 Reels/Month Formula", color = TextSecondary, fontSize = 11.sp)
                        Text("• Zero-Cost Loyalty, Review & Tracking Table", color = TextSecondary, fontSize = 11.sp)
                    }
                }

                // Price + UPI Row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = theme.midColor.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, theme.secondaryColor.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("One-Time Book Price: ₹${state.growthBookPriceInr}", color = theme.secondaryColor, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                            Text("UPI: ${state.sellerUpiId}", color = PureWhite, fontSize = 11.5.sp)
                        }
                        IconButton(onClick = { copyToClipboard(context, "UPI ID", state.sellerUpiId) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy UPI ID", tint = theme.secondaryColor)
                        }
                    }
                }

                Button(
                    onClick = {
                        val msg = "Namaste ${AppConfig.DEVELOPER_NAME} ji! Mujhe \"Growth Hacking & Ads Management\" Paid Book unlock karwani hai.\n" +
                            "Shop: ${branding.shopName}\n" +
                            "Device ID: ${state.deviceId}\n" +
                            "Price: ₹${state.growthBookPriceInr}\n" +
                            "Main UPI (${state.sellerUpiId}) par payment bhej raha hoon, kripya Book Unlock Code dein."
                        openSellerWhatsApp(context, state.sellerWhatsApp, msg)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pay_growth_book_whatsapp_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = RoyalDeep),
                ) {
                    Text(
                        text = "Payment / Book Code (${state.sellerWhatsApp.takeLast(10)})",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Key, contentDescription = null, tint = theme.secondaryColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Book Unlock Code mila hai? Yahan dalein:", color = theme.secondaryColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedTextField(
                    value = bookCode,
                    onValueChange = { bookCode = it.uppercase() },
                    placeholder = { Text("BOOK-261220-XXXXXX", color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("growth_book_code_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.accentColor,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = theme.accentColor,
                    ),
                )
                Button(
                    onClick = {
                        val res = TrialLicenseManager.redeemBookUnlockCode(context, bookCode)
                        res.onSuccess {
                            isError = false
                            feedback = it
                            onUnlocked(TrialLicenseManager.getState(context))
                        }.onFailure { err ->
                            isError = true
                            feedback = err.message ?: "Book Code valid nahi hai."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("unlock_growth_book_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.secondaryColor, contentColor = RoyalDeep),
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Book Unlock Karein", fontWeight = FontWeight.ExtraBold)
                }
                if (!feedback.isNullOrBlank()) {
                    Text(
                        text = feedback.orEmpty(),
                        color = if (isError) ErrorRed else WhatsAppGreen,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Band Karein", color = theme.accentColor, fontWeight = FontWeight.Bold)
            }
        },
    )
}

private fun renderPdfPagesFromAssets(context: Context, assetPath: String): Result<List<Bitmap>> = runCatching {
    val safeName = assetPath.substringAfterLast('/')
    val cacheFile = File(context.cacheDir, "guide_$safeName")
    context.assets.open(assetPath).use { input ->
        cacheFile.outputStream().use { output -> input.copyTo(output) }
    }
    val pfd = ParcelFileDescriptor.open(cacheFile, ParcelFileDescriptor.MODE_READ_ONLY)
    val out = mutableListOf<Bitmap>()
    pfd.use { descriptor ->
        PdfRenderer(descriptor).use { renderer ->
            val maxWidth = 1080
            for (i in 0 until renderer.pageCount) {
                renderer.openPage(i).use { page ->
                    val scale = maxWidth.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                    val bmpWidth = maxWidth
                    val bmpHeight = (page.height * scale).toInt().coerceAtLeast(1)
                    val bmp = Bitmap.createBitmap(bmpWidth, bmpHeight, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    out.add(bmp)
                }
            }
        }
    }
    out
}

private fun shareAssetPdf(context: Context, assetPath: String, fileName: String, title: String) {
    runCatching {
        val dir = File(context.cacheDir, "cards").apply { mkdirs() }
        val outFile = File(dir, fileName)
        context.assets.open(assetPath).use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "FREE Business Guide Share Karein"))
    }.onFailure {
        Toast.makeText(context, "Share nahi ho paya.", Toast.LENGTH_SHORT).show()
    }
}
