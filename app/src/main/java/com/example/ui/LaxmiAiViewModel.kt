package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ShopBrandingManager
import com.example.TrialLicenseManager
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
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import org.json.JSONArray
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
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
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

data class LaxmiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val fromUser: Boolean,
    val text: String,
    val photo: Bitmap? = null,
    val isError: Boolean = false,
)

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

class LaxmiAiViewModel : ViewModel() {
    private var lastSystemInstructionKey: String = ""
    private var primaryModelInstance: GenerativeModel? = null
    private var fallbackModelInstance: GenerativeModel? = null

    private fun getModels(context: Context): Pair<GenerativeModel, GenerativeModel> {
        val sysInst = ShopBrandingManager.buildAiSystemInstruction(context)
        if (primaryModelInstance == null || fallbackModelInstance == null || lastSystemInstructionKey != sysInst) {
            lastSystemInstructionKey = sysInst
            primaryModelInstance = createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW, sysInst = sysInst)
            fallbackModelInstance = createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL, sysInst = sysInst)
        }
        return primaryModelInstance!! to fallbackModelInstance!!
    }

    private fun createModel(modelName: String, level: ThinkingLevel, sysInst: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(sysInst) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val firebaseHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            LaxmiChatMessage(
                fromUser = false,
                text = "Namaste! Main Laxmi Mobile Shop ka Live AI Assistant hoon. Neeche yellow Mic button dabakar Hindi ya Hinglish mein bolein, ya kharab phone ki photo bhejein. Main aapko problem, repair estimate aur shop offers ki poori jankari doonga."
            )
        )
    )
    val messages: StateFlow<List<LaxmiChatMessage>> = _messages.asStateFlow()

    fun refreshBranding(context: Context) {
        val greeting = ShopBrandingManager.buildWelcomeGreeting(context)
        val current = _messages.value
        if (current.isNotEmpty() && !current.first().fromUser) {
            val updatedFirst = current.first().copy(text = greeting)
            if (updatedFirst.text != current.first().text) {
                _messages.value = listOf(updatedFirst) + current.drop(1)
            }
        }
        // Reset cached models so next prompt immediately uses updated shop branding
        lastSystemInstructionKey = ""
    }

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
        val displayPrompt = cleaned.ifEmpty {
            "कृपया इस फ़ोन की फ़ोटो देखकर बताएं कि क्या खराबी है और क्या करना चाहिए।"
        }

        _messages.value = _messages.value + LaxmiChatMessage(
            fromUser = true,
            text = displayPrompt,
            photo = scaledPhoto
        )
        _isLoading.value = true

        val appContext = context.applicationContext ?: context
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
                if (!ensureFirebaseReady(appContext)) {
                    throw IllegalStateException("Firebase AI service is not initialized.")
                }
                val historySnapshot = firebaseHistory.toList()
                val userContent = content("user") {
                    if (scaledPhoto != null) image(scaledPhoto)
                    text(displayPrompt)
                }

                val (activePrimary, activeFallback) = getModels(appContext)
                val replyText = try {
                    withTimeout(PRIMARY_TIMEOUT_MS) {
                        val chat = activePrimary.startChat(history = historySnapshot)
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
                } catch (e: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    Log.w(TAG, "Primary model timed out; falling back", e)
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        val chat = activeFallback.startChat(history = historySnapshot)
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
                    throw e
                } catch (e: Exception) {
                    if (!isTransientAiFailure(e)) {
                        throw e
                    }
                    Log.w(TAG, "Primary model hit transient error; falling back", e)
                    currentCoroutineContext().ensureActive()
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        val chat = activeFallback.startChat(history = historySnapshot)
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
                }

                val finalReply = replyText.ifBlank { streamedPartial }.trim()
                if (finalReply.isNotBlank()) {
                    firebaseHistory.add(content("user") { text(displayPrompt) })
                    firebaseHistory.add(content("model") { text(finalReply) })
                    upsertBotMessage(finalReply)
                    onCompleteReply(finalReply)
                } else {
                    val activePhone = ShopBrandingManager.getConfig(appContext).displayPhone
                    _messages.value = _messages.value + LaxmiChatMessage(
                        fromUser = false,
                        text = "AI से अभी जवाब नहीं मिल पाया। कृपया दोबारा पूछें या दुकान नंबर $activePhone पर WhatsApp करें।",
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
                Log.e(TAG, "Firebase AI call failed (${e::class.simpleName}): ${e.message}", e)
                if (streamedPartial.isNotBlank()) {
                    upsertBotMessage(streamedPartial)
                    onCompleteReply(streamedPartial)
                } else {
                    val proxyUrl = TrialLicenseManager.getAiProxyUrl(appContext)
                    val rawMsg = e.message.orEmpty().lowercase()
                    val isOfflineNet = "unable to resolve host" in rawMsg || "no address associated" in rawMsg
                    if (!isOfflineNet && proxyUrl.startsWith("https://")) {
                        val dynamicSys = ShopBrandingManager.buildAiSystemInstruction(appContext)
                        val proxyReply = callSecureAiProxy(proxyUrl, displayPrompt, dynamicSys)
                        if (!proxyReply.isNullOrBlank()) {
                            firebaseHistory.add(content("user") { text(displayPrompt) })
                            firebaseHistory.add(content("model") { text(proxyReply) })
                            upsertBotMessage(proxyReply)
                            onCompleteReply(proxyReply)
                        } else {
                            _messages.value = _messages.value + LaxmiChatMessage(
                                fromUser = false,
                                text = friendlyAiErrorMessage(e, ShopBrandingManager.getConfig(appContext).displayPhone),
                                isError = true
                            )
                        }
                    } else {
                        _messages.value = _messages.value + LaxmiChatMessage(
                            fromUser = false,
                            text = friendlyAiErrorMessage(e, ShopBrandingManager.getConfig(appContext).displayPhone),
                            isError = true
                        )
                    }
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun callSecureAiProxy(proxyUrl: String, message: String, systemInstruction: String): String? =
        LaxmiAiTools.callSecureAiProxy(proxyUrl, message, systemInstruction)

    private fun friendlyAiErrorMessage(e: Exception, activePhone: String): String {
        val raw = e.message.orEmpty().lowercase()
        return when {
            "app check" in raw || "attestation" in raw || "403" in raw ->
                "AI सुरक्षा जांच पूरी नहीं हो पाई। Play Store से ऐप अपडेट करें या सीधे दुकान नंबर $activePhone पर WhatsApp करें।"
            "quota" in raw || "429" in raw || "resource exhausted" in raw ->
                "अभी बहुत से ग्राहक AI से बात कर रहे हैं। कृपया कुछ सेकंड बाद दोबारा प्रयास करें।"
            "network" in raw || "unable to resolve host" in raw || "timeout" in raw || "failed to connect" in raw ->
                "इंटरनेट कनेक्शन धीमा या बंद है। कृपया मोबाइल डेटा चालू करके फिर कोशिश करें।"
            else ->
                "अभी AI सेवा से जुड़ने में हल्की दिक्कत आई है। कृपया कुछ सेकंड बाद दोबारा कोशिश करें या $activePhone पर WhatsApp करें।"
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

    private fun exchangeChatModel(name: String, level: ThinkingLevel) = Firebase.ai.generativeModel(
        modelName = name,
        tools = listOf(Tool.googleSearch()),
        generationConfig = generationConfig {
            maxOutputTokens = 2048
            thinkingConfig = thinkingConfig { thinkingLevel = level }
        }
    )

    private val primaryExchangeModel by lazy { exchangeModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackExchangeModel by lazy { exchangeModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val primaryExchangeChatModel by lazy { exchangeChatModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackExchangeChatModel by lazy { exchangeChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val primaryStudentModel by lazy { studentModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackStudentModel by lazy { studentModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val primaryAuditModel by lazy { auditModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackAuditModel by lazy { auditModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    internal suspend fun callSecureAiProxy(
        proxyUrl: String,
        message: String,
        systemInstruction: String,
    ): String? = withContext(Dispatchers.IO) {
        if (!proxyUrl.startsWith("https://")) return@withContext null
        runCatching {
            val payload = JSONObject().apply {
                put("action", "ai_chat")
                put("message", message)
                put("systemInstruction", systemInstruction)
            }.toString()

            val postConn = (URL(proxyUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15000
                readTimeout = 30000
                instanceFollowRedirects = false
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }

            val rawBody = try {
                postConn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                val code = postConn.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val location = postConn.getHeaderField("Location").orEmpty()
                    if (location.isBlank()) return@runCatching null
                    val getConn = (URL(location).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 15000
                        readTimeout = 30000
                        instanceFollowRedirects = true
                    }
                    try {
                        if (getConn.responseCode !in 200..299) return@runCatching null
                        getConn.inputStream.bufferedReader().use { it.readText() }
                    } finally {
                        getConn.disconnect()
                    }
                } else if (code in 200..299) {
                    postConn.inputStream.bufferedReader().use { it.readText() }
                } else {
                    return@runCatching null
                }
            } finally {
                postConn.disconnect()
            }

            val json = runCatching { JSONObject(rawBody) }.getOrNull()
            val text = json?.optString("reply").orEmpty().ifBlank { json?.optString("text").orEmpty() }
            text.trim().takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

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
            Log.w(TAG, "Primary tool model timed out; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { collectStream(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary tool model hit transient error; falling back", e)
            currentCoroutineContext().ensureActive()
            withTimeout(FALLBACK_TIMEOUT_MS) { collectStream(fallback) }
        }
    }

    private suspend fun runToolPrompt(
        context: Context,
        textPrompt: String,
        bitmap: Bitmap? = null,
        firebasePrimary: GenerativeModel,
        firebaseFallback: GenerativeModel,
    ): String {
        val appContext = context.applicationContext ?: context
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
        val c = ShopBrandingManager.getConfig(context)
        val promptText = """
            You are a conservative wholesale mobile buyer for ${c.shopName} (${c.address}).
            Estimate a VERY SAFE, MINIMUM local offline shop buyback / exchange price range in INR (NOT Flipkart/Amazon retail price, leave generous shopkeeper margin for inspection, depreciation, dead-stock risk and repairs):
            Brand: $brand
            Model: $model
            Physical Condition: $condition
            Device Age: $age
            Original Bill & Box Available: ${if (hasBill) "Yes" else "No"}
            Issues: ${problems.ifBlank { "None reported" }}
            Strict rules:
            - Budget Android phones (1-2 yrs old): typically Rs 1200 to Rs 3500 max.
            - Mid-range 5G phones (1-2 yrs old): typically Rs 3500 to Rs 7500 max.
            - Flagship / older iPhones (12/13): keep minimum wholesale buyback Rs 7000 to Rs 16000 max depending on condition.
            - If cracked/issue/no bill, deduct heavily.
            - minPrice must be at least 500, and maxPrice should be only 10-20% above minPrice.
            - bonus must be strictly between 100 and 300 INR (small upgrade store bonus).
            - summary: concise Hinglish note reminding that final price is decided only after physical inspection at ${c.shopName}. No emojis.
        """.trimIndent()
        return try {
            val jsonText = runToolPrompt(
                context = context,
                textPrompt = promptText,
                firebasePrimary = primaryExchangeModel,
                firebaseFallback = fallbackExchangeModel,
            )
            Result.success(normalizeExchangeJson(JSONObject(jsonText)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Exchange AI primary failed; trying secure AI proxy fallback", e)
            val proxyText = callSecureAiProxy(
                proxyUrl = TrialLicenseManager.getAiProxyUrl(context),
                message = promptText + "\nReturn ONLY valid JSON: {\"minPrice\":2000,\"maxPrice\":2600,\"bonus\":200,\"summary\":\"...\"}",
                systemInstruction = "Return strict JSON only. No markdown fences.",
            )
            val parsed = proxyText?.let { raw ->
                val clean = raw.substringAfter("{").substringBeforeLast("}")
                runCatching { JSONObject("{$clean}") }.getOrNull()
            }
            if (parsed != null) {
                Result.success(normalizeExchangeJson(parsed))
            } else {
                Log.e(TAG, "Exchange AI failed", e)
                Result.failure(e)
            }
        }
    }

    private fun normalizeExchangeJson(raw: JSONObject): JSONObject {
        val rawMin = raw.optInt("minPrice", raw.optInt("minPriceInr", 1500)).coerceAtLeast(500)
        val rawMax = raw.optInt("maxPrice", raw.optInt("maxPriceInr", rawMin + 600)).coerceAtLeast(rawMin + 400)
        val bonus = raw.optInt("bonus", raw.optInt("bonusOfferInr", 200)).coerceIn(0, 300)
        val summary = raw.optString("summary", raw.optString("verdict", "")).trim()
        return JSONObject().apply {
            put("minPriceInr", rawMin)
            put("maxPriceInr", rawMax)
            put("bonusOfferInr", bonus)
            put("verdict", summary.ifBlank { "Ye minimum estimated shop buyback range hai — final rate live checking ke baad pakka hoga." })
            put("newPhoneTip", "Naye phone upgrade par ₹$bonus tak extra exchange bonus mil sakta hai (live inspection ke baad).")
        }
    }

    suspend fun chatExchangeMarketPrice(
        context: Context,
        brand: String,
        model: String,
        condition: String,
        age: String,
        hasBill: Boolean,
        problems: String,
        minShopPrice: Int,
        maxShopPrice: Int,
        userQuestion: String,
    ): Result<JSONObject> {
        val c = ShopBrandingManager.getConfig(context)
        val phoneTitle = "$brand $model".trim().ifBlank { "Customer Phone" }
        val systemPrompt = """
            You are ${c.shopName}'s smart Mobile Exchange Advisor (${c.address}, Phone: ${c.displayPhone}).
            When comparing exchange prices, use live Google Search results when available to check official Indian online listings and resale benchmarks (Flipkart, Amazon India, Cashify, OLX / other e-commerce sites).
            Reply in concise, clear, polite Hinglish (6 to 8 short lines max, no raw markdown tables, no hashtags or stars).
            Always cover these 3 points clearly:
            1. Flipkart / Amazon / Online price: mention new or refurbished/exchange price found in search. Clearly distinguish NEW retail price vs USED resale price! If exact current price isn't found in search, explicitly say "lagbhag anumanit range".
            2. Dusre Resale Platform (Cashify / OLX / etc.): approximate second-hand benchmark.
            3. Hamari Dukan (${c.shopName}) ka Safe Minimum Offer: Rs $minShopPrice se Rs $maxShopPrice (bina courier wait, order cancel ya fake buyer risk ke instant checking & payment; final rate physical test ke baad).
            Never promise a higher price than Rs $maxShopPrice unless the phone is flagship + mint + bill/box, and never claim fake live numbers if you don't see them in search results.
        """.trimIndent()
        val fullPrompt = """
            $systemPrompt

            Device Details:
            Phone: $phoneTitle
            Condition: $condition
            Age: $age
            Bill & Box: ${if (hasBill) "Available" else "Not Available"}
            Issues: ${problems.ifBlank { "None" }}
            Shop Minimum Safe Estimate: Rs $minShopPrice - Rs $maxShopPrice

            Customer Question: $userQuestion
        """.trimIndent()

        try {
            val appContext = context.applicationContext ?: context
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
            val response = try {
                withTimeout(PRIMARY_TIMEOUT_MS) {
                    primaryExchangeChatModel.generateContent(fullPrompt)
                }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary exchange chat model timed out; falling back", e)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    fallbackExchangeChatModel.generateContent(fullPrompt)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientAiFailure(e)) throw e
                Log.w(TAG, "Primary exchange chat model transient error; falling back", e)
                currentCoroutineContext().ensureActive()
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    fallbackExchangeChatModel.generateContent(fullPrompt)
                }
            }

            val replyText = response.text.orEmpty().trim()
            val sourcesArr = JSONArray()
            val seenUris = mutableSetOf<String>()
            val chunks = response.candidates.firstOrNull()?.groundingMetadata?.groundingChunks.orEmpty()
            for (chunk in chunks) {
                val web = chunk.web ?: continue
                val uri = web.uri.orEmpty().trim()
                if (!uri.startsWith("https://") || !seenUris.add(uri)) continue
                val title = web.title.orEmpty().ifBlank { web.domain.orEmpty().ifBlank { "Online Source" } }
                sourcesArr.put(JSONObject().apply {
                    put("title", title.take(48))
                    put("uri", uri)
                    put("domain", web.domain.orEmpty())
                })
                if (sourcesArr.length() >= 4) break
            }

            if (replyText.isNotBlank()) {
                return Result.success(
                    JSONObject().apply {
                        put("ok", true)
                        put("reply", replyText)
                        put("grounded", sourcesArr.length() > 0)
                        put("sources", sourcesArr)
                    }
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Exchange chat Firebase AI failed; falling back to secure proxy", e)
        }

        val proxyReply = callSecureAiProxy(
            proxyUrl = TrialLicenseManager.getAiProxyUrl(context),
            message = "Phone: $phoneTitle, Condition: $condition, Age: $age, Bill: ${if (hasBill) "Yes" else "No"}, Issues: $problems. Shop minimum offer: Rs $minShopPrice-Rs $maxShopPrice. User question: $userQuestion",
            systemInstruction = systemPrompt + " Clearly mention this is an estimated market range because live web search is offline.",
        )
        return if (!proxyReply.isNullOrBlank()) {
            Result.success(
                JSONObject().apply {
                    put("ok", true)
                    put("reply", proxyReply)
                    put("grounded", false)
                    put("sources", JSONArray())
                }
            )
        } else {
            Result.failure(IllegalStateException("Exchange AI chat unreachable"))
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
            val c = ShopBrandingManager.getConfig(context)
            val scaled = scaleBitmap(bitmap, MAX_IMAGE_DIM)
            val promptText = """
                Inspect this uploaded photo for ${c.shopName} Student Club verification.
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
                firebasePrimary = primaryStudentModel,
                firebaseFallback = fallbackStudentModel,
            )
            val json = JSONObject(jsonText)
            Result.success(
                json.optBoolean("verified", false) to json.optString("studentHint", "Student ID check complete")
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Student ID verify AI failed", e)
            Result.failure(e)
        }
    }

    suspend fun auditAccounts(context: Context, statsSummary: String): Result<String> {
        val c = ShopBrandingManager.getConfig(context)
        val promptText = """
            You are ${c.shopName}'s Mathematical AI Accounting Assistant for Owner ${c.ownerName}.
            Analyze these numbers and write a crisp 3-4 line Hinglish financial summary + profit growth tip without any emojis or markdown symbols:
            $statsSummary
        """.trimIndent()
        return try {
            val text = runToolPrompt(
                context = context,
                textPrompt = promptText,
                firebasePrimary = primaryAuditModel,
                firebaseFallback = fallbackAuditModel,
            )
            Result.success(text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Account audit Firebase AI failed; trying proxy", e)
            val proxyReply = callSecureAiProxy(
                proxyUrl = TrialLicenseManager.getAiProxyUrl(context),
                message = statsSummary,
                systemInstruction = "You are ${c.shopName}'s Accounting Assistant. Write a crisp 3-4 line Hinglish financial summary + profit tip without emojis or markdown.",
            )
            if (!proxyReply.isNullOrBlank()) {
                Result.success(proxyReply)
            } else {
                Log.e(TAG, "Account audit AI failed", e)
                Result.failure(e)
            }
        }
    }

    suspend fun generateSheetExecutiveNote(context: Context, payloadJson: String): String {
        val c = ShopBrandingManager.getConfig(context)
        return try {
            val root = JSONObject(payloadJson)
            val bookingsCount = root.optJSONArray("bookings")?.length() ?: 0
            val cardsCount = root.optJSONArray("digitalCards")?.length() ?: 0
            val studentsCount = root.optJSONArray("students")?.length() ?: 0
            val productsCount = root.optJSONArray("products")?.length() ?: 0
            val videosCount = root.optJSONArray("videos")?.length() ?: 0
            val ledgerCount = root.optJSONArray("ledger")?.length() ?: 0

            val summaryLine = "Bookings & Repairs: $bookingsCount, Golden Digital Cards: $cardsCount, Students: $studentsCount, Store Products: $productsCount, Videos: $videosCount, Ledger Entries: $ledgerCount."
            val promptText = """
                You are ${c.shopName}'s Google Sheets Sync Assistant for Owner ${c.ownerName}.
                Write a clean 2-line Hinglish executive note (without emojis or markdown symbols) summarizing today's master sheet sync counts:
                $summaryLine
            """.trimIndent()
            try {
                runToolPrompt(
                    context = context,
                    textPrompt = promptText,
                    firebasePrimary = primaryAuditModel,
                    firebaseFallback = fallbackAuditModel,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                callSecureAiProxy(
                    proxyUrl = TrialLicenseManager.getAiProxyUrl(context),
                    message = summaryLine,
                    systemInstruction = "Write a clean 2-line Hinglish executive note for ${c.shopName} without emojis or markdown.",
                ).orEmpty()
            }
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
