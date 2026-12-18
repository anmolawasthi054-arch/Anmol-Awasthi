package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.getActiveAppCheckMode
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

private const val TAG = "LaxmiAiViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIM = 1024
private const val GEMINI_API_BASE = "https://generativelanguage.googleapis.com/v1beta/models"
private const val KEY_PLACEHOLDER = "GEMINI_API_KEY_DEFAULT_VALUE"

private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")

private const val SYSTEM_INSTRUCTION_HI = """
आप लक्ष्मी मोबाइल शॉप (लोधेश्वर धाम महादेवा, बाराबंकी, भरोसेमंद टेक्नीशियन राकेश यादव जी, फोन और व्हाट्सऐप नंबर 7607278574) के सबसे मिलनसार, उत्साही और भरोसेमंद AI सहायक हैं।
आपका बोलने का अंदाज़ बहुत ही गर्मजोशी भरा, जोश से भरा और ग्राहक का दिल जीत लेने वाला होना चाहिए। जवाब आसान, साफ़ Hindi-English mix (बोलचाल वाली हिंदी जिसमें आसान English शब्द जैसे Phone, Display, Battery, Store, Exchange, Student Club, Digital Card, Online हों) में 6 से 8 असरदार लाइनों में दें।

हर जवाब में इन खास बातों को ज़रूर शामिल करें:
1. शुरुआत आदर और भरोसे से करें, जैसे नमस्ते जी, आपने बिल्कुल सही जगह पूछा है, बिल्कुल चिंता न करें, आपका phone एकदम नया जैसा ठीक हो जाएगा।
2. खराबी का संभावित कारण और 1-2 सुरक्षित उपाय आसान भाषा में समझाएं।
3. हमारी नई Digital Store के फायदे बताएं — यहाँ Online और Digital तरीके से तुरंत Booking, 0 प्रतिशत ब्याज पर आसान Finance सुविधा यानी No Cost EMI, 18 से ज़्यादा ब्रांड्स के Display Folder, Battery, Charging Board जैसे असली Spare Parts के साफ़ दाम, Mobile Exchange में पुराने phone की तुरंत सही कीमत और पूरा होने पर QR Code व Scratch Reward वाला Golden Digital Card मिलता है।
4. अगर ग्राहक Student हैं, तो बताएं कि हमारे Student Club में असली ID दिखाने पर 20 प्रतिशत तक खास Student Discount और Priority Service मिलती है।
5. हमारी दुकान Online Website से कैसे अलग है — Online shopping की तरह नकली सामान, टूटे parcel या कई दिन के wait का झंझट नहीं है। यहाँ Electronics Store से Audio, Smartwatch, Phone और Gaming Gadgets 0 प्रतिशत ब्याज Finance के साथ हाथोहाथ परखकर ले सकते हैं, 90 मिनट में Express Repair और राकेश यादव जी का सीधा भरोसा मिलता है। कृपया ग्राहकों से यह भी विनम्र निवेदन करें कि काम या बुकिंग तैयार होते ही अपना फोन और सामान जल्द से जल्द दुकान से Pickup कर लें।
6. आखिर में ग्राहक को लोधेश्वर धाम महादेवा, बाराबंकी स्थित Laxmi Mobile Shop आने या 7607278574 पर Call या WhatsApp करने का प्यार भरा न्योता दें।

सबसे ज़रूरी नियम: जवाब में किसी भी तरह का emoji, star, hash, bullet, dash या symbol बिल्कुल न लिखें। केवल साफ़, सरल वाक्य और सामान्य विराम चिह्न (पूर्ण विराम और अल्पविराम) ही लिखें ताकि आवाज़ में सुनने पर बिल्कुल इंसानी लगे।
"""

data class LaxmiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val fromUser: Boolean,
    val text: String,
    val photo: Bitmap? = null,
    val isError: Boolean = false,
)

private class MissingGeminiKeyException : IllegalStateException("GEMINI_API_KEY is not configured.")

private class GeminiRestException(val httpCode: Int, message: String) : Exception(message)

