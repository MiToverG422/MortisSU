package me.weishu.kernelsu.ui.navigation3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.test.filters.SdkSuppress
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.theme.KernelSUTheme
import me.weishu.kernelsu.ui.util.rememberContentReady
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@SdkSuppress(minSdkVersion = 31)
class CouiNavigationHostTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun returningRestoresEntryStateAndPoppedEntryGetsAFreshViewModel() {
        val routes = mutableStateListOf<Route>(Route.Main)
        val input = DirectNavigationEventInput()
        compose.setContent {
            val dispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher
            DisposableEffect(dispatcher) {
                dispatcher.addInput(input)
                onDispose { dispatcher.removeInput(input) }
            }
            KernelSUTheme(uiMode = UiMode.Coui) {
                CouiNavigationHost(routes, canGoBack = true, swipeDismiss = true, onBack = { routes.removeAt(routes.lastIndex) }) { route ->
                    if (!rememberContentReady()) return@CouiNavigationHost
                    var counter by rememberSaveable { mutableIntStateOf(0) }
                    val model = viewModel<EntryModel>()
                    val label = if (route == Route.Main) "main" else "about"
                    Column {
                        BasicText("$label $counter ${model.edited}", Modifier.clickable { counter++; model.edited = true })
                        if (route == Route.Main) BasicText("open", Modifier.clickable { routes.add(Route.About) })
                    }
                }
            }
        }

        awaitPage("main 0 false").performClick()
        compose.onNodeWithText("open").performClick()
        awaitPage("about 0 false", outgoing = "main 1 true").performClick()
        compose.onNodeWithText("about 1 true").assertIsDisplayed()
        compose.runOnIdle { input.backCompleted() }
        awaitPage("main 1 true", outgoing = "about 1 true").assertIsDisplayed()
        compose.runOnIdle { assertEquals(listOf(Route.Main), routes.toList()) }
        compose.onNodeWithText("open").performClick()
        awaitPage("about 0 false", outgoing = "main 1 true").assertIsDisplayed()
    }

    private fun awaitPage(text: String, outgoing: String? = null) = compose.onNodeWithText(text).also {
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().size == 1 &&
                (outgoing == null || compose.onAllNodesWithText(outgoing).fetchSemanticsNodes().isEmpty())
        }
    }

    class EntryModel : ViewModel() {
        var edited by mutableStateOf(false)
    }
}
