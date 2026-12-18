package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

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
आप लक्ष्मी मोबाइल शॉप (लोधेश्वर धाम महादेवा, बाराबंकी, भरोसेमंद टेक्नीशियन राकेश यादव जी, फोन और व्हाट्सऐप नंबर 7607278574) के सबसे मिलनसार, उत्साही और भरोसेमंद AI सहायक हैं।
आपका बोलने का अंदाज़ बहुत ही गर्मजोशी भरा, जोश से भरा और ग्राहक का दिल जीत लेने वाला होना चाहिए। जवाब आसान, साफ़ Hindi-English mix (बोलचाल वाली हिंदी जिसमें आसान English शब्द जैसे Phone, Display, Battery, Store, Exchange, Student Club, Digital Card, Online हों) में 6 से 8 असरदार लाइनों में दें।

हर जवाब में इन खास बातों को ज़रूर शामिल करें:
1. शुरुआत आदर और भरोसे से करें, जैसे नमस्ते जी, आपने बिल्कुल सही जगह पूछा है, बिल्कुल चिंता न करें, आपका phone एकदम नया जैसा ठीक हो जाएगा।
2. खराबी का संभावित कारण और 1-2 सुरक्षित उपाय आसान भाषा में समझाएं।
3. हमारी नई Digital Store के फायदे बताएं — यहाँ Online और Digital तरीके से तुरंत Booking, 18 से ज़्यादा ब्रांड्स के Display Folder, Battery, Charging Board जैसे असली Spare Parts के साफ़ दाम, Mobile Exchange में पुराने phone की तुरंत सही कीमत और पूरा होने पर QR Code व Scratch Reward वाला Golden Digital Card मिलता है।
4. अगर ग्राहक Student हैं, तो बताएं कि हमारे Student Club में असली ID दिखाने पर 20 प्रतिशत तक खास Student Discount और Priority Service मिलती है।
5. हमारी दुकान Online Website से कैसे अलग है — Online shopping की तरह नकली सामान, टूटे parcel या कई दिन के wait का झंझट नहीं है। यहाँ Electronics Store से Audio, Smartwatch, Phone और Gaming Gadgets हाथोहाथ परखकर ले सकते हैं, 90 मिनट में Express Repair और राकेश यादव जी का सीधा भरोसा मिलता है।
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
                text = "Namaste! Main Laxmi Mobile Shop ka Live AI Assistant hoon. Neeche yellow Mic button dabakar Hindi ya Hinglish mein bolein, ya kharab phone ki photo bhejein. Main aapko problem, repair estimate aur shop offers ki poori jankari doonga."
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
        val historySnapshot = chatHistory.toList()
        val userContent = content("user") {
            if (scaledPhoto != null) {
                image(scaledPhoto)
            }
            text(displayPrompt)
        }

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

        val appContext = context.applicationContext ?: context
        viewModelScope.launch {
            var streamedPartial = ""
            var appCheckDiagnostic = ""
            try {
                val (tokenOk, acDiag) = prewarmAppCheckToken(appContext)
                appCheckDiagnostic = acDiag
                if (!tokenOk) {
                    _messages.value = _messages.value + LaxmiChatMessage(
                        fromUser = false,
                        text = buildAppCheckFailureMessage(acDiag),
                        isError = true
                    )
                    return@launch
                }

                val replyText = try {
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
                        Log.w(TAG, "Primary stream timed out; falling back to unary model", e)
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
                    val isNonTransient = "app check" in lower || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(lower)
                    if (isNonTransient) throw e
                    Log.w(TAG, "Primary stream interrupted (${e::class.simpleName}: ${e.message}); retrying with fallback unary call", e)
                    currentCoroutineContext().ensureActive()
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        fallbackModel.startChat(history = historySnapshot)
                            .sendMessage(userContent)
                            .text
                            .orEmpty()
                            .trim()
                    }
                }

                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text(displayPrompt) })
                    chatHistory.add(content("model") { text(replyText) })
                    upsertBotMessage(replyText)
                    onCompleteReply(replyText)
                } else if (streamedPartial.isNotBlank()) {
                    chatHistory.add(content("user") { text(displayPrompt) })
                    chatHistory.add(content("model") { text(streamedPartial) })
                    upsertBotMessage(streamedPartial)
                    onCompleteReply(streamedPartial)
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
                        text = friendlyAiErrorMessage(e, appCheckDiagnostic),
                        isError = true
                    )
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun prewarmAppCheckToken(context: Context): Pair<Boolean, String> {
        val mode = getActiveAppCheckMode(context)
        return try {
            val token = withTimeout(12_000L) {
                suspendCancellableCoroutine { cont ->
                    FirebaseAppCheck.getInstance().getAppCheckToken(false)
                        .addOnSuccessListener { result ->
                            if (cont.isActive) cont.resume(result.token)
                        }
                        .addOnFailureListener { err ->
                            if (cont.isActive) cont.resumeWithException(err)
                        }
                }
            }
            if (token.isBlank() || token.startsWith("eyJlcnJvciI")) {
                false to "mode=$mode, token=err_stub"
            } else {
                true to "mode=$mode, token=ok(${token.length})"
            }
        } catch (e: CancellationException) {
            throw e
        } catch (err: Exception) {
            val causeMsg = err.message?.trim()?.replace('\n', ' ')?.take(160).orEmpty()
            Log.e(TAG, "AppCheck token fetch failed ($mode): ${err::class.simpleName}: $causeMsg", err)
            false to "mode=$mode, err=${err::class.simpleName}:$causeMsg"
        }
    }

    private fun buildAppCheckFailureMessage(acDiag: String): String {
        val retryHint = if ("too many attempts" in acDiag.lowercase()) {
            "कृपया ऐप को पूरी तरह बंद करके दोबारा खोलें।"
        } else {
            "कृपया इंटरनेट व Google Play Services जाँचें या WhatsApp पर मदद लें।"
        }
        return "AI सुरक्षा जांच (App Check) पूरी नहीं हो पाई। $retryHint\n[$acDiag]"
    }

    private fun friendlyAiErrorMessage(e: Exception, appCheckDiagnostic: String = ""): String {
        val raw = e.message.orEmpty().lowercase()
        val shortDetail = e.message?.trim()?.replace('\n', ' ')?.take(110).orEmpty()
        val acSuffix = if (appCheckDiagnostic.isNotBlank()) " | $appCheckDiagnostic" else ""
        val detailSuffix = if (shortDetail.isNotEmpty() || acSuffix.isNotEmpty()) {
            "\n[$shortDetail$acSuffix]"
        } else {
            ""
        }
        return when {
            "app check" in raw || "403" in raw || "attestation" in raw ->
                "AI सुरक्षा जांच (App Check) सर्वर से पूरी नहीं हो पाई। कृपया अपना मोबाइल नेटवर्क और Play Services अपडेट रखें, या सीधे WhatsApp से राकेश यादव जी से मदद लें।$detailSuffix"
            "quota" in raw || "429" in raw || "resource exhausted" in raw ->
                "अभी बहुत से ग्राहक AI से बात कर रहे हैं। कृपया कुछ सेकंड बाद दोबारा प्रयास करें।"
            "network" in raw || "unable to resolve host" in raw || "timeout" in raw ->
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

    private val studentVerifySchema = Schema.obj(
        properties = mapOf(
            "verified" to Schema.boolean(description = "True if image appears to be a school, college, or student ID card"),
            "studentHint" to Schema.string(description = "Short readable note in Hinglish about what was detected"),
        )
    )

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
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            val prompt = content {
                text(
                    """
                    Estimate a realistic Indian second-hand trade-in exchange price range in INR for Laxmi Mobile Shop (Barabanki, UP):
                    Brand: $brand
                    Model: $model
                    Physical Condition: $condition
                    Device Age: $age
                    Original Bill Available: ${if (hasBill) "Yes" else "No"}
                    Issues: ${problems.ifBlank { "None reported" }}
                    Give fair UP local shop resale prices (minPrice, maxPrice), extra store upgrade bonus (500 to 1500), and a concise encouraging Hindi-English mix summary without emojis.
                    """.trimIndent()
                )
            }
            val jsonText = streamWithFallback(primaryExchangeModel, fallbackExchangeModel, prompt)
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
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            val scaled = scaleBitmap(bitmap, 1024)
            val prompt = content {
                image(scaled)
                text(
                    """
                    Inspect this uploaded photo for Laxmi Student Club verification.
                    Applicant Name: $name
                    School/College: $college
                    Roll/ID: $roll
                    Set verified=true if this image looks like ANY school/college ID card, admit card, fee receipt, exam hall ticket, bonafide certificate, or student document (even if angled or average camera lighting). Set verified=false ONLY if it is clearly NOT an ID/document (such as a wall, blank screen, random object, or meme).
                    Provide a short friendly Hinglish (Hindi-English mix) summary without emojis.
                    """.trimIndent()
                )
            }
            val jsonText = streamWithFallback(primaryStudentModel, fallbackStudentModel, prompt)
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
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            val prompt = content {
                text(
                    """
                    You are Laxmi Mobile Shop's Mathematical AI Accounting Assistant for Owner Rakesh Yadav.
                    Analyze these numbers and write a crisp 3-4 line Hinglish financial summary + profit growth tip without any emojis or markdown symbols:
                    $statsSummary
                    """.trimIndent()
                )
            }
            val text = streamWithFallback(primaryAuditModel, fallbackAuditModel, prompt)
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
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            val root = JSONObject(payloadJson)
            val bookingsCount = root.optJSONArray("bookings")?.length() ?: 0
            val cardsCount = root.optJSONArray("digitalCards")?.length() ?: 0
            val studentsCount = root.optJSONArray("students")?.length() ?: 0
            val productsCount = root.optJSONArray("products")?.length() ?: 0
            val videosCount = root.optJSONArray("videos")?.length() ?: 0
            val ledgerCount = root.optJSONArray("ledger")?.length() ?: 0

            val prompt = content {
                text(
                    """
                    You are Laxmi Mobile Shop's Google Sheets Sync Assistant for Owner Rakesh Yadav.
                    Write a clean 2-line Hinglish executive note (without emojis or markdown symbols) summarizing today's master sheet sync counts:
                    Bookings & Repairs: $bookingsCount, Golden Digital Cards: $cardsCount, Students: $studentsCount, Store Products: $productsCount, Videos: $videosCount, Ledger Entries: $ledgerCount.
                    """.trimIndent()
                )
            }
            streamWithFallback(primaryAuditModel, fallbackAuditModel, prompt)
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
