package com.muz.banksoalan.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.LruCache
import com.muz.banksoalan.ui.components.QuestionVectorArt
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

enum class ImageSourceType {
    DEV_DRAFT,
    OTA_WEBP,
    BUNDLED_WEBP,
    VECTOR_ORIGINAL,
    MISSING
}

enum class QuestionMediaStatus {
    DEV_DRAFT_WEBP,
    DEV_DRAFT_VECTOR,
    OTA_WEBP,
    OTA_VECTOR,
    BUNDLED_WEBP,
    BUNDLED_VECTOR,
    VECTOR_ORIGINAL,
    MISSING
}

class QuestionImageRepository(context: Context) {
    private val appContext = context.applicationContext
    private val devImagesDir = File(appContext.filesDir, DIR_DEV_IMAGES)
    private val devVectorsDir = File(appContext.filesDir, DIR_DEV_VECTORS)
    private val otaImagesDir = File(appContext.filesDir, DIR_OTA_IMAGES)
    private val otaVectorsDir = File(appContext.filesDir, DIR_OTA_VECTORS)
    private val revisionCounter = AtomicInteger(0)

    // Cache memori kecil untuk elak penyahkodan berulang semasa menatal senarai kad gambar
    private val bitmapCache = object : LruCache<String, Bitmap>(MAX_BITMAP_CACHE_KB) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    private val bundledWebpKeys: Set<String> by lazy {
        try {
            appContext.assets.list(ASSET_IMAGES_DIR)
                ?.filter { it.lowercase(Locale.US).endsWith(".webp") }
                ?.map { it.substringBeforeLast('.') }
                ?.toSet()
                ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    private val bundledVectorKeys: Set<String> by lazy {
        try {
            appContext.assets.list(ASSET_VECTORS_DIR)
                ?.filter { it.lowercase(Locale.US).endsWith(".xml") }
                ?.map { it.substringBeforeLast('.') }
                ?.toSet()
                ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun currentRevision(): Int = revisionCounter.get()

    private fun bumpRevision(affectedKey: String? = null) {
        if (affectedKey != null) {
            bitmapCache.remove(sanitizeKey(affectedKey))
        } else {
            bitmapCache.evictAll()
        }
        revisionCounter.incrementAndGet()
    }

    private fun sanitizeKey(imageKey: String): String {
        return imageKey.trim().replace(Regex("[^a-zA-Z0-9_-]"), "")
    }

    fun getDevDraftFile(imageKey: String): File {
        val safeKey = sanitizeKey(imageKey)
        return File(devImagesDir, "$safeKey.webp")
    }

    fun getDevVectorDraftFile(imageKey: String): File {
        val safeKey = sanitizeKey(imageKey)
        return File(devVectorsDir, "$safeKey.xml")
    }

    fun getOtaImageFile(imageKey: String): File {
        val safeKey = sanitizeKey(imageKey)
        return File(otaImagesDir, "$safeKey.webp")
    }

    fun getOtaVectorFile(imageKey: String): File {
        val safeKey = sanitizeKey(imageKey)
        return File(otaVectorsDir, "$safeKey.xml")
    }

    fun hasDevWebpDraft(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return false
        val file = File(devImagesDir, "$safeKey.webp")
        return file.exists() && file.length() > 0L
    }

    fun hasDevVectorDraft(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return false
        val file = File(devVectorsDir, "$safeKey.xml")
        return file.exists() && file.length() > 0L
    }

    fun hasDevDraft(imageKey: String?): Boolean {
        return hasDevWebpDraft(imageKey) || hasDevVectorDraft(imageKey)
    }

    fun hasOtaImage(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return false
        val file = File(otaImagesDir, "$safeKey.webp")
        return file.exists() && file.length() > 0L
    }

    fun hasOtaVector(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return false
        val file = File(otaVectorsDir, "$safeKey.xml")
        return file.exists() && file.length() > 0L
    }

    fun hasBundledWebp(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        val safeKey = sanitizeKey(imageKey)
        return safeKey.isNotEmpty() && safeKey in bundledWebpKeys
    }

    fun hasBundledVector(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        val safeKey = sanitizeKey(imageKey)
        return safeKey.isNotEmpty() && safeKey in bundledVectorKeys
    }

    fun getMediaStatus(imageKey: String?): QuestionMediaStatus {
        if (imageKey.isNullOrBlank()) return QuestionMediaStatus.MISSING
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return QuestionMediaStatus.MISSING

        // Lapisan 1: Draf Tempatan (WebP atau Vektor XML)
        val devWebp = File(devImagesDir, "$safeKey.webp")
        val devVec = File(devVectorsDir, "$safeKey.xml")
        val hasDevW = devWebp.exists() && devWebp.length() > 0L
        val hasDevV = devVec.exists() && devVec.length() > 0L
        if (hasDevW && hasDevV) {
            return if (devVec.lastModified() >= devWebp.lastModified()) {
                QuestionMediaStatus.DEV_DRAFT_VECTOR
            } else {
                QuestionMediaStatus.DEV_DRAFT_WEBP
            }
        }
        if (hasDevW) return QuestionMediaStatus.DEV_DRAFT_WEBP
        if (hasDevV) return QuestionMediaStatus.DEV_DRAFT_VECTOR

        // Lapisan 2: Kemas Kini OTA Rasmi
        if (hasOtaImage(safeKey)) return QuestionMediaStatus.OTA_WEBP
        if (hasOtaVector(safeKey)) return QuestionMediaStatus.OTA_VECTOR

        // Lapisan 3: Aset Terbenam dalam APK
        if (safeKey in bundledWebpKeys) return QuestionMediaStatus.BUNDLED_WEBP
        if (safeKey in bundledVectorKeys) return QuestionMediaStatus.BUNDLED_VECTOR

        // Lapisan 4: Vektor XML Asal dalam res/drawable/
        if (QuestionVectorArt.resolve(safeKey) != null) return QuestionMediaStatus.VECTOR_ORIGINAL

        return QuestionMediaStatus.MISSING
    }

    fun getImageSourceType(imageKey: String?): ImageSourceType {
        return when (getMediaStatus(imageKey)) {
            QuestionMediaStatus.DEV_DRAFT_WEBP,
            QuestionMediaStatus.DEV_DRAFT_VECTOR -> ImageSourceType.DEV_DRAFT
            QuestionMediaStatus.OTA_WEBP,
            QuestionMediaStatus.OTA_VECTOR -> ImageSourceType.OTA_WEBP
            QuestionMediaStatus.BUNDLED_WEBP,
            QuestionMediaStatus.BUNDLED_VECTOR -> ImageSourceType.BUNDLED_WEBP
            QuestionMediaStatus.VECTOR_ORIGINAL -> ImageSourceType.VECTOR_ORIGINAL
            QuestionMediaStatus.MISSING -> ImageSourceType.MISSING
        }
    }

    /**
     * Benar hanya apabila lapisan aktif semasa bagi kunci gambar ini ialah imej WebP fotorealistik
     * (bukan vektor XML), supaya bingkai kad kuiz menyesuaikan tinggi paparan dengan kemas.
     */
    fun hasRasterImage(imageKey: String?): Boolean {
        return when (getMediaStatus(imageKey)) {
            QuestionMediaStatus.DEV_DRAFT_WEBP,
            QuestionMediaStatus.OTA_WEBP,
            QuestionMediaStatus.BUNDLED_WEBP -> true
            else -> false
        }
    }

    fun hasAnyImage(imageKey: String?): Boolean {
        return getMediaStatus(imageKey) != QuestionMediaStatus.MISSING
    }

    fun getDevDraftKeys(): List<String> = getDevWebpDraftKeys()

    fun getDevWebpDraftKeys(): List<String> {
        if (!devImagesDir.exists() || !devImagesDir.isDirectory) return emptyList()
        return devImagesDir.listFiles()
            ?.filter { it.isFile && it.length() > 0L && it.name.lowercase(Locale.US).endsWith(".webp") }
            ?.map { it.name.substringBeforeLast('.') }
            ?.sorted()
            ?: emptyList()
    }

    fun getDevVectorDraftKeys(): List<String> {
        if (!devVectorsDir.exists() || !devVectorsDir.isDirectory) return emptyList()
        return devVectorsDir.listFiles()
            ?.filter { it.isFile && it.length() > 0L && it.name.lowercase(Locale.US).endsWith(".xml") }
            ?.map { it.name.substringBeforeLast('.') }
            ?.sorted()
            ?: emptyList()
    }

    fun getAllDevDraftKeys(): List<String> {
        return (getDevWebpDraftKeys() + getDevVectorDraftKeys()).distinct().sorted()
    }

    fun getDevDraftCount(): Int = getAllDevDraftKeys().size

    fun getOtaImageKeys(): List<String> {
        if (!otaImagesDir.exists() || !otaImagesDir.isDirectory) return emptyList()
        return otaImagesDir.listFiles()
            ?.filter { it.isFile && it.length() > 0L && it.name.lowercase(Locale.US).endsWith(".webp") }
            ?.map { it.name.substringBeforeLast('.') }
            ?.sorted()
            ?: emptyList()
    }

    fun getOtaVectorKeys(): List<String> {
        if (!otaVectorsDir.exists() || !otaVectorsDir.isDirectory) return emptyList()
        return otaVectorsDir.listFiles()
            ?.filter { it.isFile && it.length() > 0L && it.name.lowercase(Locale.US).endsWith(".xml") }
            ?.map { it.name.substringBeforeLast('.') }
            ?.sorted()
            ?: emptyList()
    }

    fun getImageFileSizeBytes(imageKey: String?): Long? {
        if (imageKey.isNullOrBlank()) return null
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return null
        return when (getMediaStatus(safeKey)) {
            QuestionMediaStatus.DEV_DRAFT_WEBP -> File(devImagesDir, "$safeKey.webp").length()
            QuestionMediaStatus.DEV_DRAFT_VECTOR -> File(devVectorsDir, "$safeKey.xml").length()
            QuestionMediaStatus.OTA_WEBP -> File(otaImagesDir, "$safeKey.webp").length()
            QuestionMediaStatus.OTA_VECTOR -> File(otaVectorsDir, "$safeKey.xml").length()
            QuestionMediaStatus.BUNDLED_WEBP -> try {
                appContext.assets.open("$ASSET_IMAGES_DIR/$safeKey.webp").use { it.readBytes().size.toLong() }
            } catch (_: Exception) {
                null
            }
            QuestionMediaStatus.BUNDLED_VECTOR -> try {
                appContext.assets.open("$ASSET_VECTORS_DIR/$safeKey.xml").use { it.readBytes().size.toLong() }
            } catch (_: Exception) {
                null
            }
            else -> null
        }
    }

    fun readBestLocalVectorXml(imageKey: String?): String? {
        if (imageKey.isNullOrBlank()) return null
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return null

        val devVec = File(devVectorsDir, "$safeKey.xml")
        if (devVec.exists() && devVec.length() > 0L) {
            try {
                return devVec.readText(Charsets.UTF_8)
            } catch (_: Exception) {
            }
        }

        val otaVec = File(otaVectorsDir, "$safeKey.xml")
        if (otaVec.exists() && otaVec.length() > 0L) {
            try {
                return otaVec.readText(Charsets.UTF_8)
            } catch (_: Exception) {
            }
        }

        if (safeKey in bundledVectorKeys) {
            try {
                return appContext.assets.open("$ASSET_VECTORS_DIR/$safeKey.xml")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun loadBitmapForKey(imageKey: String?): Bitmap? {
        if (imageKey.isNullOrBlank()) return null
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return null

        bitmapCache.get(safeKey)?.let { cached ->
            if (!cached.isRecycled) return cached
            bitmapCache.remove(safeKey)
        }

        val loaded: Bitmap? = when (getMediaStatus(safeKey)) {
            QuestionMediaStatus.DEV_DRAFT_WEBP -> decodeFileSafe(File(devImagesDir, "$safeKey.webp"))
            QuestionMediaStatus.DEV_DRAFT_VECTOR -> renderVectorFileSafe(File(devVectorsDir, "$safeKey.xml"))
            QuestionMediaStatus.OTA_WEBP -> decodeFileSafe(File(otaImagesDir, "$safeKey.webp"))
            QuestionMediaStatus.OTA_VECTOR -> renderVectorFileSafe(File(otaVectorsDir, "$safeKey.xml"))
            QuestionMediaStatus.BUNDLED_WEBP -> try {
                appContext.assets.open("$ASSET_IMAGES_DIR/$safeKey.webp").use { input ->
                    BitmapFactory.decodeStream(input)
                }
            } catch (_: Exception) {
                null
            }
            QuestionMediaStatus.BUNDLED_VECTOR -> try {
                val xmlText = appContext.assets.open("$ASSET_VECTORS_DIR/$safeKey.xml")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                VectorXmlRenderer.renderToBitmap(xmlText)
            } catch (_: Exception) {
                null
            }
            // Lapisan 4 (VECTOR_ORIGINAL) dikendalikan terus oleh QuestionImageView melalui QuestionVectorArt
            QuestionMediaStatus.VECTOR_ORIGINAL,
            QuestionMediaStatus.MISSING -> null
        }

        if (loaded != null) {
            bitmapCache.put(safeKey, loaded)
        }
        return loaded
    }

    /**
     * Memuat naik gambar daripada URI telefon (WebP/JPG/PNG), menyalin sekali ke cache sementara,
     * mengecilkan lebar maksimum ke 720px, membetulkan orientasi EXIF, dan menyimpan sebagai fail
     * WebP termampat di dev_images/ (serta memadam sebarang draf vektor bagi kunci yang sama).
     */
    fun saveDevDraftFromUri(
        uri: Uri,
        imageKey: String,
        maxWidth: Int = DEFAULT_MAX_WIDTH,
        quality: Int = DEFAULT_WEBP_QUALITY
    ): Result<File> {
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) {
            return Result.failure(IllegalArgumentException("Kunci gambar tidak sah."))
        }

        val tempSrc = File(
            appContext.cacheDir,
            "upload_src_${safeKey}_${System.currentTimeMillis()}.tmp"
        )

        return try {
            val inputStream = appContext.contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalArgumentException("Gagal membuka fail gambar yang dipilih."))

            inputStream.use { input ->
                FileOutputStream(tempSrc).use { output ->
                    input.copyTo(output)
                }
            }

            if (!tempSrc.exists() || tempSrc.length() == 0L) {
                return Result.failure(IllegalArgumentException("Fail gambar yang dipilih kosong atau tidak dapat dibaca."))
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(tempSrc.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return Result.failure(IllegalArgumentException("Fail yang dipilih bukan gambar yang sah."))
            }

            val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxWidth)
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            val rawBitmap = BitmapFactory.decodeFile(tempSrc.absolutePath, decodeOpts)
                ?: return Result.failure(IllegalArgumentException("Gagal menyahkod fail gambar."))

            val rotationDegrees = readExifRotationDegrees(tempSrc)
            val orientedBitmap = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                val rotated = Bitmap.createBitmap(
                    rawBitmap,
                    0,
                    0,
                    rawBitmap.width,
                    rawBitmap.height,
                    matrix,
                    true
                )
                if (rotated !== rawBitmap) rawBitmap.recycle()
                rotated
            } else {
                rawBitmap
            }

            val finalBitmap = if (orientedBitmap.width > maxWidth) {
                val targetHeight = ((orientedBitmap.height.toLong() * maxWidth.toLong()) / orientedBitmap.width.toLong())
                    .toInt()
                    .coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(orientedBitmap, maxWidth, targetHeight, true)
                if (scaled !== orientedBitmap) orientedBitmap.recycle()
                scaled
            } else {
                orientedBitmap
            }

            devImagesDir.mkdirs()
            val target = File(devImagesDir, "$safeKey.webp")
            val tempOut = File(devImagesDir, "$safeKey.webp.tmp")

            val compressed = try {
                FileOutputStream(tempOut).use { out ->
                    val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        Bitmap.CompressFormat.WEBP_LOSSY
                    } else {
                        @Suppress("DEPRECATION")
                        Bitmap.CompressFormat.WEBP
                    }
                    finalBitmap.compress(format, quality.coerceIn(50, 95), out)
                }
            } finally {
                finalBitmap.recycle()
            }

            if (!compressed || !tempOut.exists() || tempOut.length() == 0L) {
                tempOut.delete()
                return Result.failure(IllegalStateException("Gagal menukar gambar ke format WebP."))
            }

            replaceFileAtomically(tempOut, target)
            // Pastikan tiada draf vektor yang bertindih bagi kunci yang sama
            val staleVecDraft = File(devVectorsDir, "$safeKey.xml")
            if (staleVecDraft.exists()) {
                staleVecDraft.delete()
            }
            bumpRevision(safeKey)
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memproses gambar: ${e.message ?: "Ralat tidak diketahui"}"))
        } finally {
            if (tempSrc.exists()) {
                tempSrc.delete()
            }
        }
    }

    /**
     * Memuat naik fail Android Vector Drawable (.xml) daripada URI telefon, menyemak struktur XML
     * dan ujian lukisan melalui VectorXmlRenderer, lalu menyimpan sebagai draf di dev_vectors/
     * (serta memadam sebarang draf WebP bagi kunci yang sama).
     */
    fun saveDevVectorDraftFromUri(uri: Uri, imageKey: String): Result<File> {
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) {
            return Result.failure(IllegalArgumentException("Kunci vektor tidak sah."))
        }
        return try {
            val inputStream = appContext.contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalArgumentException("Gagal membuka fail XML yang dipilih."))
            val rawBytes = inputStream.use { it.readBytes() }
            if (rawBytes.isEmpty()) {
                return Result.failure(IllegalArgumentException("Fail XML yang dipilih kosong."))
            }
            if (rawBytes.size > VectorXmlRenderer.MAX_XML_BYTES) {
                return Result.failure(IllegalArgumentException("Saiz fail XML melebihi had maksimum 512 KB."))
            }
            val xmlText = String(rawBytes, Charsets.UTF_8)
            saveDevVectorDraftXml(safeKey, xmlText)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal membaca fail XML: ${e.message ?: "Ralat tidak diketahui"}"))
        }
    }

    fun saveDevVectorDraftXml(imageKey: String, xmlText: String): Result<File> {
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) {
            return Result.failure(IllegalArgumentException("Kunci vektor tidak sah."))
        }
        val parsed = VectorXmlRenderer.validateAndParse(xmlText)
            .getOrElse { return Result.failure(it) }
        val testBitmap = VectorXmlRenderer.renderDocumentToBitmap(parsed, maxSidePx = 240)
            ?: return Result.failure(IllegalArgumentException("Vektor XML gagal dilukis. Semak semula pathData dan warna."))
        testBitmap.recycle()

        return try {
            devVectorsDir.mkdirs()
            val target = File(devVectorsDir, "$safeKey.xml")
            val tempOut = File(devVectorsDir, "$safeKey.xml.tmp")
            tempOut.writeText(xmlText.trim() + "\n", Charsets.UTF_8)
            replaceFileAtomically(tempOut, target)

            // Pastikan tiada draf WebP yang bertindih bagi kunci yang sama
            val staleWebpDraft = File(devImagesDir, "$safeKey.webp")
            if (staleWebpDraft.exists()) {
                staleWebpDraft.delete()
            }
            bumpRevision(safeKey)
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan draf vektor XML: ${e.message ?: "Ralat storan"}"))
        }
    }

