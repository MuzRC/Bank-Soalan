package com.muz.banksoalan.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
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

class QuestionImageRepository(context: Context) {
    private val appContext = context.applicationContext
    private val devImagesDir = File(appContext.filesDir, DIR_DEV_IMAGES)
    private val otaImagesDir = File(appContext.filesDir, DIR_OTA_IMAGES)
    private val revisionCounter = AtomicInteger(0)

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

    fun currentRevision(): Int = revisionCounter.get()

    private fun bumpRevision() {
        revisionCounter.incrementAndGet()
    }

    private fun sanitizeKey(imageKey: String): String {
        return imageKey.trim().replace(Regex("[^a-zA-Z0-9_-]"), "")
    }

    fun getDevDraftFile(imageKey: String): File {
        val safeKey = sanitizeKey(imageKey)
        return File(devImagesDir, "$safeKey.webp")
    }

    fun getOtaImageFile(imageKey: String): File {
        val safeKey = sanitizeKey(imageKey)
        return File(otaImagesDir, "$safeKey.webp")
    }

    fun hasDevDraft(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return false
        val file = File(devImagesDir, "$safeKey.webp")
        return file.exists() && file.length() > 0L
    }

    fun hasOtaImage(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return false
        val file = File(otaImagesDir, "$safeKey.webp")
        return file.exists() && file.length() > 0L
    }

    fun hasBundledWebp(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        val safeKey = sanitizeKey(imageKey)
        return safeKey.isNotEmpty() && safeKey in bundledWebpKeys
    }

    fun hasRasterImage(imageKey: String?): Boolean {
        return hasDevDraft(imageKey) || hasOtaImage(imageKey) || hasBundledWebp(imageKey)
    }

    fun hasAnyImage(imageKey: String?): Boolean {
        if (imageKey.isNullOrBlank()) return false
        return hasRasterImage(imageKey) || QuestionVectorArt.resolve(imageKey) != null
    }

    fun getImageSourceType(imageKey: String?): ImageSourceType {
        if (imageKey.isNullOrBlank()) return ImageSourceType.MISSING
        return when {
            hasDevDraft(imageKey) -> ImageSourceType.DEV_DRAFT
            hasOtaImage(imageKey) -> ImageSourceType.OTA_WEBP
            hasBundledWebp(imageKey) -> ImageSourceType.BUNDLED_WEBP
            QuestionVectorArt.resolve(imageKey) != null -> ImageSourceType.VECTOR_ORIGINAL
            else -> ImageSourceType.MISSING
        }
    }

    fun getDevDraftKeys(): List<String> {
        if (!devImagesDir.exists() || !devImagesDir.isDirectory) return emptyList()
        return devImagesDir.listFiles()
            ?.filter { it.isFile && it.length() > 0L && it.name.lowercase(Locale.US).endsWith(".webp") }
            ?.map { it.name.substringBeforeLast('.') }
            ?.sorted()
            ?: emptyList()
    }

    fun getDevDraftCount(): Int = getDevDraftKeys().size

    fun getOtaImageKeys(): List<String> {
        if (!otaImagesDir.exists() || !otaImagesDir.isDirectory) return emptyList()
        return otaImagesDir.listFiles()
            ?.filter { it.isFile && it.length() > 0L && it.name.lowercase(Locale.US).endsWith(".webp") }
            ?.map { it.name.substringBeforeLast('.') }
            ?.sorted()
            ?: emptyList()
    }

