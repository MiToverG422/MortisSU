package me.weishu.kernelsu.ui.screen.module

import me.weishu.kernelsu.ui.uiFlag
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import me.weishu.kernelsu.ui.component.coui.CouiIcon
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.shape.CouiShape
import com.itos.coui.sheet.BottomSheet
import com.itos.coui.sheet.CouiSheetButton
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.text.rememberCouiTextStyle
import com.itos.coui.textfield.TextField
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.Module
import me.weishu.kernelsu.data.model.ModuleUpdateInfo
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.coui.CouiAddFab
import me.weishu.kernelsu.ui.component.coui.CouiSnackbar
import me.weishu.kernelsu.ui.component.coui.CouiSearchPage
import me.weishu.kernelsu.ui.component.coui.CouiToolbarAction
import me.weishu.kernelsu.ui.component.coui.CouiToolbarMenu
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.theme.CouiCardRadius
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius
import me.weishu.kernelsu.ui.theme.LocalEnableOfficialLauncher
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.AppInfo

@Composable
internal fun ModulePagerCoui(
    uiState: ModuleUiState,
    confirmDialogState: ModuleConfirmDialogState?,
    moduleEvent: Flow<ModuleEffect>,
    actions: ModuleActions,
    bottomInnerPadding: Dp,
) {
    val snackbar = remember { SnackbarHostState() }
    BindModuleEvents(confirmDialogState, moduleEvent, actions, snackbar)
    val scope = rememberCoroutineScope()
    val loading = rememberLoadingDialog()
    val search = uiState.searchStatus
    val searching = search.shouldExpand()
    val listState = rememberLazyListState()
    val searchList = rememberLazyListState()
    val latestList by rememberUpdatedState(uiState.moduleList)
    val latestResults by rememberUpdatedState(uiState.searchResults)
    val refreshing by rememberUpdatedState(uiState.isRefreshing)
    var refreshTick by remember { mutableIntStateOf(0) }
    ScrollToTopOnChange(listState, uiState.sortEnabledFirst, uiState.sortActionFirst, refreshTick,
        isBusy = { refreshing }) { latestList }
    ScrollToTopOnChange(searchList, search.searchText) { latestResults }
    val modules = if (searching && search.searchText.isNotEmpty()) uiState.searchResults else uiState.moduleList
    val shortcuts = rememberModuleShortcutState(LocalContext.current)
    val showShortcut = rememberSaveable { mutableStateOf(false) }
    val pickZip = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) actions.onOpenFlash(uris)
    }
    CouiSearchPage(
        title = stringResource(R.string.module), search = search, onSearchChange = actions.onSearchStatusChange,
        refreshing = uiState.isRefreshing, onRefresh = {
            refreshTick++
            actions.onRefresh()
        },
        searchEnabled = !uiState.magiskInstalled,
        actions = {
            CouiToolbarAction(Icons.Outlined.Cloud, stringResource(R.string.module_repos), actions.onOpenRepo)
            CouiToolbarAction(Icons.Outlined.Layers, stringResource(R.string.mount_backend), actions.onOpenMount)
            CouiToolbarMenu(
                Icons.Filled.MoreVert, stringResource(R.string.settings),
                listOf(
                    CouiMenuItem(R.string.module_sort_action_first, stringResource(R.string.module_sort_action_first),
                        checked = uiState.sortActionFirst),
                    CouiMenuItem(R.string.module_sort_enabled_first, stringResource(R.string.module_sort_enabled_first),
                        checked = uiState.sortEnabledFirst),
                ) + uiState.extraChoices().map { (id, checked) ->
                    CouiMenuItem(id, stringResource(id), checked = checked, dividerBefore = id == R.string.name_asc)
                },
            ) {
                when (it) {
                    R.string.module_sort_action_first -> actions.onToggleSortActionFirst()
                    R.string.module_sort_enabled_first -> actions.onToggleSortEnabledFirst()
                    else -> actions.onSortChoice(it)
                }
            }
        },
        floatingAction = {
            Column(
                Modifier.align(Alignment.BottomEnd).padding(start = 16.dp, end = 16.dp, bottom = bottomInnerPadding + 12.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CouiSnackbar(snackbar)
                if (uiState.installButtonVisible && !searching) {
                    CouiAddFab(stringResource(R.string.module_install)) { pickZip.launch("application/zip") }
                }
            }
        },
    ) {
        if (uiState.magiskInstalled) {
            Text(Modifier.align(Alignment.Center).padding(24.dp), stringResource(R.string.module_magisk_conflict),
                CouiTextKind.ItemTitle, textAlign = TextAlign.Center)
        } else {
            LazyColumn(
                state = if (searching) searchList else listState, modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp + bottomInnerPadding),
            ) {
                items(modules, key = { it.id }) { module ->
                    val update = uiState.updateInfo[module.id] ?: ModuleUpdateInfo.Empty
                    val closeSearch = { if (searching) actions.onSearchStatusChange(SearchStatus(search.label)) }
                    CouiModuleCard(
                        module = module, hasUpdate = update.downloadUrl.isNotEmpty(),
                        onToggle = { actions.onToggleModule(module) },
                        onUninstall = {
                            if (module.remove) actions.onUndoUninstallModule(module) else actions.onRequestUninstallConfirmation(module)
                        },
                        onUpdate = { scope.launch { loading.withLoading { actions.onRequestUpdateConfirmation(module, update) } } },
                        onOpen = { closeSearch(); actions.onOpenWebUi(module) },
                        onExecute = { closeSearch(); actions.onExecuteModuleAction(module) },
                        onShortcut = { type ->
                            shortcuts.bindModule(module)
                            shortcuts.selectType(type)
                            showShortcut.value = true
                        },
                    )
                }
            }
        }
    }
    CouiShortcutEditor(showShortcut, shortcuts)
}

