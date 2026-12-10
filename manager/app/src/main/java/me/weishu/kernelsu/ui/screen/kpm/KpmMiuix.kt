package me.weishu.kernelsu.ui.screen.kpm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.bottombar.LocalRailTitleAlpha
import me.weishu.kernelsu.ui.component.bottombar.miuixPageHorizontalInsets
import me.weishu.kernelsu.ui.component.bottombar.miuixPageTopBarInsets
import me.weishu.kernelsu.ui.component.miuix.Card
import me.weishu.kernelsu.ui.component.miuix.GlassSearchButton
import me.weishu.kernelsu.ui.component.miuix.SearchPager
import me.weishu.kernelsu.ui.component.miuix.searchPageModifier
import me.weishu.kernelsu.ui.screen.module.ExpandableDescriptionText
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.theme.isInDarkTheme
import me.weishu.kernelsu.ui.util.KpmAction
import me.weishu.kernelsu.ui.util.KpmModule
import me.weishu.kernelsu.ui.util.overScrollTopAppBar
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import me.weishu.kernelsu.ui.util.rememberTopBarOverlap
import me.weishu.kernelsu.ui.util.shouldShowSplitPane
import me.weishu.kernelsu.ui.util.withContentPadding
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.glassSearchBarTransition
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

@Composable
internal fun KpmMiuix(
    state: KpmScreenState,
    actions: KpmScreenActions,
    bottomInnerPadding: Dp,
    snackbar: SnackbarHostState,
) {
    val listState = rememberLazyListState()
    val scrollBehavior = MiuixScrollBehavior()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    var query by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    val searchStatus = SearchStatus(
        label = stringResource(android.R.string.search_go),
        searchText = query,
        current = if (searchExpanded) SearchStatus.Status.EXPANDED else SearchStatus.Status.COLLAPSED,
        resultStatus = if (query.isBlank()) SearchStatus.ResultStatus.DEFAULT else SearchStatus.ResultStatus.SHOW,
    )

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            modifier = searchStatus.searchPageModifier(),
            topBar = {
                val overlap = rememberTopBarOverlap(listState, scrollBehavior, state.modules.isNotEmpty())
                GlassTopAppBar(
                    title = stringResource(R.string.kpm),
                    contentModifier = Modifier.glassSearchBarTransition(searchExpanded, enableBlur) { 1f }.miuixPageTopBarInsets(),
                    defaultWindowInsetsPadding = false,
                    expandable = !shouldShowSplitPane(),
                    titleAlpha = LocalRailTitleAlpha.current,
                    backdrop = backdrop,
                    progressiveBlur = true,
                    actions = {
                        GlassSearchButton(searchStatus.label) { searchExpanded = true }
                    },
                    scrollBehavior = scrollBehavior,
                    isContentScrolled = overlap.value,
                    backgroundAlpha = { if (overlap.value) 1f else 0f },
                )
            },
            floatingActionButton = {
                if (state.canImport) {
                    GlassFloatingActionButton(
                        backdrop = backdrop,
                        modifier = Modifier.padding(bottom = bottomInnerPadding + 20.dp, end = 20.dp),
                        onClick = actions.importPlugin,
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            stringResource(R.string.kpm_plugin_import),
                            modifier = Modifier.size(28.dp),
                            tint = colorScheme.onPrimary,
                        )
                    }
                }
            },
            popupHost = {},
            snackbarHost = {
                SnackbarHost(
                    state = snackbar,
                    modifier = if (state.canImport) Modifier else Modifier.padding(bottom = bottomInnerPadding + 20.dp),
                )
            },
            contentWindowInsets = miuixPageHorizontalInsets(),
        ) { padding ->
            val contentPadding = padding.withContentPadding(
                extraTop = 6.dp,
                bottom = bottomInnerPadding + GlassFloatingActionButtonDefaults.Size + 20.dp + 12.dp,
            )
            PullToRefresh(
                modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier,
                isRefreshing = state.refreshing,
                pullToRefreshState = rememberPullToRefreshState(),
                onRefresh = actions.refresh,
                refreshTexts = listOf(
                    stringResource(R.string.refresh_pulling),
                    stringResource(R.string.refresh_release),
                    stringResource(R.string.refresh_refresh),
                    stringResource(R.string.refresh_complete),
                ),
                contentPadding = contentPadding,
            ) {
                val scrollModifier = Modifier
                    .overScrollTopAppBar(scrollBehavior)
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                if (state.modules.isEmpty()) {
                    Box(
                        modifier = scrollModifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState(), overscrollEffect = null)
                            .padding(padding.withContentPadding(bottom = bottomInnerPadding)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (state.inventory != null) {
                            Text(
                                text = stringResource(if (state.listFailed) R.string.kpm_list_failed else R.string.kpm_empty),
                                textAlign = TextAlign.Center,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                        }
                    }
                } else {
                    KpmMiuixList(
                        modules = state.modules,
                        state = state,
                        actions = actions,
                        modifier = scrollModifier.scrollEndHaptic(),
                        listState = listState,
                        contentPadding = contentPadding,
                        showReadError = state.listFailed,
                    )
                }
            }
        }

        searchStatus.SearchPager(
            onSearchStatusChange = {
                query = it.searchText
                searchExpanded = it.shouldExpand()
            },
        ) { searchListState, searchPadding ->
            KpmMiuixList(
                modules = state.search(query),
                state = state,
                actions = actions,
                modifier = Modifier.fillMaxSize(),
                listState = searchListState,
                contentPadding = searchPadding.withContentPadding(extraTop = 6.dp),
            )
        }
    }
}

