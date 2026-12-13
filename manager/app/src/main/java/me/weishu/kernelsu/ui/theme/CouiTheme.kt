package me.weishu.kernelsu.ui.theme

import android.app.Activity
import androidx.compose.foundation.layout.Box
import com.itos.coui.menu.ProvideCouiMenuBackdrop
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import com.itos.coui.theme.CouiColorScheme
import com.itos.coui.theme.CouiPresets
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.CouiTypography
import com.materialkolor.dynamiccolor.ColorSpec
import me.weishu.kernelsu.ui.webui.MonetColorsProvider

internal val CouiCardRadius = 20.dp

@Composable
internal fun CouiKernelSUTheme(appSettings: AppSettings, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val darkTheme = appSettings.colorMode.isDark ||
        (appSettings.colorMode.isSystem && isSystemInDarkTheme())
    val preset = defaultCouiColorScheme(darkTheme)
    val customAccent = appSettings.keyColor != 0
    val palette = rememberKernelSUColorScheme(
        seedColor = if (customAccent) Color(appSettings.keyColor) else preset.accent,
        isDark = darkTheme,
        isAmoled = appSettings.colorMode.isAmoled,
        paletteStyle = PaletteStyle.TonalSpot,
        colorSpec = ColorSpec.SpecVersion.SPEC_2025,
    )
    val background = if (darkTheme && !appSettings.colorMode.isAmoled) Color(0xFF101010) else preset.background
    val base = preset.copy(background = background, card = preset.card.compositeOver(background))
    val colors = if (customAccent) base.copy(
        accent = palette.primary,
        onAccent = palette.onPrimary,
        accentOnSurface = palette.primary,
        checkboxAccent = palette.primary,
        menuCheckboxAccent = palette.primary,
        controlAccentOverride = if (darkTheme) palette.inversePrimary else palette.primary,
    ) else base
    val type = CouiTypography()

    LaunchedEffect(darkTheme) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CouiTheme(darkTheme = darkTheme, colorScheme = colors, typography = type) {
        MonetColorsProvider.UpdateCssPalette(palette.withCouiColors(colors))
        ProvideCouiMenuBackdrop { backdropModifier ->
            Box(backdropModifier, propagateMinConstraints = true) { content() }
        }
    }
}

internal fun defaultCouiColorScheme(dark: Boolean): CouiColorScheme = if (dark) CouiPresets.Dark else CouiPresets.Light

private fun ColorScheme.withCouiColors(colors: CouiColorScheme): ColorScheme = copy(
    primary = colors.accent,
    onPrimary = colors.onAccent,
    surfaceTint = colors.accent,
    background = colors.background,
    onBackground = colors.onSurface,
    surface = colors.surface,
    onSurface = colors.onSurface,
    surfaceVariant = colors.container,
    onSurfaceVariant = colors.onSurfaceVariant,
    outlineVariant = colors.outlineVariant,
    surfaceBright = colors.card,
    surfaceDim = colors.background,
    surfaceContainerLowest = colors.background,
    surfaceContainerLow = colors.background,
    surfaceContainer = colors.background,
    surfaceContainerHigh = colors.card,
    surfaceContainerHighest = colors.container,
)
