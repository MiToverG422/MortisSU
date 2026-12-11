package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.theme.KernelSUTheme
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class CouiBottomBarTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun compactBarSelectsWithTapAndDrag() {
        assumeTrue(UiMode.Coui.isSupported)
        var showContent by mutableStateOf(true)
        compose.setContent {
            if (!showContent) return@setContent
            KernelSUTheme(uiMode = UiMode.Coui) {
                var selected by remember { mutableIntStateOf(0) }
                Box(Modifier.testTag("coui-bottom-bar")) {
                    CompactCouiBottomBar(
                        destinations = LocalBottomBarDestinations.current,
                        selected = selected,
                        navigationBadge = NavigationBadgeState(moduleUpdatableCount = 1),
                        onSelect = { selected = it },
                        insets = WindowInsets(0, 0, 0, 0),
                    )
                }
            }
        }

        try {
            val home = compose.onNodeWithText(ksuApp.getString(R.string.home))
            val modules = compose.onNodeWithText(ksuApp.getString(R.string.module))
            home.assertIsSelected()
            modules.performClick().assertIsSelected()
            compose.onNodeWithTag("coui-bottom-bar").performTouchInput {
                swipe(start = Offset(width * 0.62f, centerY), end = Offset(width * 0.15f, centerY))
            }
            home.assertIsSelected()
        } finally {
            // Finish COUI's Android springs on the UI thread before the test dispatcher shuts down.
            compose.runOnIdle { showContent = false }
            compose.waitForIdle()
        }
    }
}
