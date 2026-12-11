package me.weishu.kernelsu.ui.screen.colorpalette

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.test.platform.app.InstrumentationRegistry
import com.itos.coui.theme.CouiColorScheme
import com.itos.coui.theme.CouiPresets
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.navigation3.rememberNavigator
import me.weishu.kernelsu.ui.theme.KernelSUTheme
import me.weishu.kernelsu.ui.theme.ColorMode
import me.weishu.kernelsu.ui.theme.PaletteStyle
import me.weishu.kernelsu.ui.theme.keyColorOptions
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius
import me.weishu.kernelsu.ui.viewmodel.MainActivityViewModel
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class CardCornerRadiusTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun materialRadiusAndDefault() = verifyRadius(UiMode.Material)

    @Test
    fun miuixRadiusAndDefault() = verifyRadius(UiMode.Miuix)

    @Test
    fun couiRadiusAndDefault() = verifyRadius(UiMode.Coui)

    @Test
    fun couiSeedAndAmoledUpdateLiveTheme() {
        assumeTrue(UiMode.Coui.isSupported)
        val settings = SettingsRepositoryImpl()
        val originalMode = settings.uiMode
        val originalTheme = settings.themeMode
        val originalSeed = settings.keyColor
        val originalStyle = settings.colorStyle
        val originalSpec = settings.colorSpec
        val originalRadius = settings.cardCornerRadius
        var showContent by mutableStateOf(true)
        lateinit var appliedColors: CouiColorScheme
        var dark = false
        try {
            settings.uiMode = UiMode.Coui.value
            settings.themeMode = ColorMode.LIGHT.value
            settings.cardCornerRadius = null
            settings.keyColor = 0
            settings.colorStyle = PaletteStyle.TonalSpot.name
            compose.setContent {
                if (!showContent) return@setContent
                val uiState by viewModel<MainActivityViewModel>().uiState.collectAsStateWithLifecycle()
                val navigator = rememberNavigator(Route.ColorPalette)
                CompositionLocalProvider(LocalUiMode provides UiMode.Coui, LocalNavigator provides navigator) {
                    KernelSUTheme(uiState.appSettings, UiMode.Coui) {
                        val colors = CouiTheme.colorScheme
                        val isDark = CouiTheme.isDark
                        SideEffect {
                            appliedColors = colors
                            dark = isDark
                        }
                        ColorPaletteScreen()
                    }
                }
            }
            fun assertDefaultColors(mode: ColorMode, preset: CouiColorScheme) = compose.runOnIdle {
                assertEquals(0, settings.keyColor)
                assertEquals(mode.value, settings.themeMode)
                assertEquals(mode.isDark, dark)
                assertEquals("accent", preset.accent, appliedColors.accent)
                assertEquals("onAccent", preset.onAccent, appliedColors.onAccent)
                assertEquals("accentOnSurface", preset.accentOnSurface, appliedColors.accentOnSurface)
                assertEquals("controlAccent", preset.controlAccent, appliedColors.controlAccent)
                assertEquals("checkboxAccent", preset.checkboxAccent, appliedColors.checkboxAccent)
                assertEquals("menuCheckboxAccent", preset.menuCheckboxAccent, appliedColors.menuCheckboxAccent)
            }
            val list = compose.onNode(hasScrollToIndexAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
            val darkLabel = ksuApp.getString(R.string.settings_theme_mode_dark)
            val lightLabel = ksuApp.getString(R.string.settings_theme_mode_light)
            val appearance = "$lightLabel / $darkLabel"
            fun selectAppearance(label: String) {
                list.performScrollToNode(hasText(appearance))
                compose.onNodeWithText(appearance).performClick()
                compose.onNodeWithText(label).performClick()
            }
            fun selectSeed(label: String) {
                list.performScrollToNode(hasContentDescription(label))
                compose.onNodeWithContentDescription(label).performClick()
            }

            assertDefaultColors(ColorMode.LIGHT, CouiPresets.Light)
            compose.onNodeWithText(lightLabel).assertIsDisplayed()
            captureIfRequested("coui-default-accent-light")
            selectAppearance(darkLabel)
            assertDefaultColors(ColorMode.DARK, CouiPresets.Dark)
            compose.onNodeWithText(darkLabel).assertIsDisplayed()
            captureIfRequested("coui-default-accent-dark")
            selectAppearance("$darkLabel (AMOLED)")
            assertDefaultColors(ColorMode.DARK_AMOLED, CouiPresets.Dark)
            compose.runOnIdle { assertEquals(Color.Black, appliedColors.background) }

            selectSeed(ksuApp.getString(R.string.color_purple))
            val selectedColors = compose.runOnIdle { appliedColors }
            compose.runOnIdle {
                assertEquals(keyColorOptions[2], settings.keyColor)
                assertTrue(CouiPresets.Dark.accent != appliedColors.accent)
                settings.colorStyle = PaletteStyle.Monochrome.name
                settings.colorSpec = "SPEC_2021"
            }
            compose.waitForIdle()
            compose.runOnIdle { assertEquals(selectedColors, appliedColors) }
            compose.onNodeWithText(ksuApp.getString(R.string.settings_color_style)).assertDoesNotExist()
            compose.onNodeWithText(ksuApp.getString(R.string.settings_color_spec)).assertDoesNotExist()
            selectSeed(ksuApp.getString(R.string.settings_key_color_default))
            assertDefaultColors(ColorMode.DARK_AMOLED, CouiPresets.Dark)
        } finally {
            compose.runOnIdle { showContent = false }
            compose.waitForIdle()
            settings.themeMode = originalTheme
            settings.keyColor = originalSeed
            settings.colorStyle = originalStyle
            settings.colorSpec = originalSpec
            settings.cardCornerRadius = originalRadius
            settings.uiMode = originalMode
        }
    }

    private fun verifyRadius(mode: UiMode) {
        assumeTrue(mode.isSupported)
        val settings = SettingsRepositoryImpl()
        val original = settings.cardCornerRadius
        var showContent by mutableStateOf(true)
        settings.cardCornerRadius = null
        try {
            var appliedRadius: Dp? = null
            compose.setContent {
                if (!showContent) return@setContent
                val uiState by viewModel<MainActivityViewModel>().uiState.collectAsStateWithLifecycle()
                val navigator = rememberNavigator(Route.ColorPalette)
                CompositionLocalProvider(LocalUiMode provides mode, LocalNavigator provides navigator) {
                    KernelSUTheme(uiState.appSettings, mode) {
                        appliedRadius = LocalCardCornerRadius.current
                        ColorPaletteScreen()
                    }
                }
            }

            val title = ksuApp.getString(R.string.settings_card_corner_radius)
            compose.onNode(
                hasScrollToIndexAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange),
            ).performScrollToNode(hasContentDescription(title))
            val slider = compose.onNodeWithContentDescription(title)
            slider.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(40f)) }
            compose.onNodeWithText("40 dp").assertIsDisplayed()
            compose.runOnIdle {
                assertEquals(40, SettingsRepositoryImpl().cardCornerRadius)
                assertEquals(40.dp, appliedRadius)
            }
            captureIfRequested("card-radius-${mode.value}")

            slider.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(0f)) }
            compose.runOnIdle {
                assertEquals(0, SettingsRepositoryImpl().cardCornerRadius)
                assertEquals(0.dp, appliedRadius)
            }
            slider.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(-1f)) }
            compose.runOnIdle { assertNull(settings.cardCornerRadius) }
            slider.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(24f)) }
            slider.performTouchInput { swipe(start = center, end = centerLeft) }
            compose.runOnIdle {
                assertNull(SettingsRepositoryImpl().cardCornerRadius)
                assertNull(appliedRadius)
            }
        } finally {
            settings.cardCornerRadius = original
            if (mode == UiMode.Coui) {
                // Finish COUI's Android springs on the UI thread before the test dispatcher shuts down.
                compose.runOnIdle { showContent = false }
                compose.waitForIdle()
            }
        }
    }

    private fun captureIfRequested(name: String) {
        if (InstrumentationRegistry.getArguments().getString("capture") != "true") return
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        File(ksuApp.cacheDir, "$name.png").outputStream().use { output ->
            image.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }
}
