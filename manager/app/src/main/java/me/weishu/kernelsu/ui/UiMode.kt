package me.weishu.kernelsu.ui

import android.os.Build
import androidx.compose.runtime.staticCompositionLocalOf

enum class UiMode(val value: String) {
    Miuix("miuix"),
    Material("material"),
    Coui("coui");

    val isSupported: Boolean
        get() = this != Coui || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    companion object {
        val availableModes: List<UiMode>
            get() = entries.filter(UiMode::isSupported)

        fun fromValue(value: String): UiMode =
            entries.firstOrNull { it.value == value && it.isSupported } ?: Material

        val DEFAULT_VALUE = Material.value
    }
}

val LocalUiMode = staticCompositionLocalOf { UiMode.Material }