    fun saveOtaImageBytes(imageKey: String, bytes: ByteArray): Result<File> {
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty() || bytes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Data gambar OTA tidak sah."))
        }
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return Result.failure(IllegalArgumentException("Fail gambar OTA rosak atau bukan format imej sah."))
            }
            otaImagesDir.mkdirs()
            val target = File(otaImagesDir, "$safeKey.webp")
            val tempFile = File(otaImagesDir, "$safeKey.webp.tmp")
            tempFile.writeBytes(bytes)
            replaceFileAtomically(tempFile, target)
            bumpRevision(safeKey)
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun saveOtaVectorBytes(imageKey: String, bytes: ByteArray): Result<File> {
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty() || bytes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Data vektor OTA tidak sah."))
        }
        return try {
            val xmlText = String(bytes, Charsets.UTF_8)
            val parsed = VectorXmlRenderer.validateAndParse(xmlText)
                .getOrElse { return Result.failure(it) }
            if (parsed.pathCount <= 0) {
                return Result.failure(IllegalArgumentException("Vektor OTA tiada elemen laluan yang sah."))
            }
            otaVectorsDir.mkdirs()
            val target = File(otaVectorsDir, "$safeKey.xml")
            val tempFile = File(otaVectorsDir, "$safeKey.xml.tmp")
            tempFile.writeBytes(bytes)
            replaceFileAtomically(tempFile, target)
            bumpRevision(safeKey)
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteDevDraft(imageKey: String): Boolean {
        val webpDeleted = deleteDevWebpDraft(imageKey)
        val vecDeleted = deleteDevVectorDraft(imageKey)
        return webpDeleted || vecDeleted
    }

    fun deleteDevWebpDraft(imageKey: String): Boolean {
        val target = getDevDraftFile(imageKey)
        val deleted = if (target.exists()) target.delete() else false
        if (deleted) bumpRevision(imageKey)
        return deleted
    }

    fun deleteDevVectorDraft(imageKey: String): Boolean {
        val target = getDevVectorDraftFile(imageKey)
        val deleted = if (target.exists()) target.delete() else false
        if (deleted) bumpRevision(imageKey)
        return deleted
    }

    fun deleteOtaImage(imageKey: String): Boolean {
        val target = getOtaImageFile(imageKey)
        val deleted = if (target.exists()) target.delete() else false
        if (deleted) bumpRevision(imageKey)
        return deleted
    }

    fun deleteOtaVector(imageKey: String): Boolean {
        val target = getOtaVectorFile(imageKey)
        val deleted = if (target.exists()) target.delete() else false
        if (deleted) bumpRevision(imageKey)
        return deleted
    }

    fun promoteDevDraftToOta(imageKey: String): Boolean {
        val draft = getDevDraftFile(imageKey)
        if (!draft.exists() || draft.length() == 0L) return false
        return try {
            val safeKey = sanitizeKey(imageKey)
            otaImagesDir.mkdirs()
            val target = getOtaImageFile(safeKey)
            val tempFile = File(otaImagesDir, "$safeKey.webp.tmp")
            draft.copyTo(tempFile, overwrite = true)
            replaceFileAtomically(tempFile, target)
            draft.delete()
            // Buang vektor OTA lama bagi kunci ini supaya tidak bertindih
            val staleOtaVec = getOtaVectorFile(safeKey)
            if (staleOtaVec.exists()) staleOtaVec.delete()
            bumpRevision(safeKey)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun promoteDevVectorDraftToOta(imageKey: String): Boolean {
        val draft = getDevVectorDraftFile(imageKey)
        if (!draft.exists() || draft.length() == 0L) return false
        return try {
            val safeKey = sanitizeKey(imageKey)
            otaVectorsDir.mkdirs()
            val target = getOtaVectorFile(safeKey)
            val tempFile = File(otaVectorsDir, "$safeKey.xml.tmp")
            draft.copyTo(tempFile, overwrite = true)
            replaceFileAtomically(tempFile, target)
            draft.delete()
            // Buang gambar WebP OTA lama bagi kunci ini supaya tidak bertindih
            val staleOtaWebp = getOtaImageFile(safeKey)
            if (staleOtaWebp.exists()) staleOtaWebp.delete()
            bumpRevision(safeKey)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getEffectiveOfficialSha256(imageKey: String): String? {
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return null
        val otaFile = File(otaImagesDir, "$safeKey.webp")
        if (otaFile.exists() && otaFile.length() > 0L) {
            return try {
                computeSha256Hex(otaFile.readBytes())
            } catch (_: Exception) {
                null
            }
        }
        if (safeKey in bundledWebpKeys) {
            return try {
                appContext.assets.open("$ASSET_IMAGES_DIR/$safeKey.webp").use { input ->
                    computeSha256Hex(input.readBytes())
                }
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    fun getEffectiveOfficialVectorSha256(imageKey: String): String? {
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return null
        val otaFile = File(otaVectorsDir, "$safeKey.xml")
        if (otaFile.exists() && otaFile.length() > 0L) {
            return try {
                computeSha256Hex(otaFile.readBytes())
            } catch (_: Exception) {
                null
            }
        }
        if (safeKey in bundledVectorKeys) {
            return try {
                appContext.assets.open("$ASSET_VECTORS_DIR/$safeKey.xml").use { input ->
                    computeSha256Hex(input.readBytes())
                }
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    fun computeSha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun decodeFileSafe(file: File): Bitmap? {
        if (!file.exists() || file.length() == 0L) return null
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    private fun renderVectorFileSafe(file: File): Bitmap? {
        if (!file.exists() || file.length() == 0L) return null
        return try {
            VectorXmlRenderer.renderToBitmap(file.readText(Charsets.UTF_8))
        } catch (_: Exception) {
            null
        }
    }

    private fun readExifRotationDegrees(sourceFile: File): Float {
        return try {
            val exif = ExifInterface(sourceFile.absolutePath)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (_: Exception) {
            0f
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqMaxWidth: Int): Int {
        var inSampleSize = 1
        val maxDim = maxOf(width, height)
        if (maxDim > reqMaxWidth * 2) {
            val halfDim = maxDim / 2
            while (halfDim / inSampleSize >= reqMaxWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun replaceFileAtomically(tempFile: File, target: File) {
        if (target.exists()) {
            target.delete()
        }
        if (!tempFile.renameTo(target)) {
            tempFile.copyTo(target, overwrite = true)
            tempFile.delete()
        }
    }

    companion object {
        private const val DIR_DEV_IMAGES = "dev_images"
        private const val DIR_DEV_VECTORS = "dev_vectors"
        private const val DIR_OTA_IMAGES = "ota_images"
        private const val DIR_OTA_VECTORS = "ota_vectors"
        private const val ASSET_IMAGES_DIR = "gambar_soalan"
        private const val ASSET_VECTORS_DIR = "vektor_soalan"
        private const val MAX_BITMAP_CACHE_KB = 16 * 1024
        const val DEFAULT_MAX_WIDTH = 720
        const val DEFAULT_WEBP_QUALITY = 82
    }
}
