package com.example.core

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Hardware-backed AES-256-GCM token storage using AndroidKeyStore.
 * Stores Meta OAuth user/page tokens and CSRF state nonces securely without plaintext persistence.
 */
class SecureTokenStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

    private fun getOrCreateKey(): SecretKey {
        val existing = keyStore.getKey(KEY_ALIAS, null)
        if (existing is SecretKey) return existing

        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE).run {
            init(spec)
            generateKey()
        }
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(iv.size + cipherBytes.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(cipherBytes, 0, combined, iv.size, cipherBytes.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String? {
        return try {
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            if (combined.size <= IV_LENGTH) return null
            val iv = combined.copyOfRange(0, IV_LENGTH)
            val cipherBytes = combined.copyOfRange(IV_LENGTH, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    fun saveUserAccessToken(token: String) {
        prefs.edit().putString(KEY_USER_TOKEN, encrypt(token)).apply()
    }

    fun getUserAccessToken(): String? {
        val raw = prefs.getString(KEY_USER_TOKEN, null) ?: return null
        return decrypt(raw)
    }

    fun savePageAccessToken(pageId: String, token: String) {
        prefs.edit().putString("$KEY_PAGE_TOKEN_PREFIX$pageId", encrypt(token)).apply()
    }

    fun getPageAccessToken(pageId: String): String? {
        val raw = prefs.getString("$KEY_PAGE_TOKEN_PREFIX$pageId", null) ?: return null
        return decrypt(raw)
    }

    fun removePageAccessToken(pageId: String) {
        prefs.edit().remove("$KEY_PAGE_TOKEN_PREFIX$pageId").apply()
    }

    fun generateAndSaveOAuthState(): String {
        val bytes = ByteArray(24)
        SecureRandom().nextBytes(bytes)
        val state = Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        prefs.edit().putString(KEY_OAUTH_STATE, encrypt(state)).apply()
        return state
    }

    fun consumeAndVerifyOAuthState(incomingState: String?): Boolean {
        val raw = prefs.getString(KEY_OAUTH_STATE, null)
        prefs.edit().remove(KEY_OAUTH_STATE).apply()
        if (raw == null || incomingState.isNullOrBlank()) return false
        val expected = decrypt(raw) ?: return false
        return constantTimeEquals(expected, incomingState)
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }

    companion object {
        private const val PREFS_NAME = "fb_creator_secure_tokens"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "fb_creator_analytics_aes_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_LENGTH = 12
        private const val GCM_TAG_BITS = 128
        private const val KEY_USER_TOKEN = "user_access_token"
        private const val KEY_PAGE_TOKEN_PREFIX = "page_token_"
        private const val KEY_OAUTH_STATE = "oauth_csrf_state"
    }
}
