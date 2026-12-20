package com.atpro.passhub.security.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CryptoManager {
    private fun getSecretKey(): SecretKey {
        cachedSecretKey?.let { return it }

        return synchronized(keyLock) {
            cachedSecretKey?.let { return@synchronized it }

            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply {
                load(null)
            }
            val existingKey = keyStore.getKey(ALIAS, null) as? SecretKey
            val key = existingKey ?: createSecretKey()
            cachedSecretKey = key
            key
        }
    }
    // Membuat Kunci AES-256
    private fun createSecretKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        val spec = KeyGenParameterSpec.Builder(
            ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }
    // Fungsi Enkripsi Password
    fun encrypt(plaintext: String): String {
        if (plaintext.isEmpty()) return ""

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())

        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        val ivBase64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val ciphertextBase64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP)

        return "$ivBase64$SEPARATOR$ciphertextBase64"
    }

    // Fungsi Dekripsi Password
    fun decrypt(encryptedData: String): String {
        if (encryptedData.isEmpty() || !encryptedData.contains(SEPARATOR)) return encryptedData

        return try {
            val parts = encryptedData.split(SEPARATOR, limit = 2)
            if (parts.size != 2) return "Decryption failed"

            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), spec)

            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            "Decryption failed"
        }
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val ALIAS = "passhub_secret_key_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val SEPARATOR = "]"

        private val keyLock = Any()

        @Volatile
        private var cachedSecretKey: SecretKey? = null
    }
}
