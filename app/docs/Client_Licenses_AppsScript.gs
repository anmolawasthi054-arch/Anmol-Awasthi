/**
 * Client License Manager — Google Sheet + Apps Script Web App
 *
 * SETUP (2 minute mein ready):
 * 1. Apne Google Account par ek nayi Google Sheet banayein: "Client_Licenses"
 * 2. Menu: Extensions -> Apps Script kholein
 * 3. Is poora code ko Code.gs mein paste karke Save karein
 * 4. Editor mein upar "setupLicenseSheet" select karke ek baar Run karein (Headers auto ban jayenge)
 * 5. Deploy -> New deployment -> Web app
 *    - Execute as: Me
 *    - Who has access: Anyone
 * 6. Jo "/exec" URL mile, use App ke Seller Panel -> "Apps Script License URL" mein daalein
 *    ya developer ko bhej kar AppConfig.LICENSE_SERVER_URL mein default set karwayein.
 *
 * NOTE: Is script ko run karne ke liye koi paid plan ya API key nahi chahiye!
 */

const SHEET_NAME = "Licenses";
const DEFAULT_UPI_ID = "7310208896@nyes";
const DEFAULT_MONTHLY_PRICE = 499;
const DEFAULT_SIX_MONTH_PRICE = 2499;
const DEFAULT_BOOK_PRICE = 299;

// Same cross-phone verification keys used inside TrialLicenseManager.kt
const UNLOCK_CODE_KEY = "LMS-ANMOL-LICENSE-2026-V1";
const BOOK_CODE_KEY = "LMS-ANMOL-GROWTHBOOK-2026-V1";

function setupLicenseSheet() {
  const ss = SpreadsheetApp.getActiveSpreadsheet();
  let sheet = ss.getSheetByName(SHEET_NAME);
  if (!sheet) {
    sheet = ss.insertSheet(SHEET_NAME);
  }
  const headers = [
    "DeviceID",
    "ShopName",
    "OwnerPhone",
    "PlanName",
    "ExpiryDate",         // Format: YYYY-MM-DD (e.g. 2027-01-20)
    "Locked",             // TRUE ya FALSE
    "MonthlyPrice",
    "SixMonthPrice",
    "UpiId",
    "Message",
    "AiProxyUrl",
    "GrowthBookUnlocked", // TRUE ya FALSE
    "GrowthBookPrice",
    "LastSeen"
  ];
  sheet.getRange(1, 1, 1, headers.length).setValues([headers]).setFontWeight("bold");
  sheet.setFrozenRows(1);

  // Sample row (testing ke liye baad mein apni client row add karein)
  if (sheet.getLastRow() === 1) {
    sheet.appendRow([
      "LMS-6C49-482E",
      "Demo Client Shop",
      "919999999999",
      "Monthly Plan",
      "2027-01-20",
      false,
      DEFAULT_MONTHLY_PRICE,
      DEFAULT_SIX_MONTH_PRICE,
      DEFAULT_UPI_ID,
      "",
      "",
      false,
      DEFAULT_BOOK_PRICE,
      new Date().toISOString()
    ]);
  }
}

