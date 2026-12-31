
package com.nelasari.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class TokenManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        "nelasari_secure_tokens",
        Context.MODE_PRIVATE
    )

    private val keyAlias = "NelaSariTokenKey"
    private val transformation = "AES/GCM/NoPadding"

    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val existingKey = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build()

        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(value: String): Pair<String, String> {
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())

        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))

        val iv = Base64.encodeToString(
            cipher.iv,
            Base64.NO_WRAP
        )

        val ciphertext = Base64.encodeToString(
            encrypted,
            Base64.NO_WRAP
        )

        return Pair(iv, ciphertext)
    }

    private fun decrypt(iv: String, ciphertext: String): String {
        val cipher = Cipher.getInstance(transformation)

        val decodedIv = Base64.decode(iv, Base64.NO_WRAP)
        val decodedCiphertext = Base64.decode(ciphertext, Base64.NO_WRAP)

        cipher.init(
            Cipher.DECRYPT_MODE,
            getSecretKey(),
            GCMParameterSpec(128, decodedIv)
        )

        return String(
            cipher.doFinal(decodedCiphertext),
            Charsets.UTF_8
        )
    }

    @Synchronized
    fun saveTokens(accessToken: String, refreshToken: String) {
        val access = encrypt(accessToken)
        val refresh = encrypt(refreshToken)


        prefs.edit()
            .putString("access_iv", access.first)
            .putString("access_data", access.second)
            .putString("refresh_iv", refresh.first)
            .putString("refresh_data", refresh.second)
            .apply()
    }

    @Synchronized
    fun getAccessToken(): String? {
        return getToken("access")
    }

    @Synchronized
    fun getRefreshToken(): String? {
        return getToken("refresh")
    }

    private fun getToken(type: String): String? {
        val iv = prefs.getString("${type}_iv", null) ?: return null
        val data = prefs.getString("${type}_data", null) ?: return null

        return try {
            decrypt(iv, data)
        } catch (e: Exception) {
            clearTokens()
            null
        }
    }

    @Synchronized
    fun clearTokens() {
        prefs.edit().clear().apply()
    }
}
