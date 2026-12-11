package me.weishu.kernelsu.ui.component.bottombar

import androidx.annotation.StringRes
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.util.shouldShowSplitPane
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.AppSettings
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.OuterScreenApps
import top.yukonga.miuix.kmp.icon.symbol.PrivacySecurity
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.utils.springAnimateToPage

internal enum class BottomBarDestination(
    @get:StringRes val label: Int,
    val materialSelected: ImageVector,
    val materialUnselected: ImageVector,
    val miuixIcon: ImageVector,
) {
    Home(R.string.home, Icons.Filled.Home, Icons.Outlined.Home, MiuixIcons.Symbol.HomeScreen.toImageVector()),
    Kpm(R.string.kpm, Icons.Filled.Memory, Icons.Outlined.Memory, Icons.Outlined.Memory),
    SuperUser(R.string.superuser, Icons.Filled.Shield, Icons.Outlined.Shield, MiuixIcons.Symbol.PrivacySecurity.toImageVector()),
    Module(R.string.module, Icons.Filled.Extension, Icons.Outlined.Extension, MiuixIcons.Symbol.OuterScreenApps.toImageVector(weight = SymbolWeights.Max)),
    Setting(R.string.settings, Icons.Filled.Settings, Icons.Outlined.Settings, MiuixIcons.Symbol.AppSettings.toImageVector()),
}

internal val LocalBottomBarDestinations = staticCompositionLocalOf {
    BottomBarDestination.entries.filterNot { it == BottomBarDestination.Kpm }
}

class MainPagerState(
    val pagerState: PagerState,
    private val coroutineScope: CoroutineScope,
    initialPage: Int = pagerState.currentPage,
    private val animatePageChanges: () -> Boolean,
) {
    var selectedPage by mutableIntStateOf(initialPage)
        private set

    var isNavigating by mutableStateOf(false)
        private set

    var usePager by mutableStateOf(true)

    private var navJob: Job? = null

    fun animateToPage(targetIndex: Int) {
        if (targetIndex !in 0 until pagerState.pageCount || targetIndex == selectedPage) return

        navJob?.cancel()

        selectedPage = targetIndex

        if (!usePager) return

        isNavigating = true

        navJob = coroutineScope.launch {
            val myJob = coroutineContext.job
            try {
                if (animatePageChanges()) {
                    pagerState.springAnimateToPage(targetIndex)
                } else {
                    pagerState.scrollToPage(targetIndex)
                }
            } finally {
                if (navJob == myJob) {
                    isNavigating = false
                    if (pagerState.currentPage != targetIndex) {
                        selectedPage = pagerState.currentPage
                    }
                }
            }
        }
    }

    fun syncPage() {
        if (!usePager) return
        if (!isNavigating && selectedPage != pagerState.currentPage) {
            selectedPage = pagerState.currentPage
        }
    }
}

@Composable
fun rememberMainPagerState(
    pagerState: PagerState,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    initialPage: Int = pagerState.currentPage,
    animatePageChanges: () -> Boolean = { true },
): MainPagerState {
    val latest = androidx.compose.runtime.rememberUpdatedState(animatePageChanges)
    return remember(pagerState, coroutineScope) {
        MainPagerState(pagerState, coroutineScope, initialPage) { latest.value() }
    }
}

@Immutable
data class NavigationBadgeState(
    val superuserCount: Int = 0,
    val moduleEnabledCount: Int = 0,
    val moduleUpdatableCount: Int = 0,
)

internal enum class BadgeTone { Alert, Accent }

@Immutable
internal data class NavBadge(val count: Int, val tone: BadgeTone)

internal fun badgeFor(destination: BottomBarDestination, state: NavigationBadgeState): NavBadge? = when (destination) {
    BottomBarDestination.SuperUser ->
        state.superuserCount.takeIf { it > 0 }?.let { NavBadge(it, BadgeTone.Accent) }

    BottomBarDestination.Module -> when {
        state.moduleUpdatableCount > 0 -> NavBadge(state.moduleUpdatableCount, BadgeTone.Alert)
        state.moduleEnabledCount > 0 -> NavBadge(state.moduleEnabledCount, BadgeTone.Accent)
        else -> null
    }

    else -> null
}

@Composable
fun useNavigationRail(enableFloatingBottomBar: Boolean): Boolean {
    return shouldShowSplitPane() && !(LocalUiMode.current == UiMode.Miuix && enableFloatingBottomBar)
}

@Composable
fun BottomBar(
    blurBackdrop: LayerBackdrop?,
    backdrop: Backdrop,
    navigationBadge: NavigationBadgeState,
    modifier: Modifier = Modifier,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> BottomBarMiuix(blurBackdrop, backdrop, navigationBadge, modifier)
        UiMode.Material -> BottomBarMaterial(navigationBadge)
        UiMode.Coui -> BottomBarCoui(navigationBadge, modifier)
    }
}
