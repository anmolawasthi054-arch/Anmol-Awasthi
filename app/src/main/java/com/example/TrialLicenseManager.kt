package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.ceil

private const val LICENSE_PREFS = "lms_trial_license"
private const val KEY_DEVICE_ID = "device_id"
private const val KEY_INSTALL_MS = "install_epoch_ms"
private const val KEY_EXPIRY_MS = "expiry_epoch_ms"
private const val KEY_LAST_SEEN_MS = "last_seen_epoch_ms"
private const val KEY_PLAN_NAME = "plan_name"
private const val KEY_IS_PAID = "is_paid"
private const val KEY_FORCE_LOCKED = "force_locked"
private const val KEY_CLOCK_TAMPERED = "clock_tampered"
private const val KEY_LOCK_MESSAGE = "lock_message"
private const val KEY_REMOTE_URL = "remote_license_url"
private const val KEY_SELLER_PIN_HASH = "seller_pin_hash"
private const val KEY_SELLER_SALT = "seller_code_salt"
private const val KEY_SELLER_WHATSAPP = "seller_whatsapp"
private const val KEY_MONTHLY_PRICE = "monthly_price_inr"
private const val KEY_SIX_MONTH_PRICE = "six_month_price_inr"
private const val KEY_UPI_ID = "seller_upi_id"
private const val KEY_LAST_SYNC_NOTE = "last_sync_note"
private const val KEY_AI_PROXY_URL = "secure_ai_proxy_url"
private const val KEY_REDEEMED_CODES = "redeemed_unlock_codes"
private const val KEY_BOOK_UNLOCKED = "growth_book_unlocked"
private const val KEY_BOOK_PRICE = "growth_book_price_inr"
private const val KEY_REDEEMED_BOOK_CODES = "redeemed_book_codes"
private const val KEY_REDEEMED_OWNER_CODES = "redeemed_owner_setup_codes"
private const val KEY_APK_DOWNLOAD_URL = "apk_download_url"

const val DEFAULT_TRIAL_DAYS = 10
const val DEFAULT_GROWTH_BOOK_PRICE_INR = 299
private const val DAY_MS = 24L * 60L * 60L * 1000L
private const val CLOCK_ROLLBACK_TOLERANCE_MS = 2L * 60L * 60L * 1000L
private const val UNLOCK_CODE_KEY = "LMS-ANMOL-LICENSE-2026-V1"
private const val BOOK_CODE_KEY = "LMS-ANMOL-GROWTHBOOK-2026-V1"
private const val OWNER_CODE_KEY = "LMS-ANMOL-OWNERSETUP-2026-V1"
private const val MASTER_SELLER_SALT = "lms_master_v2_9f3a7c1e"
private const val MASTER_SELLER_PIN_HASH = "20b8bb552bd5a9303b99cfdb2c9901d2c53e37172dc33d4d616116482f7d940f"
private const val MASTER_SELLER_RECOVERY_SALT = "lms_rec_v1_4ba78326"
private const val MASTER_SELLER_RECOVERY_HASH = "7413a924cda8ce29df3bcd466c03a0883d6c2e8c54fc58322dd2b70be72d238e"
private const val SHOP_OWNER_PREFS = "laxmi_prefs"
private const val KEY_OWNER_PIN_LEGACY = "owner_pin"
private const val KEY_OWNER_PIN_HASH = "owner_pin_hash"
private const val KEY_OWNER_PIN_SALT = "owner_pin_salt"

data class TrialLicenseState(
    val deviceId: String = "",
    val installEpochMs: Long = 0L,
    val expiryEpochMs: Long = 0L,
    val effectiveNowMs: Long = 0L,
    val remainingDays: Int = DEFAULT_TRIAL_DAYS,
    val isPaidPlan: Boolean = false,
    val planName: String = "10-Din Free Demo",
    val isExpired: Boolean = false,
    val isForceLocked: Boolean = false,
    val isClockTampered: Boolean = false,
    val lockMessage: String = "",
    val remoteLicenseUrl: String = "",
    val aiProxyUrl: String = "",
    val hasSellerPin: Boolean = false,
    val sellerWhatsApp: String = AppConfig.DEVELOPER_WHATSAPP_NUMBER,
    val monthlyPriceInr: Int = 499,
    val sixMonthPriceInr: Int = 2499,
    val sellerUpiId: String = AppConfig.DEFAULT_UPI_ID,
    val lastSyncNote: String = "",
    val isGrowthBookUnlocked: Boolean = false,
    val growthBookPriceInr: Int = DEFAULT_GROWTH_BOOK_PRICE_INR,
    val apkDownloadUrl: String = AppConfig.DEFAULT_APK_DOWNLOAD_URL,
) {
    val isLocked: Boolean
        get() = isForceLocked || isClockTampered || isExpired
}

