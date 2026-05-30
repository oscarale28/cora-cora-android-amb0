package ufg.amb0.cora_cora_android.auth

import android.content.Context
import android.content.SharedPreferences

object AuthManager {
    private const val PREFS_NAME = "cora_cora_prefs"
    private const val KEY_USER_ID = "user_id"

    private lateinit var prefs: SharedPreferences
    private lateinit var authService: AuthService

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        authService = AuthService()
    }

    fun isAuthenticated(): Boolean {
        return authService.isSessionValid()
    }

    fun getCurrentUserId(): String? {
        return authService.getCurrentUserId() ?: prefs.getString(KEY_USER_ID, null)
    }

    fun setAuthenticated(userId: String) {
        prefs.edit()
            .putString(KEY_USER_ID, userId)
            .apply()
    }

    fun setUnauthenticated() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .apply()
    }

    fun getAuthService(): AuthService {
        return authService
    }
}
