package com.example.data.remote

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import com.example.core.SecureTokenStore

sealed class OAuthLaunchResult {
    data object Launched : OAuthLaunchResult()
    data class NotConfigured(val redirectUri: String) : OAuthLaunchResult()
    data class Error(val message: String) : OAuthLaunchResult()
}

sealed class OAuthCallbackResult {
    data class Success(val accessToken: String) : OAuthCallbackResult()
    data class Error(val message: String) : OAuthCallbackResult()
}

/**
 * Handles official Meta OAuth 2.0 browser-based authentication (no embedded WebView passwords,
 * no client secret embedded in the APK).
 */
class MetaOAuthManager(private val tokenStore: SecureTokenStore) {

    val appId: String
        get() = BuildConfig.META_APP_ID.trim()

    val redirectUri: String
        get() = BuildConfig.META_REDIRECT_URI.trim()

    val isConfigured: Boolean
        get() = appId.isNotBlank() && appId != "YOUR_META_APP_ID"

    val requestedScopes = listOf(
        "pages_show_list",
        "pages_read_engagement",
        "read_insights",
        "pages_read_user_content"
    )

    fun launchOAuthDialog(context: Context): OAuthLaunchResult {
        if (!isConfigured) {
            return OAuthLaunchResult.NotConfigured(redirectUri)
        }
        return try {
            val state = tokenStore.generateAndSaveOAuthState()
            val authUri = Uri.Builder()
                .scheme("https")
                .authority("www.facebook.com")
                .appendPath("v21.0")
                .appendPath("dialog")
                .appendPath("oauth")
                .appendQueryParameter("client_id", appId)
                .appendQueryParameter("redirect_uri", redirectUri)
                .appendQueryParameter("response_type", "token")
                .appendQueryParameter("scope", requestedScopes.joinToString(","))
                .appendQueryParameter("state", state)
                .build()

            val intent = Intent(Intent.ACTION_VIEW, authUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            OAuthLaunchResult.Launched
        } catch (e: Exception) {
            OAuthLaunchResult.Error("Unable to open browser for Meta login: ${e.localizedMessage ?: "unknown error"}")
        }
    }

    fun handleRedirectUri(uri: Uri): OAuthCallbackResult {
        if (uri.scheme != "fbcreatoranalytics" || uri.host != "oauth" || uri.path != "/callback") {
            return OAuthCallbackResult.Error("Unrecognized OAuth callback URI.")
        }

        // Meta implicit response_type=token returns parameters in the URL fragment (#access_token=...&state=...)
        val fragmentParams = parseKeyValuePairs(uri.fragment)
        val errorDesc = uri.getQueryParameter("error_description")
            ?: fragmentParams["error_description"]
            ?: uri.getQueryParameter("error")
            ?: fragmentParams["error"]

        if (!errorDesc.isNullOrBlank()) {
            return OAuthCallbackResult.Error("Facebook login cancelled or denied: $errorDesc")
        }

        val state = fragmentParams["state"] ?: uri.getQueryParameter("state")
        if (!tokenStore.consumeAndVerifyOAuthState(state)) {
            return OAuthCallbackResult.Error("Security verification failed (OAuth state mismatch). Please try connecting again.")
        }

        val token = fragmentParams["access_token"]
        if (token.isNullOrBlank()) {
            return OAuthCallbackResult.Error("No access token returned by Meta OAuth. Please reconnect.")
        }

        tokenStore.saveUserAccessToken(token)
        return OAuthCallbackResult.Success(token)
    }

    private fun parseKeyValuePairs(fragment: String?): Map<String, String> {
        if (fragment.isNullOrBlank()) return emptyMap()
        return fragment.split("&").mapNotNull { pair ->
            val parts = pair.split("=", limit = 2)
            if (parts.size == 2) {
                Uri.decode(parts[0]) to Uri.decode(parts[1])
            } else {
                null
            }
        }.toMap()
    }
}
