package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("smart_remote_pro_prefs", Context.MODE_PRIVATE)

    private val _theme = MutableStateFlow(prefs.getString("setting_theme", "light") ?: "light")
    val theme: StateFlow<String> = _theme

    private val _language = MutableStateFlow(prefs.getString("setting_lang", "en") ?: "en")
    val language: StateFlow<String> = _language

    private val _pinCode = MutableStateFlow(prefs.getString("setting_pin", "") ?: "")
    val pinCode: StateFlow<String> = _pinCode

    private val _isFingerprintEnabled = MutableStateFlow(prefs.getBoolean("setting_fingerprint", false))
    val isFingerprintEnabled: StateFlow<Boolean> = _isFingerprintEnabled

    private val _isChildLockEnabled = MutableStateFlow(prefs.getBoolean("setting_child_lock", false))
    val isChildLockEnabled: StateFlow<Boolean> = _isChildLockEnabled

    private val _isSoundEnabled = MutableStateFlow(prefs.getBoolean("setting_sound", true))
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled

    private val _isHapticEnabled = MutableStateFlow(prefs.getBoolean("setting_haptic", true))
    val isHapticEnabled: StateFlow<Boolean> = _isHapticEnabled

    private val _isPremium = MutableStateFlow(prefs.getBoolean("is_premium", false))
    val isPremium: StateFlow<Boolean> = _isPremium

    fun setTheme(newTheme: String) {
        prefs.edit().putString("setting_theme", newTheme).apply()
        _theme.value = newTheme
    }

    fun setLanguage(lang: String) {
        prefs.edit().putString("setting_lang", lang).apply()
        _language.value = lang
    }

    fun setPinCode(pin: String) {
        prefs.edit().putString("setting_pin", pin).apply()
        _pinCode.value = pin
    }

    fun setFingerprintEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("setting_fingerprint", enabled).apply()
        _isFingerprintEnabled.value = enabled
    }

    fun setChildLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("setting_child_lock", enabled).apply()
        _isChildLockEnabled.value = enabled
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("setting_sound", enabled).apply()
        _isSoundEnabled.value = enabled
    }

    fun setHapticEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("setting_haptic", enabled).apply()
        _isHapticEnabled.value = enabled
    }

    fun setPremium(isPremium: Boolean) {
        prefs.edit().putBoolean("is_premium", isPremium).apply()
        _isPremium.value = isPremium
    }
}
