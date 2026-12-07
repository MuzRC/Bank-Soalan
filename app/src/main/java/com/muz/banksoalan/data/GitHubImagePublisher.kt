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
    val currentKey: String = ""
)

data class PublishResultSummary(
    val totalAttempted: Int,
    val succeededKeys: List<String>,
    val failedDetails: List<String>
) {
    val isAllSuccess: Boolean
        get() = totalAttempted > 0 && succeededKeys.size == totalAttempted && failedDetails.isEmpty()
}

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
                            Result.success("Sambungan berjaya ke $fullName! Token sedia menghantar gambar OTA.")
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

    suspend fun publishDraftImages(
        token: String,
        imageKeys: List<String>,
        onProgress: (PublishProgressState) -> Unit
    ): PublishResultSummary = withContext(Dispatchers.IO) {
        val cleanedToken = token.trim()
        val distinctKeys = imageKeys.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleanedToken.isEmpty() || distinctKeys.isEmpty()) {
            return@withContext PublishResultSummary(
                totalAttempted = distinctKeys.size,
                succeededKeys = emptyList(),
                failedDetails = listOf("Token GitHub atau senarai draf gambar tidak sah.")
            )
        }

        val succeeded = mutableListOf<String>()
        val failed = mutableListOf<String>()

        distinctKeys.forEachIndexed { index, key ->
            withContext(Dispatchers.Main) {
                onProgress(
                    PublishProgressState(
                        current = index + 1,
                        total = distinctKeys.size,
                        currentKey = key
                    )
                )
            }

            val draftFile = questionImageRepository.getDevDraftFile(key)
            if (!draftFile.exists() || draftFile.length() == 0L) {
                failed.add("$key: Fail draf tidak ditemui.")
                return@forEachIndexed
            }

            try {
                val bytes = draftFile.readBytes()
                val remotePath = "$REMOTE_IMAGES_DIR/$key.webp"
                val existingSha = fetchExistingFileSha(cleanedToken, remotePath)

                val contentB64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val payload = JSONObject().apply {
                    put("message", "kemaskini: gambar soalan $key.webp melalui Dev Mode")
                    put("content", contentB64)
                    put("branch", TARGET_BRANCH)
                    if (!existingSha.isNullOrBlank()) {
                        put("sha", existingSha)
                    }
                }

                val uploadResult = putRemoteFile(cleanedToken, remotePath, payload.toString())
                if (uploadResult.isSuccess) {
                    questionImageRepository.promoteDevDraftToOta(key)
                    succeeded.add(key)
                } else {
                    val errMsg = uploadResult.exceptionOrNull()?.message ?: "Ralat muat naik"
                    failed.add("$key: $errMsg")
                    if (errMsg.contains("HTTP 401") || errMsg.contains("HTTP 403")) {
                        // Berhenti awal jika token tidak sah atau tiada izin menulis
                        return@withContext PublishResultSummary(
                            totalAttempted = distinctKeys.size,
                            succeededKeys = succeeded,
                            failedDetails = failed
                        )
                    }
                }
            } catch (e: Exception) {
                failed.add("$key: ${e.message ?: "Ralat rangkaian"}")
            }
        }

        PublishResultSummary(
            totalAttempted = distinctKeys.size,
            succeededKeys = succeeded,
            failedDetails = failed
        )
    }

    suspend fun exportDraftsToZip(
        outputUri: Uri,
        imageKeys: List<String>
    ): Result<Int> = withContext(Dispatchers.IO) {
        val distinctKeys = imageKeys.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (distinctKeys.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Tiada draf gambar untuk dieksport."))
        }
        return@withContext try {
            var exportedCount = 0
            val outStream = appContext.contentResolver.openOutputStream(outputUri)
                ?: return@withContext Result.failure(IllegalStateException("Gagal membuka lokasi simpanan fail ZIP."))

            ZipOutputStream(BufferedOutputStream(outStream)).use { zos ->
                for (key in distinctKeys) {
                    val file = questionImageRepository.getDevDraftFile(key)
                    if (file.exists() && file.length() > 0L) {
                        val entry = ZipEntry("$REMOTE_IMAGES_DIR/$key.webp")
                        zos.putNextEntry(entry)
                        zos.write(file.readBytes())
                        zos.closeEntry()
                        exportedCount += 1
                    }
                }
            }

            if (exportedCount == 0) {
                Result.failure(IllegalStateException("Tiada fail draf sah ditemui untuk dimasukkan ke dalam ZIP."))
            } else {
                Result.success(exportedCount)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengeksport ZIP: ${e.message ?: "Ralat storan"}"))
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
        private const val REPO_OWNER = "MuzRC"
        private const val REPO_NAME = "Bank-Soalan"
        private const val TARGET_BRANCH = "main"
        private const val REMOTE_IMAGES_DIR = "bank_soalan/gambar"

        const val DEFAULT_EXPORT_ZIP_NAME = "gambar_soalan_webp.zip"
        const val TERMUX_MANUAL_PUSH_CMD =
            "cd ~/Bank-Soalan && git pull --rebase && unzip -o ~/storage/downloads/gambar_soalan_webp.zip -d ~/Bank-Soalan && git add bank_soalan/gambar && git commit -m \"kemaskini: gambar soalan webp\" && git push origin main"
    }
}
