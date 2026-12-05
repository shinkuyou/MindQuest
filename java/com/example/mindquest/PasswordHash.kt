package com.example.mindquest

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

internal object PasswordHash {
    enum class Algorithm(val id: String, val factory: String, val iterations: Int, val bits: Int) {
        SHA256("pbkdf2-sha256", "PBKDF2WithHmacSHA256", 600_000, 256),
        SHA1("pbkdf2-sha1", "PBKDF2WithHmacSHA1", 1_300_000, 160),
    }

    private val random = SecureRandom()
    private val legacyFormat = Regex("[0-9a-f]{64}")

    fun create(password: String, algorithm: Algorithm): String {
        val salt = ByteArray(16).also(random::nextBytes)
        return listOf(algorithm.id, salt.hex(), derive(password, salt, algorithm).hex()).joinToString("$")
    }

    fun verify(email: String, password: String, stored: String): Boolean {
        if (legacyFormat.matches(stored)) {
            val digest = MessageDigest.getInstance("SHA-256").digest("mq:$email:$password".toByteArray())
            return MessageDigest.isEqual(digest, stored.decodeHex())
        }
        val parts = stored.split('$', limit = 3)
        if (parts.size != 3) return false
        val algorithm = Algorithm.entries.firstOrNull { it.id == parts[0] } ?: return false
        val salt = parts[1].decodeHex()?.takeIf { it.size == 16 } ?: return false
        val expected = parts[2].decodeHex()?.takeIf { it.size == algorithm.bits / 8 } ?: return false
        return MessageDigest.isEqual(derive(password, salt, algorithm), expected)
    }

    fun needsUpgrade(stored: String, algorithm: Algorithm): Boolean =
        legacyFormat.matches(stored) ||
            (algorithm == Algorithm.SHA256 && stored.startsWith(Algorithm.SHA1.id + '$'))

    private fun derive(password: String, salt: ByteArray, algorithm: Algorithm): ByteArray {
        val chars = password.toCharArray()
        val spec = PBEKeySpec(chars, salt, algorithm.iterations, algorithm.bits)
        chars.fill('\u0000')
        return try {
            SecretKeyFactory.getInstance(algorithm.factory).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun String.decodeHex(): ByteArray? {
        if (length % 2 != 0 || any { it !in '0'..'9' && it !in 'a'..'f' }) return null
        return ByteArray(length / 2) { substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    }

    private fun ByteArray.hex() = joinToString("") { "%02x".format(it) }
}