object TrialLicenseManager {

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(LICENSE_PREFS, Context.MODE_PRIVATE)

    @SuppressLint("HardwareIds")
    private fun computeDeviceId(context: Context): String {
        val raw = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty().ifBlank {
            "${Build.BRAND}-${Build.MODEL}-${UUID.randomUUID()}"
        }
        val hex = sha256Hex(raw).uppercase(Locale.US)
        return "LMS-${hex.substring(0, 4)}-${hex.substring(4, 8)}"
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun ensureInitialized(context: Context): Long {
        val p = prefs(context)
        val now = System.currentTimeMillis()
        val existingInstall = p.getLong(KEY_INSTALL_MS, 0L)
        if (existingInstall == 0L) {
            val deviceId = computeDeviceId(context)
            val expiry = now + DEFAULT_TRIAL_DAYS * DAY_MS
            p.edit {
                putString(KEY_DEVICE_ID, deviceId)
                putLong(KEY_INSTALL_MS, now)
                putLong(KEY_EXPIRY_MS, expiry)
                putLong(KEY_LAST_SEEN_MS, now)
                putString(KEY_PLAN_NAME, "10-Din Free Demo")
                putBoolean(KEY_IS_PAID, false)
                putString(KEY_SELLER_SALT, UUID.randomUUID().toString().replace("-", "").take(16))
            }
            return now
        }
        val lastSeen = p.getLong(KEY_LAST_SEEN_MS, existingInstall)
        if (now + CLOCK_ROLLBACK_TOLERANCE_MS < lastSeen) {
            p.edit { putBoolean(KEY_CLOCK_TAMPERED, true) }
            return lastSeen
        }
        if (now > lastSeen) {
            p.edit { putLong(KEY_LAST_SEEN_MS, now) }
        }
        return maxOf(now, lastSeen)
    }

    fun getState(context: Context): TrialLicenseState {
        val effectiveNow = ensureInitialized(context)
        val p = prefs(context)
        val installMs = p.getLong(KEY_INSTALL_MS, effectiveNow)
        val expiryMs = p.getLong(KEY_EXPIRY_MS, effectiveNow + DEFAULT_TRIAL_DAYS * DAY_MS)
        val remainingMs = expiryMs - effectiveNow
        val remainingDays = if (remainingMs > 0L) {
            ceil(remainingMs.toDouble() / DAY_MS.toDouble()).toInt()
        } else {
            0
        }
        val isExpired = remainingMs <= 0L
        return TrialLicenseState(
            deviceId = p.getString(KEY_DEVICE_ID, "").orEmpty(),
            installEpochMs = installMs,
            expiryEpochMs = expiryMs,
            effectiveNowMs = effectiveNow,
            remainingDays = remainingDays,
            isPaidPlan = p.getBoolean(KEY_IS_PAID, false),
            planName = p.getString(KEY_PLAN_NAME, "10-Din Free Demo").orEmpty(),
            isExpired = isExpired,
            isForceLocked = p.getBoolean(KEY_FORCE_LOCKED, false),
            isClockTampered = p.getBoolean(KEY_CLOCK_TAMPERED, false),
            lockMessage = p.getString(KEY_LOCK_MESSAGE, "").orEmpty(),
            remoteLicenseUrl = p.getString(KEY_REMOTE_URL, "").orEmpty().trim().ifBlank { AppConfig.LICENSE_SERVER_URL },
            aiProxyUrl = p.getString(KEY_AI_PROXY_URL, "").orEmpty().trim().ifBlank { AppConfig.AI_PROXY_URL },
            hasSellerPin = true,
            sellerWhatsApp = p.getString(KEY_SELLER_WHATSAPP, AppConfig.DEVELOPER_WHATSAPP_NUMBER)
                .orEmpty()
                .let { saved ->
                    if (saved.isBlank() || saved == AppConfig.SHOP_WHATSAPP_NUMBER) {
                        AppConfig.DEVELOPER_WHATSAPP_NUMBER
                    } else {
                        saved
                    }
                },
            monthlyPriceInr = p.getInt(KEY_MONTHLY_PRICE, 499),
            sixMonthPriceInr = p.getInt(KEY_SIX_MONTH_PRICE, 2499),
            sellerUpiId = p.getString(KEY_UPI_ID, "").orEmpty().trim().ifBlank { AppConfig.DEFAULT_UPI_ID },
            lastSyncNote = p.getString(KEY_LAST_SYNC_NOTE, "").orEmpty(),
            isGrowthBookUnlocked = p.getBoolean(KEY_BOOK_UNLOCKED, false),
            growthBookPriceInr = p.getInt(KEY_BOOK_PRICE, DEFAULT_GROWTH_BOOK_PRICE_INR),
            apkDownloadUrl = p.getString(KEY_APK_DOWNLOAD_URL, "").orEmpty().trim()
                .ifBlank { AppConfig.DEFAULT_APK_DOWNLOAD_URL },
        )
    }

    suspend fun syncOnlineTimeAndLicense(context: Context): TrialLicenseState =
        withContext(Dispatchers.IO) {
            val p = prefs(context)
            ensureInitialized(context)

            // 1. Check real internet time via HTTP Date header (prevents phone clock cheating)
            val serverNow = fetchNetworkEpochMs()
            if (serverNow != null && serverNow > 1_700_000_000_000L) {
                val lastSeen = p.getLong(KEY_LAST_SEEN_MS, 0L)
                p.edit {
                    putLong(KEY_LAST_SEEN_MS, maxOf(serverNow, lastSeen))
                    putBoolean(KEY_CLOCK_TAMPERED, false)
                }
            }

            // 2. If Seller configured a Remote Google Sheet / Apps Script License URL, check it
            val remoteUrl = p.getString(KEY_REMOTE_URL, "").orEmpty().trim().ifBlank { AppConfig.LICENSE_SERVER_URL }
            val deviceId = p.getString(KEY_DEVICE_ID, "").orEmpty()
            if (remoteUrl.startsWith("https://") && deviceId.isNotBlank()) {
                val sep = if (remoteUrl.contains("?")) "&" else "?"
                val fullUrl = "${remoteUrl}${sep}deviceId=${java.net.URLEncoder.encode(deviceId, "UTF-8")}"
                runCatching {
                    val conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8000
                        readTimeout = 8000
                        instanceFollowRedirects = true
                    }
                    try {
                        val code = conn.responseCode
                        if (code in 200..299) {
                            val body = conn.inputStream.bufferedReader().use { it.readText() }
                            val json = JSONObject(body)
                            val now = serverNow ?: System.currentTimeMillis()
                            p.edit {
                                if (json.has("locked")) {
                                    putBoolean(KEY_FORCE_LOCKED, json.optBoolean("locked", false))
                                } else if (json.has("active")) {
                                    putBoolean(KEY_FORCE_LOCKED, !json.optBoolean("active", true))
                                }
                                if (json.has("expiryEpochMs")) {
                                    val exp = json.optLong("expiryEpochMs", 0L)
                                    if (exp > 1_700_000_000_000L) {
                                        putLong(KEY_EXPIRY_MS, exp)
                                        if (exp > now) putBoolean(KEY_IS_PAID, true)
                                    }
                                }
                                if (json.has("planName")) {
                                    val pn = json.optString("planName", "").trim()
                                    if (pn.isNotEmpty()) putString(KEY_PLAN_NAME, pn)
                                }
                                if (json.has("message")) {
                                    putString(KEY_LOCK_MESSAGE, json.optString("message", "").trim())
                                }
                                if (json.has("monthlyPrice")) {
                                    val mp = json.optInt("monthlyPrice", 0)
                                    if (mp > 0) putInt(KEY_MONTHLY_PRICE, mp)
                                }
                                if (json.has("sixMonthPrice")) {
                                    val sp = json.optInt("sixMonthPrice", 0)
                                    if (sp > 0) putInt(KEY_SIX_MONTH_PRICE, sp)
                                }
                                if (json.has("aiProxyUrl")) {
                                    val ap = json.optString("aiProxyUrl", "").trim()
                                    if (ap.startsWith("https://")) putString(KEY_AI_PROXY_URL, ap)
                                }
                                if (json.has("upiId")) {
                                    val upi = json.optString("upiId", "").trim()
                                    if (upi.isNotBlank()) putString(KEY_UPI_ID, upi)
                                }
                                if (json.has("growthBookUnlocked")) {
                                    putBoolean(KEY_BOOK_UNLOCKED, json.optBoolean("growthBookUnlocked", false))
                                }
                                if (json.has("growthBookPrice")) {
                                    val bp = json.optInt("growthBookPrice", 0)
                                    if (bp > 0) putInt(KEY_BOOK_PRICE, bp)
                                }
                                putString(KEY_LAST_SYNC_NOTE, "Online check OK • ${formatDateTime(now)}")
                            }
                        } else {
                            p.edit { putString(KEY_LAST_SYNC_NOTE, "Server HTTP $code") }
                        }
                    } finally {
                        conn.disconnect()
                    }
                }.onFailure { err ->
                    p.edit { putString(KEY_LAST_SYNC_NOTE, "Offline (${err.localizedMessage?.take(36) ?: "no net"})") }
                }
            } else if (serverNow != null) {
                p.edit { putString(KEY_LAST_SYNC_NOTE, "Real time verified • ${formatDateTime(serverNow)}") }
            }

            getState(context)
        }