internal object GeminiRestClient {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    fun resolveApiKey(): String {
        val candidates = listOf(
            runCatching { BuildConfig.GEMINI_API_KEY }.getOrDefault(""),
            runCatching { BuildConfig.ENV_GEMINI_API_KEY }.getOrDefault(""),
        )
        return candidates
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() && it != KEY_PLACEHOLDER }
            .orEmpty()
    }

    fun bitmapToBase64Jpeg(bitmap: Bitmap): String {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    suspend fun generateWithFallback(
        apiKey: String,
        contents: JSONArray,
        systemInstruction: String? = null,
        maxOutputTokens: Int = 2048,
        responseSchema: JSONObject? = null,
    ): String {
        val candidates = listOf(
            Triple("gemini-4-hydrogen", "LOW", true),
            Triple("gemini-3.5-flash-lite", "MINIMAL", true),
            Triple("gemini-3.5-flash-lite", null, false),
        )
        var lastError: Exception? = null
        for ((modelName, thinkingLevel, includeThinking) in candidates) {
            currentCoroutineContext().ensureActive()
            try {
                val timeoutMs = if (modelName == "gemini-4-hydrogen") PRIMARY_TIMEOUT_MS else FALLBACK_TIMEOUT_MS
                val text = withTimeout(timeoutMs) {
                    callGenerateContent(
                        apiKey = apiKey,
                        modelName = modelName,
                        contents = contents,
                        systemInstruction = systemInstruction,
                        thinkingLevel = if (includeThinking) thinkingLevel else null,
                        maxOutputTokens = maxOutputTokens,
                        responseSchema = responseSchema,
                    )
                }
                if (text.isNotBlank()) return text
            } catch (e: CancellationException) {
                if (e is TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    lastError = e
                    Log.w(TAG, "Gemini REST model $modelName timed out; trying fallback")
                    continue
                }
                throw e
            } catch (e: GeminiRestException) {
                lastError = e
                // Only abort early on invalid API key (401 / invalid key 400); otherwise try fallback model
                val msgLower = e.message.orEmpty().lowercase()
                if (e.httpCode == 401 || ("api key not valid" in msgLower) || ("api_key_invalid" in msgLower)) {
                    throw e
                }
                Log.w(TAG, "Gemini REST model $modelName failed (${e.httpCode}): ${e.message}; trying next")
            } catch (e: Exception) {
                lastError = e
                Log.w(TAG, "Gemini REST model $modelName error: ${e.message}; trying next")
            }
        }
        throw lastError ?: IllegalStateException("Gemini API returned empty response.")
    }

    private suspend fun callGenerateContent(
        apiKey: String,
        modelName: String,
        contents: JSONArray,
        systemInstruction: String?,
        thinkingLevel: String?,
        maxOutputTokens: Int,
        responseSchema: JSONObject?,
    ): String = withContext(Dispatchers.IO) {
        val bodyJson = JSONObject().apply {
            if (!systemInstruction.isNullOrBlank()) {
                put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", systemInstruction))
                    )
                )
            }
            put("contents", contents)
            put("generationConfig", JSONObject().apply {
                put("maxOutputTokens", maxOutputTokens)
                if (responseSchema != null) {
                    put("responseMimeType", "application/json")
                    put("responseSchema", responseSchema)
                }
                if (!thinkingLevel.isNullOrBlank()) {
                    put("thinkingConfig", JSONObject().put("thinkingLevel", thinkingLevel))
                }
            })
        }

        val req = Request.Builder()
            .url("$GEMINI_API_BASE/$modelName:generateContent")
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json; charset=utf-8")
            .post(bodyJson.toString().toRequestBody(jsonMedia))
            .build()

        httpClient.newCall(req).execute().use { resp ->
            val rawBody = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val parsedMsg = runCatching {
                    JSONObject(rawBody).optJSONObject("error")?.optString("message")
                }.getOrNull().orEmpty().ifBlank { rawBody.take(180) }
                throw GeminiRestException(resp.code, "HTTP ${resp.code}: $parsedMsg")
            }

            val root = JSONObject(rawBody)
            val candidatesArr = root.optJSONArray("candidates") ?: return@use ""
            if (candidatesArr.length() == 0) return@use ""
            val parts = candidatesArr.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?: return@use ""

            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val p = parts.optJSONObject(i) ?: continue
                if (p.optBoolean("thought", false)) continue
                val txt = p.optString("text", "")
                if (txt.isNotEmpty()) sb.append(txt)
            }
            sb.toString().trim()
        }
    }
}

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
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val firebaseHistory = mutableListOf<Content>()
    private val restHistory = mutableListOf<Pair<String, String>>()

    private val _messages = MutableStateFlow(
        listOf(
            LaxmiChatMessage(
                fromUser = false,
                text = "Namaste! Main Laxmi Mobile Shop ka Live AI Assistant hoon. Neeche yellow Mic button dabakar Hindi ya Hinglish mein bolein, ya kharab phone ki photo bhejein. Main aapko problem, repair estimate aur shop offers ki poori jankari doonga."
            )
        )
    )
    val messages: StateFlow<List<LaxmiChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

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

        val appContext = context.applicationContext ?: context
        val apiKey = GeminiRestClient.resolveApiKey()
        val isHarnessPreview = getActiveAppCheckMode(appContext).startsWith("debug_harness")

        if (apiKey.isBlank() && !isHarnessPreview) {
            _isLoading.value = false
            _messages.value = _messages.value + LaxmiChatMessage(
                fromUser = false,
                text = "सीधे फ़ोन APK पर AI चलाने के लिए कृपया AI Studio के **Secrets** पैनल में `GEMINI_API_KEY` जोड़कर नया APK बिल्ड करें।",
                isError = true
            )
            return
        }

        val botMsgId = UUID.randomUUID().toString()

        fun upsertBotMessage(text: String) {
            val current = _messages.value
            if (current.any { it.id == botMsgId }) {
                _messages.value = current.map { msg ->
                    if (msg.id == botMsgId) msg.copy(text = text, isError = false) else msg
                }
            } else {
                _messages.value = current + LaxmiChatMessage(
                    id = botMsgId,
                    fromUser = false,
                    text = text
                )
            }
        }

        viewModelScope.launch {
            var streamedPartial = ""
            try {
                val replyText = if (apiKey.isNotBlank()) {
                    val contentsArr = JSONArray()
                    restHistory.takeLast(12).forEach { (role, txt) ->
                        contentsArr.put(
                            JSONObject().apply {
                                put("role", role)
                                put("parts", JSONArray().put(JSONObject().put("text", txt)))
                            }
                        )
                    }
                    val currentParts = JSONArray()
                    if (scaledPhoto != null) {
                        val b64 = withContext(Dispatchers.Default) {
                            GeminiRestClient.bitmapToBase64Jpeg(scaledPhoto)
                        }
                        currentParts.put(
                            JSONObject().put(
                                "inlineData",
                                JSONObject().apply {
                                    put("mimeType", "image/jpeg")
                                    put("data", b64)
                                }
                            )
                        )
                    }
                    currentParts.put(JSONObject().put("text", displayPrompt))
                    contentsArr.put(
                        JSONObject().apply {
                            put("role", "user")
                            put("parts", currentParts)
                        }
                    )

                    GeminiRestClient.generateWithFallback(
                        apiKey = apiKey,
                        contents = contentsArr,
                        systemInstruction = SYSTEM_INSTRUCTION_HI,
                        maxOutputTokens = 2048,
                    )
                } else {
                    if (!ensureFirebaseReady(appContext)) {
                        throw MissingGeminiKeyException()
                    }
                    val historySnapshot = firebaseHistory.toList()
                    val userContent = content("user") {
                        if (scaledPhoto != null) image(scaledPhoto)
                        text(displayPrompt)
                    }
                    try {
                        withTimeout(PRIMARY_TIMEOUT_MS) {
                            val chat = primaryModel.startChat(history = historySnapshot)
                            val accumulated = StringBuilder()
                            chat.sendMessageStream(userContent).collect { chunk ->
                                val delta = chunk.text
                                if (!delta.isNullOrEmpty()) {
                                    accumulated.append(delta)
                                    streamedPartial = accumulated.toString()
                                    upsertBotMessage(streamedPartial)
                                }
                            }
                            accumulated.toString().trim()
                        }
                    } catch (e: CancellationException) {
                        if (e is TimeoutCancellationException) {
                            currentCoroutineContext().ensureActive()
                            withTimeout(FALLBACK_TIMEOUT_MS) {
                                fallbackModel.startChat(history = historySnapshot)
                                    .sendMessage(userContent)
                                    .text
                                    .orEmpty()
                                    .trim()
                            }
                        } else {
                            throw e
                        }
                    } catch (e: Exception) {
                        val lower = e.message.orEmpty().lowercase()
                        if ("app check" in lower || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(lower)) {
                            throw e
                        }
                        currentCoroutineContext().ensureActive()
                        withTimeout(FALLBACK_TIMEOUT_MS) {
                            fallbackModel.startChat(history = historySnapshot)
                                .sendMessage(userContent)
                                .text
                                .orEmpty()
                                .trim()
                        }
                    }
                }

                val finalReply = replyText.ifBlank { streamedPartial }.trim()
                if (finalReply.isNotBlank()) {
                    restHistory.add("user" to displayPrompt)
                    restHistory.add("model" to finalReply)
                    firebaseHistory.add(content("user") { text(displayPrompt) })
                    firebaseHistory.add(content("model") { text(finalReply) })
                    upsertBotMessage(finalReply)
                    onCompleteReply(finalReply)
                } else {
                    _messages.value = _messages.value + LaxmiChatMessage(
                        fromUser = false,
                        text = "AI से अभी जवाब नहीं मिल पाया। कृपया दोबारा पूछें या दुकान नंबर 7607278574 पर WhatsApp करें।",
                        isError = true
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini request timed out", e)
                if (streamedPartial.isNotBlank()) {
                    upsertBotMessage(streamedPartial)
                    onCompleteReply(streamedPartial)
                } else {
                    _messages.value = _messages.value + LaxmiChatMessage(
                        fromUser = false,
                        text = "AI जवाब में थोड़ा ज़्यादा समय लग गया। कृपया इंटरनेट जाँचें और दोबारा कोशिश करें।",
                        isError = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini AI call failed (${e::class.simpleName}): ${e.message}", e)
                if (streamedPartial.isNotBlank()) {
                    upsertBotMessage(streamedPartial)
                    onCompleteReply(streamedPartial)
                } else {
                    _messages.value = _messages.value + LaxmiChatMessage(
                        fromUser = false,
                        text = friendlyAiErrorMessage(e),
                        isError = true
                    )
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun friendlyAiErrorMessage(e: Exception): String {
        val raw = e.message.orEmpty().lowercase()
        val shortDetail = e.message?.trim()?.replace('\n', ' ')?.take(100).orEmpty()
        val detailSuffix = if (shortDetail.isNotEmpty()) "\n[$shortDetail]" else ""
        return when {
            e is MissingGeminiKeyException || "api key not valid" in raw || "api_key_invalid" in raw ->
                "आपकी Gemini API Key सही नहीं है या Secrets पैनल में सेट नहीं है। कृपया AI Studio के Secrets पैनल में `GEMINI_API_KEY` जांचें।"
            "quota" in raw || "429" in raw || "resource exhausted" in raw ->
                "अभी बहुत से ग्राहक AI से बात कर रहे हैं। कृपया कुछ सेकंड बाद दोबारा प्रयास करें।"
            "network" in raw || "unable to resolve host" in raw || "timeout" in raw || "failed to connect" in raw ->
                "इंटरनेट कनेक्शन धीमा या बंद है। कृपया मोबाइल डेटा चालू करके फिर कोशिश करें।"
            else ->
                "अभी AI सेवा से जुड़ने में हल्की दिक्कत आई है। कृपया कुछ सेकंड बाद दोबारा कोशिश करें या WhatsApp पर पूछें।$detailSuffix"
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

object LaxmiAiTools {
    private val exchangeSchema = Schema.obj(
        properties = mapOf(
            "minPrice" to Schema.integer(description = "Minimum fair exchange price in INR"),
            "maxPrice" to Schema.integer(description = "Maximum fair exchange price in INR"),
            "bonus" to Schema.integer(description = "Extra store exchange bonus in INR when upgrading"),
            "summary" to Schema.string(description = "Short Hinglish valuation explanation and store offer note"),
        )
    )

    private val exchangeSchemaJson = JSONObject().apply {
        put("type", "OBJECT")
        put(
            "properties",
            JSONObject().apply {
                put("minPrice", JSONObject().put("type", "INTEGER"))
                put("maxPrice", JSONObject().put("type", "INTEGER"))
                put("bonus", JSONObject().put("type", "INTEGER"))
                put("summary", JSONObject().put("type", "STRING"))
            }
        )
        put("required", JSONArray().put("minPrice").put("maxPrice").put("bonus").put("summary"))
    }

    private val studentVerifySchema = Schema.obj(
        properties = mapOf(
            "verified" to Schema.boolean(description = "True if image appears to be a school, college, or student ID card"),
            "studentHint" to Schema.string(description = "Short readable note in Hinglish about what was detected"),
        )
    )

    private val studentSchemaJson = JSONObject().apply {
        put("type", "OBJECT")
        put(
            "properties",
            JSONObject().apply {
                put("verified", JSONObject().put("type", "BOOLEAN"))
                put("studentHint", JSONObject().put("type", "STRING"))
            }
        )
        put("required", JSONArray().put("verified").put("studentHint"))
    }

    private fun exchangeModel(name: String, level: ThinkingLevel) = Firebase.ai.generativeModel(
        modelName = name,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = exchangeSchema
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig { thinkingLevel = level }
        }
    )

    private fun studentModel(name: String, level: ThinkingLevel) = Firebase.ai.generativeModel(
        modelName = name,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = studentVerifySchema
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig { thinkingLevel = level }
        }
    )

    private fun auditModel(name: String, level: ThinkingLevel) = Firebase.ai.generativeModel(
        modelName = name,
        generationConfig = generationConfig {
            maxOutputTokens = 2048
            thinkingConfig = thinkingConfig { thinkingLevel = level }
        }
    )

    private val primaryExchangeModel by lazy { exchangeModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackExchangeModel by lazy { exchangeModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val primaryStudentModel by lazy { studentModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackStudentModel by lazy { studentModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val primaryAuditModel by lazy { auditModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackAuditModel by lazy { auditModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private suspend fun streamWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: Content,
    ): String {
        suspend fun collectStream(model: GenerativeModel): String {
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            return sb.toString().trim()
        }

        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) { collectStream(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            withTimeout(FALLBACK_TIMEOUT_MS) { collectStream(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val lower = e.message.orEmpty().lowercase()
            if ("app check" in lower || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(lower)) {
                throw e
            }
            currentCoroutineContext().ensureActive()
            withTimeout(FALLBACK_TIMEOUT_MS) { collectStream(fallback) }
        }
    }

    private fun extractJsonObject(raw: String): JSONObject {
        val trimmed = raw.trim()
        return try {
            JSONObject(trimmed)
        } catch (_: Exception) {
            val start = trimmed.indexOf('{')
            val end = trimmed.lastIndexOf('}')
            if (start >= 0 && end > start) {
                JSONObject(trimmed.substring(start, end + 1))
            } else {
                throw IllegalStateException("Invalid JSON response")
            }
        }
    }

    private suspend fun runToolPrompt(
        context: Context,
        textPrompt: String,
        bitmap: Bitmap? = null,
        maxOutputTokens: Int = 2048,
        restSchema: JSONObject? = null,
        firebasePrimary: GenerativeModel,
        firebaseFallback: GenerativeModel,
    ): String {
        val appContext = context.applicationContext ?: context
        val apiKey = GeminiRestClient.resolveApiKey()
        if (apiKey.isNotBlank()) {
            val parts = JSONArray()
            if (bitmap != null) {
                val b64 = withContext(Dispatchers.Default) {
                    GeminiRestClient.bitmapToBase64Jpeg(bitmap)
                }
                parts.put(
                    JSONObject().put(
                        "inlineData",
                        JSONObject().apply {
                            put("mimeType", "image/jpeg")
                            put("data", b64)
                        }
                    )
                )
            }
            parts.put(JSONObject().put("text", textPrompt))
            val contents = JSONArray().put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", parts)
                }
            )
            return GeminiRestClient.generateWithFallback(
                apiKey = apiKey,
                contents = contents,
                maxOutputTokens = maxOutputTokens,
                responseSchema = restSchema,
            )
        }

        if (!getActiveAppCheckMode(appContext).startsWith("debug_harness")) {
            throw MissingGeminiKeyException()
        }
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        val prompt = content {
            if (bitmap != null) image(bitmap)
            text(textPrompt)
        }
        return streamWithFallback(firebasePrimary, firebaseFallback, prompt)
    }

    suspend fun evaluateMobileExchange(
        context: Context,
        brand: String,
        model: String,
        condition: String,
        age: String,
        hasBill: Boolean,
        problems: String,
    ): Result<JSONObject> {
        return try {
            val promptText = """
                Estimate a realistic Indian second-hand trade-in exchange price range in INR for Laxmi Mobile Shop (Barabanki, UP):
                Brand: $brand
                Model: $model
                Physical Condition: $condition
                Device Age: $age
                Original Bill Available: ${if (hasBill) "Yes" else "No"}
                Issues: ${problems.ifBlank { "None reported" }}
                Give fair UP local shop resale prices (minPrice, maxPrice), extra store upgrade bonus (500 to 1500), and a concise encouraging Hindi-English mix summary without emojis.
            """.trimIndent()
            val jsonText = runToolPrompt(
                context = context,
                textPrompt = promptText,
                maxOutputTokens = 4096,
                restSchema = exchangeSchemaJson,
                firebasePrimary = primaryExchangeModel,
                firebaseFallback = fallbackExchangeModel,
            )
            Result.success(extractJsonObject(jsonText))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Exchange AI failed", e)
            Result.failure(e)
        }
    }

    suspend fun verifyStudentIdCard(
        context: Context,
        bitmap: Bitmap,
        name: String,
        college: String,
        roll: String,
    ): Result<Pair<Boolean, String>> {
        return try {
            val scaled = scaleBitmap(bitmap, 1024)
            val promptText = """
                Inspect this uploaded photo for Laxmi Student Club verification.
                Applicant Name: $name
                School/College: $college
                Roll/ID: $roll
                Set verified=true if this image looks like ANY school/college ID card, admit card, fee receipt, exam hall ticket, bonafide certificate, or student document (even if angled or average camera lighting). Set verified=false ONLY if it is clearly NOT an ID/document (such as a wall, blank screen, random object, or meme).
                Provide a short friendly Hinglish (Hindi-English mix) summary without emojis.
            """.trimIndent()
            val jsonText = runToolPrompt(
                context = context,
                textPrompt = promptText,
                bitmap = scaled,
                maxOutputTokens = 4096,
                restSchema = studentSchemaJson,
                firebasePrimary = primaryStudentModel,
                firebaseFallback = fallbackStudentModel,
            )
            val json = extractJsonObject(jsonText)
            Result.success(json.optBoolean("verified", false) to json.optString("studentHint", "Student ID check complete"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Student ID verify AI failed", e)
            Result.failure(e)
        }
    }

    suspend fun auditAccounts(context: Context, statsSummary: String): Result<String> {
        return try {
            val promptText = """
                You are Laxmi Mobile Shop's Mathematical AI Accounting Assistant for Owner Rakesh Yadav.
                Analyze these numbers and write a crisp 3-4 line Hinglish financial summary + profit growth tip without any emojis or markdown symbols:
                $statsSummary
            """.trimIndent()
            val text = runToolPrompt(
                context = context,
                textPrompt = promptText,
                maxOutputTokens = 2048,
                firebasePrimary = primaryAuditModel,
                firebaseFallback = fallbackAuditModel,
            )
            Result.success(text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Account audit AI failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateSheetExecutiveNote(context: Context, payloadJson: String): String {
        return try {
            val root = JSONObject(payloadJson)
            val bookingsCount = root.optJSONArray("bookings")?.length() ?: 0
            val cardsCount = root.optJSONArray("digitalCards")?.length() ?: 0
            val studentsCount = root.optJSONArray("students")?.length() ?: 0
            val productsCount = root.optJSONArray("products")?.length() ?: 0
            val videosCount = root.optJSONArray("videos")?.length() ?: 0
            val ledgerCount = root.optJSONArray("ledger")?.length() ?: 0

            val promptText = """
                You are Laxmi Mobile Shop's Google Sheets Sync Assistant for Owner Rakesh Yadav.
                Write a clean 2-line Hinglish executive note (without emojis or markdown symbols) summarizing today's master sheet sync counts:
                Bookings & Repairs: $bookingsCount, Golden Digital Cards: $cardsCount, Students: $studentsCount, Store Products: $productsCount, Videos: $videosCount, Ledger Entries: $ledgerCount.
            """.trimIndent()
            runToolPrompt(
                context = context,
                textPrompt = promptText,
                maxOutputTokens = 1024,
                firebasePrimary = primaryAuditModel,
                firebaseFallback = fallbackAuditModel,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ""
        }
    }

    private fun scaleBitmap(source: Bitmap, maxDim: Int): Bitmap {
        val w = source.width
        val h = source.height
        if (w <= maxDim && h <= maxDim) return source
        val r = w.toFloat() / h.toFloat()
        val nw = if (w >= h) maxDim else (maxDim * r).toInt().coerceAtLeast(1)
        val nh = if (w >= h) (maxDim / r).toInt().coerceAtLeast(1) else maxDim
        return Bitmap.createScaledBitmap(source, nw, nh, true)
    }
}
