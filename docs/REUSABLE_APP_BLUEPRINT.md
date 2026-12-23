# Reusable White-Label Local Business App Blueprint
*(Proven Model: Laxmi Mobile Shop — Android Kotlin/Compose + Offline WebView + AI Proxy + License Server)*

Use this blueprint to rapidly clone and adapt the exact same feature set for **any real-life local business** (Clinic, Garage, Coaching Center, Salon, Gym, Kirana, Dairy, Tailoring Shop, Service Center, Diagnostic Lab, etc.).

---

## 1. Core Architecture Overview
- **Shell:** Android (Kotlin + Jetpack Compose + Material 3)
- **Business UI:** Hybrid Offline WebView (`app/src/main/assets/`) with live native bridge (`LaxmiNative`)
- **Branding Engine:** `ShopBrandingManager.kt` — live-swaps logo, business name, owner name, phone, WhatsApp, address, offer note, and 6 luxury color themes across:
  - Splash Screen (`LaxmiSplashScreen.kt`)
  - OTP Login & Welcome TTS Voice (`LaxmiOtpLoginScreen.kt`, `MainActivity.kt`)
  - WebView Header (auto-shrinking title for long business names, 2-line clamp + ellipsis)
  - All DOM text nodes, `alt`/`title`/`placeholder`, `tel:`/`wa.me/` links, and dynamically opened modals (via throttled `MutationObserver`)
  - Video Showcase Canvas + AI Voiceover (`laxmi_core.js` + `ShopBrandingManager.applyBrandingToText`)
  - Golden Digital Card PNG, Watermark, QR Verification Slip & WhatsApp Share (`laxmi_digital_card.js`)
  - Printable QR Poster PNG (`laxmi_digital_card.js`)
  - AI Assistant Header, Greeting, Error Fallback Phone & Tool Prompts (`LaxmiAiInAppScreen.kt`, `LaxmiAiViewModel.kt`)
  - Offline Screen, JS Alert/Confirm Dialogs & CSV/QR Share Intents (`LaxmiWebViewScreen.kt`)
- **Security Rules (ALWAYS preserve):**
  - Never hardcode Gemini API keys inside the APK/AAB or GitHub Actions.
  - Never hardcode shared Owner/Admin PINs — use **first-time private PIN setup** inside the owner's device.
  - Keep **Shop Owner phone** (`ShopBrandingConfig.phoneDigits`) strictly separate from **Developer/Seller payment & unlock phone** (`AppConfig`).

---

## 2. Reusable 12-Feature SaaS Module Stack
| # | Module | File(s) | Purpose |
|---|---|---|---|
| 1 | Live White-Label Branding & 6 Themes | `ShopBrandingManager.kt`, `ShopBrandingDialog.kt` | Clients enter logo, name, owner, phone, address & theme without rebuilding APK |
| 2 | Adaptive Compact Headers | `MainActivity.kt`, `LaxmiSplashScreen.kt`, `LaxmiOtpLoginScreen.kt`, `LaxmiAiInAppScreen.kt`, `ShopBrandingManager.kt` | Auto-resizes long business names with ellipsis so headers stay sleek |
| 3 | Trial, Subscription & Lock Screen | `TrialLicenseManager.kt`, `LaxmiTrialLockScreen.kt`, `SellerLicenseAdminDialog.kt` | Online time verification, demo expiry lock, Play Store clean-build notice |
| 4 | Cross-Phone Single-Use Unlock Codes | `TrialLicenseManager.kt` + License Apps Script | `UNLOCK-<DAYS>-<YYMMDD>-<6HEX>` app unlock & `BOOK-<YYMMDD>-<6HEX>` paid add-on unlock with replay protection |
| 5 | Bundled Free + Paid Offline PDFs | `PdfGuideReaderDialog.kt`, `app/src/main/assets/guides/` | Native `PdfRenderer` reader; free guide (Share ON) + paid book (Share OFF) |
| 6 | Secure Server-Side AI Assistant | `LaxmiAiInAppScreen.kt`, `LaxmiAiViewModel.kt` + AI Proxy Apps Script | Voice mic, camera/photo scanner, TTS reply, safe proxy fallback with zero client API key |
| 7 | OTP Login + Welcome Voice | `LaxmiOtpLoginScreen.kt`, `MainActivity.kt` | Customer name/phone login, optional webhook SMS mode, branded Hindi+English TTS |
| 8 | Digital Membership / Warranty Card | `laxmi_digital_card.js` | Golden card PNG, real QR verification receipt, scratch reward, customer WhatsApp photo send |
| 9 | Printable Shop App QR Poster | `laxmi_digital_card.js` + ZXing | Theme-matched shop poster with real scannable QR code & auto-fit title |
| 10 | Student / VIP Pass Verification | `LaxmiAiViewModel.kt`, `laxmi_core.js`, `LaxmiWebViewScreen.kt` | AI photo verification + owner 1-tap manual approval folder & coupon WhatsApp alert |
| 11 | Owner Dashboard & Private PIN | `laxmi_core.js`, `LaxmiWebViewScreen.kt` | Bookings, catalog, videos, offers, ledger, AI accounting audit & Google Drive/Sheets sync |
| 12 | AI Showcase Video Player | `laxmi_core.js` | Animated canvas slideshow + branded captions + dynamic TTS voiceover + custom MP4 upload |

---

## 3. How to Reuse This Model for Any New Problem
To build a brand-new solution on this exact engine, only swap these **4 business-specific layers**:
1. **Identity & Copy (`AppConfig.kt` + `strings.xml` + `ShopBrandingConfig` defaults):**
   - App name, default business name, owner name, phone, address, default offer note.
   - Keep seller payment contact/UPI strictly in `AppConfig.kt`.
2. **Catalog / Service Menu (`app/src/main/assets/laxmi_catalog.js`):**
   - Replace mobile brands/spare parts with the target business items (e.g., Salon services, Clinic appointments, Garage repair packages, Coaching batches, Kirana staples).
3. **Pass / Card & AI Prompts (`LaxmiAiViewModel.kt` + `ShopBrandingManager.buildAiSystemInstruction`):**
   - Rename the pass model (e.g., *Student Pass* → *Patient Health Pass*, *Member Fitness Pass*, *Fleet Service Pass*, *Loyalty Card*).
   - Update AI system prompt & tool prompts (e.g., symptom guide, vehicle estimate, diet plan, batch matcher).
4. **PDF Guides & Video Scenes (`assets/guides/` + `DEFAULT_VIDEOS` in `laxmi_core.js`):**
   - Swap free user guide PDF, paid growth/mastery PDF, and showcase video scenes/captions.

---

## 4. Seller Deployment Checklist (Clean Client Delivery)
- Public Demo Web URL (e.g., GitHub Pages)
- AI Proxy Web App (Apps Script holding API key server-side in Script Properties)
- License Server Web App (Apps Script connected to Google Sheet tracking plan expiry, unlock codes & paid PDF add-on)
- Verify zero hardcoded keys & zero shared PINs before publishing Demo APK or Play Store AAB
