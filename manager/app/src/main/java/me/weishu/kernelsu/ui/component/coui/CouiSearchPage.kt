package me.weishu.kernelsu.ui.component.coui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.floatingactionbutton.Fab
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.layout.Scaffold
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu
import com.itos.coui.search.SearchBar
import com.itos.coui.search.rememberCouiSearchBarState
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.theme.CouiTheme
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.itos.coui.topappbar.TopAppBarButton
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.SearchStatus

@Composable
internal fun CouiSearchPage(
    title: String,
    search: SearchStatus,
    onSearchChange: (SearchStatus) -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    searchEnabled: Boolean = true,
    floatingAction: (@Composable BoxScope.() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val expanded = search.shouldExpand()
    val closeSearch = { onSearchChange(search.copy(current = SearchStatus.Status.COLLAPSED, searchText = "")) }
    BackHandler(enabled = expanded, onBack = closeSearch)
    val scroll = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior { !expanded }
    Scaffold(
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            Column {
                CouiLargeTopBar(
                    title = title,
                    onBack = onBack?.let { if (expanded) closeSearch else it },
                    backContentDescription = if (expanded) stringResource(android.R.string.cancel) else null,
                    actions = actions,
                    scrollBehavior = scroll,
                )
                SearchBar(
                    state = rememberCouiSearchBarState(expanded),
                    query = search.searchText,
                    onQueryChange = { onSearchChange(search.copy(searchText = it)) },
                    onExpandedChange = {
                        if (it) onSearchChange(search.copy(current = SearchStatus.Status.EXPANDED)) else closeSearch()
                    },
                    placeholder = stringResource(android.R.string.search_go),
                    cancelText = stringResource(android.R.string.cancel),
                    clearDescription = stringResource(com.itos.coui.R.string.coui_textfield_clear),
                    enabled = searchEnabled,
                )
            }
        },
        floatingActionButton = floatingAction,
    ) { padding ->
        val density = LocalDensity.current
        val pull = rememberRefreshGesture(with(density) { 80.dp.toPx() }, refreshing, onRefresh)
        Box(Modifier.fillMaxSize().nestedScroll(pull).nestedScroll(scroll.nestedScrollConnection)
            .padding(scroll.state.contentPadding(padding, density)).consumeWindowInsets(padding)) {
            content()
            if (refreshing || pull.fraction > 0f) {
                val angle = if (refreshing) {
                    rememberInfiniteTransition(label = "refresh").animateFloat(
                        0f, 360f, infiniteRepeatable(tween(800, easing = LinearEasing)), label = "rotation",
                    ).value
                } else 240f * pull.fraction
                val label = when {
                    refreshing -> R.string.refresh_refresh
                    pull.fraction >= 1f -> R.string.refresh_release
                    else -> R.string.refresh_pulling
                }
                CouiIcon(
                    Icons.Outlined.Refresh, stringResource(label),
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp)
                        .background(CouiTheme.colorScheme.card, CouiCapsuleShape).padding(8.dp).rotate(angle).size(24.dp),
                    tint = CouiTheme.colorScheme.accentOnSurface,
                )
            }
        }
    }
}

@Composable
private fun rememberRefreshGesture(threshold: Float, refreshing: Boolean, onRefresh: () -> Unit): RefreshGesture {
    val busy by rememberUpdatedState(refreshing)
    val refresh by rememberUpdatedState(onRefresh)
    return remember(threshold) { RefreshGesture(threshold, { busy }, { refresh() }) }
}

private class RefreshGesture(
    private val threshold: Float,
    private val refreshing: () -> Boolean,
    private val refresh: () -> Unit,
) : NestedScrollConnection {
    private var distance by mutableFloatStateOf(0f)
    val fraction get() = distance / threshold

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y >= 0f || distance == 0f) return Offset.Zero
        val consumed = available.y.coerceAtLeast(-distance)
        distance += consumed
        return Offset(0f, consumed)
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y <= 0f || refreshing()) return Offset.Zero
        distance = (distance + available.y).coerceAtMost(threshold * 2f)
        return Offset(0f, available.y)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (distance == 0f) return Velocity.Zero
        val shouldRefresh = distance >= threshold && !refreshing()
        distance = 0f
        if (shouldRefresh) refresh()
        return Velocity(0f, available.y.coerceAtLeast(0f))
    }
}

@Composable
internal fun CouiToolbarAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        TopAppBarButton(onClick = onClick) { CouiIcon(icon, label, Modifier.size(24.dp)) }
    } else {
        CouiIconButton(icon, label, onClick)
    }
}

@Composable
internal fun CouiAddFab(label: String, onClick: () -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && LocalView.current.isHardwareAccelerated) {
        val renderer = remember { runCatching { CouiFloatingRenderer.standalone() }.getOrNull() }
        if (renderer != null) {
            Fab(renderer = renderer, onClick = onClick) { CouiIcon(Icons.Filled.Add, label, Modifier.size(24.dp)) }
            return
        }
    }
    Button(text = label, style = CouiButtonStyle.Primary, onClick = onClick)
}

@Composable
internal fun <T> CouiToolbarMenu(
    icon: ImageVector,
    label: String,
    items: List<CouiMenuItem<T>>,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        CouiToolbarAction(icon, label) { expanded = true }
        Menu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = items,
            onItemClick = {
                expanded = false
                onSelect(it.value)
            },
            showSelectionCheckmark = true,
        )
    }
}
