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
import com.muz.banksoalan.model.CategoryCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ApkUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String,
    val updatedAt: String
)

data class LastUpdateRecord(
    val apkVersionCode: Int = 0,
    val apkVersionName: String = "",
    val apkReleaseNotes: String = "",
    val apkUpdatedAt: String = "",
    val lastCheckedAt: String = "",
    val totalManifestFiles: Int = 0,
    val totalManifestQuestions: Int = 0,
    val totalManifestImages: Int = 0,
    val totalManifestVectors: Int = 0,
    val manifestUpdatedAt: String = "",
    val lastSyncedAt: String = "",
    val lastSyncedSubTopics: List<String> = emptyList()
) {
    val hasData: Boolean
        get() = apkVersionName.isNotBlank() || lastCheckedAt.isNotBlank() || lastSyncedSubTopics.isNotEmpty()
}

data class UpdateCheckResult(
    val apkUpdate: ApkUpdateInfo?,
    val apkUpToDate: Boolean,
    val syncedQuestionFiles: Int,
    val syncedSubTopics: List<String>,
    val totalManifestFiles: Int,
    val syncedImageFiles: Int = 0,
    val totalManifestImages: Int = 0,
    val syncedVectorFiles: Int = 0,
    val totalManifestVectors: Int = 0,
    val summaryMessage: String,
    val lastUpdateRecord: LastUpdateRecord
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
    private val questionRepository: QuestionRepository,
    private val questionImageRepository: QuestionImageRepository
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_UPDATE, Context.MODE_PRIVATE)

    fun loadLastUpdateRecord(): LastUpdateRecord {
        val syncedList = mutableListOf<String>()
        val rawSynced = prefs.getString(KEY_LAST_SYNCED_TOPICS_JSON, null)
        if (!rawSynced.isNullOrBlank()) {
            try {
                val arr = JSONArray(rawSynced)
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i, "").trim()
                    if (item.isNotEmpty()) syncedList.add(item)
                }
            } catch (_: Exception) {
            }
        }
        return LastUpdateRecord(
            apkVersionCode = prefs.getInt(KEY_LAST_APK_VERSION_CODE, 0),
            apkVersionName = prefs.getString(KEY_LAST_APK_VERSION_NAME, "") ?: "",
            apkReleaseNotes = prefs.getString(KEY_LAST_APK_RELEASE_NOTES, "") ?: "",
            apkUpdatedAt = prefs.getString(KEY_LAST_APK_UPDATED_AT, "") ?: "",
            lastCheckedAt = prefs.getString(KEY_LAST_CHECKED_AT, "") ?: "",
            totalManifestFiles = prefs.getInt(KEY_LAST_TOTAL_MANIFEST_FILES, 0),
            totalManifestQuestions = prefs.getInt(KEY_LAST_TOTAL_MANIFEST_QUESTIONS, 0),
            totalManifestImages = prefs.getInt(KEY_LAST_TOTAL_MANIFEST_IMAGES, 0),
            totalManifestVectors = prefs.getInt(KEY_LAST_TOTAL_MANIFEST_VECTORS, 0),
            manifestUpdatedAt = prefs.getString(KEY_LAST_MANIFEST_UPDATED_AT, "") ?: "",
            lastSyncedAt = prefs.getString(KEY_LAST_SYNCED_AT, "") ?: "",
            lastSyncedSubTopics = syncedList
        )
    }

    private fun saveLastUpdateRecord(record: LastUpdateRecord) {
        val arr = JSONArray()
        record.lastSyncedSubTopics.forEach { arr.put(it) }
        prefs.edit()
            .putInt(KEY_LAST_APK_VERSION_CODE, record.apkVersionCode)
            .putString(KEY_LAST_APK_VERSION_NAME, record.apkVersionName)
            .putString(KEY_LAST_APK_RELEASE_NOTES, record.apkReleaseNotes)
            .putString(KEY_LAST_APK_UPDATED_AT, record.apkUpdatedAt)
            .putString(KEY_LAST_CHECKED_AT, record.lastCheckedAt)
            .putInt(KEY_LAST_TOTAL_MANIFEST_FILES, record.totalManifestFiles)
            .putInt(KEY_LAST_TOTAL_MANIFEST_QUESTIONS, record.totalManifestQuestions)
            .putInt(KEY_LAST_TOTAL_MANIFEST_IMAGES, record.totalManifestImages)
            .putInt(KEY_LAST_TOTAL_MANIFEST_VECTORS, record.totalManifestVectors)
            .putString(KEY_LAST_MANIFEST_UPDATED_AT, record.manifestUpdatedAt)
            .putString(KEY_LAST_SYNCED_AT, record.lastSyncedAt)
            .putString(KEY_LAST_SYNCED_TOPICS_JSON, arr.toString())
            .apply()
    }

    private fun resolveSubTopicDisplayName(relativePath: String): String {
        val normalized = relativePath.trim().removePrefix("bank_soalan/")
        for (main in CategoryCatalog.mainCategories) {
            for (sub in main.subCategories) {
                if (sub.jsonRelativePath.equals(normalized, ignoreCase = true)) {
                    return "${main.title} — ${sub.title}"
                }
            }
        }
        return normalized.removeSuffix(".json")
    }

    suspend fun checkAllUpdates(): Result<UpdateCheckResult> = withContext(Dispatchers.IO) {
        try {
            val previousRecord = loadLastUpdateRecord()
            val nowFormatted = formatCurrentLocalTimestamp()

            // 1. Semak OTA Bank Soalan, Gambar WebP & Vektor XML (manifest.json)
            var syncedCount = 0
            var syncedImagesCount = 0
            var syncedVectorsCount = 0
            var totalManifestFiles = 0
            var totalManifestQuestions = 0
            var totalManifestImages = 0
            var totalManifestVectors = 0
            var manifestUpdatedAt = previousRecord.manifestUpdatedAt
            val newlySyncedTopics = mutableListOf<String>()

            try {
                val manifestRaw = fetchUrlText(MANIFEST_RAW_URL)
                val manifestObj = JSONObject(manifestRaw)
                val rawManifestDate = manifestObj.optString("updatedAt", manifestObj.optString("generatedAt", ""))
                if (rawManifestDate.isNotBlank()) {
                    manifestUpdatedAt = formatRemoteTimestamp(rawManifestDate)
                }

                // 1a. Segerak fail JSON bank soalan
                val filesObj = manifestObj.optJSONObject("files")
                if (filesObj != null) {
                    val keys = filesObj.keys()
                    while (keys.hasNext()) {
                        val relPath = keys.next()
                        totalManifestFiles += 1
                        val entry = filesObj.getJSONObject(relPath)
                        val remoteVersion = entry.optInt("version", 1)
                        val remoteSha = entry.optString("sha256", "")
                        val remoteQCount = entry.optInt("count", entry.optInt("questionCount", 0))
                        totalManifestQuestions += remoteQCount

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
                                newlySyncedTopics.add(resolveSubTopicDisplayName(relPath))
                            }
                        }
                    }
                }

                // 1b. Segerak gambar WebP OTA daripada bahagian "images"
                val imagesObj = manifestObj.optJSONObject("images")
                if (imagesObj != null) {
                    val remoteImageKeys = mutableSetOf<String>()
                    val imgKeys = imagesObj.keys()
                    while (imgKeys.hasNext()) {
                        val imageKey = imgKeys.next().trim()
                        if (imageKey.isEmpty()) continue
                        remoteImageKeys.add(imageKey)
                        totalManifestImages += 1

                        val entry = imagesObj.getJSONObject(imageKey)
                        val relFile = entry.optString("file", "gambar/$imageKey.webp").trim().removePrefix("/")
                        val remoteVersion = entry.optInt("version", 1)
                        val remoteSha = entry.optString("sha256", "").trim().lowercase(Locale.US)

                        val localVersion = prefs.getInt("imgver_$imageKey", 0)
                        val localSha = (prefs.getString("imgsha_$imageKey", "") ?: "").lowercase(Locale.US)
                        val effectiveSha = questionImageRepository.getEffectiveOfficialSha256(imageKey)

                        val alreadyMatchesOfficial = remoteSha.isNotEmpty() &&
                            effectiveSha != null &&
                            effectiveSha == remoteSha

                        val needsImageDownload = if (alreadyMatchesOfficial) {
                            if (localVersion != remoteVersion || localSha != remoteSha) {
                                prefs.edit()
                                    .putInt("imgver_$imageKey", remoteVersion)
                                    .putString("imgsha_$imageKey", remoteSha)
                                    .apply()
                            }
                            false
                        } else {
                            remoteVersion > localVersion ||
                                (remoteSha.isNotEmpty() && remoteSha != localSha) ||
                                !questionImageRepository.hasOtaImage(imageKey)
                        }

                        if (needsImageDownload) {
                            try {
                                val imageBytes = fetchUrlBytes("$BANK_SOALAN_RAW_BASE/$relFile")
                                val downloadedSha = questionImageRepository.computeSha256Hex(imageBytes)
                                val shaMatches = remoteSha.isEmpty() || downloadedSha == remoteSha
                                if (shaMatches) {
                                    val savedImg = questionImageRepository.saveOtaImageBytes(imageKey, imageBytes)
                                    if (savedImg.isSuccess) {
                                        prefs.edit()
                                            .putInt("imgver_$imageKey", remoteVersion)
                                            .putString("imgsha_$imageKey", remoteSha.ifEmpty { downloadedSha })
                                            .apply()
                                        syncedImagesCount += 1
                                    }
                                }
                            } catch (_: Exception) {
                                // Teruskan gambar lain walaupun satu gambar gagal dimuat turun sementara
                            }
                        }
                    }

                    // Bersihkan gambar OTA lama yang sudah dikeluarkan daripada manifest rasmi
                    val existingOtaKeys = questionImageRepository.getOtaImageKeys()
                    for (oldKey in existingOtaKeys) {
                        if (oldKey !in remoteImageKeys) {
                            questionImageRepository.deleteOtaImage(oldKey)
                            prefs.edit()
                                .remove("imgver_$oldKey")
                                .remove("imgsha_$oldKey")
                                .apply()
                        }
                    }
                }

                // 1c. Segerak vektor XML OTA daripada bahagian "vectors"
                val vectorsObj = manifestObj.optJSONObject("vectors")
                if (vectorsObj != null) {
                    val remoteVectorKeys = mutableSetOf<String>()
                    val vecKeys = vectorsObj.keys()
                    while (vecKeys.hasNext()) {
                        val vecKey = vecKeys.next().trim()
                        if (vecKey.isEmpty()) continue
                        remoteVectorKeys.add(vecKey)
                        totalManifestVectors += 1

                        val entry = vectorsObj.getJSONObject(vecKey)
                        val relFile = entry.optString("file", "vektor/$vecKey.xml").trim().removePrefix("/")
                        val remoteVersion = entry.optInt("version", 1)
                        val remoteSha = entry.optString("sha256", "").trim().lowercase(Locale.US)

                        val localVersion = prefs.getInt("vecver_$vecKey", 0)
                        val localSha = (prefs.getString("vecsha_$vecKey", "") ?: "").lowercase(Locale.US)
                        val effectiveSha = questionImageRepository.getEffectiveOfficialVectorSha256(vecKey)

                        val alreadyMatchesOfficial = remoteSha.isNotEmpty() &&
                            effectiveSha != null &&
                            effectiveSha == remoteSha

                        val needsVectorDownload = if (alreadyMatchesOfficial) {
                            if (localVersion != remoteVersion || localSha != remoteSha) {
                                prefs.edit()
                                    .putInt("vecver_$vecKey", remoteVersion)
                                    .putString("vecsha_$vecKey", remoteSha)
                                    .apply()
                            }
                            false
                        } else {
                            remoteVersion > localVersion ||
                                (remoteSha.isNotEmpty() && remoteSha != localSha) ||
                                !questionImageRepository.hasOtaVector(vecKey)
                        }

                        if (needsVectorDownload) {
                            try {
                                val vectorBytes = fetchUrlBytes("$BANK_SOALAN_RAW_BASE/$relFile")
                                val downloadedSha = questionImageRepository.computeSha256Hex(vectorBytes)
                                val shaMatches = remoteSha.isEmpty() || downloadedSha == remoteSha
                                if (shaMatches) {
                                    val savedVec = questionImageRepository.saveOtaVectorBytes(vecKey, vectorBytes)
                                    if (savedVec.isSuccess) {
                                        prefs.edit()
                                            .putInt("vecver_$vecKey", remoteVersion)
                                            .putString("vecsha_$vecKey", remoteSha.ifEmpty { downloadedSha })
                                            .apply()
                                        syncedVectorsCount += 1
                                    }
                                }
                            } catch (_: Exception) {
                                // Teruskan vektor lain walaupun satu vektor gagal dimuat turun sementara
                            }
                        }
                    }

                    // Bersihkan vektor OTA lama yang sudah dikeluarkan daripada manifest rasmi
                    val existingOtaVecKeys = questionImageRepository.getOtaVectorKeys()
                    for (oldKey in existingOtaVecKeys) {
                        if (oldKey !in remoteVectorKeys) {
                            questionImageRepository.deleteOtaVector(oldKey)
                            prefs.edit()
                                .remove("vecver_$oldKey")
                                .remove("vecsha_$oldKey")
                                .apply()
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
            val remoteName = vObj.optString("versionName", BuildConfig.VERSION_NAME)
            val apkUrl = vObj.optString("apkUrl", vObj.optString("downloadUrl", ""))
            val notes = vObj.optString("releaseNotes", "").trim()
                .ifEmpty { vObj.optString("notes", "").trim() }
                .ifEmpty { vObj.optString("changelog", "").trim() }
            val rawUpdatedAt = vObj.optString("updatedAt", "").trim()
            val formattedApkUpdatedAt = if (rawUpdatedAt.isNotEmpty()) {
                formatRemoteTimestamp(rawUpdatedAt)
            } else {
                previousRecord.apkUpdatedAt
            }

            val hasNewApk = remoteCode > BuildConfig.VERSION_CODE && apkUrl.isNotBlank()
            val apkInfo = if (hasNewApk) {
                ApkUpdateInfo(
                    versionCode = remoteCode,
                    versionName = remoteName,
                    apkUrl = apkUrl,
                    releaseNotes = notes,
                    updatedAt = formattedApkUpdatedAt
                )
            } else {
                null
            }

            val finalSyncedTopics = if (newlySyncedTopics.isNotEmpty()) {
                newlySyncedTopics.sorted()
            } else {
                previousRecord.lastSyncedSubTopics
            }
            val finalSyncedAt = if (newlySyncedTopics.isNotEmpty() || syncedImagesCount > 0 || syncedVectorsCount > 0) {
                nowFormatted
            } else {
                previousRecord.lastSyncedAt
            }

            val updatedRecord = LastUpdateRecord(
                apkVersionCode = if (remoteCode > 0) remoteCode else BuildConfig.VERSION_CODE,
                apkVersionName = remoteName.ifBlank { BuildConfig.VERSION_NAME },
                apkReleaseNotes = notes.ifBlank { previousRecord.apkReleaseNotes },
                apkUpdatedAt = formattedApkUpdatedAt,
                lastCheckedAt = nowFormatted,
                totalManifestFiles = if (totalManifestFiles > 0) totalManifestFiles else previousRecord.totalManifestFiles,
                totalManifestQuestions = if (totalManifestQuestions > 0) totalManifestQuestions else previousRecord.totalManifestQuestions,
                totalManifestImages = totalManifestImages,
                totalManifestVectors = totalManifestVectors,
                manifestUpdatedAt = manifestUpdatedAt,
                lastSyncedAt = finalSyncedAt,
                lastSyncedSubTopics = finalSyncedTopics
            )
            saveLastUpdateRecord(updatedRecord)

            val syncedParts = mutableListOf<String>()
            if (syncedCount > 0) syncedParts.add("$syncedCount fail bank soalan")
            if (syncedImagesCount > 0) syncedParts.add("$syncedImagesCount gambar WebP")
            if (syncedVectorsCount > 0) syncedParts.add("$syncedVectorsCount vektor baharu")

            val summary = buildString {
                if (apkInfo != null) {
                    append("Versi APK baharu v${apkInfo.versionName} tersedia! ")
                } else {
                    append("Aplikasi sudah versi terkini (v${BuildConfig.VERSION_NAME}). ")
                }
                if (syncedParts.isNotEmpty()) {
                    append("${syncedParts.joinToString(", ")} berjaya disegerakkan.")
                } else {
                    append("Semua bank soalan, gambar, dan vektor juga sudah terkini.")
                }
            }

            Result.success(
                UpdateCheckResult(
                    apkUpdate = apkInfo,
                    apkUpToDate = apkInfo == null,
                    syncedQuestionFiles = syncedCount,
                    syncedSubTopics = newlySyncedTopics.sorted(),
                    totalManifestFiles = totalManifestFiles,
                    syncedImageFiles = syncedImagesCount,
                    totalManifestImages = totalManifestImages,
                    syncedVectorFiles = syncedVectorsCount,
                    totalManifestVectors = totalManifestVectors,
                    summaryMessage = summary,
                    lastUpdateRecord = updatedRecord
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

    private fun fetchUrlBytes(urlStr: String): ByteArray {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 20000
            requestMethod = "GET"
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "BankSoalan-Android/${BuildConfig.VERSION_NAME}")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            return conn.inputStream.use { it.readBytes() }
        } finally {
            conn.disconnect()
        }
    }

    private fun formatCurrentLocalTimestamp(): String {
        val fmt = SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.US)
        return fmt.format(Date())
    }

    private fun formatRemoteTimestamp(raw: String): String {
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd HH:mm:ss"
        )
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    if (pattern.endsWith("'Z'") || pattern == "yyyy-MM-dd HH:mm:ss") {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }
                val parsed = parser.parse(raw)
                if (parsed != null) {
                    val out = SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.US)
                    return out.format(parsed)
                }
            } catch (_: Exception) {
            }
        }
        return raw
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

        private const val KEY_LAST_APK_VERSION_CODE = "last_apk_version_code"
        private const val KEY_LAST_APK_VERSION_NAME = "last_apk_version_name"
        private const val KEY_LAST_APK_RELEASE_NOTES = "last_apk_release_notes"
        private const val KEY_LAST_APK_UPDATED_AT = "last_apk_updated_at"
        private const val KEY_LAST_CHECKED_AT = "last_checked_at"
        private const val KEY_LAST_TOTAL_MANIFEST_FILES = "last_total_manifest_files"
        private const val KEY_LAST_TOTAL_MANIFEST_QUESTIONS = "last_total_manifest_questions"
        private const val KEY_LAST_TOTAL_MANIFEST_IMAGES = "last_total_manifest_images"
        private const val KEY_LAST_TOTAL_MANIFEST_VECTORS = "last_total_manifest_vectors"
        private const val KEY_LAST_MANIFEST_UPDATED_AT = "last_manifest_updated_at"
        private const val KEY_LAST_SYNCED_AT = "last_synced_at"
        private const val KEY_LAST_SYNCED_TOPICS_JSON = "last_synced_topics_json"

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
