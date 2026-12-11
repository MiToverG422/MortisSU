package me.weishu.kernelsu.ui.screen.colorpalette

import androidx.compose.runtime.Immutable
import com.materialkolor.dynamiccolor.ColorSpec
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.screen.settings.SettingsUiState
import me.weishu.kernelsu.ui.theme.CARD_CORNER_RADIUS_RANGE
import me.weishu.kernelsu.ui.theme.ColorMode
import me.weishu.kernelsu.ui.theme.PaletteStyle
import kotlin.math.roundToInt

internal object CardRadiusSlider {
    private val followSystem = CARD_CORNER_RADIUS_RANGE.first - 1
    val range = followSystem.toFloat()..CARD_CORNER_RADIUS_RANGE.last.toFloat()
    val steps = CARD_CORNER_RADIUS_RANGE.last - followSystem - 1

    fun value(radius: Int?): Float = (radius ?: followSystem).toFloat()

    fun radius(value: Float): Int? =
        value.coerceIn(range).roundToInt().takeIf { it != followSystem }
}

@Immutable
data class ColorPaletteUiState(
    val uiState: SettingsUiState,
    val uiMode: UiMode,
    val currentColorMode: ColorMode,
    val currentPaletteStyle: PaletteStyle,
    val currentColorSpec: ColorSpec.SpecVersion,
)

@Immutable
data class ColorPaletteScreenActions(
    val onBack: () -> Unit,
    val onSetUiMode: (UiMode) -> Unit,
    val onSetThemeMode: (Int) -> Unit,
    val onSetMiuixMonet: (Boolean) -> Unit,
    val onSetKeyColor: (Int) -> Unit,
    val onSetColorMode: (ColorMode) -> Unit,
    val onSetColorStyle: (String) -> Unit,
    val onSetColorSpec: (String) -> Unit,
    val onSetEnableOfficialLauncher: (Boolean) -> Unit,
    val onSetClassicUi: (Boolean) -> Unit,
    val onSetShowSwitchIcon: (Boolean) -> Unit,
    val onSetScrollAnimation: (Boolean) -> Unit,
    val onSetEnableBlur: (Boolean) -> Unit,
    val onSetEnableFloatingBottomBar: (Boolean) -> Unit,
    val onSetEnableFloatingBottomBarBlur: (Boolean) -> Unit,
    val onSetEnableMaterialFloatingBottomBar: (Boolean) -> Unit,
    val onSetEnableNavigationBadge: (Boolean) -> Unit,
    val onSetEnablePredictiveBack: (Boolean) -> Unit,
    val onSetEnableSwipeDismiss: (Boolean) -> Unit,
    val onSetPagerInterceptionMode: (Int) -> Unit,
    val onSetPageScale: (Float) -> Unit,
    val onSetCardCornerRadius: (Int?) -> Unit,
    val onSetModuleDescriptionMaxLines: (Int) -> Unit,
)

internal val themeUiModeLabels = UiMode.availableModes.map { mode ->
    when (mode) {
        UiMode.Miuix -> "Miuix"
        UiMode.Material -> "MD3E"
        UiMode.Coui -> "COUI"
    }
}

internal val themeColorNames = listOf(
    R.string.settings_key_color_default,
    R.string.color_red,
    R.string.color_pink,
    R.string.color_purple,
    R.string.color_deep_purple,
    R.string.color_indigo,
    R.string.color_blue,
    R.string.color_cyan,
    R.string.color_teal,
    R.string.color_green,
    R.string.color_yellow,
    R.string.color_amber,
    R.string.color_orange,
    R.string.color_brown,
    R.string.color_blue_grey,
    R.string.color_sakura,
)