@Composable
internal fun CouiModuleCard(
    module: Module, hasUpdate: Boolean, onToggle: () -> Unit, onUninstall: () -> Unit,
    onUpdate: () -> Unit, onOpen: () -> Unit, onExecute: () -> Unit, onShortcut: (ShortcutType) -> Unit,
) {
    val colors = CouiTheme.colorScheme
    val active = module.enabled && !module.remove
    val web = active && module.hasWebUi
    val collapseActions = uiFlag("collapse_module_actions")
    var expanded by rememberSaveable(module.id, collapseActions) { mutableStateOf(false) }
    var canExpand by remember { mutableStateOf(false) }
    val radius = LocalCardCornerRadius.current ?: CouiCardRadius
    Column(Modifier.fillMaxWidth().clip(CouiShape(radius)).background(colors.card)) {
        Item(
            onClick = when {
                collapseActions -> ({ expanded = !expanded })
                web -> onOpen
                canExpand -> ({ expanded = !expanded })
                else -> null
            },
            summary = {
                Text(text = "${module.version}  ·  ${module.author}", kind = CouiTextKind.ItemSummary, color = colors.onSurfaceVariant)
            },
            trailing = { Switch(checked = module.enabled, enabled = !module.update, onCheckedChange = { onToggle() }) },
        ) {
            androidx.compose.foundation.text.BasicText(module.name, style = rememberCouiTextStyle(CouiTextKind.ItemTitle).copy(
                color = colors.onSurface, textDecoration = if (module.remove) TextDecoration.LineThrough else null,
            ))
        }
        if (module.description.isNotBlank()) {
            val descriptionInteractions = remember { MutableInteractionSource() }
            val descriptionClick = if (collapseActions || canExpand || web) {
                Modifier.couiButtonFeedback(interactionSource = descriptionInteractions, list = true)
                    .clickable(descriptionInteractions, indication = null) {
                        if (collapseActions || canExpand) expanded = !expanded else onOpen()
                    }
            } else {
                Modifier
            }
            ExpandableDescriptionText(
                text = module.description, expanded = expanded, maxLinesLimit = LocalModuleDescriptionMaxLines.current,
                color = colors.onSurfaceVariant, style = rememberCouiTextStyle(CouiTextKind.ItemSummary),
                textDecoration = if (module.remove) TextDecoration.LineThrough else null,
                modifier = Modifier.fillMaxWidth().then(descriptionClick).padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                onCanExpandChange = { canExpand = it },
            )
        }
        if (module.metamodule || module.isZygiskProvider || module.preinitWarning() != null) {
            FlowRow(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (module.metamodule || module.isZygiskProvider) Text(text = if (module.metamodule) "META" else "Zygisk", kind = CouiTextKind.GroupTitle, color = colors.accentOnSurface)
                module.preinitWarning()?.let {
                    Text(text = stringResource(it), kind = CouiTextKind.GroupTitle, color = colors.onSurfaceVariant)
                }
            }
        }
        ModuleActionSection(visible = !collapseActions || expanded) {
            Divider()
            FlowRow(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AnimatedVisibility(active && module.hasActionScript) {
                    ModuleCommand(stringResource(R.string.action), onExecute, { onShortcut(ShortcutType.Action) })
                }
                AnimatedVisibility(web) {
                    ModuleCommand(stringResource(R.string.open), onOpen, { onShortcut(ShortcutType.WebUI) })
                }
                if (hasUpdate) ModuleCommand(stringResource(R.string.module_update), onUpdate, enabled = !module.remove)
                ModuleCommand(stringResource(if (module.remove) R.string.undo else R.string.uninstall), onUninstall)
            }
        }
    }
}

