package me.weishu.kernelsu.ui.navigation3

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.itos.coui.navigation3.CouiBackPreset
import com.itos.coui.navigation3.PredictiveBackNavDisplay
import kotlin.math.abs

@Composable
internal fun CouiNavigationHost(
    routes: List<Route>,
    canGoBack: Boolean,
    swipeDismiss: Boolean,
    onBack: () -> Unit,
    content: @Composable (Route) -> Unit,
) {
    val currentContent = rememberUpdatedState(content)
    val entries = rememberDecoratedNavEntries(
        backStack = routes,
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
        entryProvider = { route -> NavEntry(route, contentKey = route) { currentContent.value(it) } },
    )

    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val insets = WindowInsets.systemGestures
    val systemBackEdge = if (rtl) insets.getRight(density, LayoutDirection.Rtl) else insets.getLeft(density, LayoutDirection.Ltr)
    val input = remember { DirectNavigationEventInput() }
    val dispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher
    DisposableEffect(input, dispatcher) {
        dispatcher.addInput(input)
        onDispose { dispatcher.removeInput(input) }
    }
    // Gesture navigation owns its edge. On three-button navigation the optional in-app swipe
    // feeds the same dispatcher, so an open search field or dialog can handle back first.
    val localEdge = swipeDismiss && canGoBack && routes.size > 1 && systemBackEdge == 0
    PredictiveBackNavDisplay(
        modifier = if (localEdge) Modifier.couiEdgeBack(input, rtl, routes.last()) else Modifier,
        entries = entries,
        preset = CouiBackPreset.AOSP,
        backHandlerEnabled = canGoBack,
        onBack = onBack,
    )
}

private fun Modifier.couiEdgeBack(input: DirectNavigationEventInput, rtl: Boolean, route: Route) = pointerInput(input, rtl, route) {
    val edgeWidth = 24.dp.toPx()
    val sign = if (rtl) -1f else 1f
    val edge = if (rtl) NavigationEvent.EDGE_RIGHT else NavigationEvent.EDGE_LEFT
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val fromEdge = if (rtl) size.width - down.position.x else down.position.x
        if (fromEdge > edgeWidth) return@awaitEachGesture
        var started = false
        try {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val touch = event.changes.firstOrNull { it.id == down.id } ?: break
                if (event.changes.size != 1) break
                val delta = touch.position - down.position
                val distance = delta.x * sign
                if (!started && (distance < -viewConfiguration.touchSlop || abs(delta.y) > viewConfiguration.touchSlop && abs(delta.y) > distance)) break
                if (!started && touch.pressed && distance > viewConfiguration.touchSlop && distance > abs(delta.y)) {
                    input.backStarted(NavigationEvent(touchX = down.position.x, touchY = down.position.y, swipeEdge = edge))
                    started = true
                }
                if (started) {
                    touch.consume()
                    val progress = (distance / (size.width * 0.5f).coerceAtLeast(1f)).coerceIn(0f, 1f)
                    if (touch.pressed) {
                        input.backProgressed(NavigationEvent(touchX = touch.position.x, touchY = touch.position.y, progress = progress, swipeEdge = edge))
                    } else {
                        if (progress >= 0.45f) input.backCompleted() else input.backCancelled()
                        started = false
                    }
                }
                if (!touch.pressed) break
            }
        } finally {
            if (started) input.backCancelled()
        }
    }
}
