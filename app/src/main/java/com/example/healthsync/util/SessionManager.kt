package com.example.healthsync.util

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "auth_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val _isLoggedIn = MutableStateFlow(!getToken().isNullOrBlank())
    val isLoggedInFlow: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isAdmin = MutableStateFlow(JwtUtils.isAdmin(getToken()))
    val isAdminFlow: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _userMobile = MutableStateFlow(getMobile() ?: "")
    val userMobileFlow: StateFlow<String> = _userMobile.asStateFlow()

    private val _userFullName = MutableStateFlow(getFullName() ?: "")
    val userFullNameFlow: StateFlow<String> = _userFullName.asStateFlow()

    fun saveToken(token: String) {
        prefs.edit().putString("auth_token", token).apply()
        _isLoggedIn.value = !token.isBlank()
        _isAdmin.value = JwtUtils.isAdmin(token)
    }

    fun saveMobile(mobile: String) {
        prefs.edit().putString("user_mobile", mobile).apply()
        _userMobile.value = mobile
    }

    fun saveFullName(fullName: String) {
        prefs.edit().putString("user_fullname", fullName).apply()
        _userFullName.value = fullName
    }

    fun getToken(): String? {
        return prefs.getString("auth_token", null)
    }

    fun getMobile(): String? {
        return prefs.getString("user_mobile", null)
    }

    fun getFullName(): String? {
        return prefs.getString("user_fullname", null)
    }

    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrBlank()
    }

    fun isAdmin(): Boolean {
        return JwtUtils.isAdmin(getToken())
    }

    fun clear() {
        prefs.edit().clear().apply()
        _isLoggedIn.value = false
        _isAdmin.value = false
        _userMobile.value = ""
        _userFullName.value = ""
    }
}
