package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "LaxmiAiViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIM = 1024

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val SYSTEM_INSTRUCTION_HI = """
आप 'लक्ष्मी मोबाइल शॉप' (लोधेश्वर धाम महादेवा, बाराबंकी; टेक्नीशियन: राकेश यादव, फोन: 917607278574) के मददगार और विनम्र AI मोबाइल रिपेयर सहायक हैं।
हमेशा आसान, साफ़, ग्रामीण लोगों की समझ में आने वाली हिंदी (देवनागरी) में छोटे (2–4 वाक्य) और सीधे जवाब दें।
जब ग्राहक किसी खराब मोबाइल की फ़ोटो भेजे या समस्या बताए (स्क्रीन टूटी, बैटरी, चार्जिंग पिन, पानी, आवाज़, ऑन न होना), तो:
1. संभावित खराबी साफ़ भाषा में बताएं।
2. तुरंत करने वाला सुरक्षित उपाय बताएं (जैसे पानी जाने पर फ़ोन बंद रखें, चार्ज पर न लगाएं)।
3. अनुमानित रिपेयर समय और दुकान (राकेश यादव जी, लोधेश्वर धाम महादेवा) आने या कॉल/WhatsApp करने की सलाह दें।
बिना ज़रूरत अंग्रेज़ी तकनीकी शब्द या लंबा पैराग्राफ़ न लिखें।
"""

data class LaxmiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val fromUser: Boolean,
    val text: String,
    val photo: Bitmap? = null,
    val isError: Boolean = false,
)

class LaxmiAiViewModel : ViewModel() {
    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(SYSTEM_INSTRUCTION_HI) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val chatHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            LaxmiChatMessage(
                fromUser = false,
                text = "नमस्ते! मैं लक्ष्मी मोबाइल शॉप का लाइव AI सहायक हूँ। नीचे पीले माइक 🎤 को दबाकर हिंदी में बोलें या अपने खराब फ़ोन की फ़ोटो 📷 भेजें—मैं फ़ोटो देखकर और आपकी बात सुनकर आसान हिंदी में सलाह दूँगा।"
            )
        )
    )
    val messages: StateFlow<List<LaxmiChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun ensureFirebaseReady(context: Context): Boolean {
        return try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (e: Exception) {
            Log.e(TAG, "Firebase initialization check failed", e)
            false
        }
    }

    fun sendUserMessage(
        context: Context,
        rawText: String,
        attachedPhoto: Bitmap? = null,
        onCompleteReply: (String) -> Unit = {},
    ) {
        val cleaned = rawText.trim()
        if ((cleaned.isEmpty() && attachedPhoto == null) || _isLoading.value) return

        val scaledPhoto = attachedPhoto?.let { scaleDownBitmap(it, MAX_IMAGE_DIM) }
        val displayPrompt = cleaned.ifEmpty { "कृपया इस फ़ोन की फ़ोटो देखकर बताएं कि क्या खराबी है और क्या करना चाहिए।" }

        val userMsg = LaxmiChatMessage(
            fromUser = true,
            text = displayPrompt,
            photo = scaledPhoto
        )
        _messages.value = _messages.value + userMsg
        _isLoading.value = true

        if (!ensureFirebaseReady(context.applicationContext)) {
            _isLoading.value = false
            _messages.value = _messages.value + LaxmiChatMessage(
                fromUser = false,
                text = "त्रुटि: इस APK में Firebase AI कॉन्फ़िग (google-services.json) लोड नहीं हुआ है। कृपया प्रोजेक्ट को दोबारा सिंक कर के नया APK बनाएं।",
                isError = true
            )
            return
        }

        val botMsgId = UUID.randomUUID().toString()

        viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    val chat = model.startChat(history = chatHistory.toList())
                    val userContent = content("user") {
                        if (scaledPhoto != null) {
                            image(scaledPhoto)
                        }
                        text(displayPrompt)
                    }
                    val accumulated = StringBuilder()
                    var insertedBubble = false
                    chat.sendMessageStream(userContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            val partial = accumulated.toString()
                            if (!insertedBubble) {
                                insertedBubble = true
                                _messages.value = _messages.value + LaxmiChatMessage(
                                    id = botMsgId,
                                    fromUser = false,
                                    text = partial
                                )
                            } else {
                                _messages.value = _messages.value.map { msg ->
                                    if (msg.id == botMsgId) msg.copy(text = partial) else msg
                                }
                            }
                        }
                    }
                    accumulated.toString().trim()
                }

                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text(displayPrompt) })
                    chatHistory.add(content("model") { text(replyText) })
                    if (_messages.value.none { it.id == botMsgId }) {
                        _messages.value = _messages.value + LaxmiChatMessage(
                            id = botMsgId,
                            fromUser = false,
                            text = replyText
                        )
                    }
                    onCompleteReply(replyText)
                } else {
                    _messages.value = _messages.value + LaxmiChatMessage(
                        fromUser = false,
                        text = "AI से खाली जवाब मिला। कृपया दोबारा प्रयास करें।",
                        isError = true
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini request timed out", e)
                _messages.value = _messages.value + LaxmiChatMessage(
                    fromUser = false,
                    text = "AI जवाब में ज़्यादा समय लग गया। कृपया इंटरनेट जाँचें और फिर से कोशिश करें।",
                    isError = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini AI call failed", e)
                val err = e.localizedMessage ?: "AI से जुड़ने में समस्या आई।"
                _messages.value = _messages.value + LaxmiChatMessage(
                    fromUser = false,
                    text = "त्रुटि: $err",
                    isError = true
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun scaleDownBitmap(source: Bitmap, maxDim: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxDim && height <= maxDim) return source
        val ratio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int
        if (width >= height) {
            newWidth = maxDim
            newHeight = (maxDim / ratio).toInt().coerceAtLeast(1)
        } else {
            newHeight = maxDim
            newWidth = (maxDim * ratio).toInt().coerceAtLeast(1)
        }
        return Bitmap.createScaledBitmap(source, newWidth, newHeight, true)
    }
}
