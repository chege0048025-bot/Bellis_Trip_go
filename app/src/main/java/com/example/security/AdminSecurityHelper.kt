package com.example.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object AdminSecurityHelper {
    const val ADMIN_EMAIL = "simonkaranjac@gmail.com"
    const val PASSWORD_EXPIRY_DAYS = 7L
    const val PASSWORD_EXPIRY_MILLIS = PASSWORD_EXPIRY_DAYS * 24L * 60L * 60L * 1000L
    const val OTP_EXPIRY_MILLIS = 10L * 60L * 1000L
    const val MAX_FAILED_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MILLIS = 5L * 60L * 1000L

    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 100_000
    private const val KEY_LENGTH_BITS = 256
    private const val OTP_UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val OTP_LOWER = "abcdefghijkmnpqrstuvwxyz"
    private const val OTP_DIGITS = "23456789"
    private const val OTP_ALL = OTP_UPPER + OTP_LOWER + OTP_DIGITS

    fun isAdminEmail(email: String): Boolean {
        return email.trim().equals(ADMIN_EMAIL, ignoreCase = true)
    }

    fun generateOneTimePassword(length: Int = 8): String {
        val random = SecureRandom()
        val targetLength = length.coerceAtLeast(8)
        val chars = CharArray(targetLength)
        chars[0] = OTP_UPPER[random.nextInt(OTP_UPPER.length)]
        chars[1] = OTP_LOWER[random.nextInt(OTP_LOWER.length)]
        chars[2] = OTP_DIGITS[random.nextInt(OTP_DIGITS.length)]
        for (i in 3 until targetLength) {
            chars[i] = OTP_ALL[random.nextInt(OTP_ALL.length)]
        }
        // Fisher-Yates shuffle
        for (i in chars.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val tmp = chars[i]
            chars[i] = chars[j]
            chars[j] = tmp
        }
        return String(chars)
    }

    fun validatePasswordStrength(password: String): String? {
        if (password.length < 8) {
            return "Admin password must be at least 8 characters."
        }
        if (!password.any { it.isUpperCase() }) {
            return "Include at least one uppercase letter."
        }
        if (!password.any { it.isLowerCase() }) {
            return "Include at least one lowercase letter."
        }
        if (!password.any { it.isDigit() || !it.isLetterOrDigit() }) {
            return "Include at least one number or special symbol."
        }
        return null
    }

    fun generateSaltBase64(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hashPassword(password: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
        val hash = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    fun verifyPassword(password: String, expectedHashBase64: String, saltBase64: String): Boolean {
        if (expectedHashBase64.isBlank() || saltBase64.isBlank()) return false
        return runCatching {
            val actualBytes = Base64.decode(hashPassword(password, saltBase64), Base64.NO_WRAP)
            val expectedBytes = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
            MessageDigest.isEqual(actualBytes, expectedBytes)
        }.getOrDefault(false)
    }

    fun isPasswordExpired(passwordSetAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (passwordSetAtMillis <= 0L) return true
        return (nowMillis - passwordSetAtMillis) >= PASSWORD_EXPIRY_MILLIS
    }

    fun remainingExpiryLabel(passwordSetAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (passwordSetAtMillis <= 0L) return "Not configured"
        val remaining = (PASSWORD_EXPIRY_MILLIS - (nowMillis - passwordSetAtMillis)).coerceAtLeast(0L)
        if (remaining == 0L) return "Expired · Rotation required"
        val totalHours = remaining / (60L * 60L * 1000L)
        val days = totalHours / 24L
        val hours = totalHours % 24L
        return if (days > 0L) {
            "Expires in ${days}d ${hours}h"
        } else {
            val mins = ((remaining % (60L * 60L * 1000L)) / (60L * 1000L)).coerceAtLeast(1L)
            "Expires in ${hours}h ${mins}m"
        }
    }
}
