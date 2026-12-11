package me.weishu.kernelsu.ui.screen.scriptrun

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.text.rememberCouiTextStyle
import com.itos.coui.textfield.TextField
import com.itos.coui.theme.CouiColor
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.script.PreparedScript
import me.weishu.kernelsu.data.script.ScriptParam
import me.weishu.kernelsu.ui.component.coui.CouiIcon
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceChoice
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiPreferencePage
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceSwitch
import me.weishu.kernelsu.ui.util.ShellHighlightColors
import me.weishu.kernelsu.ui.util.rememberShellHighlight

@Composable
internal fun ScriptRunScreenCoui(state: ScriptRunUiState, actions: ScriptRunActions) {
    val colors = CouiTheme.colorScheme
    val errorColor = if (CouiTheme.isDark) CouiColor.Night.RED else CouiColor.Day.RED
    CouiPreferencePage(
        title = stringResource(R.string.script_run_title),
        onBack = actions.onBack,
    ) {
        val prepared = state.prepared
        if (state.phase == ScriptRunPhase.FAILED) {
            CouiPreferenceGroup {
                Item(summary = { Text(text = state.error.orEmpty(), kind = CouiTextKind.ItemSummary) }) {
                    Text(text = stringResource(R.string.script_error_title), kind = CouiTextKind.ItemTitle, color = errorColor)
                }
            }
            if (state.offerInstall) InstallScriptAsModule(actions.onInstallAsModule)
            return@CouiPreferencePage
        }
        if (prepared == null) {
            CouiPreferenceGroup {
                Item(Modifier.semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }) {
                    Text(text = stringResource(R.string.script_preparing), kind = CouiTextKind.ItemTitle)
                }
            }
            return@CouiPreferencePage
        }
        val manifest = prepared.manifest
        CouiPreferenceGroup {
            Item(summary = {
                Column {
                    Text(text = scriptSubtitle(manifest.id, manifest.version, manifest.versionCode),
                        kind = CouiTextKind.ItemSummary, color = colors.onSurfaceVariant)
                    if (manifest.author.isNotBlank()) {
                        Text(text = "${stringResource(R.string.module_author)}: ${manifest.author}",
                            kind = CouiTextKind.ItemSummary, color = colors.onSurfaceVariant)
                    }
                }
            }) { Text(text = manifest.name, kind = CouiTextKind.ItemTitle) }
            if (manifest.description.isNotBlank()) {
                Divider()
                Item { Text(text = manifest.description, kind = CouiTextKind.ItemSummary) }
            }
            Divider()
            Item(summary = {
                Text(text = lastRunText(LocalContext.current, state.lastRun),
                    kind = CouiTextKind.ItemSummary, color = colors.onSurfaceVariant)
            }) { Text(text = stringResource(R.string.script_notice), kind = CouiTextKind.ItemTitle) }
        }
        if (state.offerInstall) InstallScriptAsModule(actions.onInstallAsModule)
        val params = prepared.params.params
        if (params.isNotEmpty()) {
            CouiPreferenceGroup {
                Text(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), stringResource(R.string.script_params),
                    CouiTextKind.GroupTitle, colors.onSurfaceVariant)
                params.forEachIndexed { index, param ->
                    key(param.key) {
                        if (index > 0) Divider()
                        val value = state.values[param.key] ?: param.defaultValue
                        val changeValue = { newValue: String -> actions.onValueChange(param.key, newValue) }
                        when (param) {
                            is ScriptParam.Bool -> CouiPreferenceSwitch(
                                title = param.label, summary = param.description, checked = value == "true",
                                onCheckedChange = { changeValue(it.toString()) },
                            )
                            is ScriptParam.Choice -> CouiPreferenceChoice(
                                title = param.label, summary = param.description,
                                items = param.options.map { it.label ?: it.value },
                                selectedIndex = param.options.indexOfFirst { it.value == value },
                                onItemSelected = { changeValue(param.options[it].value) },
                            )
                            is ScriptParam.Text, is ScriptParam.Integer -> {
                                val errorMessage = state.errors[param.key]?.let { paramErrorText(param, it) }
                                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                                    TextField(
                                        modifier = Modifier.fillMaxWidth().semantics {
                                            if (errorMessage != null) error(errorMessage)
                                        },
                                        title = param.label, value = value, onValueChange = changeValue,
                                        keyboardOptions = if (param is ScriptParam.Integer) {
                                            KeyboardOptions(keyboardType = integerKeyboardType(param))
                                        } else KeyboardOptions.Default,
                                    )
                                    (errorMessage ?: param.description)?.let {
                                        Text(Modifier.padding(top = 4.dp), it, CouiTextKind.ItemSummary,
                                            color = if (errorMessage == null) colors.onSurfaceVariant else errorColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        ScriptSource(prepared)
        Button(modifier = Modifier.fillMaxWidth().padding(16.dp), text = stringResource(R.string.script_run),
            style = CouiButtonStyle.Primary, enabled = state.canRun, onClick = actions.onRun)
    }
}

@Composable
private fun InstallScriptAsModule(onInstall: () -> Unit) {
    CouiPreferenceGroup {
        Item { Text(text = stringResource(R.string.script_local_notice), kind = CouiTextKind.ItemSummary) }
        Button(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            text = stringResource(R.string.script_install_anyway), onClick = onInstall)
    }
}

@Composable
private fun ScriptSource(prepared: PreparedScript) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "Source expansion")
    val colors = CouiTheme.colorScheme
    CouiPreferenceGroup {
        Item(
            onClick = { expanded = !expanded },
            summary = if (prepared.actionSourceTruncated) {
                { Text(text = stringResource(R.string.script_source_truncated), kind = CouiTextKind.ItemSummary,
                    color = colors.onSurfaceVariant) }
            } else null,
            trailing = { CouiIcon(Icons.Filled.ExpandMore, stringResource(R.string.expand), Modifier.rotate(rotation)) },
        ) { Text(text = stringResource(R.string.script_source), kind = CouiTextKind.ItemTitle) }
        AnimatedVisibility(expanded) {
            val source = rememberShellHighlight(prepared.actionSource, ShellHighlightColors.forBackground(colors.background))
            SelectionContainer {
                BasicText(source, Modifier.horizontalScroll(rememberScrollState()).padding(16.dp),
                    softWrap = false, style = rememberCouiTextStyle(CouiTextKind.ItemSummary)
                        .copy(color = colors.onSurface, fontFamily = FontFamily.Monospace))
            }
        }
    }
}
