package com.muz.banksoalan.data

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.muz.banksoalan.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class ApkUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String,
    val updatedAt: String
)

data class UpdateCheckResult(
    val apkUpdate: ApkUpdateInfo?,
    val apkUpToDate: Boolean,
    val syncedQuestionFiles: Int,
    val totalManifestFiles: Int,
    val summaryMessage: String
)

enum class ApkDownloadStatus {
    IDLE,
    DOWNLOADING,
    COMPLETED,
    FAILED
}

data class ApkDownloadProgress(
    val status: ApkDownloadStatus = ApkDownloadStatus.IDLE,
    val progressPercent: Int = 0,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = -1L,
    val downloadedFile: File? = null,
    val versionName: String = "",
    val versionCode: Int = 0,
    val errorMessage: String? = null
)

class UpdateManager(
    context: Context,
    private val questionRepository: QuestionRepository
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_UPDATE, Context.MODE_PRIVATE)

    suspend fun checkAllUpdates(): Result<UpdateCheckResult> = withContext(Dispatchers.IO) {
        try {
            // 1. Semak OTA Bank Soalan (manifest.json)
            var syncedCount = 0
            var totalManifestFiles = 0
            try {
                val manifestRaw = fetchUrlText(MANIFEST_RAW_URL)
                val manifestObj = JSONObject(manifestRaw)
                val filesObj = manifestObj.optJSONObject("files")
                if (filesObj != null) {
                    val keys = filesObj.keys()
                    while (keys.hasNext()) {
                        val relPath = keys.next()
                        totalManifestFiles += 1
                        val entry = filesObj.getJSONObject(relPath)
                        val remoteVersion = entry.optInt("version", 1)
                        val remoteSha = entry.optString("sha256", "")
                        val localVersion = prefs.getInt("qver_$relPath", 0)
                        val localSha = prefs.getString("qsha_$relPath", "") ?: ""

                        val needsDownload = remoteVersion > localVersion ||
                            (remoteSha.isNotEmpty() && remoteSha != localSha) ||
                            !questionRepository.hasOverride(relPath)

                        if (needsDownload) {
                            val jsonRaw = fetchUrlText("$BANK_SOALAN_RAW_BASE/$relPath")
                            val saved = questionRepository.validateAndSaveOverride(relPath, jsonRaw)
                            if (saved.isSuccess) {
                                prefs.edit()
                                    .putInt("qver_$relPath", remoteVersion)
                                    .putString("qsha_$relPath", remoteSha)
                                    .apply()
                                syncedCount += 1
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Teruskan semakan APK walaupun manifest gagal sementara
            }

            // 2. Semak Versi APK (version.json)
            val versionRaw = fetchUrlText(VERSION_RAW_URL)
            val vObj = JSONObject(versionRaw)
            val remoteCode = vObj.optInt("versionCode", 0)
            val remoteName = vObj.optString("versionName", "1.0.0")
            val apkUrl = vObj.optString("apkUrl", vObj.optString("downloadUrl", ""))
            val notes = vObj.optString("releaseNotes", "")
            val updatedAt = vObj.optString("updatedAt", "")

            val hasNewApk = remoteCode > BuildConfig.VERSION_CODE && apkUrl.isNotBlank()
            val apkInfo = if (hasNewApk) {
                ApkUpdateInfo(
                    versionCode = remoteCode,
                    versionName = remoteName,
                    apkUrl = apkUrl,
                    releaseNotes = notes,
                    updatedAt = updatedAt
                )
            } else {
                null
            }

            val summary = buildString {
                if (apkInfo != null) {
                    append("Versi APK baharu v${apkInfo.versionName} tersedia! ")
                } else {
                    append("Aplikasi sudah versi terkini (v${BuildConfig.VERSION_NAME}). ")
                }
                if (syncedCount > 0) {
                    append("$syncedCount fail bank soalan baharu berjaya disegerakkan.")
                } else {
                    append("Semua bank soalan juga sudah terkini.")
                }
            }

            Result.success(
                UpdateCheckResult(
                    apkUpdate = apkInfo,
                    apkUpToDate = apkInfo == null,
                    syncedQuestionFiles = syncedCount,
                    totalManifestFiles = totalManifestFiles,
                    summaryMessage = summary
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyemak kemas kini. Pastikan internet aktif. (${e.message ?: "Ralat rangkaian"})"))
        }
    }

    /**
     * Memulakan muat turun APK melalui Android DownloadManager.
     * Berjalan di latar belakang walaupun skrin telefon dimatikan (screen off).
     */
    fun startBackgroundApkDownload(info: ApkUpdateInfo): Long {
        val fileName = "BankSoalan-v${info.versionName}.apk"
        val destDir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val existing = if (destDir != null) File(destDir, fileName) else null
        if (existing != null && existing.exists()) {
            existing.delete()
        }

        val request = DownloadManager.Request(Uri.parse(info.apkUrl))
            .setTitle("Kemas Kini Bank Soalan v${info.versionName}")
            .setDescription("Memuat turun fail APK di latar belakang...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setMimeType("application/vnd.android.package-archive")
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)
            .setDestinationInExternalFilesDir(appContext, Environment.DIRECTORY_DOWNLOADS, fileName)

        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = dm.enqueue(request)
        prefs.edit()
            .putLong(KEY_PENDING_DOWNLOAD_ID, downloadId)
            .putString(KEY_PENDING_APK_FILENAME, fileName)
            .putString(KEY_PENDING_APK_VERSION_NAME, info.versionName)
            .putInt(KEY_PENDING_APK_VERSION_CODE, info.versionCode)
            .remove(KEY_READY_APK_FILENAME)
            .remove(KEY_READY_APK_VERSION_NAME)
            .remove(KEY_READY_APK_VERSION_CODE)
            .apply()
        return downloadId
    }

    /**
     * Membaca status dan kemajuan muat turun semasa secara langsung daripada DownloadManager.
     * Jika muat turun sudah tamat, simpan rujukan fail APK supaya butang 'Pasang APK Sekarang' kekal tersedia.
     */
    fun syncCurrentDownloadState(): ApkDownloadProgress {
        val pendingId = getPendingDownloadId()
        if (pendingId != -1L) {
            val pendingVersionName = prefs.getString(KEY_PENDING_APK_VERSION_NAME, "") ?: ""
            val pendingVersionCode = prefs.getInt(KEY_PENDING_APK_VERSION_CODE, 0)
            val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val query = DownloadManager.Query().setFilterById(pendingId)
            try {
                dm.query(query)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                        val downloadedIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                        val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)

                        val status = if (statusIdx >= 0) cursor.getInt(statusIdx) else DownloadManager.STATUS_FAILED
                        val downloaded = if (downloadedIdx >= 0) cursor.getLong(downloadedIdx).coerceAtLeast(0L) else 0L
                        val total = if (totalIdx >= 0) cursor.getLong(totalIdx) else -1L

                        return when (status) {
                            DownloadManager.STATUS_PENDING,
                            DownloadManager.STATUS_PAUSED,
                            DownloadManager.STATUS_RUNNING -> {
                                val pct = if (total > 0L) {
                                    ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                                } else {
                                    -1
                                }
                                ApkDownloadProgress(
                                    status = ApkDownloadStatus.DOWNLOADING,
                                    progressPercent = pct,
                                    bytesDownloaded = downloaded,
                                    totalBytes = total,
                                    versionName = pendingVersionName,
                                    versionCode = pendingVersionCode
                                )
                            }
                            DownloadManager.STATUS_SUCCESSFUL -> {
                                val apkFile = getPendingApkFile()
                                val pendingName = prefs.getString(KEY_PENDING_APK_FILENAME, null)
                                clearPendingDownload()
                                if (apkFile != null && pendingName != null) {
                                    prefs.edit()
                                        .putString(KEY_READY_APK_FILENAME, pendingName)
                                        .putString(KEY_READY_APK_VERSION_NAME, pendingVersionName)
                                        .putInt(KEY_READY_APK_VERSION_CODE, pendingVersionCode)
                                        .apply()
                                    val size = apkFile.length()
                                    ApkDownloadProgress(
                                        status = ApkDownloadStatus.COMPLETED,
                                        progressPercent = 100,
                                        bytesDownloaded = size,
                                        totalBytes = size,
                                        downloadedFile = apkFile,
                                        versionName = pendingVersionName,
                                        versionCode = pendingVersionCode
                                    )
                                } else {
                                    ApkDownloadProgress(
                                        status = ApkDownloadStatus.FAILED,
                                        versionName = pendingVersionName,
                                        errorMessage = "Fail APK yang dimuat turun tidak ditemui. Sila cuba muat turun semula."
                                    )
                                }
                            }
                            else -> {
                                clearPendingDownload()
                                ApkDownloadProgress(
                                    status = ApkDownloadStatus.FAILED,
                                    versionName = pendingVersionName,
                                    errorMessage = "Muat turun APK gagal. Sila pastikan sambungan internet stabil dan cuba semula."
                                )
                            }
                        }
                    } else {
                        clearPendingDownload()
                    }
                }
            } catch (_: Exception) {
                return ApkDownloadProgress(
                    status = ApkDownloadStatus.DOWNLOADING,
                    progressPercent = -1,
                    versionName = pendingVersionName,
                    versionCode = pendingVersionCode
                )
            }
        }

        // Semak jika sudah ada fail APK yang selesai dimuat turun dan belum dipasang
        val readyFileName = prefs.getString(KEY_READY_APK_FILENAME, null)
        val readyVersionName = prefs.getString(KEY_READY_APK_VERSION_NAME, "") ?: ""
        val readyVersionCode = prefs.getInt(KEY_READY_APK_VERSION_CODE, 0)
        if (!readyFileName.isNullOrBlank()) {
            val dir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            val readyFile = if (dir != null) File(dir, readyFileName) else null
            if (readyFile != null && readyFile.exists() && readyFile.length() > 0L) {
                if (readyVersionCode == 0 || readyVersionCode > BuildConfig.VERSION_CODE) {
                    val size = readyFile.length()
                    return ApkDownloadProgress(
                        status = ApkDownloadStatus.COMPLETED,
                        progressPercent = 100,
                        bytesDownloaded = size,
                        totalBytes = size,
                        downloadedFile = readyFile,
                        versionName = readyVersionName,
                        versionCode = readyVersionCode
                    )
                } else {
                    // Aplikasi sudah dikemas kini ke versi ini -> bersihkan fail APK lama
                    readyFile.delete()
                    clearReadyApk()
                }
            } else {
                clearReadyApk()
            }
        }

        return ApkDownloadProgress(status = ApkDownloadStatus.IDLE)
    }

    fun getPendingDownloadId(): Long {
        return prefs.getLong(KEY_PENDING_DOWNLOAD_ID, -1L)
    }

    fun clearPendingDownload() {
        prefs.edit()
            .remove(KEY_PENDING_DOWNLOAD_ID)
            .remove(KEY_PENDING_APK_FILENAME)
            .remove(KEY_PENDING_APK_VERSION_NAME)
            .remove(KEY_PENDING_APK_VERSION_CODE)
            .apply()
    }

    fun clearReadyApk() {
        prefs.edit()
            .remove(KEY_READY_APK_FILENAME)
            .remove(KEY_READY_APK_VERSION_NAME)
            .remove(KEY_READY_APK_VERSION_CODE)
            .apply()
    }

    fun getPendingApkFile(): File? {
        val fileName = prefs.getString(KEY_PENDING_APK_FILENAME, null) ?: return null
        val dir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: return null
        val file = File(dir, fileName)
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun canRequestInstallPackages(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appContext.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        return try {
            val apkUri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun fetchUrlText(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 15000
            requestMethod = "GET"
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "BankSoalan-Android/${BuildConfig.VERSION_NAME}")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val PREFS_UPDATE = "bank_soalan_update_prefs"
        private const val KEY_PENDING_DOWNLOAD_ID = "pending_download_id"
        private const val KEY_PENDING_APK_FILENAME = "pending_apk_filename"
        private const val KEY_PENDING_APK_VERSION_NAME = "pending_apk_version_name"
        private const val KEY_PENDING_APK_VERSION_CODE = "pending_apk_version_code"

        private const val KEY_READY_APK_FILENAME = "ready_apk_filename"
        private const val KEY_READY_APK_VERSION_NAME = "ready_apk_version_name"
        private const val KEY_READY_APK_VERSION_CODE = "ready_apk_version_code"

        const val GITHUB_REPO_URL = "https://github.com/MuzRC/Bank-Soalan"
        const val GITHUB_ISSUES_URL = "https://github.com/MuzRC/Bank-Soalan/issues"
        private const val RAW_BASE = "https://raw.githubusercontent.com/MuzRC/Bank-Soalan/main"
        private const val VERSION_RAW_URL = "$RAW_BASE/version.json"
        private const val MANIFEST_RAW_URL = "$RAW_BASE/manifest.json"
        private const val BANK_SOALAN_RAW_BASE = "$RAW_BASE/bank_soalan"

        fun formatBytes(bytes: Long): String {
            if (bytes < 0L) return "0 B"
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            return when {
                mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
                kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
                else -> "$bytes B"
            }
        }
    }
}
