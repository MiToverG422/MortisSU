package me.weishu.kernelsu.ui.component.bottombar

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.couiNavigationFeedback
import com.itos.coui.motion.couiPressMotion
import com.itos.coui.motion.rememberCouiPressMotion
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.component.coui.CouiIcon

@Composable
internal fun BottomBarCoui(navigationBadge: NavigationBadgeState, modifier: Modifier = Modifier) {
    if (!Natives.isFullFeatured()) return

    val state = LocalMainPagerState.current
    val destinations = LocalBottomBarDestinations.current
    val selected = state.selectedPage.coerceIn(destinations.indices)
    val hasBadges = destinations.any { badgeFor(it, navigationBadge) != null }
    // Kit 17.0 reserves room for two side actions and its item API has no badge slot.
    val minimumNativeWidth = 192.dp + 8.dp * (destinations.size - 1) +
        48.dp * destinations.size * LocalDensity.current.fontScale.coerceAtLeast(1f)
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val compact: @Composable () -> Unit = {
            CompactCouiBottomBar(destinations, selected, navigationBadge, state::animateToPage)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            maxWidth >= minimumNativeWidth && !hasBadges && LocalView.current.isHardwareAccelerated
        ) {
            NativeCouiBottomBar(destinations, selected, state::animateToPage, compact)
        } else {
            compact()
        }
    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
private fun NativeCouiBottomBar(
    destinations: List<BottomBarDestination>,
    selected: Int,
    onSelect: (Int) -> Unit,
    compact: @Composable () -> Unit,
) {
    val renderer = remember { runCatching { CouiFloatingRenderer() }.getOrNull() }
    if (renderer == null) {
        compact()
        return
    }
    val colors = CouiTheme.colorScheme
    NavigationBar(
        renderer = renderer,
        items = destinations.map { destination ->
            CouiNavigationItem(stringResource(destination.label), destination.materialUnselected, destination.materialSelected)
        },
        selectedIndex = selected,
        selectedColor = colors.accentOnSurface,
        unselectedColor = colors.onSurfaceVariant,
        onSelection = onSelect,
    )
}

@Composable
internal fun CompactCouiBottomBar(
    destinations: List<BottomBarDestination>,
    selected: Int,
    navigationBadge: NavigationBadgeState,
    onSelect: ((Int) -> Unit)?,
    insets: WindowInsets = WindowInsets.tappableElement,
) {
    val colors = CouiTheme.colorScheme
    val layoutDirection = LocalLayoutDirection.current
    val currentOnSelect by rememberUpdatedState(onSelect)
    var previewIndex by remember(destinations) { mutableIntStateOf(-1) }
    val pressMotion = rememberCouiPressMotion()
    val bottomMargin = if (insets.getBottom(LocalDensity.current) > 0) 16.dp else 24.dp
    val interactive = onSelect != null
    val dragModifier = if (interactive) {
        Modifier.pointerInput(destinations, layoutDirection) {
            fun destinationAt(x: Float): Int {
                val position = (x * destinations.size / size.width).toInt().coerceIn(destinations.indices)
                return if (layoutDirection == LayoutDirection.Ltr) position else destinations.lastIndex - position
            }
            detectHorizontalDragGestures(
                onDragStart = { previewIndex = destinationAt(it.x) },
                onDragCancel = { previewIndex = -1 },
                onDragEnd = {
                    if (previewIndex in destinations.indices) currentOnSelect?.invoke(previewIndex)
                    previewIndex = -1
                },
                onHorizontalDrag = { change, _ -> previewIndex = destinationAt(change.position.x) },
            )
        }
    } else Modifier
    val pressModifier = if (interactive) {
        Modifier.couiPressMotion(pressMotion).graphicsLayer {
            scaleX = pressMotion.scale.value
            scaleY = pressMotion.scale.value
        }
    } else Modifier

    Box(
        modifier = Modifier
            .windowInsetsPadding(insets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomMargin)
            .widthIn(max = 400.dp)
            .fillMaxWidth()
            .then(pressModifier)
            .shadow(4.dp, CouiCapsuleShape)
            .clip(CouiCapsuleShape)
            .background(colors.container)
            .border(1.dp, colors.outlineVariant, CouiCapsuleShape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .selectableGroup()
                .then(dragModifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            destinations.forEachIndexed { index, destination ->
                key(destination) {
                    val isSelected = index == (previewIndex.takeIf { it >= 0 } ?: selected)
                    val interactions = remember { MutableInteractionSource() }
                    val color by animateColorAsState(if (isSelected) colors.accentOnSurface else colors.onSurfaceVariant)
                    val selectionModifier = if (interactive) {
                        Modifier.couiNavigationFeedback(CouiTheme.isDark, interactions).selectable(
                            selected = isSelected,
                            onClick = { currentOnSelect?.invoke(index) },
                            role = Role.Tab,
                            interactionSource = interactions,
                            indication = null,
                        )
                    } else Modifier
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .then(selectionModifier)
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                    ) {
                        CouiNavigationIcon(
                            if (isSelected) destination.materialSelected else destination.materialUnselected,
                            color, badgeFor(destination, navigationBadge),
                        )
                        BasicText(
                            text = stringResource(destination.label),
                            style = CouiTheme.typography.label.copy(
                                color = color, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CouiNavigationIcon(icon: ImageVector, tint: Color, badge: NavBadge?) {
    Box(contentAlignment = Alignment.Center) {
        CouiIcon(icon, null, Modifier.size(24.dp), tint)
        if (badge != null) {
            val colors = CouiTheme.colorScheme
            val alert = badge.tone == BadgeTone.Alert
            BasicText(
                text = badge.count.toString(),
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-3).dp)
                    .background(if (alert) Color(0xFFBA3434) else colors.controlAccent, CouiCapsuleShape)
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                style = TextStyle(color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium),
            )
        }
    }
}
