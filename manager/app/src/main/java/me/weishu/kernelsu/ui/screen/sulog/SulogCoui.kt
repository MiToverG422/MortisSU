package me.weishu.kernelsu.ui.screen.sulog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import me.weishu.kernelsu.ui.component.coui.couiWindowMaterial
import com.itos.coui.layout.Item
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.LocalCouiTextStyle
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.coui.*
import me.weishu.kernelsu.ui.util.SulogEntry
import me.weishu.kernelsu.ui.util.SulogEventFilter

@Composable
internal fun SulogScreenCoui(state: SulogScreenState, actions: SulogActions) {
    var searchMode by rememberSaveable { mutableStateOf(SearchStatus.Status.COLLAPSED) }
    var query by rememberSaveable { mutableStateOf(state.searchText) }
    val search = SearchStatus("", query, searchMode)
    val searching = search.shouldExpand()
    val entries = if (searching) state.visibleEntries else state.browseEntries
    var selectedEntry by remember { mutableStateOf<SulogEntry?>(null) }
    var detailsVisible by remember { mutableStateOf(false) }
    val browseList = rememberLazyListState()
    val searchList = rememberLazyListState()
    val latestEntries = rememberUpdatedState(entries)
    if (searching) {
        ScrollToTopOnChange(searchList, state.searchText) { latestEntries.value }
    } else {
        ScrollToTopOnChange(browseList, state.selectedFilters, state.selectedFilePath) { latestEntries.value }
    }
    CouiSearchPage(
        title = stringResource(R.string.settings_sulog),
        search = search,
        onSearchChange = {
            searchMode = it.current
            if (query != it.searchText) {
                query = it.searchText
                actions.onSearchTextChange(query)
            }
        },
        refreshing = state.isLoading || state.isRefreshing,
        onRefresh = actions.onRefresh,
        onBack = actions.onBack,
        actions = {
            CouiIconButton(Icons.Filled.DeleteSweep, stringResource(R.string.sulog_clean_title), actions.onCleanFile)
            CouiToolbarMenu(
                Icons.Filled.FilterList, stringResource(R.string.sulog_filter_title),
                SulogEventFilter.entries.map { CouiMenuItem(it, sulogFilterLabel(it), checked = it in state.selectedFilters) },
                actions.onToggleFilter,
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = if (searching) searchList else browseList,
            contentPadding = PaddingValues(bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding() + 16.dp),
        ) {
            if (!searching) {
                item { SulogStatusCoui(state, actions) }
                item {
                    val selector = buildSulogFileSelector(state.files, state.selectedFilePath)
                    CouiPreferenceGroup {
                        CouiPreferenceChoice(
                            stringResource(R.string.sulog_log_files), selector.items, selector.selectedIndex,
                            { index -> state.files.getOrNull(index)?.let { actions.onSelectFile(it.path) } },
                        )
                    }
                }
            }
            if (state.errorMessage != null) {
                item {
                    CouiPreferenceGroup {
                        Item(summary = { LogCaption(state.errorMessage) }) {
                            Text(text = stringResource(R.string.sulog_failed_to_load), kind = CouiTextKind.ItemTitle)
                        }
                    }
                }
            } else {
                itemsIndexed(entries, key = { index, entry -> "$index-${entry.key}" }) { _, entry ->
                    CouiPreferenceGroup {
                        Item(
                            onClick = {
                                selectedEntry = entry
                                detailsVisible = true
                            },
                            summary = {
                                Column {
                                    sulogEntryDescription(entry)?.let { LogCaption(it, 2) }
                                    entry.timestampText?.let { LogCaption(it) }
                                    val tags = sulogEntrySummaryTags(entry)
                                    if (tags.isNotEmpty()) LogCaption(tags.joinToString(" · "))
                                }
                            },
                            trailing = { sulogEntryStatus(entry)?.let { LogCaption(it) } },
                        ) {
                            Text(text = sulogEntryTitle(entry), kind = CouiTextKind.ItemTitle)
                        }
                    }
                }
            }
        }
    }
    selectedEntry?.let { entry ->
        val dismiss = { detailsVisible = false }
        Dialog(
            backdrop = rememberCouiWindowBackdrop(),
            material = couiWindowMaterial(),
            visible = detailsVisible,
            onDismissRequest = dismiss,
            title = sulogEntryTitle(entry),
            confirmAction = CouiDialogAction(stringResource(android.R.string.ok), dismiss),
        ) {
            Column(Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                SelectionContainer {
                    BasicText(sulogEntryDetailText(entry), style = LocalCouiTextStyle.current.copy(
                        color = CouiTheme.colorScheme.onSurface, fontFamily = FontFamily.Monospace,
                    ))
                }
            }
        }
    }
}

@Composable
private fun LogCaption(text: String, maxLines: Int = Int.MAX_VALUE) {
    Text(text = text, kind = CouiTextKind.ItemSummary, color = CouiTheme.colorScheme.onSurfaceVariant,
        maxLines = maxLines, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun SulogStatusCoui(state: SulogScreenState, actions: SulogActions) {
    val message = when (state.sulogStatus) {
        "unsupported" -> R.string.sulog_unsupported_title
        "managed" -> R.string.feature_status_managed_summary
        "forced" -> R.string.feature_status_forced_summary
        "supported" if !state.isSulogEnabled -> R.string.sulog_disabled_title
        else -> return
    }
    CouiPreferenceGroup {
        if (state.sulogStatus == "supported") {
            CouiPreferenceLink(stringResource(message), stringResource(R.string.sulog_enable_action), onClick = actions.onEnableSulog)
        } else {
            Item { Text(text = stringResource(message), kind = CouiTextKind.ItemTitle) }
        }
    }
}
