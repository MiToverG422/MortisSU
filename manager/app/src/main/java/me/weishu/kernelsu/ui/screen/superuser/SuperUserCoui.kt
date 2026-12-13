package me.weishu.kernelsu.ui.screen.superuser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.coui.CouiSearchPage
import me.weishu.kernelsu.ui.component.coui.CouiToolbarAction
import me.weishu.kernelsu.ui.component.coui.CouiToolbarMenu
import me.weishu.kernelsu.ui.theme.CouiCardRadius
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius
import me.weishu.kernelsu.ui.util.ownerNameForUid
import me.weishu.kernelsu.ui.viewmodel.AppSortType

@Composable
internal fun SuperUserPagerCoui(uiState: SuperUserUiState, actions: SuperUserActions, bottomInnerPadding: Dp) {
    val searching = uiState.searchStatus.shouldExpand()
    val query = uiState.searchStatus.searchText
    val recent = searching && query.isEmpty()
    val normalList = rememberLazyListState()
    val searchList = rememberLazyListState()
    val groups = when {
        recent -> uiState.recentlyInstalledResults
        searching -> uiState.searchResults
        else -> uiState.groupedApps
    }
    val currentGroups by rememberUpdatedState(uiState.groupedApps)
    val searchGroups by rememberUpdatedState(if (recent) uiState.recentlyInstalledResults else uiState.searchResults)
    val currentRefresh by rememberUpdatedState(uiState.isRefreshing)
    var refreshTick by remember { mutableIntStateOf(0) }
    ScrollToTopOnChange(normalList, uiState.sortConfig, uiState.showSystemApps, uiState.showOnlyPrimaryUserApps,
        refreshTick, isBusy = { currentRefresh }) { currentGroups }
    ScrollToTopOnChange(searchList, query) { searchGroups }

    CouiSearchPage(
        title = stringResource(R.string.superuser),
        search = uiState.searchStatus,
        onSearchChange = actions.onSearchStatusChange,
        refreshing = uiState.isRefreshing,
        onRefresh = {
            refreshTick++
            actions.onRefresh()
        },
        actions = {
            CouiToolbarAction(Icons.AutoMirrored.Outlined.Article, stringResource(R.string.settings_sulog), actions.onOpenSulog)
            val sort = uiState.sortConfig
            val sortTypes = listOf(
                AppSortType.NAME to R.string.sort_by_name, AppSortType.PACKAGE_NAME to R.string.sort_by_package_name,
                AppSortType.INSTALL_TIME to R.string.sort_by_install_time, AppSortType.UPDATE_TIME to R.string.sort_by_update_time,
            )
            CouiToolbarMenu(
                Icons.AutoMirrored.Filled.Sort, stringResource(R.string.menu_sort),
                sortTypes.map { (type, label) ->
                    CouiMenuItem<AppSortType?>(type, stringResource(label), selected = sort.sortType == type)
                } + CouiMenuItem<AppSortType?>(null, stringResource(R.string.sort_reverse), checked = sort.reversed, dividerBefore = true),
            ) { actions.onUpdateSortConfig(if (it == null) sort.toggleReversed() else sort.withType(it)) }
            CouiToolbarMenu(
                Icons.Filled.MoreVert, stringResource(R.string.settings),
                buildList {
                    add(CouiMenuItem(R.string.show_system_apps, stringResource(R.string.show_system_apps), checked = uiState.showSystemApps))
                    if (uiState.userIds.size > 1) {
                        add(CouiMenuItem(R.string.show_only_primary_user_apps, stringResource(R.string.show_only_primary_user_apps),
                            checked = uiState.showOnlyPrimaryUserApps))
                    }
                },
            ) { if (it == R.string.show_system_apps) actions.onToggleShowSystemApps() else actions.onToggleShowOnlyPrimaryUserApps() }
        },
    ) {
        LazyColumn(
            state = if (searching) searchList else normalList,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp + bottomInnerPadding),
        ) {
            if (recent && groups.isNotEmpty()) item {
                Text(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), stringResource(R.string.recently_installed),
                    CouiTextKind.GroupTitle, CouiTheme.colorScheme.onSurfaceVariant)
            }
            itemsIndexed(groups, key = { _, group -> group.uid }) { index, group ->
                var expanded by rememberSaveable(group.uid) { mutableStateOf(false) }
                val radius = LocalCardCornerRadius.current ?: CouiCardRadius
                val top = if (index == 0) radius else 0.dp
                val bottom = if (index == groups.lastIndex) radius else 0.dp
                val open = {
                    if (searching) actions.onSearchStatusChange(SearchStatus(uiState.searchStatus.label))
                    actions.onOpenProfile(group)
                }
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(top, top, bottom, bottom))
                    .background(CouiTheme.colorScheme.card)) {
                    CouiAppGroup(group, onOpen = open, onExpand = { expanded = !expanded })
                    AnimatedVisibility(visible = group.apps.size > 1 && (searching || expanded)) {
                        Column {
                            for (app in group.apps) {
                                val matched = searching && app.displayIdentifier in group.matchedIdentifiers
                                Item(
                                    modifier = Modifier.padding(start = 16.dp),
                                    icon = { AppIconImage(Modifier.size(34.dp), app.packageInfo, app.label) },
                                    summary = { Text(text = app.displayIdentifier, kind = CouiTextKind.ItemSummary,
                                        color = CouiTheme.colorScheme.onSurfaceVariant) },
                                    onClick = open,
                                ) {
                                    Text(text = app.label, kind = CouiTextKind.ItemTitle,
                                        color = if (matched) CouiTheme.colorScheme.accentOnSurface else CouiTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                    if (index < groups.lastIndex) Divider()
                }
            }
        }
    }
}

@Composable
private fun CouiAppGroup(group: GroupedApps, onOpen: () -> Unit, onExpand: () -> Unit) {
    val multiple = group.apps.size > 1
    val interaction = remember { MutableInteractionSource() }
    val colors = CouiTheme.colorScheme
    val tags = buildList {
        if (group.anyAllowSu) add("ROOT")
        if (group.shouldUmount) add("UMOUNT")
        if (group.anyCustom) add("CUSTOM")
        if (group.uid / 100000 != 0) add("USER " + group.uid / 100000)
    }
    Item(
        modifier = Modifier.couiButtonFeedback(interactionSource = interaction, list = true)
            .combinedClickable(interactionSource = interaction, indication = null, onClick = onOpen,
                onLongClick = if (multiple) onExpand else null),
        iconSize = 44.dp,
        icon = { AppIconImage(Modifier.size(44.dp), group.primary.packageInfo, group.primary.label) },
        summary = {
            Text(text = if (multiple) stringResource(R.string.group_contains_apps, group.apps.size) else group.primary.displayIdentifier,
                kind = CouiTextKind.ItemSummary, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        trailing = {
            if (group.showQuickSwitch()) QuickSwitch(group) else Column {
                for (tag in tags) Text(text = tag, kind = CouiTextKind.GroupTitle, color = colors.accentOnSurface)
            }
        },
    ) {
        Text(text = if (multiple) group.ownerName ?: ownerNameForUid(group.uid) else group.primary.label,
            kind = CouiTextKind.ItemTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
