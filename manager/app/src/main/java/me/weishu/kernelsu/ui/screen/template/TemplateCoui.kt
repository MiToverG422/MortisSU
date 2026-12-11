package me.weishu.kernelsu.ui.screen.template

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.layout.Item
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiSearchPage
import me.weishu.kernelsu.ui.component.coui.CouiToolbarAction
import me.weishu.kernelsu.ui.component.coui.CouiToolbarMenu

@Composable
internal fun AppProfileTemplateScreenCoui(state: TemplateUiState, actions: TemplateActions) {
    val title = stringResource(R.string.settings_profile_template)
    var query by rememberSaveable { mutableStateOf("") }
    var searchMode by rememberSaveable { mutableStateOf(SearchStatus.Status.COLLAPSED) }
    val search = SearchStatus(label = title, searchText = query, current = searchMode)
    CouiSearchPage(
        title = title,
        search = search,
        onSearchChange = {
            query = it.searchText
            searchMode = it.current
        },
        refreshing = state.isRefreshing,
        onRefresh = { actions.onRefresh(true) },
        onBack = actions.onBack,
        actions = {
            CouiToolbarAction(Icons.Filled.Add, stringResource(R.string.app_profile_template_create), actions.onCreateTemplate)
            CouiToolbarMenu(
                Icons.Filled.MoreVert, stringResource(R.string.app_profile_import_export),
                listOf(R.string.app_profile_import_from_clipboard, R.string.app_profile_export_to_clipboard).map {
                    CouiMenuItem(it, stringResource(it))
                },
            ) { if (it == R.string.app_profile_import_from_clipboard) actions.onImport() else actions.onExport() }
        },
    ) {
        if (state.templateList.isEmpty() && !state.isRefreshing && (state.offline || state.error != null)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val message = if (state.offline) stringResource(R.string.network_offline) else state.error?.localizedMessage
                    if (!message.isNullOrBlank()) Text(text = message, kind = CouiTextKind.ItemSummary)
                    Button(text = stringResource(R.string.network_retry), onClick = { actions.onRefresh(false) }, style = CouiButtonStyle.Secondary)
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = WindowInsets.navigationBars.asPaddingValues()) {
                items(state.templateList.filter { it.name.contains(query, true) || it.id.contains(query, true) || it.author.contains(query, true) },
                    key = { it.id }) { template ->
                    CouiPreferenceGroup {
                        Item(
                            onClick = { actions.onOpenTemplate(template) },
                            summary = {
                                val details = buildList {
                                    add(if (template.author.isBlank()) template.id else "${template.id}@${template.author}")
                                    if (template.description.isNotBlank()) add(template.description)
                                    add("UID ${template.uid} · GID ${template.gid}")
                                    add(template.context)
                                }
                                Text(text = details.joinToString("\n"), kind = CouiTextKind.ItemSummary)
                            },
                            trailing = { Text(text = if (template.local) "local" else "remote", kind = CouiTextKind.ItemValue) },
                        ) { Text(text = template.name, kind = CouiTextKind.ItemTitle) }
                    }
                }
            }
        }
    }
}
