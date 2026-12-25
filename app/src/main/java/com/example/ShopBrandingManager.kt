package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.Color
import androidx.core.content.edit
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File

private const val BRANDING_PREFS = "lms_shop_branding"
private const val KEY_SHOP_NAME = "shop_name"
private const val KEY_OWNER_NAME = "owner_name"
private const val KEY_PHONE_DIGITS = "phone_digits"
private const val KEY_ADDRESS = "address"
private const val KEY_EXTRA_OFFER = "extra_offer_note"
private const val KEY_THEME_ID = "theme_id"
private const val KEY_HAS_LOGO = "has_custom_logo"
private const val LOGO_FILE_NAME = "custom_shop_logo.png"

data class ShopThemePreset(
    val id: String,
    val label: String,
    val bgDeepHex: String,
    val bgCardHex: String,
    val bgStrongHex: String,
    val accentHex: String,
    val secondaryHex: String,
    val softHex: String,
    val deepColor: Color,
    val navyColor: Color,
    val midColor: Color,
    val accentColor: Color,
    val secondaryColor: Color,
)

data class ShopBrandingConfig(
    val shopName: String = "Laxmi Mobile Shop",
    val ownerName: String = "Rakesh Yadav",
    val phoneDigits: String = "7607278574",
    val address: String = "Lodheshwar Dham Mahadeva, Barabanki",
    val extraOfferNote: String = "0% ब्याज Finance, 90 मिनट Express Repair और जल्द Pickup सुविधा",
    val themeId: String = "emerald",
    val hasCustomLogo: Boolean = false,
    val logoVersion: Long = 0L,
) {
    val isCustomShop: Boolean
        get() = shopName.trim() != "Laxmi Mobile Shop" ||
            ownerName.trim() != "Rakesh Yadav" ||
            phoneDigits.filter { it.isDigit() }.takeLast(10) != "7607278574" ||
            address.trim() != "Lodheshwar Dham Mahadeva, Barabanki" ||
            themeId != "emerald" ||
            hasCustomLogo

    val whatsappDigits: String
        get() {
            val d = phoneDigits.filter { it.isDigit() }
            return when {
                d.length == 10 -> "91$d"
                d.isNotBlank() -> d
                else -> AppConfig.SHOP_WHATSAPP_NUMBER
            }
        }

    val displayPhone: String
        get() = phoneDigits.filter { it.isDigit() }.takeLast(10).ifBlank { "7607278574" }

    val theme: ShopThemePreset
        get() = ShopBrandingManager.themePresets.firstOrNull { it.id == themeId }
            ?: ShopBrandingManager.themePresets.first()
}

object ShopBrandingManager {