    fun getImageFileSizeBytes(imageKey: String?): Long? {
        if (imageKey.isNullOrBlank()) return null
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return null
        val devFile = File(devImagesDir, "$safeKey.webp")
        if (devFile.exists() && devFile.length() > 0L) return devFile.length()
        val otaFile = File(otaImagesDir, "$safeKey.webp")
        if (otaFile.exists() && otaFile.length() > 0L) return otaFile.length()
        if (safeKey in bundledWebpKeys) {
            return try {
                appContext.assets.open("$ASSET_IMAGES_DIR/$safeKey.webp").use { it.readBytes().size.toLong() }
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    fun loadBitmapForKey(imageKey: String?): Bitmap? {
        if (imageKey.isNullOrBlank()) return null
        val safeKey = sanitizeKey(imageKey)
        if (safeKey.isEmpty()) return null

        // Lapisan 1: Draf Tempatan Dev Mode
        val devFile = File(devImagesDir, "$safeKey.webp")
        if (devFile.exists() && devFile.length() > 0L) {
            try {
                BitmapFactory.decodeFile(devFile.absolutePath)?.let { return it }
            } catch (_: Exception) {
            }
        }

        // Lapisan 2: Gambar OTA Rasmi
        val otaFile = File(otaImagesDir, "$safeKey.webp")
        if (otaFile.exists() && otaFile.length() > 0L) {
            try {
                BitmapFactory.decodeFile(otaFile.absolutePath)?.let { return it }
            } catch (_: Exception) {
            }
        }

        // Lapisan 3: Aset WebP Terbenam dalam APK
        if (safeKey in bundledWebpKeys) {
            try {
                appContext.assets.open("$ASSET_IMAGES_DIR/$safeKey.webp").use { input ->
                    BitmapFactory.decodeStream(input)?.let { return it }
                }
            } catch (_: Exception) {
            }
        }

        // Lapisan 4 (Vektor XML) dikendalikan oleh QuestionImageView melalui QuestionVectorArt
        return null
    }

    /**
     * Memuat naik gambar daripada URI telefon (WebP/JPG/PNG), mengecilkan lebar maksimum ke 720px,
     * membetulkan orientasi EXIF, dan menyimpan sebagai fail WebP termampat di dev_images/.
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
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            } ?: return Result.failure(IllegalArgumentException("Gagal membuka fail gambar yang dipilih."))

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return Result.failure(IllegalArgumentException("Fail yang dipilih bukan gambar yang sah."))
            }

            val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxWidth)
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            val rawBitmap = appContext.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return Result.failure(IllegalArgumentException("Gagal menyahkod fail gambar."))

            val rotationDegrees = readExifRotationDegrees(uri)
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
            val tempFile = File(devImagesDir, "$safeKey.webp.tmp")

            val compressed = try {
                FileOutputStream(tempFile).use { out ->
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

            if (!compressed || !tempFile.exists() || tempFile.length() == 0L) {
                tempFile.delete()
                return Result.failure(IllegalStateException("Gagal menukar gambar ke format WebP."))
            }

            replaceFileAtomically(tempFile, target)
            bumpRevision()
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memproses gambar: ${e.message ?: "Ralat tidak diketahui"}"))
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
            bumpRevision()
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteDevDraft(imageKey: String): Boolean {
        val target = getDevDraftFile(imageKey)
        val deleted = if (target.exists()) target.delete() else false
        if (deleted) bumpRevision()
        return deleted
    }

    fun deleteOtaImage(imageKey: String): Boolean {
        val target = getOtaImageFile(imageKey)
        val deleted = if (target.exists()) target.delete() else false
        if (deleted) bumpRevision()
        return deleted
    }

    fun promoteDevDraftToOta(imageKey: String): Boolean {
        val draft = getDevDraftFile(imageKey)
        if (!draft.exists() || draft.length() == 0L) return false
        return try {
            otaImagesDir.mkdirs()
            val target = getOtaImageFile(imageKey)
            val tempFile = File(otaImagesDir, "${sanitizeKey(imageKey)}.webp.tmp")
            draft.copyTo(tempFile, overwrite = true)
            replaceFileAtomically(tempFile, target)
            draft.delete()
            bumpRevision()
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

    fun computeSha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun readExifRotationDegrees(uri: Uri): Float {
        return try {
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                val exif = ExifInterface(input)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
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
        private const val DIR_OTA_IMAGES = "ota_images"
        private const val ASSET_IMAGES_DIR = "gambar_soalan"
        const val DEFAULT_MAX_WIDTH = 720
        const val DEFAULT_WEBP_QUALITY = 82
    }
}