@Composable
private fun KpmMiuixList(
    modules: List<KpmModule>,
    state: KpmScreenState,
    actions: KpmScreenActions,
    modifier: Modifier,
    listState: LazyListState,
    contentPadding: PaddingValues,
    showReadError: Boolean = false,
) {
    LazyColumn(
        modifier = modifier.focusRestorer().fillMaxHeight(),
        state = listState,
        contentPadding = contentPadding,
        overscrollEffect = null,
    ) {
        if (showReadError) {
            item { Text(stringResource(R.string.kpm_list_failed), modifier = Modifier.padding(12.dp)) }
        }
        items(modules, key = KpmModule::name) { module ->
            KpmMiuixCard(module, state, actions)
        }
    }
}

@Composable
private fun KpmMiuixCard(module: KpmModule, state: KpmScreenState, actions: KpmScreenActions) {
    val expanded = state.expandedPlugin == module.name
    val description = kpmPluginDescription(module)
    val runtimeLabel = stringResource(if (module.loaded) R.string.kpm_plugin_unload else R.string.kpm_plugin_load)
    val actionIconTint = colorScheme.onSurface.copy(alpha = if (isInDarkTheme()) 0.7f else 0.9f)

    Card(
        modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp),
        insideMargin = PaddingValues(16.dp),
        onClick = { actions.expand(module.name) }.takeIf { module.installed || description.isNotEmpty() },
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 4.dp)) {
                Text(module.name, fontSize = 17.sp, fontWeight = FontWeight(550), color = colorScheme.onSurface)
                module.version?.let {
                    KpmMiuixMetadata(stringResource(R.string.module_version) + ": " + it, Modifier.padding(top = 2.dp))
                }
                module.author?.let {
                    KpmMiuixMetadata(stringResource(R.string.module_author) + ": " + it, Modifier.padding(bottom = 1.dp))
                }
            }
            Switch(
                modifier = Modifier.semantics { contentDescription = runtimeLabel },
                checked = module.loaded,
                enabled = state.canToggleRuntime(module),
                onCheckedChange = { loaded -> actions.change(module, if (loaded) KpmAction.Load else KpmAction.Unload) },
            )
        }

        if (description.isNotBlank()) {
            ExpandableDescriptionText(
                text = description,
                expanded = expanded,
                maxLinesLimit = LocalModuleDescriptionMaxLines.current,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                fontSize = 14.sp,
                color = colorScheme.onSurfaceVariantSummary,
            )
        }

        if (module.installed) {
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val label = stringResource(R.string.kpm_load_on_boot)
                    Text(label, fontSize = 14.sp, color = colorScheme.onSurface)
                    Switch(
                        modifier = Modifier.semantics { contentDescription = label },
                        checked = module.loadOnBoot,
                        enabled = !state.busy && !state.refreshing,
                        onCheckedChange = { enabled ->
                            actions.change(module, if (enabled) KpmAction.EnableAtBoot else KpmAction.DisableAtBoot)
                        },
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = 0.5.dp,
                color = colorScheme.outline.copy(alpha = 0.5f),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(
                    minHeight = 35.dp,
                    minWidth = 35.dp,
                    enabled = !state.busy && !state.refreshing,
                    onClick = { actions.change(module, KpmAction.Remove) },
                    backgroundColor = colorScheme.secondaryContainer.copy(alpha = 0.8f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(MiuixIcons.Symbol.Delete.toImageVector(), null, Modifier.size(20.dp), tint = actionIconTint)
                        Text(
                            text = stringResource(R.string.kpm_plugin_remove),
                            modifier = Modifier.padding(start = 4.dp, end = 3.dp),
                            color = actionIconTint,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpmMiuixMetadata(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        fontSize = 12.sp,
        fontWeight = FontWeight(550),
        color = colorScheme.onSurfaceVariantSummary,
    )
}
