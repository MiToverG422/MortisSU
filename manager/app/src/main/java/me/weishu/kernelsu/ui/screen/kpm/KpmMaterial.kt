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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.material.ExpressiveScaffold
import me.weishu.kernelsu.ui.component.material.ExpressiveSwitch
import me.weishu.kernelsu.ui.component.material.SearchAppBar
import me.weishu.kernelsu.ui.component.material.SnackBarHost
import me.weishu.kernelsu.ui.component.material.TonalCard
import me.weishu.kernelsu.ui.screen.module.ExpandableDescriptionText
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.KpmAction
import me.weishu.kernelsu.ui.util.KpmModule

@Composable
internal fun KpmMaterial(
    state: KpmScreenState,
    actions: KpmScreenActions,
    bottomInnerPadding: Dp,
    snackbar: SnackbarHostState,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val refreshState = rememberPullToRefreshState()
    val listState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    var query by rememberSaveable { mutableStateOf("") }

    ExpressiveScaffold(
        topBar = {
            SearchAppBar(
                title = { Text(stringResource(R.string.kpm)) },
                searchText = query,
                onSearchTextChange = { query = it },
                onClearClick = { query = "" },
                snackbarHostState = snackbar,
                scrollBehavior = scrollBehavior,
                searchContent = { padding, _ ->
                    KpmMaterialList(
                        modules = state.search(query),
                        state = state,
                        actions = actions,
                        bottomInnerPadding = padding,
                        modifier = Modifier.fillMaxSize(),
                    )
                },
            )
        },
        floatingActionButton = {
            if (state.canImport) {
                val label = stringResource(R.string.kpm_plugin_import)
                SmallExtendedFloatingActionButton(
                    modifier = Modifier.padding(bottom = bottomInnerPadding),
                    expanded = !listState.canScrollBackward,
                    onClick = actions.importPlugin,
                    icon = { Icon(Icons.Filled.Add, label) },
                    text = { Text(label) },
                )
            }
        },
        snackbarHost = {
            SnackBarHost(
                hostState = snackbar,
                modifier = Modifier.padding(bottom = if (state.canImport) 0.dp else bottomInnerPadding),
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    ) { padding ->
        PullToRefreshBox(
            modifier = Modifier.fillMaxSize().padding(padding),
            isRefreshing = state.refreshing,
            onRefresh = {
                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                actions.refresh()
            },
            state = refreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = state.refreshing,
                    state = refreshState,
                )
            },
        ) {
            if (state.inventory != null && state.modules.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = bottomInnerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(if (state.listFailed) R.string.kpm_list_failed else R.string.kpm_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            } else {
                KpmMaterialList(
                    modules = state.modules,
                    state = state,
                    actions = actions,
                    bottomInnerPadding = bottomInnerPadding,
                    listState = listState,
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    showReadError = state.listFailed,
                )
            }
        }
    }
}

@Composable
private fun KpmMaterialList(
    modules: List<KpmModule>,
    state: KpmScreenState,
    actions: KpmScreenActions,
    bottomInnerPadding: Dp,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    showReadError: Boolean = false,
) {
    LazyColumn(
        modifier = modifier,
        state = listState,
        verticalArrangement = Arrangement.spacedBy(13.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = bottomInnerPadding + 16.dp + 56.dp + 16.dp,
        ),
    ) {
        if (showReadError) item { Text(stringResource(R.string.kpm_list_failed)) }
        items(modules, key = KpmModule::name) { module ->
            KpmMaterialCard(module, state, actions)
        }
    }
}

@Composable
private fun KpmMaterialCard(module: KpmModule, state: KpmScreenState, actions: KpmScreenActions) {
    val expanded = state.expandedPlugin == module.name
    val description = kpmPluginDescription(module)
    val runtimeLabel = stringResource(if (module.loaded) R.string.kpm_plugin_unload else R.string.kpm_plugin_load)
    val haptics = LocalHapticFeedback.current

    TonalCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { actions.expand(module.name) }.takeIf { module.installed || description.isNotEmpty() },
    ) {
        Column(Modifier.padding(16.dp, 14.dp, 16.dp, 10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = module.name,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium,
                        lineHeight = MaterialTheme.typography.bodySmall.lineHeight,
                    )
                    module.version?.let {
                        KpmMaterialMetadata(stringResource(R.string.module_version) + ": " + it)
                    }
                    module.author?.let {
                        KpmMaterialMetadata(stringResource(R.string.module_author) + ": " + it)
                    }
                }
                ExpressiveSwitch(
                    modifier = Modifier.semantics { contentDescription = runtimeLabel },
                    checked = module.loaded,
                    enabled = state.canToggleRuntime(module),
                    onCheckedChange = { loaded ->
                        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        actions.change(module, if (loaded) KpmAction.Load else KpmAction.Unload)
                    },
                )
            }

            if (description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                ExpandableDescriptionText(
                    text = description,
                    expanded = expanded,
                    maxLinesLimit = LocalModuleDescriptionMaxLines.current,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (module.installed) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val label = stringResource(R.string.kpm_load_on_boot)
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                        ExpressiveSwitch(
                            modifier = Modifier.semantics { contentDescription = label },
                            checked = module.loadOnBoot,
                            enabled = !state.busy && !state.refreshing,
                            onCheckedChange = { enabled ->
                                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                actions.change(module, if (enabled) KpmAction.EnableAtBoot else KpmAction.DisableAtBoot)
                            },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(thickness = Dp.Hairline)
                Spacer(Modifier.height(4.dp))
                FilledTonalButton(
                    modifier = Modifier.align(Alignment.End).defaultMinSize(52.dp, 32.dp),
                    enabled = !state.busy && !state.refreshing,
                    onClick = { actions.change(module, KpmAction.Remove) },
                    contentPadding = ButtonDefaults.TextButtonContentPadding,
                ) {
                    Icon(Icons.Outlined.Delete, null, Modifier.size(20.dp))
                    Text(
                        text = stringResource(R.string.kpm_plugin_remove),
                        modifier = Modifier.padding(start = 7.dp),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun KpmMaterialMetadata(text: String) {
    Text(
        text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
    )
}
