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
            Result.failure(Exception("Gagal menyemak kemaskini. Pastikan internet aktif. (${e.message ?: "Ralat rangkaian"})"))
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
            .setTitle("Kemaskini Bank Soalan v${info.versionName}")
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
            .apply()
        return downloadId
    }

    fun getPendingDownloadId(): Long {
        return prefs.getLong(KEY_PENDING_DOWNLOAD_ID, -1L)
    }

    fun clearPendingDownload() {
        prefs.edit()
            .remove(KEY_PENDING_DOWNLOAD_ID)
            .remove(KEY_PENDING_APK_FILENAME)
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

        const val GITHUB_REPO_URL = "https://github.com/MuzRC/Bank-Soalan"
        const val GITHUB_ISSUES_URL = "https://github.com/MuzRC/Bank-Soalan/issues"
        private const val RAW_BASE = "https://raw.githubusercontent.com/MuzRC/Bank-Soalan/main"
        private const val VERSION_RAW_URL = "$RAW_BASE/version.json"
        private const val MANIFEST_RAW_URL = "$RAW_BASE/manifest.json"
        private const val BANK_SOALAN_RAW_BASE = "$RAW_BASE/bank_soalan"
    }
}
