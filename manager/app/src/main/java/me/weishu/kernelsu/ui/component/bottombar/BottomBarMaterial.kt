package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.theme.LocalEnableMaterialFloatingBottomBar

private const val FloatingTabAnimationDuration = 250

private class FloatingTabDrag(
    val startIndex: Int,
    initialBounds: Rect,
    private val tabs: List<IndexedValue<Rect>>,
) {
    var targetIndex by mutableIntStateOf(startIndex)
        private set
    var indicatorBounds by mutableStateOf(initialBounds)
        private set
    private var centerX = initialBounds.center.x

    fun moveBy(deltaX: Float) {
        centerX = (centerX + deltaX).coerceIn(tabs.first().value.center.x, tabs.last().value.center.x)
        val rightIndex = tabs.indexOfFirst { it.value.center.x >= centerX }
        val left = tabs[(rightIndex - 1).coerceAtLeast(0)]
        val right = tabs[rightIndex]
        val span = right.value.center.x - left.value.center.x
        val fraction = if (span > 0f) (centerX - left.value.center.x) / span else 0f
        indicatorBounds = lerp(left.value, right.value, fraction)
        targetIndex = if (fraction < 0.5f) left.index else right.index
    }
}

@Composable
fun BottomBarMaterial(navigationBadge: NavigationBadgeState) {
    val fullFeatured = Natives.isFullFeatured()
    if (!fullFeatured) return

    val mainPagerState = LocalMainPagerState.current
    val navigationInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout).only(
        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
    )

    if (LocalEnableMaterialFloatingBottomBar.current) {
        FloatingBottomBarMaterial(
            selectedIndex = mainPagerState.selectedPage,
            onSelect = mainPagerState::animateToPage,
            navigationBadge = navigationBadge,
            windowInsets = navigationInsets,
        )
        return
    }

    ShortNavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        windowInsets = navigationInsets,
    ) {
        LocalBottomBarDestinations.current.forEachIndexed { index, destination ->
            val selected = mainPagerState.selectedPage == index
            ShortNavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        mainPagerState.animateToPage(index)
                    }
                },
                icon = {
                    NavigationIconWithBadge(
                        icon = if (selected) destination.materialSelected else destination.materialUnselected,
                        contentDescription = stringResource(destination.label),
                        badge = badgeFor(destination, navigationBadge),
                    )
                },
                label = {
                    Text(
                        stringResource(destination.label),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

@Composable
internal fun FloatingBottomBarMaterial(
    selectedIndex: Int,
    onSelect: ((Int) -> Unit)?,
    navigationBadge: NavigationBadgeState,
    windowInsets: WindowInsets,
) {
    val destinations = LocalBottomBarDestinations.current
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestSelectedIndex by rememberUpdatedState(selectedIndex)
    val tabBounds = remember(destinations) { mutableStateMapOf<Int, Rect>() }
    var drag by remember(destinations) { mutableStateOf<FloatingTabDrag?>(null) }
    var settlingFrom by remember(destinations) { mutableStateOf<Rect?>(null) }
    val settleProgress = remember(settlingFrom) { Animatable(0f) }
    val bottomGap = if (windowInsets.asPaddingValues().calculateBottomPadding() > 0.dp) 8.dp else 16.dp
    val barPadding = 6.dp
    val tabSpacing = 6.dp

    LaunchedEffect(settlingFrom) {
        if (settlingFrom != null) {
            settleProgress.animateTo(1f, tween(FloatingTabAnimationDuration, easing = FastOutSlowInEasing))
            settlingFrom = null
        }
    }

    fun finishDrag(commit: Boolean) {
        val finished = drag ?: return
        settlingFrom = finished.indicatorBounds
        drag = null
        if (commit && finished.startIndex == latestSelectedIndex && finished.targetIndex != finished.startIndex) {
            latestOnSelect?.invoke(finished.targetIndex)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(windowInsets)
            .padding(start = 12.dp, end = 12.dp, bottom = bottomGap),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val tabCount = destinations.size
        val tabsWidth = (maxWidth - barPadding * 2 - tabSpacing * (tabCount - 1)).coerceAtLeast(0.dp)
        val tabWidth = minOf(48.dp, tabsWidth / tabCount)
        val labelWidth = (tabsWidth - tabWidth * tabCount).coerceIn(0.dp, 128.dp)
        val highlightedIndex = drag?.targetIndex ?: selectedIndex
        val showStaticSelection = drag == null && settlingFrom == null

        Surface(
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = barPadding, vertical = 4.dp)
                    .drawBehind {
                        val indicator = drag?.indicatorBounds ?: settlingFrom?.let { start ->
                            lerp(start, tabBounds[selectedIndex] ?: start, settleProgress.value)
                        }
                        if (indicator != null) {
                            drawRoundRect(
                                color = colors.primaryContainer,
                                topLeft = indicator.topLeft,
                                size = indicator.size,
                                cornerRadius = CornerRadius(minOf(indicator.width, indicator.height) / 2f),
                            )
                        }
                    }
                    .then(if (onSelect == null) Modifier.clearAndSetSemantics {} else Modifier.selectableGroup()),
                horizontalArrangement = Arrangement.spacedBy(tabSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                destinations.forEachIndexed { index, destination ->
                    val selected = index == selectedIndex
                    val highlighted = index == highlightedIndex
                    val measureTab = if (onSelect != null) {
                        Modifier.onPlaced { coordinates ->
                            tabBounds[index] = Rect(coordinates.positionInParent(), coordinates.size.toSize())
                        }
                    } else {
                        Modifier
                    }
                    val dragGesture = if (onSelect != null && selected) {
                        Modifier.pointerInput(destinations, index, haptics) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    val bounds = tabBounds[index] ?: return@detectDragGesturesAfterLongPress
                                    val tabs = tabBounds.map { (tab, rect) -> IndexedValue(tab, rect) }
                                        .sortedBy { it.value.center.x }
                                    settlingFrom = null
                                    drag = FloatingTabDrag(index, bounds, tabs)
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onDrag = { _, amount -> drag?.moveBy(amount.x) },
                                onDragEnd = { finishDrag(commit = true) },
                                onDragCancel = { finishDrag(commit = false) },
                            )
                        }
                    } else {
                        Modifier
                    }
                    FloatingBottomBarTab(
                        label = stringResource(destination.label),
                        icon = if (highlighted) destination.materialSelected else destination.materialUnselected,
                        badge = badgeFor(destination, navigationBadge),
                        selected = selected,
                        highlighted = highlighted,
                        showStaticSelection = showStaticSelection,
                        onClick = onSelect?.let { select -> { if (!selected) select(index) } },
                        tabWidth = tabWidth,
                        labelWidth = labelWidth,
                        modifier = measureTab.then(dragGesture),
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingBottomBarTab(
    label: String,
    icon: ImageVector,
    badge: NavBadge?,
    selected: Boolean,
    highlighted: Boolean,
    showStaticSelection: Boolean,
    onClick: (() -> Unit)?,
    tabWidth: Dp,
    labelWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val background by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else Color.Transparent,
        animationSpec = tween(FloatingTabAnimationDuration, easing = FastOutSlowInEasing),
        label = "floatingTabBackground",
    )
    val contentColor by animateColorAsState(
        targetValue = if (highlighted) colors.onPrimaryContainer else colors.onSurfaceVariant,
        animationSpec = tween(FloatingTabAnimationDuration, easing = FastOutSlowInEasing),
        label = "floatingTabContent",
    )
    val iconPadding = (tabWidth - 24.dp).coerceAtLeast(0.dp) / 2
    val labelSpacing = 8.dp
    val tabInteraction = if (onClick != null) {
        Modifier
            .selectable(
                selected = selected,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .semantics { contentDescription = label }
    } else {
        Modifier
    }

    Box(
        modifier = modifier.defaultMinSize(minWidth = tabWidth, minHeight = 48.dp).then(tabInteraction),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.matchParentSize()
                .clip(CircleShape)
                .background(if (showStaticSelection) background else Color.Transparent)
                .then(if (onClick != null) Modifier.indication(interactionSource, ripple()) else Modifier)
        )
        Row(
            modifier = Modifier.padding(horizontal = iconPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                NavigationIconWithBadge(icon = icon, contentDescription = null, badge = badge)
                AnimatedVisibility(
                    visible = selected && labelWidth > labelSpacing,
                    enter = expandHorizontally(
                        animationSpec = tween(FloatingTabAnimationDuration, easing = FastOutSlowInEasing),
                        expandFrom = Alignment.Start,
                    ) + fadeIn(tween(FloatingTabAnimationDuration)),
                    exit = shrinkHorizontally(
                        animationSpec = tween(FloatingTabAnimationDuration, easing = FastOutSlowInEasing),
                        shrinkTowards = Alignment.Start,
                    ) + fadeOut(tween(FloatingTabAnimationDuration)),
                ) {
                    Text(
                        text = label,
                        modifier = Modifier
                            .widthIn(max = labelWidth)
                            .padding(start = labelSpacing)
                            .clearAndSetSemantics {},
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun NavigationIconWithBadge(
    icon: ImageVector,
    contentDescription: String?,
    badge: NavBadge?,
) {
    if (badge != null) {
        BadgedBox(
            badge = {
                when (badge.tone) {
                    BadgeTone.Alert -> Badge {
                        Text(badge.count.toString())
                    }

                    BadgeTone.Accent -> Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Text(badge.count.toString())
                    }
                }
            }
        ) {
            Icon(icon, contentDescription)
        }
    } else {
        Icon(icon, contentDescription)
    }
}
