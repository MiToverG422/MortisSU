package me.weishu.kernelsu.ui.screen.colorpalette

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.test.platform.app.InstrumentationRegistry
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.navigation3.rememberNavigator
import me.weishu.kernelsu.ui.theme.KernelSUTheme
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius
import me.weishu.kernelsu.ui.viewmodel.MainActivityViewModel
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CardCornerRadiusTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun materialRadiusAndDefault() = verifyRadius(UiMode.Material)

    @Test
    fun miuixRadiusAndDefault() = verifyRadius(UiMode.Miuix)

    private fun verifyRadius(mode: UiMode) {
        val settings = SettingsRepositoryImpl()
        val original = settings.cardCornerRadius
        settings.cardCornerRadius = null
        try {
            var appliedRadius: Dp? = null
            compose.setContent {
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
            val reset = ksuApp.getString(R.string.settings_card_corner_radius_reset)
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
            captureIfRequested(mode)

            slider.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(0f)) }
            compose.runOnIdle {
                assertEquals(0, SettingsRepositoryImpl().cardCornerRadius)
                assertEquals(0.dp, appliedRadius)
            }
            compose.onNodeWithText(reset).performClick()
            compose.runOnIdle {
                assertNull(SettingsRepositoryImpl().cardCornerRadius)
                assertNull(appliedRadius)
            }
        } finally {
            settings.cardCornerRadius = original
        }
    }

    private fun captureIfRequested(mode: UiMode) {
        if (InstrumentationRegistry.getArguments().getString("capture") != "true") return
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        File(ksuApp.cacheDir, "card-radius-${mode.value}.png").outputStream().use { output ->
            image.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }
}