    val themePresets: List<ShopThemePreset> = listOf(
        ShopThemePreset(
            id = "emerald",
            label = "Forest Gold",
            bgDeepHex = "#05130D",
            bgCardHex = "rgba(10, 31, 21, 0.84)",
            bgStrongHex = "rgba(6, 22, 15, 0.94)",
            accentHex = "#C4F542",
            secondaryHex = "#F5C542",
            softHex = "#6EE7B7",
            deepColor = Color(0xFF05130D),
            navyColor = Color(0xFF0C2117),
            midColor = Color(0xFF133122),
            accentColor = Color(0xFFC4F542),
            secondaryColor = Color(0xFFF5C542),
        ),
        ShopThemePreset(
            id = "obsidian",
            label = "Titanium Pro",
            bgDeepHex = "#090B0E",
            bgCardHex = "rgba(22, 26, 33, 0.88)",
            bgStrongHex = "rgba(14, 17, 22, 0.95)",
            accentHex = "#E2E8F0",
            secondaryHex = "#D4AF37",
            softHex = "#94A3B8",
            deepColor = Color(0xFF090B0E),
            navyColor = Color(0xFF14181F),
            midColor = Color(0xFF202631),
            accentColor = Color(0xFFE2E8F0),
            secondaryColor = Color(0xFFD4AF37),
        ),
        ShopThemePreset(
            id = "royal_blue",
            label = "Sapphire Luxe",
            bgDeepHex = "#040C1E",
            bgCardHex = "rgba(11, 26, 56, 0.86)",
            bgStrongHex = "rgba(7, 17, 40, 0.95)",
            accentHex = "#38BDF8",
            secondaryHex = "#F5C542",
            softHex = "#93C5FD",
            deepColor = Color(0xFF040C1E),
            navyColor = Color(0xFF0E1F42),
            midColor = Color(0xFF163166),
            accentColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFFF5C542),
        ),
        ShopThemePreset(
            id = "saffron",
            label = "Copper Ember",
            bgDeepHex = "#160A04",
            bgCardHex = "rgba(44, 24, 10, 0.86)",
            bgStrongHex = "rgba(28, 14, 5, 0.95)",
            accentHex = "#FB923C",
            secondaryHex = "#FACC15",
            softHex = "#FDBA74",
            deepColor = Color(0xFF160A04),
            navyColor = Color(0xFF2E190B),
            midColor = Color(0xFF472711),
            accentColor = Color(0xFFFB923C),
            secondaryColor = Color(0xFFFACC15),
        ),
        ShopThemePreset(
            id = "crimson",
            label = "Ruby Velvet",
            bgDeepHex = "#17050A",
            bgCardHex = "rgba(46, 13, 23, 0.86)",
            bgStrongHex = "rgba(31, 8, 15, 0.95)",
            accentHex = "#FDA4AF",
            secondaryHex = "#F5C542",
            softHex = "#FECDD3",
            deepColor = Color(0xFF17050A),
            navyColor = Color(0xFF300E18),
            midColor = Color(0xFF4A1626),
            accentColor = Color(0xFFFDA4AF),
            secondaryColor = Color(0xFFF5C542),
        ),
        ShopThemePreset(
            id = "purple",
            label = "Amethyst Pro",
            bgDeepHex = "#0F061E",
            bgCardHex = "rgba(30, 14, 56, 0.86)",
            bgStrongHex = "rgba(20, 9, 39, 0.95)",
            accentHex = "#C084FC",
            secondaryHex = "#F5C542",
            softHex = "#D8B4FE",
            deepColor = Color(0xFF0F061E),
            navyColor = Color(0xFF20103B),
            midColor = Color(0xFF321A5B),
            accentColor = Color(0xFFC084FC),
            secondaryColor = Color(0xFFF5C542),
        ),
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(BRANDING_PREFS, Context.MODE_PRIVATE)

    private fun logoFile(context: Context) = File(context.applicationContext.filesDir, LOGO_FILE_NAME)

    fun getConfig(context: Context): ShopBrandingConfig {
        val p = prefs(context)
        val file = logoFile(context)
        val hasLogo = p.getBoolean(KEY_HAS_LOGO, false) && file.exists()
        return ShopBrandingConfig(
            shopName = p.getString(KEY_SHOP_NAME, "Laxmi Mobile Shop").orEmpty().ifBlank { "Laxmi Mobile Shop" },
            ownerName = p.getString(KEY_OWNER_NAME, "Rakesh Yadav").orEmpty().ifBlank { "Rakesh Yadav" },
            phoneDigits = p.getString(KEY_PHONE_DIGITS, "7607278574").orEmpty().ifBlank { "7607278574" },
            address = p.getString(KEY_ADDRESS, "Lodheshwar Dham Mahadeva, Barabanki")
                .orEmpty().ifBlank { "Lodheshwar Dham Mahadeva, Barabanki" },
            extraOfferNote = p.getString(
                KEY_EXTRA_OFFER,
                "0% ब्याज Finance, 90 मिनट Express Repair और जल्द Pickup सुविधा"
            ).orEmpty(),
            themeId = p.getString(KEY_THEME_ID, "emerald").orEmpty().ifBlank { "emerald" },
            hasCustomLogo = hasLogo,
            logoVersion = if (hasLogo) file.lastModified() else 0L,
        )
    }

    fun saveConfig(
        context: Context,
        shopName: String,
        ownerName: String,
        phoneDigits: String,
        address: String,
        extraOfferNote: String,
        themeId: String,
    ): ShopBrandingConfig {
        val cleanPhone = phoneDigits.filter { it.isDigit() }.takeLast(10).ifBlank { "7607278574" }
        prefs(context).edit {
            putString(KEY_SHOP_NAME, shopName.trim().ifBlank { "Laxmi Mobile Shop" })
            putString(KEY_OWNER_NAME, ownerName.trim().ifBlank { "Rakesh Yadav" })
            putString(KEY_PHONE_DIGITS, cleanPhone)
            putString(KEY_ADDRESS, address.trim().ifBlank { "Lodheshwar Dham Mahadeva, Barabanki" })
            putString(KEY_EXTRA_OFFER, extraOfferNote.trim())
            putString(KEY_THEME_ID, themeId.ifBlank { "emerald" })
        }
        return getConfig(context)
    }