function doGet(e) {
  const params = (e && e.parameter) ? e.parameter : {};
  const deviceId = String(params.deviceId || "").trim().toUpperCase();
  const action = String(params.action || "").trim().toLowerCase();

  // Health check jab browser mein URL kholo
  if (!deviceId) {
    return jsonResponse({
      ok: true,
      status: "Client License Server Live hai!",
      upiId: DEFAULT_UPI_ID,
      monthlyPrice: DEFAULT_MONTHLY_PRICE,
      sixMonthPrice: DEFAULT_SIX_MONTH_PRICE,
      growthBookPrice: DEFAULT_BOOK_PRICE
    });
  }

  // Optional: URL se quick app unlock code (?deviceId=LMS-XXXX-XXXX&action=code&days=30)
  if (action === "code") {
    const days = parseInt(params.days || "30", 10) || 30;
    const code = buildUnlockCode(deviceId, days);
    return jsonResponse({ ok: true, deviceId: deviceId, days: days, unlockCode: code });
  }

  // Optional: URL se Paid Book unlock code (?deviceId=LMS-XXXX-XXXX&action=bookcode)
  if (action === "bookcode") {
    const bookCode = buildBookUnlockCode(deviceId);
    return jsonResponse({ ok: true, deviceId: deviceId, bookCode: bookCode });
  }

  const ss = SpreadsheetApp.getActiveSpreadsheet();
  let sheet = ss.getSheetByName(SHEET_NAME);
  if (!sheet) {
    setupLicenseSheet();
    sheet = ss.getSheetByName(SHEET_NAME);
  }

  const rows = sheet.getDataRange().getValues();
  for (let i = 1; i < rows.length; i++) {
    const rowId = String(rows[i][0] || "").trim().toUpperCase();
    if (rowId === deviceId) {
      // LastSeen timestamp update
      sheet.getRange(i + 1, 14).setValue(new Date().toISOString());

      const planName = String(rows[i][3] || "").trim();
      const expiryRaw = rows[i][4];
      const lockedVal = String(rows[i][5] || "").trim().toUpperCase();
      const isLocked = lockedVal === "TRUE" || lockedVal === "YES" || lockedVal === "1" || rows[i][5] === true;
      const monthlyPrice = parseInt(rows[i][6], 10) || DEFAULT_MONTHLY_PRICE;
      const sixMonthPrice = parseInt(rows[i][7], 10) || DEFAULT_SIX_MONTH_PRICE;
      const upiId = String(rows[i][8] || "").trim() || DEFAULT_UPI_ID;
      const message = String(rows[i][9] || "").trim();
      const aiProxyUrl = String(rows[i][10] || "").trim();
      const bookVal = String(rows[i][11] || "").trim().toUpperCase();
      const bookUnlocked = bookVal === "TRUE" || bookVal === "YES" || bookVal === "1" || rows[i][11] === true;
      const bookPrice = parseInt(rows[i][12], 10) || DEFAULT_BOOK_PRICE;

      let expiryEpochMs = 0;
      if (expiryRaw instanceof Date) {
        const d = new Date(expiryRaw.getTime());
        d.setHours(23, 59, 59, 999);
        expiryEpochMs = d.getTime();
      } else if (String(expiryRaw || "").trim()) {
        const parsed = new Date(String(expiryRaw).trim() + "T23:59:59+05:30");
        if (!isNaN(parsed.getTime())) expiryEpochMs = parsed.getTime();
      }

      const out = {
        ok: true,
        deviceId: deviceId,
        locked: isLocked,
        monthlyPrice: monthlyPrice,
        sixMonthPrice: sixMonthPrice,
        upiId: upiId,
        message: message,
        growthBookUnlocked: bookUnlocked,
        growthBookPrice: bookPrice
      };
      if (planName) out.planName = planName;
      if (expiryEpochMs > 0) out.expiryEpochMs = expiryEpochMs;
      if (aiProxyUrl && aiProxyUrl.indexOf("https://") === 0) out.aiProxyUrl = aiProxyUrl;
      return jsonResponse(out);
    }
  }

  // Naya client device — apne aap Sheet mein register ho jayega (10-day demo default chalu rahega)
  sheet.appendRow([
    deviceId,
    "",
    "",
    "10-Din Free Demo",
    "",
    false,
    DEFAULT_MONTHLY_PRICE,
    DEFAULT_SIX_MONTH_PRICE,
    DEFAULT_UPI_ID,
    "",
    "",
    false,
    DEFAULT_BOOK_PRICE,
    new Date().toISOString()
  ]);

  return jsonResponse({
    ok: true,
    registered: true,
    deviceId: deviceId,
    monthlyPrice: DEFAULT_MONTHLY_PRICE,
    sixMonthPrice: DEFAULT_SIX_MONTH_PRICE,
    upiId: DEFAULT_UPI_ID,
    growthBookPrice: DEFAULT_BOOK_PRICE
  });
}

function getDateTag() {
  const now = new Date();
  const yy = String(now.getFullYear()).slice(-2);
  const mm = String(now.getMonth() + 1).padStart(2, "0");
  const dd = String(now.getDate()).padStart(2, "0");
  return yy + mm + dd;
}

function sha256HexPrefix(payload, len) {
  const bytes = Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, payload, Utilities.Charset.UTF_8);
  let hex = "";
  for (let i = 0; i < bytes.length; i++) {
    const b = (bytes[i] + 256) % 256;
    hex += ("0" + b.toString(16)).slice(-2);
  }
  return hex.slice(0, len).toUpperCase();
}

function buildUnlockCode(deviceId, days) {
  const dateTag = getDateTag();
  const payload = UNLOCK_CODE_KEY + "|" + deviceId.trim().toUpperCase() + "|" + days + "|" + dateTag;
  return "UNLOCK-" + days + "-" + dateTag + "-" + sha256HexPrefix(payload, 6);
}

function buildBookUnlockCode(deviceId) {
  const dateTag = getDateTag();
  const payload = BOOK_CODE_KEY + "|" + deviceId.trim().toUpperCase() + "|" + dateTag;
  return "BOOK-" + dateTag + "-" + sha256HexPrefix(payload, 6);
}

function jsonResponse(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}
