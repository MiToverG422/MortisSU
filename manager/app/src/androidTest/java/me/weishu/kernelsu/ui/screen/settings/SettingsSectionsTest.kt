package me.weishu.kernelsu.ui.screen.settings

import me.weishu.kernelsu.ui.util.MountPolicy
import me.weishu.kernelsu.ui.util.MountReport
import me.weishu.kernelsu.ui.util.MountRow
import android.graphics.Bitmap
import android.view.KeyEvent
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.test.platform.app.InstrumentationRegistry
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.dialog.GlassModalFocusHost
import me.weishu.kernelsu.ui.component.miuix.GlassMenuHost
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Navigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.navigation3.rememberNavigator
import me.weishu.kernelsu.ui.screen.colorpalette.ColorPaletteScreen
import me.weishu.kernelsu.ui.screen.colorpalette.themeUiModeLabels
import me.weishu.kernelsu.ui.theme.KernelSUTheme
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius
import me.weishu.kernelsu.ui.util.LocalPageBackdrop
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import me.weishu.kernelsu.ui.viewmodel.MainActivityViewModel
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop

class SettingsSectionsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun materialMountChoices() = verifyMountChoices(UiMode.Material)

    @Test
    fun miuixMountChoices() = verifyMountChoices(UiMode.Miuix)

    @Test
    fun couiMountChoices() = verifyMountChoices(UiMode.Coui)

    private fun verifyMountChoices(mode: UiMode) {
        assumeTrue(mode.isSupported)
        lateinit var mountWindow: View
        val defaultMode = mutableStateOf("hybrid")
        val external = mutableStateOf<String?>(null)
        var showContent by mutableStateOf(true)
        compose.setContent {
            if (!showContent) return@setContent
            mountWindow = LocalView.current
            val state by viewModel<MainActivityViewModel>().uiState.collectAsStateWithLifecycle()
            val navigator = rememberNavigator(Route.Settings)
            CompositionLocalProvider(LocalUiMode provides mode, LocalNavigator provides navigator) {
                KernelSUTheme(state.appSettings, mode) {
                    val content: @Composable () -> Unit = {
                        var selected by remember { mutableStateOf("inherit") }
                        Column(Modifier.systemBarsPadding()) {
                            MountChoices(
                                MountPolicy(defaultMode.value, external.value, listOf(
                                    MountRow("demo.font", "Font Pack", selected),
                                    MountRow("demo.theme", "System Theme", "ofs"),
                                ), MountReport("mounted", overlay = listOf("/product"), magic = listOf("/system"),
                                    fallback = listOf("/system"))), failed = false, saving = false,
                            ) { id, value ->
                                if (id == null) defaultMode.value = value else {
                                    assertEquals("demo.font", id)
                                    selected = value
                                }
                            }
                        }
                    }
                    if (mode == UiMode.Miuix) {
                        Scaffold {
                            CompositionLocalProvider(LocalPageBackdrop provides null) {
                                GlassModalFocusHost(activeDestination = navigator.current()) {
                                    GlassMenuHost { content() }
                                }
                            }
                        }
                    } else {
                        content()
                    }
                }
            }
        }
        try {
            node(R.string.mount_hybrid).assertIsDisplayed()
            compose.onNodeWithText(ksuApp.getString(R.string.mount_fallback, "/system"), substring = true).assertIsDisplayed()
            compose.onNodeWithText("Font Pack").performTouchInput { click() }
            compose.waitUntil(5_000) { compose.onAllNodesWithText("Magic Mount").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Magic Mount").performTouchInput { click() }
            compose.waitForIdle()
            node(R.string.mount_inherit).assertDoesNotExist()
            compose.onNodeWithText("Magic Mount").assertIsDisplayed()
            capture("mount-${mode.value}")
            node(R.string.mount_default_mode).performTouchInput { click() }
            if (mode == UiMode.Coui) capturePopup("coui-mount-options", mountWindow)
            node(R.string.mount_meta_mode).performTouchInput { click() }
            node(R.string.mount_meta_hint).assertIsDisplayed()
            compose.onNodeWithText("Font Pack").assertDoesNotExist()
            node(R.string.mount_default_mode).performTouchInput { click() }
            node(R.string.mount_hybrid).performTouchInput { click() }
            compose.onNodeWithText("Magic Mount").assertIsDisplayed()
            compose.runOnIdle { external.value = "meta-demo" }
            compose.onNodeWithText("meta-demo").assertIsDisplayed()
            compose.onNodeWithText("Font Pack").assertDoesNotExist()
        } finally {
            // Dispose COUI springs on the main thread before test dispatcher shutdown.
            compose.runOnIdle { showContent = false }
            compose.waitForIdle()
        }
    }

    @Test
    fun materialSettingsAndThemeSwitch() = verifySettings(UiMode.Material, UiMode.Miuix, "Miuix")

    @Test
    fun miuixSettingsAndThemeSwitch() = verifySettings(UiMode.Miuix, UiMode.Material, "MD3E")

    @Test
    fun switchFromMaterialToCoui() = verifySettings(UiMode.Material, UiMode.Coui, "COUI")

    @Test
    fun couiSettingsAndSwitchToMiuix() = verifySettings(UiMode.Coui, UiMode.Miuix, "Miuix")

    private fun verifySettings(start: UiMode, destination: UiMode, option: String) {
        assumeTrue(start.isSupported && destination.isSupported)
        val repo = SettingsRepositoryImpl()
        val originalMode = repo.uiMode
        val originalTheme = repo.themeMode
        val originalRadius = repo.cardCornerRadius
        repo.uiMode = start.value
        try {
            lateinit var navigator: Navigator
            lateinit var windowView: View
            var displayedMode: UiMode? = null
            var displayedRadius: Int? = null
            compose.setContent {
                windowView = LocalView.current
                val mainState by viewModel<MainActivityViewModel>().uiState.collectAsStateWithLifecycle()
                navigator = rememberNavigator(Route.Settings)
                CompositionLocalProvider(
                    LocalUiMode provides mainState.uiMode,
                    LocalNavigator provides navigator,
                ) {
                    KernelSUTheme(mainState.appSettings, mainState.uiMode) {
                        val radius = LocalCardCornerRadius.current
                        SideEffect {
                            displayedMode = mainState.uiMode
                            displayedRadius = radius?.value?.toInt()
                        }
                        if (mainState.uiMode == UiMode.Miuix) {
                            val backdrop = rememberBlurBackdrop(mainState.enableBlur)
                            Scaffold {
                                CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
                                    GlassModalFocusHost(activeDestination = navigator.current()) {
                                        GlassMenuHost {
                                            Box(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
                                                SettingsContent(navigator)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            SettingsContent(navigator)
                        }
                    }
                }
            }

            node(R.string.settings_theme).assertIsDisplayed()
            node(R.string.send_log).assertIsDisplayed()
            node(R.string.about).assertIsDisplayed()
            node(R.string.settings_ui_mode).assertDoesNotExist()
            node(R.string.settings_uninstall).assertExists()
            expectedRows.values.flatten().forEach { node(it).assertDoesNotExist() }
            capture("settings-overview-${start.value}")

            for ((section, rows) in expectedRows) {
                node(section.title).performClick()
                compose.runOnIdle { assertEquals(Route.SettingsDetail(section), navigator.current()) }
                rows.forEach { node(it).assertExists() }
                capture("settings-${section.name}-${start.value}")
                node(R.string.send_log).assertDoesNotExist()
                node(R.string.about).assertDoesNotExist()
                compose.onNodeWithContentDescription(ksuApp.getString(R.string.settings)).performClick()
                node(R.string.settings_theme).assertIsDisplayed()
            }

            node(R.string.settings_theme).performClick()
            if (start == UiMode.Coui) capture("coui-theme-preview")
            if (start == UiMode.Material || start == UiMode.Miuix) {
                val appName = ksuApp.getString(if (repo.enableOfficialLauncher) R.string.app_name_official else R.string.app_name)
                val previewTop = compose.onAllNodesWithText(appName).fetchSemanticsNodes().minOf { it.boundsInRoot.top }
                val styleRows = compose.onAllNodesWithText(ksuApp.getString(R.string.settings_ui_mode)).fetchSemanticsNodes()
                check(styleRows.all { it.boundsInRoot.top > previewTop }) { "The style selector precedes the theme preview" }
            }
            scrollToStyleSelector()
            capture("settings-theme-style-${start.value}")
            for (radius in listOf(32, 0)) {
                repo.uiMode = start.value
                repo.cardCornerRadius = radius
                compose.waitUntil(5_000) { displayedMode == start && displayedRadius == radius }
                openStyleMenu(option)
                capturePopup("style-menu-${start.value}-$radius", windowView)
                InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                compose.waitUntil(5_000) { compose.onAllNodesWithText(option).fetchSemanticsNodes().isEmpty() }
                compose.runOnIdle {
                    assertEquals(start.value, repo.uiMode)
                    assertEquals(Route.ColorPalette, navigator.current())
                }
                openStyleMenu(option)
                compose.onNodeWithText(option).performTouchInput { click() }
                compose.waitUntil(5_000) { repo.uiMode == destination.value && displayedMode == destination }
            }
            scrollToStyleSelector()
            compose.runOnIdle { assertEquals(Route.ColorPalette, navigator.current()) }
            compose.runOnIdle { navigator.pop() }
            node(R.string.settings_theme).assertIsDisplayed()
            node(R.string.settings_ui_mode).assertDoesNotExist()
        } finally {
            repo.cardCornerRadius = originalRadius
            repo.uiMode = originalMode
            repo.themeMode = originalTheme
        }
    }

    @Composable
    private fun SettingsContent(navigator: Navigator) {
        val current = navigator.current()
        if (current == Route.ColorPalette) {
            ColorPaletteScreen()
            return
        }
        val actions = SettingsScreenActions(
            onBack = navigator::pop,
            onSetCheckModuleUpdate = {},
            onOpenTheme = { navigator.push(Route.ColorPalette) },
            onOpenSection = { navigator.push(Route.SettingsDetail(it)) },
            onOpenProfileTemplate = {},
            onSetSuCompatMode = {},
            onSetKernelUmountEnabled = {},
            onSetSelinuxHideEnabled = {},
            onSetSulogEnabled = {},
            onSetAdbRootEnabled = {},
            onSetShellSuAdbOnlyEnabled = {},
            onSetAvcSpoofEnabled = {},
            onSetDefaultUmountModules = {},
            onSetEnableWebDebugging = {},
            onSetAutoJailbreak = {},
            onSetUseSoftReboot = {},
            onOpenWebUi = { _, _ -> },
            onOpenAbout = {},
        )
        val section = (current as? Route.SettingsDetail)?.section
        when (LocalUiMode.current) {
            UiMode.Material -> SettingPagerMaterial(sample, actions, 0.dp, section, showKernelSettings = true)
            UiMode.Coui -> SettingPagerCoui(sample, actions, 0.dp, section, showKernelSettings = true)
            UiMode.Miuix -> SettingPagerMiuix(sample, actions, 0.dp, section, showKernelSettings = true)
        }
    }

    private fun node(label: Int) = compose.onNodeWithText(ksuApp.getString(label))

    private fun scrollToStyleSelector() {
        val verticalList = hasScrollToIndexAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
        compose.onNode(verticalList).performScrollToNode(hasText(ksuApp.getString(R.string.settings_ui_mode)))
        node(R.string.settings_ui_mode).assertIsDisplayed()
    }

    private fun openStyleMenu(option: String) {
        scrollToStyleSelector()
        node(R.string.settings_ui_mode).performTouchInput { click() }
        compose.waitUntil(5_000) { compose.onAllNodesWithText(option).fetchSemanticsNodes().isNotEmpty() }
        themeUiModeLabels.forEach { label ->
            check(compose.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()) { "Missing style option $label" }
        }
        compose.onNodeWithText(option).assertIsDisplayed()
    }

    private fun capturePopup(name: String, view: View) {
        if (InstrumentationRegistry.getArguments().getString("capture") != "true") return
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        val committed = CountDownLatch(1)
        compose.runOnIdle {
            view.viewTreeObserver.registerFrameCommitCallback { committed.countDown() }
            view.postInvalidateOnAnimation()
        }
        check(committed.await(4, TimeUnit.SECONDS)) { "No frame submitted for $name" }
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        automation.waitForIdle(450, 4_000)
        val image = checkNotNull(automation.takeScreenshot())
        try {
            File(ksuApp.cacheDir, "$name.png").outputStream().use { output ->
                image.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
        } finally {
            image.recycle()
        }
    }

    private fun capture(name: String) {
        if (InstrumentationRegistry.getArguments().getString("capture") != "true") return
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        File(ksuApp.cacheDir, "$name.png").outputStream().use { output ->
            image.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }

    private companion object {
        val sample = SettingsUiState(isLkmMode = true, isToolkitInstalled = true)
        val expectedRows = mapOf(
            SettingsSection.Display to listOf(R.string.quick_root, R.string.icon_actions),
            SettingsSection.Management to listOf(R.string.settings_profile_template, R.string.settings_sucompat),
        )
    }
}
