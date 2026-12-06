package com.muz.banksoalan.data

import android.content.Context
import java.security.MessageDigest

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

    private fun sha256Hex(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val PREFS_NAME = "bank_soalan_dev_sec_prefs"
        private const val KEY_PIN_HASH = "dev_pin_sha256"
        private const val PIN_SALT = "BankSoalan::MuzRC::DevSalt::v1::"
        private const val DEFAULT_PIN_HASH = "f52e5200f3c5907f74eec60e58a55bfbd580d5d73aa15ade39cdbba5664b5324"
    }
}
