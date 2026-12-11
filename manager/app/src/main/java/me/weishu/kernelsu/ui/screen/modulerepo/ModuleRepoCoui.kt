package me.weishu.kernelsu.ui.screen.modulerepo

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.layout.Item
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.text.rememberCouiTextStyle
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.RepoModule
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiSearchPage
import me.weishu.kernelsu.ui.component.coui.CouiToolbarMenu
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines

@Composable
internal fun ModuleRepoScreenCoui(state: ModuleRepoUiState, actions: ModuleRepoActions) {
    val browseList = rememberLazyListState()
    val searchList = rememberLazyListState()
    val searching = state.searchStatus.shouldExpand()
    val modules = if (searching) state.searchResults else state.modules
    val latestModules = rememberUpdatedState(modules)
    val latestRefreshing = rememberUpdatedState(state.isRefreshing)
    var refreshCount by remember { mutableIntStateOf(0) }
    val refresh = { refreshCount++; actions.onRefresh() }
    val loader = rememberRepoIconLoader()
    if (searching) {
        ScrollToTopOnChange(searchList, state.searchStatus.searchText) { latestModules.value }
    } else {
        ScrollToTopOnChange(browseList, state.sortOrder, refreshCount, isBusy = { latestRefreshing.value }) { latestModules.value }
    }
    CouiSearchPage(
        title = stringResource(R.string.module_repos),
        search = state.searchStatus,
        onSearchChange = actions.onSearchStatusChange,
        refreshing = state.isRefreshing,
        onRefresh = refresh,
        onBack = actions.onBack,
        actions = {
            val options = listOf(
                RepoSort.UPDATED to R.string.module_repos_sort_updated,
                RepoSort.NAME to R.string.module_repos_sort_name,
                RepoSort.STARS to R.string.module_repos_sort_stars,
            )
            CouiToolbarMenu(Icons.AutoMirrored.Filled.Sort, stringResource(R.string.menu_sort), options.map { (sort, label) ->
                CouiMenuItem(sort, stringResource(label), selected = sort == state.sortOrder)
            }, actions.onSetSortOrder)
        },
    ) {
        if (!searching && modules.isEmpty()) {
            RepoStateMessage(state.emptyStateMessage ?: R.string.processing,
                onRetry = refresh.takeIf { state.emptyStateMessage != null })
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = if (searching) searchList else browseList,
                contentPadding = PaddingValues(bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding() + 16.dp),
            ) {
                if (state.stale) item { RepoNotice(R.string.module_repo_using_cache) }
                items(modules, key = { it.moduleId }, contentType = { "module" }) { module ->
                    RepoCard(module, loader, repoInstallStateOf(module, state.installedVersions)) {
                        if (searching) actions.onSearchStatusChange(
                            state.searchStatus.copy(current = SearchStatus.Status.COLLAPSED, searchText = ""),
                        )
                        actions.onOpenRepoDetail(module)
                    }
                }
            }
        }
    }
}

@Composable
private fun RepoCard(module: RepoModule, loader: RepoIconLoader, installState: RepoInstallState, open: () -> Unit) {
    val labels = listOfNotNull(
        if (module.metamodule) "META" else null,
        if (module.isScript) stringResource(R.string.module_repo_script_badge) else null,
        when (installState) {
            RepoInstallState.UPDATABLE -> stringResource(R.string.module_repo_update_available)
            RepoInstallState.INSTALLED -> stringResource(R.string.module_repo_installed)
            RepoInstallState.NONE -> null
        },
    )
    CouiPreferenceGroup {
        Item(
            onClick = open,
            summary = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    RepoCaption("ID: " + module.moduleId)
                    if (module.authors.isNotBlank()) RepoCaption(stringResource(R.string.module_author) + ": " + module.authors)
                    if (module.summary.isNotBlank()) {
                        val lineLimit = LocalModuleDescriptionMaxLines.current
                        var expanded by rememberSaveable(module.moduleId) { mutableStateOf(false) }
                        var overflows by remember(module.summary, lineLimit) { mutableStateOf(false) }
                        BasicText(
                            module.summary,
                            modifier = Modifier.fillMaxWidth().animateContentSize()
                                .clickable { if (expanded || overflows) expanded = !expanded else open() },
                            style = rememberCouiTextStyle(CouiTextKind.ItemSummary).copy(color = CouiTheme.colorScheme.onSurfaceVariant),
                            maxLines = if (expanded) Int.MAX_VALUE else lineLimit,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
                        )
                    }
                    if (labels.isNotEmpty()) {
                        Text(text = labels.joinToString(" · "), kind = CouiTextKind.ItemSummary, color = CouiTheme.colorScheme.accentOnSurface)
                    }
                    val metadata = listOfNotNull(
                        module.latestVersion.takeIf(String::isNotBlank),
                        module.stars?.takeIf { it > 0 }?.let { "★ " + formatStarCount(it) },
                        module.latestReleaseTime.takeIf(String::isNotBlank),
                    )
                    if (metadata.isNotEmpty()) RepoCaption(metadata.joinToString(" · "))
                }
            },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RepoModuleIcon(loader, module.iconUrl, Modifier.padding(end = 8.dp))
                Text(text = module.moduleName, kind = CouiTextKind.ItemTitle)
            }
        }
    }
}

@Composable
internal fun RepoCaption(text: String) {
    Text(text = text, kind = CouiTextKind.ItemSummary, color = CouiTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun RepoNotice(message: Int) {
    Text(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp),
        text = stringResource(message), kind = CouiTextKind.GroupFooter, color = CouiTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun RepoStateMessage(message: Int, onRetry: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RepoCaption(stringResource(message))
        if (onRetry != null) Button(text = stringResource(R.string.network_retry), onClick = onRetry)
    }
}
