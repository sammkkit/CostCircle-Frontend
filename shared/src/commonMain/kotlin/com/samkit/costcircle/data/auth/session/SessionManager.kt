package com.samkit.costcircle.data.auth.session

import com.russhwolf.settings.Settings

// Android backs this with the existing "session" SharedPreferences, so logged-in users stay logged in.
class SessionManager(private val prefs: Settings) {

    companion object {
        private const val KEY_JWT_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PICTURE = "user_picture"
        private const val KEY_BIOMETRIC = "is_biometric_enabled"
    }

    fun saveUserSession(token: String, userId: Long, name: String, email: String, picture: String?) {
        prefs.putString(KEY_JWT_TOKEN, token)
        prefs.putLong(KEY_USER_ID, userId)
        prefs.putString(KEY_USER_NAME, name)
        prefs.putString(KEY_USER_EMAIL, email)
        if (picture != null) prefs.putString(KEY_USER_PICTURE, picture)
    }

    fun saveToken(token: String) = prefs.putString(KEY_JWT_TOKEN, token)

    fun saveUserId(userId: Long) = prefs.putLong(KEY_USER_ID, userId)

    fun setBiometricEnabled(enabled: Boolean) = prefs.putBoolean(KEY_BIOMETRIC, enabled)

    fun isBiometricEnabled(): Boolean = prefs.getBoolean(KEY_BIOMETRIC, false)

    fun getUserId(): Long = prefs.getLong(KEY_USER_ID, 0)

    fun getToken(): String? = prefs.getStringOrNull(KEY_JWT_TOKEN)

    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, "User")

    fun setUserName(name: String) = prefs.putString(KEY_USER_NAME, name)

    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, "")

    fun getUserPicture(): String? = prefs.getStringOrNull(KEY_USER_PICTURE)

    fun isLoggedIn(): Boolean = getToken() != null

    fun clear() = prefs.clear()
}
