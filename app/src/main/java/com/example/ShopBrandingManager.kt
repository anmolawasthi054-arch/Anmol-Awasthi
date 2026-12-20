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

    fun buildWebViewInjectorJs(context: Context, config: ShopBrandingConfig): String {
        val t = config.theme
        val logoDataUrl = if (config.hasCustomLogo) getLogoDataUrl(context) else ""
        val json = JSONObject().apply {
            put("shopName", config.shopName)
            put("ownerName", config.ownerName)
            put("phone", config.displayPhone)
            put("waDigits", config.whatsappDigits)
            put("address", config.address)
            put("extraOffer", config.extraOfferNote)
            put("bgDeep", t.bgDeepHex)
            put("bgCard", t.bgCardHex)
            put("bgStrong", t.bgStrongHex)
            put("accent", t.accentHex)
            put("secondary", t.secondaryHex)
            put("soft", t.softHex)
            put("logoDataUrl", logoDataUrl)
            put("isCustom", config.isCustomShop)
        }.toString()
        val quoted = JSONObject.quote(json)

        return """
        (function(){
          try {
            var b = JSON.parse($quoted);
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
            document.body.style.background = b.bgDeep;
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
              '.brand-header { background: linear-gradient(145deg, ' + b.bgStrong + ' 0%, ' + b.bgCard + ' 100%) !important; border: 1.5px solid ' + b.accent + '55 !important; box-shadow: 0 12px 28px rgba(0,0,0,0.48), inset 0 1px 0 rgba(255,255,255,0.12) !important; } ' +
              '.brand-logo-img { border-color: ' + b.accent + ' !important; background: ' + b.bgDeep + ' !important; box-shadow: 0 0 18px ' + b.accent + '66 !important; } ' +
              '.brand-title { text-shadow: 0 2px 14px ' + b.accent + '44 !important; } ' +
              '.brand-addr { color: ' + b.secondary + ' !important; } ' +
              '.brand-sub { color: ' + b.accent + ' !important; } ' +
              '.brand-bottom-row { border-top: 1px solid ' + b.accent + '28 !important; } ' +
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
            if (b.logoDataUrl) {
              var imgs = document.querySelectorAll('img[src*="laxmi_logo"]');
              for (var i = 0; i < imgs.length; i++) {
                imgs[i].src = b.logoDataUrl;
              }
            }
            if (b.isCustom) {
              var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null, false);
              var node;
              while ((node = walker.nextNode())) {
                var p = node.parentNode;
                if (!p || p.tagName === 'SCRIPT' || p.tagName === 'STYLE' || p.tagName === 'INPUT' || p.tagName === 'TEXTAREA') continue;
                var txt = node.nodeValue;
                if (!txt || txt.trim().length === 0) continue;
                var updated = txt
                  .replace(/लक्ष्मी मोबाइल शॉप/g, b.shopName)
                  .replace(/Laxmi Mobile Shop/g, b.shopName)
                  .replace(/लक्ष्मी AI मददगार/g, b.shopName + ' AI')
                  .replace(/लक्ष्मी AI मदद/g, b.shopName + ' AI')
                  .replace(/लक्ष्मी AI/g, b.shopName + ' AI')
                  .replace(/लक्ष्मी छात्र क्लब/g, b.shopName + ' छात्र क्लब')
                  .replace(/राकेश यादव जी/g, b.ownerName + ' जी')
                  .replace(/राकेश यादव/g, b.ownerName)
                  .replace(/Rakesh Yadav/g, b.ownerName)
                  .replace(/लोधेश्वर धाम महादेवा,\s*बाराबंकी/g, b.address)
                  .replace(/7607278574/g, b.phone);
                if (updated !== txt) node.nodeValue = updated;
              }
            }
            window.LMS_ACTIVE_PHONE = b.waDigits;
            window.LMS_ACTIVE_SHOP_NAME = b.shopName;
            window.callShop = function() {
              window.location.href = 'tel:+91' + b.phone;
            };
            window.openWhatsAppChat = function(msg) {
              var text = String(msg || ('Namaste ' + b.shopName + '! Mujhe jankari chahiye.')).replace(/Laxmi Mobile Shop/g, b.shopName);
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