    private fun fetchNetworkEpochMs(): Long? {
        val urls = listOf(
            "https://anmolawasthi054-arch.github.io/Anmol-Awasthi/",
            "https://www.google.com/generate_204",
        )
        for (target in urls) {
            val dateMs = runCatching {
                val conn = (URL(target).openConnection() as HttpURLConnection).apply {
                    requestMethod = "HEAD"
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                try {
                    val d = conn.date
                    if (d > 1_700_000_000_000L) d else null
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
            if (dateMs != null) return dateMs
        }
        return null
    }

    fun setSellerPin(context: Context, pin: String): Boolean {
        // Seller Panel is permanently locked with the Master Seller PIN hash so new phones cannot override it.
        return false
    }

    fun verifySellerPin(context: Context, pin: String): Boolean {
        val clean = pin.filter { it.isDigit() }
        if (clean.length < 4) return false
        return sha256Hex("$MASTER_SELLER_SALT:$clean") == MASTER_SELLER_PIN_HASH
    }

    fun verifySellerRecoveryCode(context: Context, code: String): Boolean {
        val clean = code.trim()
        if (clean.length < 6) return false
        return sha256Hex("$MASTER_SELLER_RECOVERY_SALT:$clean") == MASTER_SELLER_RECOVERY_HASH
    }

    fun setShopOwnerPin(context: Context, newPin: String): Boolean {
        val clean = newPin.filter { it.isDigit() }.take(6)
        if (clean.length < 4) return false
        val salt = UUID.randomUUID().toString().replace("-", "").take(16)
        val hash = sha256Hex("$salt:$clean")
        context.applicationContext.getSharedPreferences(SHOP_OWNER_PREFS, Context.MODE_PRIVATE).edit {
            putString(KEY_OWNER_PIN_SALT, salt)
            putString(KEY_OWNER_PIN_HASH, hash)
            remove(KEY_OWNER_PIN_LEGACY)
        }
        return true
    }

    fun hasCustomShopOwnerPin(context: Context): Boolean {
        val sp = context.applicationContext.getSharedPreferences(SHOP_OWNER_PREFS, Context.MODE_PRIVATE)
        return !sp.getString(KEY_OWNER_PIN_HASH, "").isNullOrBlank() ||
            !sp.getString(KEY_OWNER_PIN_LEGACY, "").isNullOrBlank()
    }

    fun verifyOwnerAccessPin(context: Context, pin: String): Boolean {
        val clean = pin.filter { it.isDigit() }
        if (clean.length < 4) return false

        // Zero-Access Privacy: ONLY the shop owner's own private PIN can open their Owner Panel.
        // Seller's Master PIN cannot spy on or open a client's private dashboard.
        val sp = context.applicationContext.getSharedPreferences(SHOP_OWNER_PREFS, Context.MODE_PRIVATE)
        val savedHash = sp.getString(KEY_OWNER_PIN_HASH, "").orEmpty()
        val savedSalt = sp.getString(KEY_OWNER_PIN_SALT, "").orEmpty()
        if (savedHash.isNotBlank() && savedSalt.isNotBlank()) {
            return sha256Hex("$savedSalt:$clean") == savedHash
        }
        // One-time seamless migration if a legacy plaintext owner_pin already exists on device
        val legacy = sp.getString(KEY_OWNER_PIN_LEGACY, "").orEmpty().trim()
        if (legacy.length >= 4 && clean == legacy) {
            setShopOwnerPin(context, legacy)
            return true
        }
        return false
    }

    private fun computeOwnerSetupSignature(deviceId: String, dateTag: String): String =
        sha256Hex("$OWNER_CODE_KEY|${deviceId.trim().uppercase(Locale.US)}|$dateTag")
            .take(6)
            .uppercase(Locale.US)

    fun generateOwnerSetupCode(targetDeviceId: String): String {
        val cleanId = targetDeviceId.trim().uppercase(Locale.US)
        val dateTag = currentDateTag()
        val sig = computeOwnerSetupSignature(cleanId, dateTag)
        return "OWNSET-$dateTag-$sig"
    }

    fun redeemOwnerSetupCodeAndSetPin(
        context: Context,
        rawCode: String,
        newPin: String,
    ): Result<String> {
        val cleanCode = rawCode.trim().uppercase(Locale.US)
        val cleanPin = newPin.filter { it.isDigit() }.take(6)
        if (cleanPin.length < 4) {
            return Result.failure(IllegalArgumentException("कृपया 4 से 6 अंकों का अपना नया गुप्त Owner PIN डालें।"))
        }
        val p = prefs(context)
        val redeemed = p.getStringSet(KEY_REDEEMED_OWNER_CODES, emptySet()).orEmpty().toMutableSet()
        if (cleanCode in redeemed) {
            return Result.failure(IllegalArgumentException("यह 1-Time Owner Code पहले ही उपयोग हो चुका है! Seller से नया कोड मंगवाएं।"))
        }
        val parts = cleanCode.split("-")
        if (parts.size != 3 || parts[0] != "OWNSET") {
            return Result.failure(IllegalArgumentException("गलत कोड फॉर्मेट! सही फॉर्मेट: OWNSET-261223-XXXXXX"))
        }
        val dateTag = parts[1]
        if (dateTag.length != 6 || dateTag.any { !it.isDigit() }) {
            return Result.failure(IllegalArgumentException("गलत कोड फॉर्मेट! सही फॉर्मेट: OWNSET-261223-XXXXXX"))
        }
        val state = getState(context)
        val expectedSig = computeOwnerSetupSignature(state.deviceId, dateTag)
        if (parts[2] != expectedSig) {
            return Result.failure(IllegalArgumentException("यह कोड इस Device ID (${state.deviceId}) के लिए मान्य नहीं है।"))
        }
        if (!setShopOwnerPin(context, cleanPin)) {
            return Result.failure(IllegalArgumentException("PIN सेव नहीं हो पाया — 4 से 6 अंक डालें।"))
        }
        redeemed.add(cleanCode)
        p.edit { putStringSet(KEY_REDEEMED_OWNER_CODES, redeemed) }
        return Result.success("आपका निजी Owner PIN सुरक्षित सेट हो गया! अब केवल आप ही अपना डैशबोर्ड खोल सकते हैं।")
    }

    fun buildOwnerSetupWhatsAppMessage(deviceId: String, code: String): String = """
        नमस्ते सर! 🙏
        आपके दुकान के **Owner Panel (डैशबोर्ड)** को पूरी प्राइवेसी के साथ चालू / रीसेट करने का **1-Time Setup Code** नीचे दिया गया है:

        Device ID: ${deviceId.trim().uppercase(Locale.US)}
        1-Time Owner Setup Code: $code

        कैसे चालू करें:
        1) ऐप में Owner Panel (दुकानदार लॉगिन) खोलें।
        2) ऊपर वाला 1-Time Code डालें और **अपना खुद का नया गुप्त 4–6 अंकों का PIN** सेट करें।
        3) बस हो गया! यह कोड 1 बार लगते ही बंद हो जाएगा।

        🔒 100% प्राइवेसी गारंटी: आपका बनाया हुआ PIN आपके फोन में एन्क्रिप्टेड रहता है — आम ग्राहक या Seller/Developer भी आपका Owner Panel और हिसाब-किताब नहीं खोल सकते।

        धन्यवाद! — ${AppConfig.DEVELOPER_NAME} (${AppConfig.DEVELOPER_PHONE})
    """.trimIndent()

    private fun currentDateTag(): String =
        SimpleDateFormat("yyMMdd", Locale.US).format(Date())

    private fun computeCrossPhoneSignature(deviceId: String, days: Int, dateTag: String): String =
        sha256Hex("$UNLOCK_CODE_KEY|${deviceId.trim().uppercase(Locale.US)}|$days|$dateTag")
            .take(6)
            .uppercase(Locale.US)

    fun generateUnlockCodeForDevice(context: Context, targetDeviceId: String, days: Int): String {
        val cleanId = targetDeviceId.trim().uppercase(Locale.US)
        val dateTag = currentDateTag()
        val sig = computeCrossPhoneSignature(cleanId, days, dateTag)
        return "UNLOCK-$days-$dateTag-$sig"
    }

    fun redeemUnlockCode(context: Context, rawCode: String): Result<String> {
        val clean = rawCode.trim().uppercase(Locale.US)
        val p = prefs(context)
        val redeemed = p.getStringSet(KEY_REDEEMED_CODES, emptySet()).orEmpty().toMutableSet()
        if (clean in redeemed) {
            return Result.failure(IllegalArgumentException("Ye Unlock Code pehle hi use ho chuka hai! Naya code mangwayein."))
        }

        val parts = clean.split("-")
        val state = getState(context)

        val validDays: Int = when {
            parts.size == 4 && parts[0] == "UNLOCK" -> {
                val days = parts[1].toIntOrNull()
                    ?: return Result.failure(IllegalArgumentException("Code mein din galat hain."))
                if (days !in 1..3650) {
                    return Result.failure(IllegalArgumentException("Code mein din galat hain."))
                }
                val dateTag = parts[2]
                if (dateTag.length != 6 || dateTag.any { !it.isDigit() }) {
                    return Result.failure(IllegalArgumentException("Galat code format! Example: UNLOCK-30-261220-XXXXXX"))
                }
                val expectedSig = computeCrossPhoneSignature(state.deviceId, days, dateTag)
                if (parts[3] != expectedSig) {
                    return Result.failure(IllegalArgumentException("Ye Unlock Code is Device ID (${state.deviceId}) ke liye valid nahi hai."))
                }
                days
            }
            else -> return Result.failure(
                IllegalArgumentException("Galat code format! Sahi format: UNLOCK-30-261220-XXXXXX")
            )
        }

        redeemed.add(clean)
        p.edit { putStringSet(KEY_REDEEMED_CODES, redeemed) }

        extendByDays(
            context,
            validDays,
            when {
                validDays >= 360 -> "1-Year Plan"
                validDays >= 180 -> "6-Monthly Plan"
                validDays >= 28 -> "Monthly Plan"
                else -> "$validDays-Din Plan"
            }
        )
        return Result.success("App $validDays din ke liye unlock ho gaya hai!")
    }

    fun buildUnlockCodeWhatsAppMessage(deviceId: String, code: String, days: Int): String = """
        Namaste Sir! 🙏
        Payment receive ho gayi hai. Aapka app unlock karne ka code neeche diya gaya hai:

        Device ID: ${deviceId.trim().uppercase(Locale.US)}
        Plan Validity: +$days Din
        Unlock Code: $code

        Kaise Unlock Karein:
        1) App ke Lock Screen par "Unlock Code मिला है? यहाँ डालें" box mein ye code paste karein.
        2) "ऐप तुरंत Unlock करें" button dabayein.
        (Ye code sirf aapke is Device ID par 1 baar kaam karega.)

        Thank you! — ${AppConfig.DEVELOPER_NAME} (${AppConfig.DEVELOPER_PHONE})
    """.trimIndent()

    private fun computeBookCodeSignature(deviceId: String, dateTag: String): String =
        sha256Hex("$BOOK_CODE_KEY|${deviceId.trim().uppercase(Locale.US)}|$dateTag")
            .take(6)
            .uppercase(Locale.US)

    fun generateBookUnlockCode(targetDeviceId: String): String {
        val cleanId = targetDeviceId.trim().uppercase(Locale.US)
        val dateTag = currentDateTag()
        val sig = computeBookCodeSignature(cleanId, dateTag)
        return "BOOK-$dateTag-$sig"
    }

    fun redeemBookUnlockCode(context: Context, rawCode: String): Result<String> {
        val clean = rawCode.trim().uppercase(Locale.US)
        val p = prefs(context)
        val redeemed = p.getStringSet(KEY_REDEEMED_BOOK_CODES, emptySet()).orEmpty().toMutableSet()
        if (clean in redeemed) {
            return Result.failure(IllegalArgumentException("Ye Book Code pehle hi use ho chuka hai!"))
        }
        val parts = clean.split("-")
        if (parts.size != 3 || parts[0] != "BOOK") {
            return Result.failure(IllegalArgumentException("Galat Book Code format! Sahi format: BOOK-261220-XXXXXX"))
        }
        val dateTag = parts[1]
        if (dateTag.length != 6 || dateTag.any { !it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Galat Book Code format! Sahi format: BOOK-261220-XXXXXX"))
        }
        val state = getState(context)
        val expectedSig = computeBookCodeSignature(state.deviceId, dateTag)
        if (parts[2] != expectedSig) {
            return Result.failure(IllegalArgumentException("Ye Book Code is Device ID (${state.deviceId}) ke liye valid nahi hai."))
        }
        redeemed.add(clean)
        p.edit {
            putStringSet(KEY_REDEEMED_BOOK_CODES, redeemed)
            putBoolean(KEY_BOOK_UNLOCKED, true)
        }
        return Result.success("Growth Hacking & Ads Book unlock ho gayi hai! Ab aap ise kabhi bhi padh sakte hain.")
    }

    fun setGrowthBookUnlocked(context: Context, unlocked: Boolean): TrialLicenseState {
        prefs(context).edit { putBoolean(KEY_BOOK_UNLOCKED, unlocked) }
        return getState(context)
    }

    fun saveGrowthBookPrice(context: Context, priceInr: Int): TrialLicenseState {
        prefs(context).edit { putInt(KEY_BOOK_PRICE, priceInr.coerceAtLeast(1)) }
        return getState(context)
    }

    fun buildBookUnlockWhatsAppMessage(deviceId: String, code: String): String = """
        Namaste Sir! 🙏
        "Growth Hacking & Ads Management (Hindi + English Guide)" book ka payment receive ho gaya hai.

        Device ID: ${deviceId.trim().uppercase(Locale.US)}
        Book Unlock Code: $code

        Kaise Kholein:
        1) App mein Owner Board -> Book section kholein.
        2) Paid Book card par tap karein aur ye Code daalkar "Book Unlock Karein" dabayein.
        (Ye code sirf aapke is Device ID par 1 baar kaam karega.)

        Thank you! — ${AppConfig.DEVELOPER_NAME} (${AppConfig.DEVELOPER_PHONE})
    """.trimIndent()

    fun extendByDays(context: Context, days: Int, label: String): TrialLicenseState {
        val state = getState(context)
        val base = maxOf(state.effectiveNowMs, state.expiryEpochMs)
        val newExpiry = base + days * DAY_MS
        prefs(context).edit {
            putLong(KEY_EXPIRY_MS, newExpiry)
            putBoolean(KEY_IS_PAID, days >= 28 || state.isPaidPlan)
            putBoolean(KEY_FORCE_LOCKED, false)
            putBoolean(KEY_CLOCK_TAMPERED, false)
            putString(KEY_PLAN_NAME, label)
            putString(KEY_LOCK_MESSAGE, "")
        }
        return getState(context)
    }

    fun setForceLocked(context: Context, locked: Boolean, message: String = ""): TrialLicenseState {
        prefs(context).edit {
            putBoolean(KEY_FORCE_LOCKED, locked)
            if (message.isNotBlank() || !locked) {
                putString(KEY_LOCK_MESSAGE, message)
            }
        }
        return getState(context)
    }

    fun resetTenDayTrial(context: Context): TrialLicenseState {
        val now = System.currentTimeMillis()
        prefs(context).edit {
            putLong(KEY_INSTALL_MS, now)
            putLong(KEY_EXPIRY_MS, now + DEFAULT_TRIAL_DAYS * DAY_MS)
            putLong(KEY_LAST_SEEN_MS, now)
            putBoolean(KEY_IS_PAID, false)
            putBoolean(KEY_FORCE_LOCKED, false)
            putBoolean(KEY_CLOCK_TAMPERED, false)
            putString(KEY_PLAN_NAME, "10-Din Free Demo")
            putString(KEY_LOCK_MESSAGE, "")
        }
        return getState(context)
    }

    fun getAiProxyUrl(context: Context): String =
        prefs(context).getString(KEY_AI_PROXY_URL, "").orEmpty().trim().ifBlank { AppConfig.AI_PROXY_URL }

    fun saveSellerConfig(
        context: Context,
        remoteUrl: String,
        aiProxyUrl: String,
        whatsAppDigits: String,
        monthlyPrice: Int,
        sixMonthPrice: Int,
        upiId: String,
        apkDownloadUrl: String = "",
    ): TrialLicenseState {
        val digits = whatsAppDigits.filter { it.isDigit() }
            .let { if (it.length == 10) "91$it" else it }
            .ifBlank { AppConfig.DEVELOPER_WHATSAPP_NUMBER }
        prefs(context).edit {
            putString(KEY_REMOTE_URL, remoteUrl.trim())
            putString(KEY_AI_PROXY_URL, aiProxyUrl.trim())
            putString(KEY_SELLER_WHATSAPP, digits)
            putInt(KEY_MONTHLY_PRICE, monthlyPrice.coerceAtLeast(1))
            putInt(KEY_SIX_MONTH_PRICE, sixMonthPrice.coerceAtLeast(1))
            putString(KEY_UPI_ID, upiId.trim())
            putString(KEY_APK_DOWNLOAD_URL, apkDownloadUrl.trim())
        }
        return getState(context)
    }

    fun formatDate(epochMs: Long): String {
        if (epochMs <= 0L) return "-"
        return SimpleDateFormat("dd MMM yyyy", Locale("en", "IN")).format(Date(epochMs))
    }

    fun formatDateTime(epochMs: Long): String {
        if (epochMs <= 0L) return "-"
        return SimpleDateFormat("dd MMM, hh:mm a", Locale("en", "IN")).format(Date(epochMs))
    }

    fun buildSalesDemoPitch(state: TrialLicenseState): String {
        val apkBlock = if (state.apkDownloadUrl.isNotBlank()) {
            "\n        📥 Direct Android APK Download:\n        ${state.apkDownloadUrl}\n"
        } else {
            ""
        }
        return """
        Namaste Sir! 🙏
        Apni Mobile / Electronics Shop ke liye apna khud ka Branded App + Website banwayein (10 Din Bilkul FREE Trial ke saath!).

        ✅ Live Demo Link:
        ${AppConfig.PUBLIC_APP_URL}

        📝 Online Booking / Demo Registration Page:
        ${AppConfig.BOOKING_PAGE_URL}
$apkBlock
        📍 Live Proof / Reference Shop (Google Maps):
        Laxmi Mobile Shop — Lodheshwar Dham Mahadeva, Barabanki
        (Search: "Laxmi Mobile Shop Mahadeva Barabanki" on Google Maps)

        🚀 App ke Main Features (App mein apni dukan ka Naam, Logo, Number & Rang badalkar turant check karein):
        • 18 Mobile Brands + 15 Spare Parts saaf rates & labor ke saath Repair Booking
        • Branded Electronics Store + 0% Interest Finance & Fast Pickup Alerts
        • Old Phone Exchange AI Estimator + Student Club (20% Off) + QR Scratch Digital Card
        • Live Voice/Photo AI Assistant (Hindi + English)
        • Owner Control Panel (Bookings, Stock, Ledger, PDF Locker, Google Sheet Backup)
        • Scannable Shop App QR Poster (print karke dukan par lagayein)

        🔒 100% Private Zero-Access Owner Security (Koi Shak Nahi!):
        • App install karne ke baad apna **Device ID** WhatsApp par bhejein — hum aapko ek **1-Time Owner Setup Code** denge.
        • Us code se aap **apna gupt Owner PIN khud banayenge** — wo code turant expire ho jayega.
        • Aapke grahak ya **hum (Seller/Developer) bhi aapka Owner Panel aur hisaab-kitaab nahi khol sakte!**
        • Agar aap kabhi PIN bhool jayein, to naya 1-Time Reset Code mangwa kar PIN badal sakte hain.

        🎁 10 Din FREE Trial & Plans (Apna Plan Batayein):
        • Monthly Plan: ₹${state.monthlyPriceInr} / mahina (30 din)
        • 6-Monthly Plan: ₹${state.sixMonthPriceInr} / 6 mahine (180 din — Best Saving!)

        Agar aapko app pasand aaye to confirmation ke liye bas reply mein bhejein:
        1) Shop Name  2) Owner Name  3) WhatsApp Number
        4) City / Google Maps Link  5) Plan (Monthly ya 6-Monthly)
        6) Owner Panel chalu karne ke liye apna Device ID
        Developer Contact: ${AppConfig.DEVELOPER_NAME} (${AppConfig.DEVELOPER_PHONE})
        """.trimIndent()
    }

    fun buildClientDeliveryNotice(state: TrialLicenseState): String = """
        📄 OFFICIAL APP DELIVERY & SUPPORT NOTICE

        Thank you for choosing our Smart Shop App! Aapka branded App + Web Link taiyaar hai.

        1️⃣ Hum aage aapki kis prakar help karenge (Included Support):
        • Dukan ke Naam, Logo, Phone, Address & Rates ki setup help
        • Chhote technical updates aur bug-fix support
        • Google Sheet Backup & QR Poster setup guidance
        • Plan renewal par turant instant app unlock support

        2️⃣ 100% Private Owner Panel (Zero-Access Privacy Guarantee):
        • Owner Panel kholne ke liye aapka **Device ID** humein WhatsApp karein — hum aapko **1-Time Setup Code** bhejenge.
        • Us code se aap **apna private Owner PIN khud set karein** (code 1 baar use hote hi band ho jayega).
        • Aapka PIN encrypted rehta hai: **na grahak aur na Seller/Developer aapka Owner Panel dekh sakte hain.**
        • PIN bhoolne par bas WhatsApp par naya 1-Time Reset Code mangwa lein.

        3️⃣ Zaroori Notice (AI Assistant & Play Store ke bare mein):
        • Agar aap app ko sirf direct APK ke zariye chalate hain, to Google suraksha (App Check) ki wajah se Built-in AI Assistant ruk sakta hai.
        • Ise 100% smoothly chalane ke do surakshit raaste hain:
          (a) App ko Google Play Store par apne developer account se publish karwayein (keyless Firebase AI poori tarah chalu ho jayega), YA
          (b) Hamare Secure Server AI Proxy URL ke through connect karein (bina APK mein koi API key daale).

        4️⃣ 10-Day Free Trial & Auto-Lock Rule:
        • Shuruat ke 10 din aapke liye bilkul FREE Trial hai (saare features check karein).
        • 10 din poore hote hi agar payment nahi hua to app AUTOMATIC Soft-Lock ho jayega.
        • Aapka koi bhi data (bookings, grahak, cards, hisaab) delete NAHI hoga.
        • Monthly (₹${state.monthlyPriceInr}) ya 6-Monthly (₹${state.sixMonthPriceInr}) payment confirm hote hi app dubara turant start ho jayega.
        • Renew nahi karwane par koi zabardasti ya extra charge nahi hai.

        Device ID: ${state.deviceId}
        Online Booking Page: ${AppConfig.BOOKING_PAGE_URL}
        UPI ID: ${state.sellerUpiId}
        Developer Contact: ${AppConfig.DEVELOPER_NAME} (+${state.sellerWhatsApp})
    """.trimIndent()
}
