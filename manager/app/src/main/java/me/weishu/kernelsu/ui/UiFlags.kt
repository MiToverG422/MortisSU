package me.weishu.kernelsu.ui

import androidx.compose.runtime.mutableStateMapOf
import me.weishu.kernelsu.ksuApp

private val flags = mutableStateMapOf<String, Boolean>()
private val preferences get() = ksuApp.getSharedPreferences("settings", 0)

internal fun uiFlag(key: String): Boolean =
    flags[key] ?: preferences.getBoolean(key, key == "meta_first")

internal fun setUiFlag(key: String, value: Boolean) {
    preferences.edit().putBoolean(key, value).apply()
    flags[key] = value
}
