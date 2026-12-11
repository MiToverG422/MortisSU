package me.weishu.kernelsu.ui.screen.kpm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.shape.CouiShape
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.text.rememberCouiTextStyle
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.coui.CouiAddFab
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceSwitch
import me.weishu.kernelsu.ui.component.coui.CouiSearchPage
import me.weishu.kernelsu.ui.component.coui.CouiSnackbar
import me.weishu.kernelsu.ui.screen.module.ExpandableDescriptionText
import me.weishu.kernelsu.ui.theme.CouiCardRadius
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.KpmAction
import me.weishu.kernelsu.ui.util.KpmModule

@Composable
internal fun KpmCoui(
    state: KpmScreenState,
    actions: KpmScreenActions,
    bottomPadding: Dp,
    snackbar: SnackbarHostState,
) {
    val haptics = LocalHapticFeedback.current
    val title = stringResource(R.string.kpm)
    var query by rememberSaveable { mutableStateOf("") }
    var searchState by rememberSaveable { mutableStateOf(SearchStatus.Status.COLLAPSED) }
    val searching = searchState == SearchStatus.Status.EXPANDED
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    CouiSearchPage(
        title = title, search = SearchStatus(title, query, searchState),
        onSearchChange = {
            query = it.searchText
            searchState = it.current
        },
        refreshing = state.refreshing,
        onRefresh = {
            haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
            actions.refresh()
        },
        actions = {},
        floatingAction = {
            Column(
                Modifier.align(Alignment.BottomEnd).padding(start = 16.dp, end = 16.dp, bottom = bottomPadding + 12.dp),
                horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CouiSnackbar(snackbar)
                if (state.canImport && !searching) {
                    CouiAddFab(stringResource(R.string.kpm_plugin_import), actions.importPlugin)
                }
            }
        },
    ) {
        if (!searching && state.inventory != null && state.modules.isEmpty()) {
            Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = bottomPadding),
                contentAlignment = Alignment.Center) {
                Text(Modifier.padding(horizontal = 24.dp),
                    stringResource(if (state.listFailed) R.string.kpm_list_failed else R.string.kpm_empty),
                    CouiTextKind.ItemTitle, CouiTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(), state = if (searching) searchListState else listState,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp + bottomPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!searching && state.listFailed) item {
                    Text(text = stringResource(R.string.kpm_list_failed), kind = CouiTextKind.ItemSummary)
                }
                items(if (searching) state.search(query) else state.modules, key = KpmModule::name) { module ->
                    KpmPluginCard(module, state, actions)
                }
            }
        }
    }
}

@Composable
private fun KpmPluginCard(module: KpmModule, state: KpmScreenState, actions: KpmScreenActions) {
    val colors = CouiTheme.colorScheme
    val expanded = state.expandedPlugin == module.name
    val description = kpmPluginDescription(module)
    val runtimeLabel = stringResource(if (module.loaded) R.string.kpm_plugin_unload else R.string.kpm_plugin_load)
    val haptics = LocalHapticFeedback.current
    Column(Modifier.fillMaxWidth().clip(CouiShape(LocalCardCornerRadius.current ?: CouiCardRadius)).background(colors.card)) {
        Item(
            onClick = if (module.installed || description.isNotEmpty()) ({ actions.expand(module.name) }) else null,
            summary = {
                Column {
                    module.version?.let {
                        Text(text = "${stringResource(R.string.module_version)}: $it", kind = CouiTextKind.ItemSummary,
                            color = colors.onSurfaceVariant)
                    }
                    module.author?.let {
                        Text(text = "${stringResource(R.string.module_author)}: $it", kind = CouiTextKind.ItemSummary,
                            color = colors.onSurfaceVariant)
                    }
                }
            },
            trailing = {
                Switch(
                    modifier = Modifier.semantics { contentDescription = runtimeLabel },
                    checked = module.loaded, enabled = state.canToggleRuntime(module),
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        actions.change(module, if (it) KpmAction.Load else KpmAction.Unload)
                    },
                )
            },
        ) { Text(text = module.name, kind = CouiTextKind.ItemTitle) }
        if (description.isNotBlank()) {
            Item(onClick = { actions.expand(module.name) }) {
                ExpandableDescriptionText(
                    text = description, expanded = expanded, maxLinesLimit = LocalModuleDescriptionMaxLines.current,
                    color = colors.onSurfaceVariant, style = rememberCouiTextStyle(CouiTextKind.ItemSummary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (module.installed) {
            AnimatedVisibility(expanded) {
                CouiPreferenceSwitch(
                    title = stringResource(R.string.kpm_load_on_boot), checked = module.loadOnBoot,
                    enabled = !state.busy && !state.refreshing,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        actions.change(module, if (it) KpmAction.EnableAtBoot else KpmAction.DisableAtBoot)
                    },
                )
            }
            Divider()
            Button(modifier = Modifier.align(Alignment.End).padding(horizontal = 12.dp, vertical = 6.dp),
                text = stringResource(R.string.kpm_plugin_remove), style = CouiButtonStyle.Transparent,
                enabled = !state.busy && !state.refreshing, onClick = { actions.change(module, KpmAction.Remove) })
        }
    }
}
