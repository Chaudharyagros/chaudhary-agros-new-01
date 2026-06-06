package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class ActiveUser(
    val uid: String,
    val name: String,
    val role: String, // "admin" | "worker"
    val phoneNumber: String,
    val workerId: String
)

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("chaudhary_agros_prefs", Context.MODE_PRIVATE)
    
    private val _currentUser = MutableStateFlow<ActiveUser?>(null)
    val currentUser: StateFlow<ActiveUser?> = _currentUser

    private val _themeMode = MutableStateFlow(prefs.getString("theme_mode", "system") ?: "system")
    val themeMode: StateFlow<String> = _themeMode

    fun setThemeMode(mode: String) {
        prefs.edit().putString("theme_mode", mode).apply()
        _themeMode.value = mode
    }

    init {
        val uid = prefs.getString("uid", null)
        val name = prefs.getString("name", null)
        val role = prefs.getString("role", null)
        val phoneNumber = prefs.getString("phoneNumber", null)
        val workerId = prefs.getString("workerId", null)

        if (uid != null && name != null && role != null && phoneNumber != null && workerId != null) {
            _currentUser.value = ActiveUser(uid, name, role, phoneNumber, workerId)
        }
    }

    fun login(uid: String, name: String, role: String, phoneNumber: String, workerId: String) {
        prefs.edit().apply {
            putString("uid", uid)
            putString("name", name)
            putString("role", role)
            putString("phoneNumber", phoneNumber)
            putString("workerId", workerId)
            apply()
        }
        _currentUser.value = ActiveUser(uid, name, role, phoneNumber, workerId)
    }

    fun logout() {
        prefs.edit().apply {
            remove("uid")
            remove("name")
            remove("role")
            remove("phoneNumber")
            remove("workerId")
            apply()
        }
        _currentUser.value = null
    }
}
