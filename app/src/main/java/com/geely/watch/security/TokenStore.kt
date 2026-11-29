package com.geely.watch.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Stores server-issued tokens encrypted with an Android Keystore AES key.
 *
 * This class does not perform authentication and must only receive tokens
 * returned by an approved Geely authentication flow. Never log token values.
 */
class TokenStore(context: android.content.Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        android.content.Context.MODE_PRIVATE
    )

    @Synchronized
    fun save(accessToken: String, refreshToken: String?) {
        require(accessToken.isNotBlank()) { "Access token must not be blank" }
        val editor = preferences.edit()
            .putString(KEY_ACCESS, encrypt(accessToken))
        if (refreshToken.isNullOrBlank()) {
            editor.remove(KEY_REFRESH)
        } else {
            editor.putString(KEY_REFRESH, encrypt(refreshToken))
        }
        check(editor.commit()) { "Unable to persist tokens" }
    }

    @Synchronized
    fun readAccessToken(): String? = preferences.getString(KEY_ACCESS, null)?.let(::decrypt)

    @Synchronized
    fun readRefreshToken(): String? = preferences.getString(KEY_REFRESH, null)?.let(::decrypt)

    @Synchronized
    fun clear() {
        check(preferences.edit().clear().commit()) { "Unable to clear tokens" }
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val payload = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        return "$iv:$payload"
    }

    private fun decrypt(value: String): String {
        val parts = value.split(':', limit = 2)
        require(parts.size == 2) { "Invalid encrypted token format" }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val encrypted = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateKey(),
            GCMParameterSpec(GCM_TAG_BITS, iv)
        )
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEY_STORE
        )
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val PREFS_NAME = "geely_secure_tokens"
        const val KEY_ACCESS = "access_token"
        const val KEY_REFRESH = "refresh_token"
        const val KEY_ALIAS = "com.geely.watch.token_key"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
    }
}
