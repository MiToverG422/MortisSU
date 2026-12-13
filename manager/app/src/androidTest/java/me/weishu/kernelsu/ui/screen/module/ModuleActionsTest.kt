package me.weishu.kernelsu.ui.screen.module

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import me.weishu.kernelsu.data.model.Module
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.*
import me.weishu.kernelsu.ui.theme.KernelSUTheme
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ModuleActionsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun material() = verify(UiMode.Material)
    @Test fun miuix() = verify(UiMode.Miuix)
    @Test fun coui() = verify(UiMode.Coui)

    private fun verify(mode: UiMode) {
        org.junit.Assume.assumeTrue(mode.isSupported)
        val key = "collapse_module_actions"
        val original = uiFlag(key)
        var active by mutableStateOf(true)
        var opened = 0
        val sample = Module(
            id = "demo", name = "Font Pack", author = "Demo", version = "1.0", versionCode = 1,
            description = "First line\nSecond line\nThird line", enabled = true, update = false,
            remove = false, updateJson = "", hasWebUi = true, hasActionScript = true,
            metamodule = false, actionIconPath = null, webUiIconPath = null,
        )
        val open: () -> Unit = { opened++ }
        try {
            compose.runOnIdle { setUiFlag(key, true) }
            compose.setContent {
                if (!active) return@setContent
                KernelSUTheme(uiMode = mode) {
                    CompositionLocalProvider(LocalUiMode provides mode, LocalModuleDescriptionMaxLines provides 1) {
                        Column(Modifier.fillMaxWidth().padding(16.dp).testTag("cards")) {
                            for (module in listOf(sample, sample.copy(id = "empty", name = "System Theme", description = ""))) {
                                when (mode) {
                                    UiMode.Material -> MaterialModuleItem(module, "", {}, {}, {}, {}, open, {}, {})
                                    UiMode.Miuix -> ModuleItem(module, "", {}, {}, {}, {}, {}, {}, open)
                                    UiMode.Coui -> CouiModuleCard(module, false, {}, {}, {}, open, {}, {})
                                }
                            }
                        }
                    }
                }
            }
            val cards = compose.onNodeWithTag("cards")
            fun height() = cards.fetchSemanticsNode().size.height
            fun tap(title: String) {
                compose.onNodeWithText(title, substring = true, useUnmergedTree = true).performTouchInput { click() }
                compose.waitForIdle()
            }
            val initial = height()
            tap("Font Pack")
            val expanded = height()
            assertTrue(expanded > initial)
            if (InstrumentationRegistry.getArguments().getString("capture") == "true") {
                val image = cards.captureToImage().asAndroidBitmap()
                File(ksuApp.cacheDir, "actions-${mode.value}.png").outputStream().use {
                    image.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
            }
            tap("Font Pack")
            assertEquals(initial, height())
            tap("System Theme")
            assertTrue(height() > initial && height() < expanded)
            assertEquals(0, opened)
        } finally {
            compose.runOnIdle { active = false }
            compose.waitForIdle()
            setUiFlag(key, original)
        }
    }
}