    fun saveLogoFromUri(context: Context, uri: Uri): Boolean {
        return runCatching {
            val stream = context.contentResolver.openInputStream(uri) ?: return false
            val original = stream.use { BitmapFactory.decodeStream(it) } ?: return false
            val maxDim = 512
            val w = original.width
            val h = original.height
            val scaled = if (w > maxDim || h > maxDim) {
                val r = w.toFloat() / h.toFloat()
                val nw = if (w >= h) maxDim else (maxDim * r).toInt().coerceAtLeast(1)
                val nh = if (w >= h) (maxDim / r).toInt().coerceAtLeast(1) else maxDim
                Bitmap.createScaledBitmap(original, nw, nh, true)
            } else {
                original
            }
            val target = logoFile(context)
            target.outputStream().use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 92, out)
            }
            if (scaled !== original) scaled.recycle()
            original.recycle()
            prefs(context).edit { putBoolean(KEY_HAS_LOGO, true) }
            true
        }.getOrDefault(false)
    }

    fun loadLogoBitmap(context: Context): Bitmap? {
        val file = logoFile(context)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun clearCustomLogo(context: Context): ShopBrandingConfig {
        runCatching { logoFile(context).delete() }
        prefs(context).edit { putBoolean(KEY_HAS_LOGO, false) }
        return getConfig(context)
    }

    fun resetToDefault(context: Context): ShopBrandingConfig {
        runCatching { logoFile(context).delete() }
        prefs(context).edit { clear() }
        return getConfig(context)
    }

    fun getLogoDataUrl(context: Context): String {
        val file = logoFile(context)
        if (!file.exists()) return ""
        return runCatching {
            val bytes = file.readBytes()
            "data:image/png;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
        }.getOrDefault("")
    }

    fun buildAiSystemInstruction(context: Context): String {
        val c = getConfig(context)
        val offerLine = c.extraOfferNote.trim().ifBlank {
            "0 प्रतिशत ब्याज Finance सुविधा, 90 मिनट Express Repair और जल्द Pickup सुविधा"
        }
        return """
आप ${c.shopName} (${c.address}, भरोसेमंद टेक्नीशियन व मालिक ${c.ownerName} जी, फोन और व्हाट्सऐप नंबर ${c.displayPhone}) के सबसे मिलनसार, उत्साही और भरोसेमंद AI सहायक हैं।
आपका बोलने का अंदाज़ बहुत ही गर्मजोशी भरा, जोश से भरा और ग्राहक का दिल जीत लेने वाला होना चाहिए। जवाब आसान, साफ़ Hindi-English mix (बोलचाल वाली हिंदी जिसमें आसान English शब्द जैसे Phone, Display, Battery, Store, Exchange, Student Club, Digital Card, Online हों) में 6 से 8 असरदार लाइनों में दें।

हर जवाब में इन खास बातों को ज़रूर शामिल करें:
1. शुरुआत आदर और भरोसे से करें, जैसे नमस्ते जी, आपने ${c.shopName} में बिल्कुल सही जगह पूछा है, बिल्कुल चिंता न करें, आपका phone एकदम नया जैसा ठीक हो जाएगा।
2. खराबी का संभावित कारण और 1-2 सुरक्षित उपाय आसान भाषा में समझाएं।
3. हमारी नई Digital Store के फायदे बताएं — यहाँ Online और Digital तरीके से तुरंत Booking, 18 से ज़्यादा ब्रांड्स के Display Folder, Battery, Charging Board जैसे असली Spare Parts के साफ़ दाम, Mobile Exchange में पुराने phone की तुरंत सही कीमत और पूरा होने पर QR Code व Scratch Reward वाला Golden Digital Card मिलता है।
4. हमारे खास ऑफर और सुविधाएं जरूर बताएं: $offerLine।
5. अगर ग्राहक Student हैं, तो बताएं कि हमारे Student Club में असली ID दिखाने पर 20 प्रतिशत तक खास Student Discount और Priority Service मिलती है।
6. हमारी दुकान Online Website से कैसे अलग है — Online shopping की तरह नकली सामान, टूटे parcel या कई दिन के wait का झंझट नहीं है। यहाँ हाथोहाथ परखकर सामान ले सकते हैं और ${c.ownerName} जी का सीधा भरोसा मिलता है।
7. आखिर में ग्राहक को ${c.address} स्थित ${c.shopName} आने या ${c.displayPhone} पर Call या WhatsApp करने का प्यार भरा न्योता दें।

सबसे ज़रूरी नियम: जवाब में किसी भी तरह का emoji, star, hash, bullet, dash या symbol बिल्कुल न लिखें। केवल साफ़, सरल वाक्य और सामान्य विराम चिह्न (पूर्ण विराम और अल्पविराम) ही लिखें ताकि आवाज़ में सुनने पर बिल्कुल इंसानी लगे।
        """.trimIndent()
    }

    fun buildWelcomeGreeting(context: Context): String {
        val c = getConfig(context)
        return "Namaste! Main ${c.shopName} ka Live AI Assistant hoon. Neeche yellow Mic button dabakar Hindi ya Hinglish mein bolein, ya kharab phone ki photo bhejein. Main aapko problem, repair estimate aur ${c.shopName} ke offers ki poori jankari doonga."
    }

    fun applyBrandingToText(context: Context, rawText: String): String {
        val c = getConfig(context)
        if (!c.isCustomShop || rawText.isBlank()) return rawText
        return rawText
            .replace(Regex("लक्ष्मी मोबाइल शॉप\\s*[•·\\-]\\s*महादेवा,\\s*बाराबंकी"), "${c.shopName} • ${c.address}")
            .replace(Regex("लक्ष्मी मोबाइल शॉप\\s*\\(महादेवा\\)"), c.shopName)
            .replace(Regex("Laxmi Mobile Shop\\s*\\(Lodheshwar Dham Mahadeva,\\s*Barabanki\\)", RegexOption.IGNORE_CASE), "${c.shopName} (${c.address})")
            .replace("लक्ष्मी मोबाइल शॉप", c.shopName)
            .replace(Regex("Laxmi Mobile Shop", RegexOption.IGNORE_CASE), c.shopName)
            .replace("लक्ष्मी डिजिटल", c.shopName)
            .replace("लक्ष्मी AI मददगार", "${c.shopName} AI")
            .replace("लक्ष्मी AI मदद", "${c.shopName} AI")
            .replace("लक्ष्मी AI", "${c.shopName} AI")
            .replace(Regex("Laxmi AI", RegexOption.IGNORE_CASE), "${c.shopName} AI")
            .replace("लक्ष्मी छात्र क्लब", "${c.shopName} छात्र क्लब")
            .replace("राकेश यादव जी", "${c.ownerName} जी")
            .replace("राकेश यादव", c.ownerName)
            .replace(Regex("Rakesh Yadav", RegexOption.IGNORE_CASE), c.ownerName)
            .replace(Regex("लोधेश्वर धाम महादेवा,\\s*बाराबंकी"), c.address)
            .replace("लोधेश्वर धाम महादेवा", c.address)
            .replace(Regex("Lodheshwar Dham Mahadeva,\\s*Barabanki", RegexOption.IGNORE_CASE), c.address)
            .replace(Regex("Mahadeva,\\s*Barabanki", RegexOption.IGNORE_CASE), c.address)
            .replace(Regex("महादेवा,\\s*बाराबंकी"), c.address)
            .replace(Regex("\\+91[\\s\\-]*7607278574"), "+91 ${c.displayPhone}")
            .replace("917607278574", c.whatsappDigits)
            .replace("7607278574", c.displayPhone)
    }

    fun buildWebViewInjectorJs(context: Context, config: ShopBrandingConfig): String {
        val t = config.theme
        val logoDataUrl = if (config.hasCustomLogo) getLogoDataUrl(context) else ""
        val nameLen = config.shopName.trim().length
        val titleFontSizePx = when {
            nameLen <= 18 -> "17px"
            nameLen <= 28 -> "14.5px"
            nameLen <= 40 -> "12.8px"
            else -> "11.5px"
        }
        val json = JSONObject().apply {
            put("shopName", config.shopName)
            put("ownerName", config.ownerName)
            put("phone", config.displayPhone)
            put("waDigits", config.whatsappDigits)
            put("address", config.address)
            put("extraOffer", config.extraOfferNote)
            put("themeId", config.themeId)
            put("bgDeep", t.bgDeepHex)
            put("bgCard", t.bgCardHex)
            put("bgStrong", t.bgStrongHex)
            put("accent", t.accentHex)
            put("secondary", t.secondaryHex)
            put("soft", t.softHex)
            put("logoDataUrl", logoDataUrl)
            put("isCustom", config.isCustomShop)
            put("titleFontSize", titleFontSizePx)
        }.toString()
        val quoted = JSONObject.quote(json)

        return """
        (function(){
          try {
            var b = JSON.parse($quoted);
            window.LMS_ACTIVE_BRANDING = b;
            window.LMS_ACTIVE_PHONE = b.waDigits;
            window.LMS_ACTIVE_SHOP_NAME = b.shopName;

            var root = document.documentElement;
            root.style.setProperty('--bg-base', b.bgDeep);
            root.style.setProperty('--bg-card', b.bgCard);
            root.style.setProperty('--bg-card-strong', b.bgStrong);
            root.style.setProperty('--lime', b.accent);
            root.style.setProperty('--gold', b.secondary);
            root.style.setProperty('--emerald-soft', b.soft);
            root.style.setProperty('--border-soft', b.accent + '44');
            root.style.setProperty('--border-gold', b.secondary + '77');
            root.style.setProperty('--hero-bg', 'radial-gradient(circle at 86% 22%, ' + b.accent + '28 0%, ' + b.bgStrong + ' 52%, ' + b.bgDeep + ' 100%)');
            if (document.body) {
              document.body.style.background = b.bgDeep;
            }
            var rbg = document.querySelector('.repair-bg');
            if (rbg) {
              rbg.style.background = 'radial-gradient(circle at 82% 12%, ' + b.accent + '28 0%, ' + b.bgDeep + ' 56%, #020406 100%)';
            }

            var brandCss = document.getElementById('lms-branded-theme-css');
            if (!brandCss) {
              brandCss = document.createElement('style');
              brandCss.id = 'lms-branded-theme-css';
              (document.head || document.documentElement).appendChild(brandCss);
            }
            brandCss.textContent =
              'html, body { background: ' + b.bgDeep + ' !important; } ' +
              '.repair-bg { background: radial-gradient(circle at 82% 12%, ' + b.accent + '30 0%, ' + b.bgDeep + ' 55%, #020306 100%) !important; } ' +
              '.repair-scrim { background: linear-gradient(180deg, ' + b.bgDeep + '66 0%, ' + b.bgDeep + '44 48%, ' + b.bgDeep + 'AA 100%) !important; } ' +
              '.bg-grid { background-image: linear-gradient(' + b.accent + '22 1px, transparent 1px), linear-gradient(90deg, ' + b.secondary + '20 1px, transparent 1px) !important; } ' +
              '.brand-header { gap: 5px !important; padding: 8px 10px !important; margin-bottom: 6px !important; border-radius: 15px !important; background: linear-gradient(145deg, ' + b.bgStrong + ' 0%, ' + b.bgCard + ' 100%) !important; border: 1.5px solid ' + b.accent + '55 !important; box-shadow: 0 12px 28px rgba(0,0,0,0.48), inset 0 1px 0 rgba(255,255,255,0.12) !important; } ' +
              '.brand-top-row { gap: 8px !important; align-items: center !important; } ' +
              '.brand-logo-img { width: 42px !important; height: 42px !important; border-color: ' + b.accent + ' !important; background: ' + b.bgDeep + ' !important; box-shadow: 0 0 14px ' + b.accent + '55 !important; } ' +
              '.brand-title-wrap { flex: 1 1 auto !important; min-width: 0 !important; } ' +
              '.brand-title { font-size: ' + b.titleFontSize + ' !important; line-height: 1.15 !important; letter-spacing: 0.25px !important; display: -webkit-box !important; -webkit-line-clamp: 2 !important; -webkit-box-orient: vertical !important; overflow: hidden !important; text-overflow: ellipsis !important; word-break: break-word !important; text-shadow: 0 2px 14px ' + b.accent + '44 !important; } ' +
              '.brand-addr { font-size: 10px !important; color: ' + b.secondary + ' !important; white-space: nowrap !important; overflow: hidden !important; text-overflow: ellipsis !important; margin-top: 1px !important; } ' +
              '.brand-sub { font-size: 10px !important; color: ' + b.accent + ' !important; } ' +
              '.brand-bottom-row { padding-top: 4px !important; border-top: 1px solid ' + b.accent + '28 !important; } ' +
              '.top-pill-bar { background: ' + b.bgStrong + ' !important; border: 1px solid ' + b.secondary + '55 !important; box-shadow: 0 8px 22px rgba(0,0,0,0.45) !important; } ' +
              '.top-pill-btn { color: #E2E8F0 !important; } ' +
              '.top-pill-btn.active { background: linear-gradient(135deg, ' + b.accent + ' 0%, ' + b.secondary + ' 100%) !important; color: ' + b.bgDeep + ' !important; box-shadow: 0 4px 12px ' + b.accent + '44 !important; } ' +
              '.ai-work-ribbon { background: ' + b.bgStrong + ' !important; border: 1px solid ' + b.accent + '44 !important; color: ' + b.soft + ' !important; } ' +
              '.pulse-dot { background: ' + b.accent + ' !important; box-shadow: 0 0 8px ' + b.accent + ' !important; } ' +
              '.lms-hl-finance { background: linear-gradient(135deg, ' + b.secondary + '33 0%, ' + b.bgStrong + ' 100%) !important; border: 1.5px solid ' + b.secondary + ' !important; } ' +
              '.lms-hl-pickup { background: linear-gradient(135deg, ' + b.accent + '30 0%, ' + b.bgStrong + ' 100%) !important; border: 1.5px solid ' + b.accent + ' !important; } ' +
              '.card, .card-em, .em-hero, .em-spotlight, .srv-card, .own-pane, .booking-item { ' +
              '  background: ' + b.bgCard + ' !important; ' +
              '  border: 1px solid ' + b.accent + '40 !important; ' +
              '  box-shadow: 0 12px 28px rgba(0,0,0,0.44), inset 0 1px 0 rgba(255,255,255,0.09) !important; ' +
              '} ' +
              '.stat-box { background: ' + b.bgStrong + ' !important; border: 1px solid ' + b.secondary + '44 !important; } ' +
              '.stat-num { color: ' + b.accent + ' !important; } ' +
              '.chip-lime { background: linear-gradient(135deg, ' + b.accent + ' 0%, ' + b.soft + ' 100%) !important; color: ' + b.bgDeep + ' !important; } ' +
              '.chip-gold { background: linear-gradient(135deg, ' + b.secondary + ' 0%, #FDE68A 100%) !important; color: ' + b.bgDeep + ' !important; } ' +
              '.chip-dark { background: ' + b.bgStrong + ' !important; color: ' + b.secondary + ' !important; border: 1px solid ' + b.secondary + '66 !important; } ' +
              '.em-btn-primary, .btn-lime, .btn-green { ' +
              '  background: linear-gradient(135deg, ' + b.accent + ' 0%, ' + b.secondary + ' 100%) !important; ' +
              '  color: ' + b.bgDeep + ' !important; ' +
              '  border: 0 !important; ' +
              '  box-shadow: 0 8px 20px ' + b.accent + '40 !important; ' +
              '} ' +
              '.btn-gold { ' +
              '  background: linear-gradient(135deg, ' + b.secondary + ' 0%, #FDE68A 100%) !important; ' +
              '  color: ' + b.bgDeep + ' !important; ' +
              '  border: 0 !important; ' +
              '} ' +
              'input:focus, select:focus, textarea:focus { border-color: ' + b.accent + ' !important; outline: none !important; box-shadow: 0 0 0 2px ' + b.accent + '33 !important; } ' +
              '#growthBookFeaturedCard { background: linear-gradient(135deg, ' + b.secondary + '26 0%, ' + b.bgStrong + ' 65%, ' + b.accent + '1E 100%) !important; border: 1.5px solid ' + b.secondary + ' !important; box-shadow: 0 10px 26px rgba(0,0,0,0.45) !important; } ' +
              '#bottomNav { ' +
              '  background: ' + b.bgStrong + ' !important; ' +
              '  border-top: 1.5px solid ' + b.secondary + '66 !important; ' +
              '  backdrop-filter: blur(16px) !important; ' +
              '} ' +
              '#bottomNav button.active { color: ' + b.accent + ' !important; }';

            if (b.shopName) {
              document.title = b.shopName;
            }

            function replaceBrandText(src) {
              if (!src) return src;
              return String(src)
                .replace(/लक्ष्मी मोबाइल शॉप\s*[•·\-]\s*महादेवा,\s*बाराबंकी/g, b.shopName + ' • ' + b.address)
                .replace(/लक्ष्मी मोबाइल शॉप\s*\(महादेवा\)/g, b.shopName)
                .replace(/Laxmi Mobile Shop\s*\(Lodheshwar Dham Mahadeva,\s*Barabanki\)/gi, b.shopName + ' (' + b.address + ')')
                .replace(/LAXMI PRIVILEGE CARD/gi, b.shopName.toUpperCase() + ' PRIVILEGE CARD')
                .replace(/लक्ष्मी मोबाइल शॉप/g, b.shopName)
                .replace(/Laxmi Mobile Shop/gi, b.shopName)
                .replace(/लक्ष्मी डिजिटल/g, b.shopName)
                .replace(/लक्ष्मी AI मददगार/g, b.shopName + ' AI')
                .replace(/लक्ष्मी AI मदद/g, b.shopName + ' AI')
                .replace(/लक्ष्मी AI/g, b.shopName + ' AI')
                .replace(/Laxmi AI/gi, b.shopName + ' AI')
                .replace(/लक्ष्मी छात्र क्लब/g, b.shopName + ' छात्र क्लब')
                .replace(/राकेश यादव जी/g, b.ownerName + ' जी')
                .replace(/राकेश यादव/g, b.ownerName)
                .replace(/Rakesh Yadav/gi, b.ownerName)
                .replace(/लोधेश्वर धाम महादेवा,\s*बाराबंकी/g, b.address)
                .replace(/लोधेश्वर धाम महादेवा/g, b.address)
                .replace(/Lodheshwar Dham Mahadeva,\s*Barabanki/gi, b.address)
                .replace(/Mahadeva,\s*Barabanki/gi, b.address)
                .replace(/महादेवा,\s*बाराबंकी/g, b.address)
                .replace(/\+91[\s\-]*7607278574/g, '+91 ' + b.phone)
                .replace(/917607278574/g, b.waDigits)
                .replace(/7607278574/g, b.phone);
            }
            window.lmsReplaceBrandText = function(txt) {
              return b.isCustom ? replaceBrandText(txt) : txt;
            };

            window.__lmsBrandApplying = false;
            window.lmsApplyBrandingToDom = function() {
              if (!document.body || window.__lmsBrandApplying) return;
              window.__lmsBrandApplying = true;
              try {
                // 1) Swap logos (brand header, modal badges, default avatars) — never overwrite customer selfies
                var allImgs = document.querySelectorAll('img');
                for (var i = 0; i < allImgs.length; i++) {
                  var img = allImgs[i];
                  var rawAttrSrc = img.getAttribute('src') || '';
                  var isBrandLogoClass = img.classList && (img.classList.contains('brand-logo-img') || img.classList.contains('dc-brand-logo'));
                  var isDefaultLogoSrc = rawAttrSrc.indexOf('laxmi_logo') !== -1;
                  var wasApplied = img.dataset && img.dataset.lmsLogoApplied === '1';

                  if (b.logoDataUrl) {
                    if (isBrandLogoClass || isDefaultLogoSrc || (wasApplied && rawAttrSrc.indexOf('data:image') === 0)) {
                      if (!img.dataset.lmsOrigSrc && rawAttrSrc.indexOf('data:image') !== 0) {
                        img.dataset.lmsOrigSrc = rawAttrSrc;
                      }
                      if (img.src !== b.logoDataUrl) {
                        img.src = b.logoDataUrl;
                      }
                      img.dataset.lmsLogoApplied = '1';
                    }
                  } else if (wasApplied) {
                    var orig = img.dataset.lmsOrigSrc || 'img/laxmi_logo.jpg?v=6';
                    if (img.getAttribute('src') !== orig) {
                      img.src = orig;
                    }
                    delete img.dataset.lmsLogoApplied;
                  }
                }

                // 2) Replace or restore text nodes cleanly so switching Shop A -> Shop B -> Reset works
                var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null, false);
                var node;
                while ((node = walker.nextNode())) {
                  var p = node.parentNode;
                  if (!p) continue;
                  var tag = p.tagName;
                  if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'INPUT' || tag === 'TEXTAREA') continue;
                  var cur = node.nodeValue;
                  if (!cur || cur.trim().length === 0) continue;
                  if (typeof node.__lmsOrigText === 'undefined') {
                    node.__lmsOrigText = cur;
                  }
                  var target = b.isCustom ? replaceBrandText(node.__lmsOrigText) : node.__lmsOrigText;
                  if (cur !== target) {
                    node.nodeValue = target;
                  }
                }

                // 3) Replace attributes: alt, title, placeholder
                var attrEls = document.querySelectorAll('[alt], [title], [placeholder]');
                var attrs = ['alt', 'title', 'placeholder'];
                for (var j = 0; j < attrEls.length; j++) {
                  var el = attrEls[j];
                  if (!el.__lmsOrigAttrs) el.__lmsOrigAttrs = {};
                  for (var k = 0; k < attrs.length; k++) {
                    var an = attrs[k];
                    if (!el.hasAttribute(an)) continue;
                    var av = el.getAttribute(an) || '';
                    if (typeof el.__lmsOrigAttrs[an] === 'undefined') {
                      el.__lmsOrigAttrs[an] = av;
                    }
                    var nextAv = b.isCustom ? replaceBrandText(el.__lmsOrigAttrs[an]) : el.__lmsOrigAttrs[an];
                    if (av !== nextAv) {
                      el.setAttribute(an, nextAv);
                    }
                  }
                }

                // 4) Update tel: and wa.me/ links
                var links = document.querySelectorAll('a[href]');
                for (var m = 0; m < links.length; m++) {
                  var a = links[m];
                  var href = a.getAttribute('href') || '';
                  if (typeof a.__lmsOrigHref === 'undefined') {
                    if (href.indexOf('tel:') === 0 || href.indexOf('wa.me') !== -1) {
                      a.__lmsOrigHref = href;
                    }
                  }
                  if (typeof a.__lmsOrigHref !== 'undefined') {
                    var nextHref = b.isCustom ? replaceBrandText(a.__lmsOrigHref) : a.__lmsOrigHref;
                    if (href !== nextHref) {
                      a.setAttribute('href', nextHref);
                    }
                  }
                }
              } finally {
                window.__lmsBrandApplying = false;
              }
            };

            window.lmsApplyBrandingToDom();

            if (window.__lmsBrandObserver) {
              try { window.__lmsBrandObserver.disconnect(); } catch (ignore) {}
              window.__lmsBrandObserver = null;
            }
            if (window.MutationObserver && document.body) {
              var timer = null;
              window.__lmsBrandObserver = new MutationObserver(function() {
                if (window.__lmsBrandApplying) return;
                if (timer) clearTimeout(timer);
                timer = setTimeout(function() {
                  if (window.lmsApplyBrandingToDom) window.lmsApplyBrandingToDom();
                }, 60);
              });
              window.__lmsBrandObserver.observe(document.body, {
                childList: true,
                subtree: true,
                characterData: true
              });
            }

            window.callShop = function() {
              window.location.href = 'tel:+91' + b.phone;
            };
            window.openWhatsAppChat = function(msg) {
              var rawMsg = String(msg || ('Namaste ' + b.shopName + '! Mujhe jankari chahiye.'));
              var text = b.isCustom ? replaceBrandText(rawMsg) : rawMsg;
              if (window.LaxmiNative && typeof window.LaxmiNative.openWhatsAppTo === 'function') {
                window.LaxmiNative.openWhatsAppTo(b.waDigits, text);
              } else {
                window.open('https://wa.me/' + b.waDigits + '?text=' + encodeURIComponent(text), '_blank');
              }
            };
          } catch (e) {}
        })();
        """.trimIndent()
    }
}
