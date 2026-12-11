package me.weishu.kernelsu.ui.screen.install

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.radiobutton.RadioButton
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.coui.CouiIcon
import me.weishu.kernelsu.ui.component.coui.CouiIconButton
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceChoice
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceLink
import me.weishu.kernelsu.ui.component.coui.CouiPreferencePage
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceSwitch
import me.weishu.kernelsu.ui.util.KpmImageAction
import me.weishu.kernelsu.ui.util.LkmSelection

@Composable
internal fun InstallScreenCoui(state: InstallUiState, actions: InstallScreenActions) {
    val selectMethod = installMethodSelection(actions)
    CouiPreferencePage(title = stringResource(R.string.install), onBack = actions.onBack) {
        CouiPreferenceGroup {
            state.installMethodOptions.forEachIndexed { index, method ->
                if (index > 0) Divider()
                val isSelected = method.javaClass == state.installMethod?.javaClass
                Item(
                    modifier = Modifier.semantics { selected = isSelected },
                    trailing = { RadioButton(selected = isSelected) },
                    summary = method.summary?.let { { Text(text = it, kind = CouiTextKind.ItemSummary,
                        color = CouiTheme.colorScheme.onSurfaceVariant) } },
                    onClick = { selectMethod(method) },
                ) { Text(text = stringResource(method.label), kind = CouiTextKind.ItemTitle) }
            }
        }
        AnimatedVisibility(state.showKpmOptions) {
            val kpm = state.kpm
            CouiPreferenceGroup {
                CouiPreferenceChoice(stringResource(R.string.kpm), KpmImageAction.entries.map { stringResource(it.label) },
                    kpm.action.ordinal, { actions.onSelectKpmAction(KpmImageAction.entries[it]) }, kpmModeSummary(kpm))
                if (kpm.showSourceOptions && kpm.showAutoExtract) {
                    Divider()
                    CouiPreferenceSwitch(stringResource(R.string.kpm_auto_extract), kpm.autoExtract,
                        actions.onToggleKpmAutoExtract, kpmAutoExtractSummary(kpm))
                }
                if (kpm.showSourceOptions && !kpm.fromPackage && !kpm.useAutomaticSource) {
                    Divider()
                    CouiPreferenceLink(stringResource(R.string.kpm_select_image), kpmSelectedImageSummary(kpm),
                        enabled = kpm.backend?.canPatch == true, onClick = actions.onSelectKpmImage)
                }
            }
        }
        AnimatedVisibility(state.showInstallOptions) {
            Column {
                CouiPreferenceGroup {
                    val download = state.installMethod is InstallMethod.DownloadFile
                    val partitions = if (download) state.remoteDisplayPartitions else state.displayPartitions
                    if (partitions.isNotEmpty()) {
                        val label = stringResource(R.string.install_select_partition)
                        CouiPreferenceChoice(
                            if (download) label else "$label (${state.slotSuffix})", partitions,
                            if (download) state.remotePartitionSelectionIndex else state.partitionSelectionIndex,
                            actions.onSelectPartition, enabled = state.canSelectPartition,
                        )
                        Divider()
                    }
                    if (state.canForceBackup) {
                        CouiPreferenceSwitch(stringResource(R.string.install_force_backup), state.forceBackup,
                            actions.onSelectForceBackup, stringResource(R.string.install_force_backup_summary))
                        Divider()
                    }
                    val lkm = state.lkmSelection as? LkmSelection.LkmUri
                    Item(onClick = actions.onUploadLkm, summary = lkm?.let {
                        { Text(text = stringResource(R.string.selected_lkm, it.uri.lastPathSegment ?: "(file)"),
                            kind = CouiTextKind.ItemSummary) }
                    }, trailing = {
                        if (lkm != null) CouiIconButton(Icons.Filled.Close, stringResource(android.R.string.cancel), actions.onClearLkm)
                    }) { Text(text = stringResource(R.string.install_upload_lkm_file), kind = CouiTextKind.ItemTitle) }
                }
                CouiPreferenceGroup {
                    Item(onClick = actions.onAdvancedOptionsClicked, trailing = {
                        CouiIcon(if (state.advancedOptionsShown) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
                    }) { Text(text = stringResource(R.string.advanced_options), kind = CouiTextKind.ItemTitle) }
                    AnimatedVisibility(state.advancedOptionsShown) {
                        Column {
                            Divider()
                            CouiPreferenceSwitch(stringResource(R.string.allow_shell), state.allowShell, actions.onSelectAllowShell,
                                stringResource(R.string.allow_shell_summary))
                            Divider()
                            CouiPreferenceSwitch(stringResource(R.string.enable_adb), state.enableAdb, actions.onSelectEnableAdb,
                                stringResource(R.string.enable_adb_summary))
                        }
                    }
                }
            }
        }
        Button(modifier = Modifier.fillMaxWidth().padding(16.dp), style = CouiButtonStyle.Primary,
            text = stringResource(if (state.installMethod != null) R.string.install_next else state.kpm.startLabel),
            enabled = state.canContinue, onClick = actions.onNext)
    }
}