@Composable
private fun ModuleCommand(label: String, onClick: () -> Unit, onLongClick: (() -> Unit)? = null, enabled: Boolean = true) {
    val interaction = remember { MutableInteractionSource() }
    val color = CouiTheme.colorScheme.accentOnSurface
    Box(
        Modifier.clip(CouiCapsuleShape).couiButtonFeedback(interactionSource = interaction, enabled = enabled)
            .combinedClickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button,
                onClick = onClick, onLongClick = onLongClick)
            .heightIn(min = 44.dp).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (uiFlag("icon_actions") && label != stringResource(R.string.module_update)) {
            val icon = when (label) {
                stringResource(R.string.open) -> Icons.Outlined.Code
                stringResource(R.string.action) -> Icons.Outlined.PlayArrow
                stringResource(R.string.undo) -> Icons.Outlined.Refresh
                else -> Icons.Outlined.Delete
            }
            CouiIcon(icon, label, Modifier.size(22.dp), tint = color)
        } else Text(text = label, kind = CouiTextKind.ItemValue, color = if (enabled) color else color.copy(alpha = 0.38f))
    }
}

@Composable
private fun CouiShortcutEditor(visible: MutableState<Boolean>, shortcut: ModuleShortcutState) {
    val context = LocalContext.current
    val pickIcon = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) shortcut.updateIconUri(uri.toString())
    }
    BottomSheet(
        visible = visible, showDragHandle = true,
        titleContent = { Text(text = stringResource(R.string.module_shortcut_title), kind = CouiTextKind.SheetTitle) },
        leadingButton = CouiSheetButton(label = stringResource(android.R.string.cancel), onClick = { visible.value = false }),
        trailingButton = CouiSheetButton(
            label = stringResource(if (shortcut.hasExistingShortcut) R.string.module_update else android.R.string.ok),
            enabled = shortcut.name.isNotBlank(),
            onClick = { shortcut.createShortcut(context); visible.value = false },
        ),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            val imageModifier = Modifier.size(80.dp).clip(CouiShape(20.dp)).background(Color.White)
            val preview = shortcut.previewIcon
            if (preview != null) Image(preview, null, imageModifier)
            else Image(AppInfo.appIconForeground(), null, imageModifier,
                contentScale = if (LocalEnableOfficialLauncher.current) FixedScale(1.5f) else ContentScale.Fit)
            Button(text = stringResource(R.string.module_shortcut_icon_pick), onClick = { pickIcon.launch("image/*") })
            if (shortcut.iconUri != shortcut.defaultShortcutIconUri) {
                Button(text = stringResource(R.string.settings_card_corner_radius_reset), onClick = shortcut::resetIconToDefault)
            }
            TextField(value = shortcut.name, onValueChange = shortcut::updateName, modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.module_shortcut_name_label))
            Button(text = stringResource(R.string.module_shortcut_copy_scheme), onClick = {
                shortcut.buildShortcutUrl()?.let { url ->
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("MortisSU", url))
                    Toast.makeText(context, R.string.module_shortcut_scheme_copied, Toast.LENGTH_SHORT).show()
                }
            })
            if (shortcut.hasExistingShortcut) {
                Button(text = stringResource(R.string.module_shortcut_delete), onClick = {
                    shortcut.deleteShortcut(context)
                    visible.value = false
                })
            }
        }
    }
}
