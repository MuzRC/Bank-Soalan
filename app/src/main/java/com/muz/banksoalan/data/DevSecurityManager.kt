package com.muz.banksoalan.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class DevSecurityManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun verifyPin(inputPin: String): Boolean {
        val storedHash = prefs.getString(KEY_PIN_HASH, DEFAULT_PIN_HASH) ?: DEFAULT_PIN_HASH
        return sha256Hex(PIN_SALT + inputPin.trim()) == storedHash
    }

    fun updatePin(newPin: String): Boolean {
        val cleaned = newPin.trim()
        if (cleaned.length < 4) return false
        prefs.edit().putString(KEY_PIN_HASH, sha256Hex(PIN_SALT + cleaned)).apply()
        return true
    }

    fun resetPinToDefault() {
        prefs.edit().putString(KEY_PIN_HASH, DEFAULT_PIN_HASH).apply()
    }

    fun hasGitHubToken(): Boolean {
        return !getGitHubToken().isNullOrBlank()
    }

    fun saveGitHubToken(rawToken: String): Boolean {
        val cleaned = rawToken.trim()
        if (cleaned.length < 16) return false
        return try {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val encrypted = cipher.doFinal(cleaned.toByteArray(Charsets.UTF_8))

            prefs.edit()
                .putString(KEY_GH_TOKEN_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                .putString(KEY_GH_TOKEN_CT, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                .apply()
            true
        } catch (_: Exception) {
            // Jika kunci Keystore lama rosak, jana semula kunci sekali lagi
            try {
                deleteKeystoreKey()
                val freshKey = getOrCreateSecretKey()
                val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, freshKey)
                val iv = cipher.iv
                val encrypted = cipher.doFinal(cleaned.toByteArray(Charsets.UTF_8))

                prefs.edit()
                    .putString(KEY_GH_TOKEN_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                    .putString(KEY_GH_TOKEN_CT, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                    .apply()
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun getGitHubToken(): String? {
        val ivB64 = prefs.getString(KEY_GH_TOKEN_IV, null) ?: return null
        val ctB64 = prefs.getString(KEY_GH_TOKEN_CT, null) ?: return null
        if (ivB64.isBlank() || ctB64.isBlank()) return null

        return try {
            val secretKey = getExistingSecretKey() ?: return null
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            val encrypted = Base64.decode(ctB64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
            val plainBytes = cipher.doFinal(encrypted)
            val token = String(plainBytes, Charsets.UTF_8).trim()
            token.ifEmpty { null }
        } catch (_: Exception) {
            null
        }
    }

    fun getMaskedGitHubToken(): String? {
        val token = getGitHubToken() ?: return null
        return when {
            token.length <= 10 -> "••••••••"
            token.startsWith("github_pat_") && token.length > 18 ->
                "github_pat_••••${token.takeLast(4)}"
            else -> "${token.take(4)}••••${token.takeLast(4)}"
        }
    }

    fun clearGitHubToken() {
        prefs.edit()
            .remove(KEY_GH_TOKEN_IV)
            .remove(KEY_GH_TOKEN_CT)
            .apply()
    }

    private fun getExistingSecretKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return if (keyStore.containsAlias(KEYSTORE_ALIAS)) {
            keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey
        } else {
            null
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        getExistingSecretKey()?.let { return it }
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun deleteKeystoreKey() {
        try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(KEYSTORE_ALIAS)) {
                keyStore.deleteEntry(KEYSTORE_ALIAS)
            }
        } catch (_: Exception) {
        }
    }

    private fun sha256Hex(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val PREFS_NAME = "bank_soalan_dev_sec_prefs"
        private const val KEY_PIN_HASH = "dev_pin_sha256"
        private const val PIN_SALT = "BankSoalan::MuzRC::DevSalt::v1::"
        private const val DEFAULT_PIN_HASH = "f52e5200f3c5907f74eec60e58a55bfbd580d5d73aa15ade39cdbba5664b5324"

        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEYSTORE_ALIAS = "BankSoalan_GitHubPat_AesGcm_v1"
        private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        private const val KEY_GH_TOKEN_IV = "gh_pat_iv_b64"
        private const val KEY_GH_TOKEN_CT = "gh_pat_ct_b64"
    }
}
