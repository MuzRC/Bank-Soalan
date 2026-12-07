package com.muz.banksoalan.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.muz.banksoalan.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class PublishProgressState(
    val current: Int = 0,
    val total: Int = 0,
    val currentKey: String = "",
    val fileLabel: String = ""
)

data class PublishResultSummary(
    val totalAttempted: Int,
    val succeededKeys: List<String>,
    val failedDetails: List<String>,
    val succeededWebpCount: Int = 0,
    val succeededVectorCount: Int = 0
) {
    val isAllSuccess: Boolean
        get() = totalAttempted > 0 && succeededKeys.size == totalAttempted && failedDetails.isEmpty()
}

data class ExportZipSummary(
    val totalCount: Int,
    val webpCount: Int,
    val vectorCount: Int
)

class GitHubImagePublisher(
    context: Context,
    private val questionImageRepository: QuestionImageRepository
) {
    private val appContext = context.applicationContext

    suspend fun testConnection(token: String): Result<String> = withContext(Dispatchers.IO) {
        val cleaned = token.trim()
        if (cleaned.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Token GitHub masih kosong."))
        }
        try {
            val conn = openGitHubConnection(
                urlStr = "$GITHUB_API_BASE/repos/$REPO_OWNER/$REPO_NAME",
                method = "GET",
                token = cleaned
            )
            try {
                val code = conn.responseCode
                val body = readResponseBody(conn, code)
                when (code) {
                    in 200..299 -> {
                        val obj = JSONObject(body)
                        val fullName = obj.optString("full_name", "$REPO_OWNER/$REPO_NAME")
                        val permissions = obj.optJSONObject("permissions")
                        val canPush = permissions?.optBoolean("push", true) ?: true
                        if (!canPush) {
                            Result.failure(
                                IllegalStateException(
                                    "Token sah untuk $fullName, tetapi tiada kebenaran menulis. Pastikan Contents ditetapkan kepada Read and write."
                                )
                            )
                        } else {
                            Result.success("Sambungan berjaya ke $fullName! Token sedia menghantar gambar dan vektor OTA.")
                        }
                    }
                    401 -> Result.failure(IllegalStateException("Token tidak sah atau telah tamat tempoh (HTTP 401)."))
                    403 -> Result.failure(IllegalStateException("Akses ditolak oleh GitHub (HTTP 403). Semak kebenaran Contents: Read and write."))
                    404 -> Result.failure(IllegalStateException("Repositori $REPO_OWNER/$REPO_NAME tidak ditemui atau tidak dipilih dalam skop token (HTTP 404)."))
                    else -> Result.failure(IllegalStateException("Ralat GitHub HTTP $code: ${extractGitHubMessage(body)}"))
                }
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghubungi GitHub: ${e.message ?: "Ralat rangkaian"}"))
        }
    }

    /**
     * Mengambil teks XML vektor bersih (bukan binari APK) bagi sesuatu kunci gambar:
     * 1) Draf/OTA/Aset vektor tempatan jika wujud.
     * 2) Vektor OTA di GitHub (bank_soalan/vektor/<kunci>.xml).
     * 3) Vektor asal sumber di GitHub (app/src/main/res/drawable/q_<kunci>.xml).
     */
    suspend fun fetchSourceVectorXml(imageKey: String): Result<String> = withContext(Dispatchers.IO) {
        val safeKey = imageKey.trim().replace(Regex("[^a-zA-Z0-9_-]"), "")
        if (safeKey.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Kunci vektor tidak sah."))
        }

        // 1. Utamakan teks XML vektor tempatan terkini (draf/OTA/aset) jika ada
        val localXml = questionImageRepository.readBestLocalVectorXml(safeKey)
        if (!localXml.isNullOrBlank() && localXml.contains("<vector")) {
            return@withContext Result.success(localXml.trim() + "\n")
        }

        // 2. Tarik teks mentah dari GitHub (cuba vektor OTA dulu, kemudian drawable asal)
        val candidateUrls = listOf(
            "$RAW_GITHUB_BASE/$REMOTE_VECTORS_DIR/$safeKey.xml",
            "$RAW_GITHUB_BASE/$REMOTE_DRAWABLE_DIR/q_$safeKey.xml"
        )
        var lastError: String? = null
        for (url in candidateUrls) {
            try {
                val text = fetchRawPublicText(url)
                if (text != null && text.contains("<vector")) {
                    return@withContext Result.success(text.trim() + "\n")
                }
            } catch (e: Exception) {
                lastError = e.message
            }
        }

        Result.failure(
            Exception(
                "Gagal memuat turun teks XML vektor untuk '$safeKey'. Pastikan sambungan internet aktif dan fail wujud di GitHub." +
                    if (!lastError.isNullOrBlank()) " ($lastError)" else ""
            )
        )
    }

    suspend fun saveTextToUri(outputUri: Uri, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val out = appContext.contentResolver.openOutputStream(outputUri)
                ?: return@withContext Result.failure(IllegalStateException("Gagal membuka lokasi simpanan fail."))
            out.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
                stream.flush()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan fail: ${e.message ?: "Ralat storan"}"))
        }
    }

    /**
     * Menghantar semua draf tempatan (WebP dan Vektor XML) ke GitHub secara serentak.
     * Apabila jenis media berubah untuk sesuatu kunci (contohnya Vektor -> WebP atau sebaliknya),
     * fail jenis lama di GitHub akan dipadamkan secara automatik supaya tiada pertindihan.
     */
    suspend fun publishAllDraftMedia(
        token: String,
        onProgress: (PublishProgressState) -> Unit
    ): PublishResultSummary = withContext(Dispatchers.IO) {
        val cleanedToken = token.trim()
        val allKeys = questionImageRepository.getAllDevDraftKeys()
        if (cleanedToken.isEmpty() || allKeys.isEmpty()) {
            return@withContext PublishResultSummary(
                totalAttempted = allKeys.size,
                succeededKeys = emptyList(),
                failedDetails = listOf("Token GitHub atau senarai draf tidak sah.")
            )
        }

        val succeeded = mutableListOf<String>()
        val failed = mutableListOf<String>()
        var webpSuccess = 0
        var vectorSuccess = 0

        allKeys.forEachIndexed { index, key ->
            val status = questionImageRepository.getMediaStatus(key)
            val isVectorDraft = status == QuestionMediaStatus.DEV_DRAFT_VECTOR
            val fileLabel = if (isVectorDraft) "$key.xml" else "$key.webp"

            withContext(Dispatchers.Main) {
                onProgress(
                    PublishProgressState(
                        current = index + 1,
                        total = allKeys.size,
                        currentKey = key,
                        fileLabel = fileLabel
                    )
                )
            }

            val draftFile = if (isVectorDraft) {
                questionImageRepository.getDevVectorDraftFile(key)
            } else {
                questionImageRepository.getDevDraftFile(key)
            }

            if (!draftFile.exists() || draftFile.length() == 0L) {
                failed.add("$fileLabel: Fail draf tidak ditemui.")
                return@forEachIndexed
            }

            try {
                val bytes = draftFile.readBytes()
                val remotePath = if (isVectorDraft) {
                    "$REMOTE_VECTORS_DIR/$key.xml"
                } else {
                    "$REMOTE_IMAGES_DIR/$key.webp"
                }
                val oppositeRemotePath = if (isVectorDraft) {
                    "$REMOTE_IMAGES_DIR/$key.webp"
                } else {
                    "$REMOTE_VECTORS_DIR/$key.xml"
                }

                val existingSha = fetchExistingFileSha(cleanedToken, remotePath)
                val contentB64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val commitMsg = if (isVectorDraft) {
                    "kemaskini: vektor soalan $key.xml melalui Dev Mode"
                } else {
                    "kemaskini: gambar soalan $key.webp melalui Dev Mode"
                }

                val payload = JSONObject().apply {
                    put("message", commitMsg)
                    put("content", contentB64)
                    put("branch", TARGET_BRANCH)
                    if (!existingSha.isNullOrBlank()) {
                        put("sha", existingSha)
                    }
                }

                val uploadResult = putRemoteFile(cleanedToken, remotePath, payload.toString())
                if (uploadResult.isSuccess) {
                    // Padam fail jenis berlawanan di GitHub jika wujud supaya pengguna sentiasa dapat versi muktamad
                    try {
                        val oppositeSha = fetchExistingFileSha(cleanedToken, oppositeRemotePath)
                        if (!oppositeSha.isNullOrBlank()) {
                            val delMsg = "kemaskini: buang fail lama $oppositeRemotePath diganti oleh $fileLabel"
                            deleteRemoteFile(cleanedToken, oppositeRemotePath, oppositeSha, delMsg)
                        }
                    } catch (_: Exception) {
                        // Jangan gagalkan status muat naik utama jika pembersihan fail lama tergendala sementara
                    }

                    if (isVectorDraft) {
                        questionImageRepository.promoteDevVectorDraftToOta(key)
                        vectorSuccess += 1
                    } else {
                        questionImageRepository.promoteDevDraftToOta(key)
                        webpSuccess += 1
                    }
                    succeeded.add(fileLabel)
                } else {
                    val errMsg = uploadResult.exceptionOrNull()?.message ?: "Ralat muat naik"
                    failed.add("$fileLabel: $errMsg")
                    if (errMsg.contains("HTTP 401") || errMsg.contains("HTTP 403")) {
                        return@withContext PublishResultSummary(
                            totalAttempted = allKeys.size,
                            succeededKeys = succeeded,
                            failedDetails = failed,
                            succeededWebpCount = webpSuccess,
                            succeededVectorCount = vectorSuccess
                        )
                    }
                }
            } catch (e: Exception) {
                failed.add("$fileLabel: ${e.message ?: "Ralat rangkaian"}")
            }
        }

        PublishResultSummary(
            totalAttempted = allKeys.size,
            succeededKeys = succeeded,
            failedDetails = failed,
            succeededWebpCount = webpSuccess,
            succeededVectorCount = vectorSuccess
        )
    }

    suspend fun publishDraftImages(
        token: String,
        imageKeys: List<String>,
        onProgress: (PublishProgressState) -> Unit
    ): PublishResultSummary {
        return publishAllDraftMedia(token, onProgress)
    }

    suspend fun exportAllDraftsToZip(outputUri: Uri): Result<ExportZipSummary> = withContext(Dispatchers.IO) {
        val allKeys = questionImageRepository.getAllDevDraftKeys()
        if (allKeys.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Tiada draf gambar atau vektor untuk dieksport."))
        }
        return@withContext try {
            var webpCount = 0
            var vectorCount = 0
            val outStream = appContext.contentResolver.openOutputStream(outputUri)
                ?: return@withContext Result.failure(IllegalStateException("Gagal membuka lokasi simpanan fail ZIP."))

            ZipOutputStream(BufferedOutputStream(outStream)).use { zos ->
                for (key in allKeys) {
                    val status = questionImageRepository.getMediaStatus(key)
                    if (status == QuestionMediaStatus.DEV_DRAFT_VECTOR) {
                        val file = questionImageRepository.getDevVectorDraftFile(key)
                        if (file.exists() && file.length() > 0L) {
                            zos.putNextEntry(ZipEntry("$REMOTE_VECTORS_DIR/$key.xml"))
                            zos.write(file.readBytes())
                            zos.closeEntry()
                            vectorCount += 1
                        }
                    } else if (status == QuestionMediaStatus.DEV_DRAFT_WEBP) {
                        val file = questionImageRepository.getDevDraftFile(key)
                        if (file.exists() && file.length() > 0L) {
                            zos.putNextEntry(ZipEntry("$REMOTE_IMAGES_DIR/$key.webp"))
                            zos.write(file.readBytes())
                            zos.closeEntry()
                            webpCount += 1
                        }
                    }
                }
            }

            val total = webpCount + vectorCount
            if (total == 0) {
                Result.failure(IllegalStateException("Tiada fail draf sah ditemui untuk dimasukkan ke dalam ZIP."))
            } else {
                Result.success(ExportZipSummary(totalCount = total, webpCount = webpCount, vectorCount = vectorCount))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengeksport ZIP: ${e.message ?: "Ralat storan"}"))
        }
    }

    suspend fun exportDraftsToZip(
        outputUri: Uri,
        imageKeys: List<String>
    ): Result<Int> {
        return exportAllDraftsToZip(outputUri).map { it.totalCount }
    }

    private fun fetchRawPublicText(urlStr: String): String? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "BankSoalan-Android/${BuildConfig.VERSION_NAME}")
        }
        try {
            val code = conn.responseCode
            if (code == 404) return null
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchExistingFileSha(token: String, remotePath: String): String? {
        val url = "$GITHUB_API_BASE/repos/$REPO_OWNER/$REPO_NAME/contents/$remotePath?ref=$TARGET_BRANCH"
        val conn = openGitHubConnection(url, "GET", token)
        try {
            val code = conn.responseCode
            val body = readResponseBody(conn, code)
            return when (code) {
                200 -> JSONObject(body).optString("sha", "").ifBlank { null }
                404 -> null
                401 -> throw IllegalStateException("Token tidak sah atau tamat tempoh (HTTP 401).")
                403 -> throw IllegalStateException("Tiada kebenaran membaca fail repo (HTTP 403).")
                else -> throw IllegalStateException("Gagal menyemak fail sedia ada (HTTP $code): ${extractGitHubMessage(body)}")
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun putRemoteFile(token: String, remotePath: String, jsonBody: String): Result<Unit> {
        val url = "$GITHUB_API_BASE/repos/$REPO_OWNER/$REPO_NAME/contents/$remotePath"
        val conn = openGitHubConnection(url, "PUT", token).apply {
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        try {
            conn.outputStream.use { os ->
                os.write(jsonBody.toByteArray(Charsets.UTF_8))
                os.flush()
            }
            val code = conn.responseCode
            val body = readResponseBody(conn, code)
            return when (code) {
                200, 201 -> Result.success(Unit)
                401 -> Result.failure(IllegalStateException("Token tidak sah atau tamat tempoh (HTTP 401)."))
                403 -> Result.failure(IllegalStateException("Akses menulis ditolak (HTTP 403). Pastikan Contents: Read and write diaktifkan."))
                404 -> Result.failure(IllegalStateException("Repositori tidak ditemui dalam skop token (HTTP 404)."))
                409 -> Result.failure(IllegalStateException("Konflik versi fail di GitHub (HTTP 409). Cuba hantar semula."))
                422 -> Result.failure(IllegalStateException("Data fail tidak diterima oleh GitHub (HTTP 422): ${extractGitHubMessage(body)}"))
                else -> Result.failure(IllegalStateException("Gagal muat naik (HTTP $code): ${extractGitHubMessage(body)}"))
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun deleteRemoteFile(
        token: String,
        remotePath: String,
        sha: String,
        commitMessage: String
    ): Result<Unit> {
        val url = "$GITHUB_API_BASE/repos/$REPO_OWNER/$REPO_NAME/contents/$remotePath"
        val payload = JSONObject().apply {
            put("message", commitMessage)
            put("sha", sha)
            put("branch", TARGET_BRANCH)
        }.toString()
        val conn = openGitHubConnection(url, "DELETE", token).apply {
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        try {
            conn.outputStream.use { os ->
                os.write(payload.toByteArray(Charsets.UTF_8))
                os.flush()
            }
            val code = conn.responseCode
            val body = readResponseBody(conn, code)
            return when (code) {
                200, 204, 404 -> Result.success(Unit)
                else -> Result.failure(IllegalStateException("Gagal memadam fail lama (HTTP $code): ${extractGitHubMessage(body)}"))
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun openGitHubConnection(
        urlStr: String,
        method: String,
        token: String
    ): HttpURLConnection {
        return (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 20000
            readTimeout = 30000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", "BankSoalan-Android/${BuildConfig.VERSION_NAME}")
        }
    }

    private fun readResponseBody(conn: HttpURLConnection, statusCode: Int): String {
        val stream = if (statusCode in 200..299) conn.inputStream else conn.errorStream
        return stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
    }

    private fun extractGitHubMessage(body: String): String {
        return try {
            JSONObject(body).optString("message", "").ifBlank { "Tiada perincian" }
        } catch (_: Exception) {
            body.take(120).ifBlank { "Tiada perincian" }
        }
    }

    companion object {
        private const val GITHUB_API_BASE = "https://api.github.com"
        private const val RAW_GITHUB_BASE = "https://raw.githubusercontent.com/MuzRC/Bank-Soalan/main"
        private const val REPO_OWNER = "MuzRC"
        private const val REPO_NAME = "Bank-Soalan"
        private const val TARGET_BRANCH = "main"
        private const val REMOTE_IMAGES_DIR = "bank_soalan/gambar"
        private const val REMOTE_VECTORS_DIR = "bank_soalan/vektor"
        private const val REMOTE_DRAWABLE_DIR = "app/src/main/res/drawable"

        const val DEFAULT_EXPORT_ZIP_NAME = "media_soalan_ota.zip"
        const val TERMUX_MANUAL_PUSH_CMD =
            "cd ~/Bank-Soalan && git pull --rebase && unzip -o ~/storage/downloads/media_soalan_ota.zip -d ~/Bank-Soalan && git add bank_soalan/ && git commit -m \"kemaskini: gambar dan vektor soalan ota\" && git push origin main"
    }
}
