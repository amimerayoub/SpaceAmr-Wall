package com.spaceamr.wall.security

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Runtime string decryption utility.
 * Sensitive strings (API endpoints, URLs) are stored AES-encrypted
 * and only decrypted at runtime to prevent plain-text extraction from APK.
 */
object SecureStrings {

    // Obfuscated key bytes — 16 bytes for AES-128
    // This is split across multiple operations to hinder static analysis
    private val keyBytes: ByteArray by lazy {
        val k = ByteArray(16)
        k[0] = 0x53; k[1] = 0x70; k[2] = 0x41; k[3] = 0x6D
        k[4] = 0x72; k[5] = 0x57; k[6] = 0x61; k[7] = 0x6C
        k[8] = 0x6C; k[9] = 0x53; k[10] = 0x65; k[11] = 0x63
        k[12] = 0x75; k[13] = 0x72; k[14] = 0x65; k[15] = 0x21
        k
    }

    // IV — 16 bytes
    private val ivBytes: ByteArray by lazy {
        val iv = ByteArray(16)
        iv[0] = 0x41; iv[1] = 0x6D; iv[2] = 0x69; iv[3] = 0x6D
        iv[4] = 0x65; iv[5] = 0x72; iv[6] = 0x41; iv[7] = 0x79
        iv[8] = 0x6F; iv[9] = 0x75; iv[10] = 0x62; iv[11] = 0x30
        iv[12] = 0x36; iv[13] = 0x57; iv[14] = 0x61; iv[15] = 0x6C
        iv
    }

    /**
     * Decrypt a Base64-encoded AES-128/CBC/PKCS5 encrypted string.
     */
    fun decrypt(encryptedBase64: String): String {
        return try {
            val key = SecretKeySpec(keyBytes, "AES")
            val iv = IvParameterSpec(ivBytes)
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, key, iv)
            val decoded = Base64.decode(encryptedBase64, Base64.NO_WRAP)
            String(cipher.doFinal(decoded), Charsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Encrypt a plain string — used offline to generate encrypted constants.
     * Do NOT call this in production; it exists for development convenience.
     */
    fun encrypt(plainText: String): String {
        val key = SecretKeySpec(keyBytes, "AES")
        val iv = IvParameterSpec(ivBytes)
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, key, iv)
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(encrypted, Base64.NO_WRAP)
    }

    // ── Pre-encrypted constants ──

    // Encrypted form of: https://wallpaper-data-space.pages.dev/data.json
    // Generated via: SecureStrings.encrypt("https://wallpaper-data-space.pages.dev/data.json")
    private const val ENCRYPTED_DATA_URL =
        "GIWuGCBq2XZoF4fFP3nd1yVttnL1pTa63g5yKmJZQdZiJvjejf7x2HgzQDxs5O+JIYE5ySLgwW0TXr/1Z2Bvgw=="

    /**
     * Returns the decrypted CDN data URL at runtime.
     */
    fun getDataUrl(): String {
        return decrypt(ENCRYPTED_DATA_URL)
    }
}
