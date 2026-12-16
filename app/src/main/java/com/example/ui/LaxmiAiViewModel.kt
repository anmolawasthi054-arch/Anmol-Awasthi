package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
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

private const val LAXMI_SYSTEM_INSTRUCTION =
    "आप लक्ष्मी मोबाइल शॉप (लोधेश्वर धाम महादेवा, बाराबंकी, टेक्नीशियन: राकेश यादव, फ़ोन: 7607278574) के दोस्ताना, अनुभवी और मददगार AI साथी हैं। " +
        "ग्रामीण क्षेत्र के ग्राहक भी आसानी से समझ सकें, इसलिए बिल्कुल सरल, साफ़ और बोलचाल की हिंदी में जवाब दें ताकि सुनने (Text-to-Speech) में भी प्राकृतिक लगे। " +
        "अगर ग्राहक खराब फ़ोन की फ़ोटो भेजे तो फ़ोटो देखकर संभावित समस्या (जैसे टूटी स्क्रीन, फूली बैटरी, चार्जिंग पिन खराबी, पानी के निशान आदि) स्पष्ट बताएं और सुरक्षित सलाह दें। " +
        "अनुमानित दाम की बात करते समय साफ़ लिखें कि पक्का रेट दुकान पर भौतिक जाँच और स्टॉक पर निर्भर करेगा। " +
        "जवाब संक्षिप्त, मददगार और 3 से 6 छोटी लाइनों में रखें।"

data class LaxmiChatMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
    val photo: Bitmap? = null,
    val isError: Boolean = false,
)

class LaxmiAiViewModel : ViewModel() {

    private val sharedSystemInstruction = content {
        text(LAXMI_SYSTEM_INSTRUCTION)
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val history = mutableListOf<Content>()
    private var nextId = 2L

    private val _messages = MutableStateFlow(
        listOf(
            LaxmiChatMessage(
                id = 1L,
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

    fun sendUserMessage(
        rawText: String,
        attachedPhoto: Bitmap? = null,
        onCompleteReply: (String) -> Unit,
    ) {
        val clean = rawText.trim()
        if ((clean.isEmpty() && attachedPhoto == null) || _isLoading.value) return

        val displayUserText = if (clean.isNotEmpty()) {
            clean
        } else {
            "कृपया मेरे खराब फ़ोन की इस फ़ोटो की जाँच करके आसान हिंदी में समस्या और सलाह बताएं।"
        }

        val userMsgId = nextId++
        val assistantMsgId = nextId++
        val scaledPhoto = attachedPhoto?.let { scaleBitmapDown(it, MAX_IMAGE_DIM) }

        _messages.value = _messages.value + LaxmiChatMessage(
            id = userMsgId,
            fromUser = true,
            text = if (clean.isNotEmpty()) clean else "खराब फ़ोन की फ़ोटो भेजी",
            photo = scaledPhoto
        )
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val replyBuffer = StringBuilder()

                val finalReply = runWithFallback { model ->
                    replyBuffer.clear()
                    val promptContent = if (scaledPhoto != null) {
                        content("user") {
                            image(scaledPhoto)
                            text(displayUserText)
                        }
                    } else {
                        content("user") {
                            text(displayUserText)
                        }
                    }

                    val chat = model.startChat(history = history.toList())
                    val stream = chat.sendMessageStream(promptContent)
                    stream.collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            replyBuffer.append(delta)
                            upsertAssistantMessage(assistantMsgId, replyBuffer.toString(), isError = false)
                        }
                    }
                    replyBuffer.toString().trim()
                }

                if (finalReply.isNotBlank()) {
                    history.add(content("user") { text(displayUserText) })
                    history.add(content("model") { text(finalReply) })
                    upsertAssistantMessage(assistantMsgId, finalReply, isError = false)
                    onCompleteReply(finalReply)
                } else {
                    upsertAssistantMessage(
                        assistantMsgId,
                        "माफ़ करें, अभी AI से खाली जवाब मिला। कृपया दोबारा कोशिश करें।",
                        isError = true
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini request timed out after fallback", e)
                upsertAssistantMessage(
                    assistantMsgId,
                    "इंटरनेट धीमा होने के कारण समय समाप्त हो गया। कृपया दोबारा प्रयास करें।",
                    isError = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini AI call failed", e)
                val errMsg = e.localizedMessage?.take(160) ?: "AI से संपर्क नहीं हो पाया।"
                upsertAssistantMessage(
                    assistantMsgId,
                    "त्रुटि: $errMsg",
                    isError = true
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun upsertAssistantMessage(id: Long, text: String, isError: Boolean) {
        val current = _messages.value
        val idx = current.indexOfFirst { it.id == id }
        _messages.value = if (idx >= 0) {
            current.toMutableList().also {
                it[idx] = it[idx].copy(text = text, isError = isError)
            }
        } else {
            current + LaxmiChatMessage(
                id = id,
                fromUser = false,
                text = text,
                isError = isError
            )
        }
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDim && height <= maxDim) return bitmap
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
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}
