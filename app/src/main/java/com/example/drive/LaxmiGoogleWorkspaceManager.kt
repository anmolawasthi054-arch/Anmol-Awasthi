package com.example.drive

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class WorkspaceSyncResult(
    val ok: Boolean,
    val message: String,
    val folderId: String = "",
    val folderUrl: String = "",
    val sheetId: String = "",
    val sheetUrl: String = "",
    val sheetName: String = "",
    val rowsSynced: Int = 0,
    val aiSummary: String = "",
)

data class DrivePdfUploadResult(
    val ok: Boolean,
    val message: String,
    val fileId: String = "",
    val webViewLink: String = "",
    val folderUrl: String = "",
)

object LaxmiGoogleWorkspaceManager {
    private const val TAG = "LaxmiWorkspace"
    private const val PREFS_NAME = "laxmi_prefs"

    private const val KEY_FOLDER_ID = "ws_drive_folder_id"
    private const val KEY_FOLDER_URL = "ws_drive_folder_url"
    private const val KEY_SHEET_ID = "ws_linked_sheet_id"
    private const val KEY_SHEET_URL = "ws_linked_sheet_url"
    private const val KEY_SHEET_NAME = "ws_linked_sheet_name"
    private const val KEY_LAST_SYNC = "ws_last_sync_at"
    private const val KEY_AI_SUMMARY = "ws_last_ai_summary"
    private const val KEY_AUTO_SYNC = "ws_auto_sync_enabled"

    const val SCOPE_DRIVE_FILE = "https://www.googleapis.com/auth/drive.file"
    const val SCOPE_SPREADSHEETS = "https://www.googleapis.com/auth/spreadsheets"

    private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
    private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
    private const val SHEETS_BASE_URL = "https://sheets.googleapis.com/v4/spreadsheets"

    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private val PDF_MEDIA = "application/pdf".toMediaType()

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val TAB_NAMES = listOf(
        "Bookings_Repairs",
        "Golden_Digital_Cards",
        "Student_Club_IDs",
        "Electronics_Store",
        "Video_Gallery",
        "Offers_Coupons",
        "Accounts_Ledger",
        "Settings_Links",
        "PDF_Book_Locker",
    )

    fun getLinkedInfo(context: Context): JSONObject {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val sheetId = prefs.getString(KEY_SHEET_ID, "").orEmpty()
        val folderId = prefs.getString(KEY_FOLDER_ID, "").orEmpty()
        return JSONObject().apply {
            put("linked", sheetId.isNotBlank())
            put("folderId", folderId)
            put("folderUrl", prefs.getString(KEY_FOLDER_URL, "").orEmpty())
            put("sheetId", sheetId)
            put("sheetUrl", prefs.getString(KEY_SHEET_URL, "").orEmpty())
            put("sheetName", prefs.getString(KEY_SHEET_NAME, "Laxmi Mobile Shop - Master Database").orEmpty())
            put("lastSyncAt", prefs.getString(KEY_LAST_SYNC, "").orEmpty())
            put("aiSummary", prefs.getString(KEY_AI_SUMMARY, "").orEmpty())
            put("autoSync", prefs.getBoolean(KEY_AUTO_SYNC, true))
        }
    }

