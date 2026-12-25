package com.example.myapplication.data.local

import android.content.Context
import com.example.myapplication.data.model.Account

class SessionManager(context: Context) {

    private val userSession = context.applicationContext.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
    private val loginPrefs = context.applicationContext.getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE)
    private val settingsPrefs = context.applicationContext.getSharedPreferences("Settings", Context.MODE_PRIVATE)

    val isLoggedIn: Boolean
        get() = userSession.getBoolean("IS_LOGGED_IN", false)

    val userId: String
        get() = userSession.getString("USER_ID", "") ?: ""

    val username: String
        get() = userSession.getString("USERNAME", "") ?: ""

    val fullName: String
        get() = userSession.getString("FULLNAME", "") ?: ""

    val userRole: String
        get() = userSession.getString("USER_ROLE", "") ?: ""

    fun saveUserSession(account: Account) {
        userSession.edit()
            .putString("USER_ID", account.id)
            .putString("USERNAME", account.username)
            .putString("FULLNAME", account.name)
            .putString("USER_ROLE", account.role)
            .putBoolean("IS_LOGGED_IN", true)
            .apply()
    }

    fun clearUserSession() {
        userSession.edit().clear().apply()
    }

    fun isRememberMeEnabled(): Boolean = loginPrefs.getBoolean("REMEMBER", false)

    fun getRememberedUsername(): String = loginPrefs.getString("USER", "") ?: ""

    fun getRememberedPassword(): String = loginPrefs.getString("PASS", "") ?: ""

    fun saveRememberMe(remember: Boolean, username: String, password: String) {
        if (remember) {
            loginPrefs.edit()
                .putBoolean("REMEMBER", true)
                .putString("USER", username)
                .putString("PASS", password)
                .apply()
        } else {
            loginPrefs.edit().clear().apply()
        }
    }

    fun clearAllSessions() {
        loginPrefs.edit().clear().apply()
        userSession.edit().clear().apply()
    }

    var promoNotificationsEnabled: Boolean
        get() = settingsPrefs.getBoolean("promo_notifications", true)
        set(value) = settingsPrefs.edit().putBoolean("promo_notifications", value).apply()

    var reminderNotificationsEnabled: Boolean
        get() = settingsPrefs.getBoolean("reminder_notifications", true)
        set(value) = settingsPrefs.edit().putBoolean("reminder_notifications", value).apply()
}
