package com.assignmentshub.app.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.assignmentshub.app.BuildConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

object AuthManager {
    private fun prefs(c: Context) = c.getSharedPreferences("auth", Context.MODE_PRIVATE)

    fun isSignedIn(c: Context) = prefs(c).getBoolean("signedIn", false)
    fun displayName(c: Context) = prefs(c).getString("name", "") ?: ""
    fun email(c: Context) = prefs(c).getString("email", "") ?: ""

    private fun save(c: Context, name: String, email: String) {
        prefs(c).edit().putBoolean("signedIn", true).putString("name", name).putString("email", email).apply()
    }

    fun signOut(c: Context) {
        prefs(c).edit().clear().apply()
    }

    /** [activityContext] must be an Activity so Google's account sheet can show. */
    suspend fun signIn(activityContext: Context): Result<Unit> {
        val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (clientId.isBlank()) {
            // Demo mode: no Google project configured yet.
            save(activityContext, "Demo user", "demo@assignmentshub.app")
            return Result.success(Unit)
        }
        return try {
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
                .build()
            val result = CredentialManager.create(activityContext).getCredential(activityContext, request)
            val cred = result.credential
            if (cred is CustomCredential &&
                cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val google = GoogleIdTokenCredential.createFrom(cred.data)
                save(activityContext, google.displayName ?: "", google.id)
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Unexpected credential type"))
            }
        } catch (e: GetCredentialException) {
            Result.failure(e)
        }
    }
}