    fun setAutoSync(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_AUTO_SYNC, enabled)
        }
    }

    fun isAutoSyncEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_AUTO_SYNC, true) && !prefs.getString(KEY_SHEET_ID, "").isNullOrBlank()
    }

    fun linkExistingSheet(context: Context, sheetIdOrUrl: String): JSONObject {
        val extracted = extractSpreadsheetId(sheetIdOrUrl)
        if (extracted.isBlank()) {
            return JSONObject().apply {
                put("ok", false)
                put("message", "Sahi Google Sheet ID ya URL paste karein.")
            }
        }
        val url = "https://docs.google.com/spreadsheets/d/$extracted/edit"
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_SHEET_ID, extracted)
            putString(KEY_SHEET_URL, url)
            putString(KEY_SHEET_NAME, "Linked Shop Google Sheet")
        }
        return getLinkedInfo(context).apply {
            put("ok", true)
            put("message", "Google Sheet Owner Page se link ho gayi! Ab 'Google Sheet Me Save Karein' dabaye.")
        }
    }

    suspend fun createFolderAndSyncAll(
        context: Context,
        accessToken: String,
        payloadJson: String,
        aiSummaryNote: String,
        forceCreateNew: Boolean,
    ): WorkspaceSyncResult = withContext(Dispatchers.IO) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            var folderId = if (forceCreateNew) "" else prefs.getString(KEY_FOLDER_ID, "").orEmpty()
            var folderUrl = if (forceCreateNew) "" else prefs.getString(KEY_FOLDER_URL, "").orEmpty()
            var sheetId = if (forceCreateNew) "" else prefs.getString(KEY_SHEET_ID, "").orEmpty()
            var sheetUrl = if (forceCreateNew) "" else prefs.getString(KEY_SHEET_URL, "").orEmpty()
            var sheetName = prefs.getString(KEY_SHEET_NAME, "Laxmi Mobile Shop - Master Database").orEmpty()

            if (folderId.isBlank()) {
                val createdFolder = createDriveFolder(accessToken, "Laxmi Mobile Shop - Master Data")
                folderId = createdFolder.first
                folderUrl = createdFolder.second
            }

            if (sheetId.isBlank()) {
                sheetName = "Laxmi Mobile Shop - Master Database"
                val createdSheet = createSpreadsheetInFolder(accessToken, sheetName, folderId)
                sheetId = createdSheet.first
                sheetUrl = createdSheet.second
            }

            ensureWorksheetTabsAndHeaders(accessToken, sheetId)

            val rowsSynced = writeMasterPayloadToSheet(
                accessToken = accessToken,
                spreadsheetId = sheetId,
                payloadJson = payloadJson,
                aiSummaryNote = aiSummaryNote,
            )

            val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            prefs.edit {
                putString(KEY_FOLDER_ID, folderId)
                putString(KEY_FOLDER_URL, folderUrl)
                putString(KEY_SHEET_ID, sheetId)
                putString(KEY_SHEET_URL, sheetUrl)
                putString(KEY_SHEET_NAME, sheetName)
                putString(KEY_LAST_SYNC, nowStr)
                if (aiSummaryNote.isNotBlank()) putString(KEY_AI_SUMMARY, aiSummaryNote)
            }

            WorkspaceSyncResult(
                ok = true,
                message = "Drive Folder + 9-tab Master Google Sheet mein $rowsSynced rows save ho gaye!",
                folderId = folderId,
                folderUrl = folderUrl,
                sheetId = sheetId,
                sheetUrl = sheetUrl,
                sheetName = sheetName,
                rowsSynced = rowsSynced,
                aiSummary = aiSummaryNote,
            )
        } catch (e: Exception) {
            Log.e(TAG, "Drive/Sheets sync failed", e)
            WorkspaceSyncResult(
                ok = false,
                message = e.localizedMessage ?: "Google Drive / Sheet sync fail hua.",
            )
        }
    }

    suspend fun uploadPdfToDriveFolder(
        context: Context,
        accessToken: String,
        base64DataUrl: String,
        fileName: String,
    ): DrivePdfUploadResult = withContext(Dispatchers.IO) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            var folderId = prefs.getString(KEY_FOLDER_ID, "").orEmpty()
            var folderUrl = prefs.getString(KEY_FOLDER_URL, "").orEmpty()
            if (folderId.isBlank()) {
                val createdFolder = createDriveFolder(accessToken, "Laxmi Mobile Shop - Master Data")
                folderId = createdFolder.first
                folderUrl = createdFolder.second
                prefs.edit {
                    putString(KEY_FOLDER_ID, folderId)
                    putString(KEY_FOLDER_URL, folderUrl)
                }
            }

            val bytes = decodeBase64Bytes(base64DataUrl)
                ?: return@withContext DrivePdfUploadResult(
                    ok = false,
                    message = "PDF file read nahi ho payi — kripya dubara chunein."
                )

            val cleanName = fileName.trim().ifBlank { "Laxmi_Shop_Book.pdf" }
                .let { if (it.lowercase(Locale.ROOT).endsWith(".pdf")) it else "$it.pdf" }

            val metadata = JSONObject().apply {
                put("name", cleanName)
                put("mimeType", "application/pdf")
                if (folderId.isNotBlank()) {
                    put("parents", JSONArray().put(folderId))
                }
            }

            val multipartBody = MultipartBody.Builder("laxmi_pdf_boundary_${System.currentTimeMillis()}")
                .setType("multipart/related".toMediaType())
                .addPart(metadata.toString().toRequestBody(JSON_MEDIA))
                .addPart(bytes.toRequestBody(PDF_MEDIA))
                .build()

            val request = Request.Builder()
                .url("$DRIVE_UPLOAD_URL?uploadType=multipart&fields=id,name,webViewLink")
                .header("Authorization", "Bearer $accessToken")
                .post(multipartBody)
                .build()

            httpClient.newCall(request).execute().use { resp ->
                val text = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val errMsg = try {
                        JSONObject(text).optJSONObject("error")?.optString("message").orEmpty()
                    } catch (_: Exception) {
                        ""
                    }.ifBlank { "HTTP ${resp.code}: PDF Drive upload fail hua" }
                    return@withContext DrivePdfUploadResult(ok = false, message = errMsg)
                }
                val json = JSONObject(text)
                val fileId = json.optString("id")
                val link = json.optString("webViewLink").ifBlank {
                    "https://drive.google.com/file/d/$fileId/view"
                }
                DrivePdfUploadResult(
                    ok = true,
                    message = "PDF Book '$cleanName' aapke Google Drive folder mein save ho gayi!",
                    fileId = fileId,
                    webViewLink = link,
                    folderUrl = folderUrl,
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "PDF Drive upload failed", e)
            DrivePdfUploadResult(
                ok = false,
                message = e.localizedMessage ?: "Google Drive par PDF upload fail hua."
            )
        }
    }

    suspend fun syncViaAppsScriptFallback(
        context: Context,
        webAppUrl: String,
        payloadJson: String,
        aiSummaryNote: String,
    ): WorkspaceSyncResult = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = webAppUrl.trim()
            if (!cleanUrl.startsWith("https://")) {
                return@withContext WorkspaceSyncResult(
                    ok = false,
                    message = "Apps Script URL valid nahi hai."
                )
            }
            val packet = JSONObject().apply {
                put("action", "full_master_sync")
                put("timestamp", SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date()))
                put("aiSummary", aiSummaryNote)
                put("payload", JSONObject(payloadJson))
            }.toString()

            val request = Request.Builder()
                .url(cleanUrl)
                .post(packet.toRequestBody(JSON_MEDIA))
                .build()

            httpClient.newCall(request).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext WorkspaceSyncResult(
                        ok = false,
                        message = "Apps Script server HTTP ${resp.code} mila."
                    )
                }
                val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
                    putString(KEY_LAST_SYNC, "$nowStr (Apps Script)")
                    if (aiSummaryNote.isNotBlank()) putString(KEY_AI_SUMMARY, aiSummaryNote)
                }
                WorkspaceSyncResult(
                    ok = true,
                    message = if (bodyStr.contains("ok", ignoreCase = true) || bodyStr.contains("success", ignoreCase = true)) {
                        "Backup Apps Script Google Sheet par data save ho gaya!"
                    } else {
                        "Data Apps Script Sheet Webhook par bheja gaya!"
                    },
                    aiSummary = aiSummaryNote,
                )
            }
        } catch (e: Exception) {
            WorkspaceSyncResult(
                ok = false,
                message = e.localizedMessage ?: "Apps Script backup connect nahi ho paya."
            )
        }
    }

    fun saveBase64PdfToCache(context: Context, base64DataUrl: String, fileName: String): File? {
        val bytes = decodeBase64Bytes(base64DataUrl) ?: return null
        val dir = File(context.cacheDir, "books").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "Laxmi_Book_${System.currentTimeMillis()}.pdf" }
            .let { if (it.lowercase(Locale.ROOT).endsWith(".pdf")) it else "$it.pdf" }
        val outFile = File(dir, safeName)
        outFile.writeBytes(bytes)
        return outFile
    }

    fun buildMasterCsvExportFile(context: Context, payloadJson: String): File {
        val root = try {
            JSONObject(payloadJson)
        } catch (_: Exception) {
            JSONObject()
        }
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM so Hindi/₹ symbols open cleanly in Google Sheets & Excel

        fun esc(v: Any?): String {
            val s = v?.toString().orEmpty().replace("\"", "\"\"")
            return "\"$s\""
        }

        fun addSection(title: String, headers: List<String>, rows: List<List<String>>) {
            sb.append(esc("=== $title ===")).append('\n')
            sb.append(headers.joinToString(",") { esc(it) }).append('\n')
            for (r in rows) sb.append(r.joinToString(",") { esc(it) }).append('\n')
            sb.append('\n')
        }

        val bookings = root.optJSONArray("bookings") ?: JSONArray()
        val bRows = (0 until bookings.length()).mapNotNull { bookings.optJSONObject(it) }.map { b ->
            listOf(
                b.optString("Booking ID"), b.optString("CustomerId"), b.optString("Customer Name"),
                b.optString("Mobile Number"), b.optString("Device / Product"), b.optString("Problem / Item"),
                b.opt("Price")?.toString() ?: "0", b.optString("Status"), b.optString("Timestamp")
            )
        }
        addSection("Bookings & Repairs", listOf("Booking ID", "Customer ID", "Customer Name", "Mobile", "Device", "Problem", "Amount (INR)", "Status", "Date"), bRows)

        val cards = root.optJSONArray("digitalCards") ?: JSONArray()
        val cRows = (0 until cards.length()).mapNotNull { cards.optJSONObject(it) }.map { c ->
            listOf(c.optString("cardId"), c.optString("customerName"), c.optString("mobile"), c.optString("device"), c.optString("problem"), c.opt("amount")?.toString() ?: "0", c.optString("bookingDate"), c.optString("pickupDate"))
        }
        addSection("Golden Digital Cards", listOf("Card ID", "Customer Name", "Mobile", "Device", "Problem", "Amount", "Booking Date", "Pickup Date"), cRows)

        val students = root.optJSONArray("students") ?: JSONArray()
        val sRows = (0 until students.length()).mapNotNull { students.optJSONObject(it) }.map { s ->
            listOf(s.optString("id"), s.optString("name"), s.optString("mobile"), s.optString("college"), s.optString("rollNo"), s.optString("status"), s.optString("timestamp"))
        }
        addSection("Student Club IDs", listOf("ID", "Name", "Mobile", "College", "Roll No", "Status", "Date"), sRows)

        val products = root.optJSONArray("products") ?: JSONArray()
        val pRows = (0 until products.length()).mapNotNull { products.optJSONObject(it) }.map { p ->
            listOf(p.optString("id"), p.optString("category"), p.optString("name"), p.optString("brand"), p.opt("price")?.toString() ?: "0", p.opt("stock")?.toString() ?: "0")
        }
        addSection("Electronics Store", listOf("ID", "Category", "Product Name", "Brand", "Price", "Stock"), pRows)

        val books = root.optJSONArray("pdfBooks") ?: JSONArray()
        val bkRows = (0 until books.length()).mapNotNull { books.optJSONObject(it) }.map { bk ->
            listOf(bk.optString("id"), bk.optString("title"), bk.optString("category"), if (bk.optBoolean("locked", true)) "PIN Locked" else "Unlocked", bk.optString("driveUrl"), bk.optString("fileName"), bk.optString("addedAt"))
        }
        addSection("PDF Book Locker", listOf("Book ID", "Title", "Category", "Lock Status", "Google Drive Link", "File Name", "Added At"), bkRows)

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "Laxmi_Mobile_Shop_Master_Sheet.csv")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    private fun decodeBase64Bytes(raw: String): ByteArray? {
        return try {
            val comma = raw.indexOf(',')
            val b64 = if (comma >= 0) raw.substring(comma + 1) else raw
            Base64.decode(b64, Base64.DEFAULT)
        } catch (_: Exception) {
            null
        }
    }

    private fun createDriveFolder(accessToken: String, folderName: String): Pair<String, String> {
        val body = JSONObject().apply {
            put("name", folderName)
            put("mimeType", "application/vnd.google-apps.folder")
        }
        val resp = executeJsonRequest(
            method = "POST",
            url = "$DRIVE_FILES_URL?fields=id,name,webViewLink",
            accessToken = accessToken,
            jsonBody = body.toString(),
        )
        val id = resp.getString("id")
        val link = resp.optString("webViewLink").ifBlank { "https://drive.google.com/drive/folders/$id" }
        return id to link
    }

    private fun createSpreadsheetInFolder(
        accessToken: String,
        title: String,
        folderId: String,
    ): Pair<String, String> {
        val body = JSONObject().apply {
            put("name", title)
            put("mimeType", "application/vnd.google-apps.spreadsheet")
            if (folderId.isNotBlank()) {
                put("parents", JSONArray().put(folderId))
            }
        }
        val resp = executeJsonRequest(
            method = "POST",
            url = "$DRIVE_FILES_URL?fields=id,name,webViewLink",
            accessToken = accessToken,
            jsonBody = body.toString(),
        )
        val id = resp.getString("id")
        val link = resp.optString("webViewLink").ifBlank { "https://docs.google.com/spreadsheets/d/$id/edit" }
        return id to link
    }

    private fun ensureWorksheetTabsAndHeaders(accessToken: String, spreadsheetId: String) {
        val meta = executeJsonRequest(
            method = "GET",
            url = "$SHEETS_BASE_URL/$spreadsheetId?fields=sheets.properties",
            accessToken = accessToken,
            jsonBody = null,
        )
        val existingSheets = meta.optJSONArray("sheets") ?: JSONArray()
        val existingTitles = mutableSetOf<String>()
        var firstSheetId: Int? = null
        var firstSheetTitle = ""

        for (i in 0 until existingSheets.length()) {
            val props = existingSheets.optJSONObject(i)?.optJSONObject("properties") ?: continue
            val title = props.optString("title")
            if (i == 0) {
                firstSheetId = props.optInt("sheetId")
                firstSheetTitle = title
            }
            if (title.isNotBlank()) existingTitles.add(title)
        }

        val requests = JSONArray()
        val createdTabIds = mutableListOf<Int>()

        if (firstSheetId != null && !existingTitles.contains(TAB_NAMES[0]) &&
            (firstSheetTitle == "Sheet1" || existingTitles.size == 1)
        ) {
            requests.put(
                JSONObject().put(
                    "updateSheetProperties",
                    JSONObject().apply {
                        put(
                            "properties",
                            JSONObject().apply {
                                put("sheetId", firstSheetId)
                                put("title", TAB_NAMES[0])
                                put("gridProperties", JSONObject().put("frozenRowCount", 1))
                            }
                        )
                        put("fields", "title,gridProperties.frozenRowCount")
                    }
                )
            )
            existingTitles.add(TAB_NAMES[0])
            createdTabIds.add(firstSheetId)
        }

        for (tab in TAB_NAMES) {
            if (!existingTitles.contains(tab)) {
                requests.put(
                    JSONObject().put(
                        "addSheet",
                        JSONObject().put(
                            "properties",
                            JSONObject().apply {
                                put("title", tab)
                                put("gridProperties", JSONObject().put("frozenRowCount", 1))
                            }
                        )
                    )
                )
            }
        }

        if (requests.length() > 0) {
            val batchResp = executeJsonRequest(
                method = "POST",
                url = "$SHEETS_BASE_URL/$spreadsheetId:batchUpdate",
                accessToken = accessToken,
                jsonBody = JSONObject().put("requests", requests).toString(),
            )
            val replies = batchResp.optJSONArray("replies") ?: JSONArray()
            for (i in 0 until replies.length()) {
                val addedId = replies.optJSONObject(i)
                    ?.optJSONObject("addSheet")
                    ?.optJSONObject("properties")
                    ?.optInt("sheetId", -1) ?: -1
                if (addedId >= 0) createdTabIds.add(addedId)
            }
        }

        if (createdTabIds.isNotEmpty()) {
            val styleReqs = JSONArray()
            for (sid in createdTabIds) {
                styleReqs.put(
                    JSONObject().put(
                        "repeatCell",
                        JSONObject().apply {
                            put(
                                "range",
                                JSONObject().apply {
                                    put("sheetId", sid)
                                    put("startRowIndex", 0)
                                    put("endRowIndex", 1)
                                }
                            )
                            put(
                                "cell",
                                JSONObject().put(
                                    "userEnteredFormat",
                                    JSONObject().apply {
                                        put(
                                            "backgroundColor",
                                            JSONObject().apply {
                                                put("red", 0.027)
                                                put("green", 0.078)
                                                put("blue", 0.055)
                                            }
                                        )
                                        put(
                                            "textFormat",
                                            JSONObject().apply {
                                                put("bold", true)
                                                put(
                                                    "foregroundColor",
                                                    JSONObject().apply {
                                                        put("red", 0.768)
                                                        put("green", 0.960)
                                                        put("blue", 0.259)
                                                    }
                                                )
                                            }
                                        )
                                    }
                                )
                            )
                            put("fields", "userEnteredFormat(backgroundColor,textFormat)")
                        }
                    )
                )
            }
            executeJsonRequest(
                method = "POST",
                url = "$SHEETS_BASE_URL/$spreadsheetId:batchUpdate",
                accessToken = accessToken,
                jsonBody = JSONObject().put("requests", styleReqs).toString(),
            )
        }
    }

    private fun writeMasterPayloadToSheet(
        accessToken: String,
        spreadsheetId: String,
        payloadJson: String,
        aiSummaryNote: String,
    ): Int {
        val root = try {
            JSONObject(payloadJson)
        } catch (_: Exception) {
            JSONObject()
        }

        val clearRanges = JSONArray()
        for (tab in TAB_NAMES) clearRanges.put("'$tab'!A:Z")
        executeJsonRequest(
            method = "POST",
            url = "$SHEETS_BASE_URL/$spreadsheetId/values:batchClear",
            accessToken = accessToken,
            jsonBody = JSONObject().put("ranges", clearRanges).toString(),
        )

        val valueRanges = JSONArray()
        var totalRows = 0

        // Tab 1: Bookings_Repairs
        val bookingsRows = mutableListOf(
            listOf(
                "Booking ID", "Customer ID", "Customer Name", "Mobile Number",
                "Device / Product", "Brand", "Model", "Service / Problem",
                "Note", "Amount Paid (INR)", "Status", "Booking Date",
                "Completed Date", "Pickup Date", "Is Student"
            )
        )
        val bookings = root.optJSONArray("bookings") ?: JSONArray()
        for (i in 0 until bookings.length()) {
            val b = bookings.optJSONObject(i) ?: continue
            bookingsRows.add(
                listOf(
                    b.optString("Booking ID"),
                    b.optString("CustomerId"),
                    b.optString("Customer Name"),
                    b.optString("Mobile Number"),
                    b.optString("Device / Product"),
                    b.optString("Brand"),
                    b.optString("Model"),
                    b.optString("Problem / Item"),
                    b.optString("ProblemNote"),
                    b.opt("Price")?.toString() ?: "0",
                    b.optString("Status"),
                    b.optString("Timestamp"),
                    b.optString("CompletedAt"),
                    b.optString("ClosedAt"),
                    if (b.optBoolean("IsStudent", false)) "Yes" else "No"
                )
            )
            totalRows++
        }
        valueRanges.put(makeValueRange("Bookings_Repairs", bookingsRows))

        // Tab 2: Golden_Digital_Cards
        val cardRows = mutableListOf(
            listOf(
                "Card ID", "Customer ID", "Booking ID", "Customer Name",
                "Mobile Number", "Device", "Problem / Work", "Amount Paid (INR)",
                "Booking Date", "Pickup Date", "Shop Name", "Saved At"
            )
        )
        val cards = root.optJSONArray("digitalCards") ?: JSONArray()
        for (i in 0 until cards.length()) {
            val c = cards.optJSONObject(i) ?: continue
            cardRows.add(
                listOf(
                    c.optString("cardId"),
                    c.optString("customerId"),
                    c.optString("bookingId"),
                    c.optString("customerName"),
                    c.optString("mobile"),
                    c.optString("device"),
                    c.optString("problem"),
                    c.opt("amount")?.toString() ?: "0",
                    c.optString("bookingDate"),
                    c.optString("pickupDate"),
                    c.optString("shopName"),
                    c.optString("savedAt")
                )
            )
            totalRows++
        }
        valueRanges.put(makeValueRange("Golden_Digital_Cards", cardRows))

        // Tab 3: Student_Club_IDs
        val stuRows = mutableListOf(
            listOf(
                "Student ID", "Student Name", "Mobile Number", "School / College",
                "Roll No", "Coupon Code", "Verification Status", "AI Summary", "Timestamp"
            )
        )
        val students = root.optJSONArray("students") ?: JSONArray()
        for (i in 0 until students.length()) {
            val s = students.optJSONObject(i) ?: continue
            stuRows.add(
                listOf(
                    s.optString("id"),
                    s.optString("name"),
                    s.optString("mobile"),
                    s.optString("college"),
                    s.optString("rollNo"),
                    s.optString("discountCode"),
                    s.optString("status").ifBlank { if (s.optBoolean("aiVerified", false)) "Verified" else "Pending" },
                    s.optString("aiSummary"),
                    s.optString("timestamp")
                )
            )
            totalRows++
        }
        valueRanges.put(makeValueRange("Student_Club_IDs", stuRows))

        // Tab 4: Electronics_Store
        val prodRows = mutableListOf(
            listOf(
                "Product ID", "Category", "Product Name", "Brand",
                "Selling Price (INR)", "MRP (INR)", "Stock", "Warranty", "Badge"
            )
        )
        val products = root.optJSONArray("products") ?: JSONArray()
        for (i in 0 until products.length()) {
            val p = products.optJSONObject(i) ?: continue
            prodRows.add(
                listOf(
                    p.optString("id"),
                    p.optString("category"),
                    p.optString("name"),
                    p.optString("brand"),
                    p.opt("price")?.toString() ?: "0",
                    p.opt("mrp")?.toString() ?: "0",
                    p.opt("stock")?.toString() ?: "0",
                    p.optString("warranty"),
                    p.optString("badge")
                )
            )
            totalRows++
        }
        valueRanges.put(makeValueRange("Electronics_Store", prodRows))

        // Tab 5: Video_Gallery
        val vidRows = mutableListOf(
            listOf("Video ID", "Category", "Title", "Duration", "Views", "External Link / Type", "Description")
        )
        val videos = root.optJSONArray("videos") ?: JSONArray()
        for (i in 0 until videos.length()) {
            val v = videos.optJSONObject(i) ?: continue
            val linkType = when {
                v.optString("mediaBlobKey").isNotBlank() -> "Owner Device Video"
                v.optString("url").isNotBlank() -> v.optString("url")
                else -> "AI Studio Playable Video"
            }
            vidRows.add(
                listOf(
                    v.optString("id"),
                    v.optString("category"),
                    v.optString("title"),
                    v.optString("duration"),
                    v.optString("views"),
                    linkType,
                    v.optString("desc")
                )
            )
            totalRows++
        }
        valueRanges.put(makeValueRange("Video_Gallery", vidRows))

        // Tab 6: Offers_Coupons
        val offerRows = mutableListOf(
            listOf("Offer ID", "Badge", "Title", "Coupon Code", "Description")
        )
        val offers = root.optJSONArray("offers") ?: JSONArray()
        for (i in 0 until offers.length()) {
            val o = offers.optJSONObject(i) ?: continue
            offerRows.add(
                listOf(
                    o.optString("id"),
                    o.optString("badge"),
                    o.optString("title"),
                    o.optString("code"),
                    o.optString("desc")
                )
            )
            totalRows++
        }
        valueRanges.put(makeValueRange("Offers_Coupons", offerRows))

        // Tab 7: Accounts_Ledger
        val ledRows = mutableListOf(
            listOf("Transaction ID", "Type", "Category", "Amount (INR)", "Note", "Date")
        )
        val ledger = root.optJSONArray("ledger") ?: JSONArray()
        for (i in 0 until ledger.length()) {
            val l = ledger.optJSONObject(i) ?: continue
            ledRows.add(
                listOf(
                    l.optString("id"),
                    l.optString("type"),
                    l.optString("category"),
                    l.opt("amount")?.toString() ?: "0",
                    l.optString("note"),
                    l.optString("date")
                )
            )
            totalRows++
        }
        valueRanges.put(makeValueRange("Accounts_Ledger", ledRows))

        // Tab 8: Settings_Links + Gemini AI Executive Note
        val setRows = mutableListOf(
            listOf("Setting Key", "Value", "Updated At")
        )
        val nowIso = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        val social = root.optJSONObject("social") ?: JSONObject()
        val otp = root.optJSONObject("otp") ?: JSONObject()
        setRows.add(listOf("Instagram URL", social.optString("instagram"), nowIso))
        setRows.add(listOf("Facebook URL", social.optString("facebook"), nowIso))
        setRows.add(listOf("WhatsApp Channel", social.optString("whatsapp"), nowIso))
        setRows.add(listOf("YouTube Channel", social.optString("youtube"), nowIso))
        setRows.add(listOf("Google Maps Link", social.optString("maps"), nowIso))
        setRows.add(listOf("Apps Script Webhook", social.optString("webAppUrl"), nowIso))
        setRows.add(listOf("OTP Mode", otp.optString("mode", "preview"), nowIso))
        setRows.add(listOf("OTP Webhook URL", otp.optString("webhookUrl"), nowIso))
        if (aiSummaryNote.isNotBlank()) {
            setRows.add(listOf("Gemini AI Business Summary", aiSummaryNote, nowIso))
        }
        totalRows += setRows.size - 1
        valueRanges.put(makeValueRange("Settings_Links", setRows))

        // Tab 9: PDF_Book_Locker
        val bookRows = mutableListOf(
            listOf("Book ID", "Title", "Category", "Lock Status", "Google Drive Link", "File Name", "Notes", "Added At")
        )
        val books = root.optJSONArray("pdfBooks") ?: JSONArray()
        for (i in 0 until books.length()) {
            val bk = books.optJSONObject(i) ?: continue
            bookRows.add(
                listOf(
                    bk.optString("id"),
                    bk.optString("title"),
                    bk.optString("category"),
                    if (bk.optBoolean("locked", true)) "PIN Locked" else "Unlocked",
                    bk.optString("driveUrl"),
                    bk.optString("fileName"),
                    bk.optString("notes"),
                    bk.optString("addedAt"),
                )
            )
            totalRows++
        }
        valueRanges.put(makeValueRange("PDF_Book_Locker", bookRows))

        val batchBody = JSONObject().apply {
            put("valueInputOption", "USER_ENTERED")
            put("data", valueRanges)
        }
        executeJsonRequest(
            method = "POST",
            url = "$SHEETS_BASE_URL/$spreadsheetId/values:batchUpdate",
            accessToken = accessToken,
            jsonBody = batchBody.toString(),
        )
        return totalRows
    }

    private fun makeValueRange(tabName: String, rows: List<List<String>>): JSONObject {
        val valuesArr = JSONArray()
        for (row in rows) {
            val rowArr = JSONArray()
            for (cell in row) rowArr.put(cell)
            valuesArr.put(rowArr)
        }
        return JSONObject().apply {
            put("range", "'$tabName'!A1")
            put("majorDimension", "ROWS")
            put("values", valuesArr)
        }
    }

    private fun executeJsonRequest(
        method: String,
        url: String,
        accessToken: String,
        jsonBody: String?,
    ): JSONObject {
        val builder = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .header("Accept", "application/json")

        when (method) {
            "GET" -> builder.get()
            "POST" -> builder.post((jsonBody ?: "{}").toRequestBody(JSON_MEDIA))
            "PUT" -> builder.put((jsonBody ?: "{}").toRequestBody(JSON_MEDIA))
        }

        httpClient.newCall(builder.build()).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val errMsg = try {
                    JSONObject(text).optJSONObject("error")?.optString("message").orEmpty()
                } catch (_: Exception) {
                    ""
                }.ifBlank { "HTTP ${resp.code}: Drive/Sheets request failed" }
                throw IllegalStateException(errMsg)
            }
            return if (text.isBlank()) JSONObject() else JSONObject(text)
        }
    }

    fun extractSpreadsheetId(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return ""
        val match = Regex("/spreadsheets/d/([a-zA-Z0-9-_]+)").find(trimmed)
        if (match != null) return match.groupValues[1]
        return if (trimmed.matches(Regex("[a-zA-Z0-9-_]{15,}"))) trimmed else ""
    }
}
