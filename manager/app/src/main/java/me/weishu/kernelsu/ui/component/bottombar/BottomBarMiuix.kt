package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.component.FloatingBottomBar
import me.weishu.kernelsu.ui.component.FloatingBottomBarItem
import me.weishu.kernelsu.ui.theme.LocalEnableFloatingBottomBar
import me.weishu.kernelsu.ui.theme.LocalEnableFloatingBottomBarBlur
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.BadgedBox
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun BottomBarMiuix(
    blurBackdrop: LayerBackdrop?,
    backdrop: Backdrop,
    navigationBadge: NavigationBadgeState,
    modifier: Modifier,
) {
    val fullFeatured = Natives.isFullFeatured()
    if (!fullFeatured) return

    val mainState = LocalMainPagerState.current
    val enableFloatingBottomBar = LocalEnableFloatingBottomBar.current
    val enableFloatingBottomBarBlur = LocalEnableFloatingBottomBarBlur.current

    val destinations = LocalBottomBarDestinations.current
    val guardedModifier = modifier.pointerInput(Unit) {
        detectTapGestures { }
    }
    if (!enableFloatingBottomBar) {
        GlassNavigationBar(
            items = destinations.map { destination ->
                GlassNavigationItem(
                    icon = destination.miuixIcon,
                    label = stringResource(destination.label),
                    badge = rememberNavigationBadge(destination, navigationBadge),
                )
            },
            selectedIndex = mainState.selectedPage,
            onSelect = { mainState.animateToPage(it) },
            backdrop = blurBackdrop.takeIf { isRuntimeShaderSupported() },
            modifier = guardedModifier.padding(horizontal = 24.dp).widthIn(max = 400.dp),
        )
    } else {
        val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            .let { inset -> if (inset != 0.dp) 8.dp + inset else 28.dp }
        BoxWithConstraints(
            modifier = guardedModifier.padding(start = 20.dp, end = 20.dp, bottom = bottomPadding),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val tabWidth = ((maxWidth - 8.dp) / destinations.size).coerceIn(0.dp, 76.dp)
            key(destinations) {
                FloatingBottomBar(
                    modifier = Modifier,
                    selectedIndex = mainState.selectedPage,
                    onSelected = { mainState.animateToPage(it) },
                    backdrop = backdrop,
                    tabsCount = destinations.size,
                    isBlurEnabled = enableFloatingBottomBarBlur,
                ) { activateTab ->
                    destinations.forEachIndexed { index, destination ->
                        val label = stringResource(destination.label)
                        FloatingBottomBarItem(
                            selected = mainState.selectedPage == index,
                            onClick = { activateTab(index) },
                            modifier = Modifier.width(tabWidth)
                        ) {
                            val badge = navigationBadgeFor(destination, navigationBadge, floating = true)
                            val icon: @Composable () -> Unit = {
                                Icon(imageVector = destination.miuixIcon, contentDescription = label)
                            }
                            if (badge != null) {
                                BadgedBox(badge = { badge() }) { icon() }
                            } else {
                                icon()
                            }
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun rememberNavigationBadge(
    destination: BottomBarDestination,
    state: NavigationBadgeState,
): (@Composable () -> Unit)? {
    if (destination != BottomBarDestination.SuperUser && destination != BottomBarDestination.Module) return null
    val currentState by rememberUpdatedState(state)
    return remember(destination) { { navigationBadgeFor(destination, currentState)?.invoke() } }
}

private fun navigationBadgeFor(
    destination: BottomBarDestination,
    state: NavigationBadgeState,
    floating: Boolean = false,
): (@Composable () -> Unit)? {
    val badge = badgeFor(destination, state) ?: return null
    return when (badge.tone) {
        BadgeTone.Alert -> {
            {
                Badge {
                    Text(badge.count.toString())
                }
            }
        }

        BadgeTone.Accent -> {
            {
                Badge(
                    containerColor = if (floating) MiuixTheme.colorScheme.primaryContainer else MiuixTheme.colorScheme.primary,
                    contentColor = if (floating) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.onPrimary,
                ) {
                    Text(badge.count.toString())
                }
            }
        }
    }
}
