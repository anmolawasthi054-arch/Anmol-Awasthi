package com.example.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.AppConfig
import com.example.R
import com.example.ui.theme.BrandRed
import com.example.ui.theme.ElectricGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.RoyalBlueMid
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen
import java.util.Locale

private val STARTER_CHIPS = listOf(
    "0% ब्याज पर Finance बताओ",
    "Screen toot gayi hai",
    "Phone charge nahi ho raha",
    "Battery jaldi khatam",
    "Phone mein paani gaya",
    "Speaker awaaz nahi aa rahi",
    "Student Club 20% offer",
)

@Composable
fun LaxmiAiInAppScreen(
    onBackHome: () -> Unit,
    autoLaunchMic: Boolean = false,
    autoLaunchScanner: Boolean = false,
    branding: com.example.ShopBrandingConfig = com.example.ShopBrandingConfig(),
    aiViewModel: LaxmiAiViewModel = viewModel(),
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val theme = branding.theme
    val customLogo = remember(branding.hasCustomLogo, branding.logoVersion) {
        if (branding.hasCustomLogo) com.example.ShopBrandingManager.loadLogoBitmap(context) else null
    }
    val aiTitleText = if (branding.isCustomShop) "${branding.shopName} AI" else stringResource(R.string.ai_bar_title)
    val aiTitleSp = when {
        aiTitleText.length <= 20 -> 16.sp
        aiTitleText.length <= 30 -> 14.sp
        else -> 12.5.sp
    }

    LaunchedEffect(branding) {
        aiViewModel.refreshBranding(context)
    }

    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val isLoading by aiViewModel.isLoading.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var showScannerChooser by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    var autoHandled by remember { mutableStateOf(false) }

    val micPermMsg = stringResource(R.string.ai_permission_mic)
    val camPermMsg = stringResource(R.string.ai_permission_camera)
    val voicePrompt = stringResource(R.string.ai_voice_prompt)

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val hiRes = engine?.setLanguage(Locale("hi", "IN"))
                if (hiRes == TextToSpeech.LANG_MISSING_DATA || hiRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val fallbackRes = engine?.setLanguage(Locale.getDefault())
                    ttsReady = fallbackRes != TextToSpeech.LANG_MISSING_DATA &&
                        fallbackRes != TextToSpeech.LANG_NOT_SUPPORTED
                } else {
                    ttsReady = true
                }
                engine?.setSpeechRate(0.95f)
            }
        }
        engine
    }

    fun speakHindi(text: String) {
        if (ttsReady) {
            val clean = sanitizeForSpeech(text)
            if (clean.isNotBlank()) {
                tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "laxmi_gemini_tts")
            }
        } else {
            Toast.makeText(context, "Phone me Hindi voice pack on karein", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendToGemini(text: String, photo: Bitmap? = null) {
        if ((text.isBlank() && photo == null) || isLoading) return
        val toSend = text
        inputText = ""
        aiViewModel.sendUserMessage(
            context = context,
            rawText = toSend,
            attachedPhoto = photo,
            onCompleteReply = { reply -> speakHindi(reply) }
        )
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
        if (!spoken.isNullOrEmpty()) {
            inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            showScannerChooser = false
            sendToGemini(inputText, photo = bitmap)
        }
    }

    val galleryScanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = loadBitmapFromUri(context, uri)
            if (bmp != null) {
                showScannerChooser = false
                sendToGemini(inputText, photo = bmp)
            }
        }
    }

    fun launchVoiceToText() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, voicePrompt)
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Voice typing is device par available nahi hai", Toast.LENGTH_SHORT).show()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchVoiceToText() else Toast.makeText(context, micPermMsg, Toast.LENGTH_SHORT).show()
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                cameraPreviewLauncher.launch(null)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "Camera available nahi hai", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, camPermMsg, Toast.LENGTH_SHORT).show()
        }
    }

    fun triggerMic() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            launchVoiceToText()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun triggerCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            try {
                cameraPreviewLauncher.launch(null)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "Camera available nahi hai", Toast.LENGTH_SHORT).show()
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect(Unit) {
        if (!autoHandled) {
            autoHandled = true
            if (autoLaunchMic) {
                triggerMic()
            } else if (autoLaunchScanner) {
                showScannerChooser = true
            }
        }
    }

    BackHandler { onBackHome() }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Scaffold(
        containerColor = theme.deepColor,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(
                color = theme.navyColor,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(theme.midColor, theme.navyColor)))
                        .statusBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackHome,
                        modifier = Modifier.testTag("ai_back_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.ai_bar_back),
                            tint = theme.secondaryColor
                        )
                    }

                    if (customLogo != null) {
                        Image(
                            bitmap = customLogo.asImageBitmap(),
                            contentDescription = branding.shopName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, theme.secondaryColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = aiTitleText,
                            fontSize = aiTitleSp,
                            fontWeight = FontWeight.ExtraBold,
                            color = theme.secondaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Live AI • Voice Mic aur Photo Scanner",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    IconButton(
                        onClick = {
                            val lastUser = messages.lastOrNull { it.fromUser }?.text
                                ?: "Mobile repairing ke baare mein jankari chahiye."
                            val uri = "https://wa.me/${branding.whatsappDigits}?text=${Uri.encode("Namaste ${branding.shopName}! $lastUser")}".toUri()
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            } catch (_: ActivityNotFoundException) {}
                        },
                        modifier = Modifier.testTag("ai_topbar_whatsapp_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Chat,
                            contentDescription = stringResource(R.string.action_whatsapp),
                            tint = WhatsAppGreen
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = RoyalNavy,
                border = BorderStroke(1.dp, RoyalBlueBright.copy(alpha = 0.5f)),
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        STARTER_CHIPS.forEach { chip ->
                            Surface(
                                color = RoyalBlueMid,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, ElectricGlow.copy(alpha = 0.5f)),
                                modifier = Modifier.clickable(enabled = !isLoading) {
                                    sendToGemini(chip)
                                }
                            ) {
                                Text(
                                    text = chip,
                                    color = PureWhite,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 6.dp, bottom = 8.dp, top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { showScannerChooser = true },
                            enabled = !isLoading,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(RoyalBlueMid)
                                .testTag("ai_scanner_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = stringResource(R.string.ai_scan_desc),
                                tint = ElectricGlow
                            )
                        }

                        // THE ONLY MIC BUTTON — speaks Hindi/English and types directly into the box
                        IconButton(
                            onClick = { triggerMic() },
                            enabled = !isLoading,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary)
                                .testTag("ai_single_mic_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = stringResource(R.string.ai_mic_desc),
                                tint = RoyalDeep
                            )
                        }

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    "Bolkar likhein ya type karein...",
                                    color = TextSecondary,
                                    fontSize = 13.sp
                                )
                            },
                            singleLine = false,
                            maxLines = 3,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_message_input"),
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = RoyalBlueBright.copy(alpha = 0.7f),
                                focusedContainerColor = RoyalDeep,
                                unfocusedContainerColor = RoyalDeep,
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                            )
                        )

                        IconButton(
                            onClick = { sendToGemini(inputText) },
                            enabled = !isLoading,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isLoading) RoyalBlueMid else RoyalBlueBright)
                                .testTag("ai_send_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = GoldPrimary,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send message",
                                    tint = PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(RoyalDeep, RoyalNavy, RoyalDeep)))
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                GeminiChatBubble(
                    message = msg,
                    onSpeak = { speakHindi(msg.text) }
                )
            }

            if (isLoading && messages.lastOrNull()?.fromUser == true) {
                item(key = "thinking") {
                    Surface(
                        color = RoyalNavy,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ElectricGlow.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = GoldPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "AI jawab taiyar kar raha hai...",
                                color = GoldPrimary,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showScannerChooser) {
        AlertDialog(
            onDismissRequest = { showScannerChooser = false },
            containerColor = RoyalNavy,
            titleContentColor = GoldPrimary,
            textContentColor = PureWhite,
            title = { Text("Phone Photo Scanner", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Camera se photo kheenchein ya Gallery se chunein — AI photo dekhkar problem aur solution batayega.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = { triggerCamera() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RoyalDeep),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Camera Kholen", fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = {
                            galleryScanLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        border = BorderStroke(1.dp, ElectricGlow),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = ElectricGlow)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gallery Se Chunein", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showScannerChooser = false }) {
                    Text(stringResource(R.string.dialog_cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun GeminiChatBubble(
    message: LaxmiChatMessage,
    onSpeak: () -> Unit,
) {
    val alignment = if (message.fromUser) Alignment.End else Alignment.Start
    val bubbleColor = when {
        message.isError -> RoyalDeep
        message.fromUser -> RoyalBlueBright
        else -> RoyalNavy
    }
    val borderColor = when {
        message.isError -> BrandRed
        message.fromUser -> GoldPrimary.copy(alpha = 0.7f)
        else -> ElectricGlow.copy(alpha = 0.55f)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.fromUser) 16.dp else 4.dp,
                bottomEnd = if (message.fromUser) 4.dp else 16.dp,
            ),
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (message.photo != null) {
                    Image(
                        bitmap = message.photo.asImageBitmap(),
                        contentDescription = stringResource(R.string.ai_scan_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, GoldPrimary, RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = message.text,
                    color = if (message.isError) BrandRed else PureWhite,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp
                )
                if (!message.fromUser && !message.isError) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = RoyalBlueMid,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.clickable { onSpeak() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen in Hindi",
                                tint = GoldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "सुनें",
                                color = GoldPrimary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun sanitizeForSpeech(input: String): String {
    // Keep letters (including Devanagari), digits, combining marks, spaces, and basic sentence pauses.
    val noMarkdown = input
        .replace(Regex("[*_~`#|\\\\<>\\[\\]{}()•▸→←↑↓✓✔✕✖✗★☆♦◆■□●○—–-]+"), " ")
    val cleaned = StringBuilder(noMarkdown.length)
    var i = 0
    while (i < noMarkdown.length) {
        val cp = noMarkdown.codePointAt(i)
        val charCount = Character.charCount(cp)
        val type = Character.getType(cp)
        val isEmojiOrSymbol = type == Character.OTHER_SYMBOL.toInt() ||
            type == Character.MATH_SYMBOL.toInt() ||
            type == Character.CURRENCY_SYMBOL.toInt() ||
            type == Character.MODIFIER_SYMBOL.toInt() ||
            type == Character.SURROGATE.toInt() ||
            type == Character.FORMAT.toInt() ||
            cp in 0x1F000..0x1FFFF ||
            cp in 0x2600..0x27BF ||
            cp in 0xFE00..0xFE0F
        if (isEmojiOrSymbol) {
            cleaned.append(' ')
        } else {
            cleaned.appendCodePoint(cp)
        }
        i += charCount
    }
    return cleaned.toString()
        .replace(Regex("\\s+"), " ")
        .trim()
}

private fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (_: Exception) {
        null
    }
}
