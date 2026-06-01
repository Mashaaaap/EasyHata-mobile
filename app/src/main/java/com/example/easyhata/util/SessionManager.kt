package com.example.easyhata.util

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("easyhata_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) = prefs.edit().putString("token", token).apply()
    fun getToken(): String? = prefs.getString("token", null)
    fun isLoggedIn(): Boolean = getToken() != null
    fun clear() = prefs.edit().clear().apply()
    fun saveUserId(id: String) = prefs.edit().putString("userId", id).apply()
    fun getUserId(): String? = prefs.getString("userId", null)

    fun saveDateOfBirth(date: String) = prefs.edit().putString("dateOfBirth", date).apply()
    fun getDateOfBirth(): String? = prefs.getString("dateOfBirth", null)
}