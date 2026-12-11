package me.weishu.kernelsu.ui.screen.templateeditor

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiColor
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.coui.CouiEditorField
import me.weishu.kernelsu.ui.component.coui.CouiIconButton
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiPreferencePage
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.profile.RootProfileConfig

@Composable
internal fun TemplateEditorScreenCoui(state: TemplateEditorUiState, actions: TemplateEditorActions) {
    val template = state.template
    val title = when {
        state.isCreation -> R.string.app_profile_template_create
        state.readOnly -> R.string.app_profile_template_view
        else -> R.string.app_profile_template_edit
    }
    val deleteDialog = rememberConfirmDialog(onConfirm = actions.onDelete)
    val deleteLabel = stringResource(R.string.app_profile_template_delete)
    CouiPreferencePage(
        title = stringResource(title),
        onBack = actions.onBack,
        backContentDescription = stringResource(R.string.settings_profile_template),
        actions = {
            if (!state.readOnly) {
                if (!state.isCreation) {
                    CouiIconButton(Icons.Filled.DeleteOutline, deleteLabel, {
                        deleteDialog.showConfirm(title = deleteLabel, content = template.name.ifBlank { template.id },
                            confirm = deleteLabel)
                    })
                }
                CouiIconButton(Icons.Filled.Check, stringResource(R.string.app_profile_template_save), actions.onSave,
                    enabled = state.idErrorHint.isEmpty() && isTemplateValid(template))
            }
        },
    ) {
        if (!state.isCreation) {
            Text(text = state.titleSummary, kind = CouiTextKind.GroupTitle, modifier = Modifier.padding(start = 28.dp, top = 16.dp))
        }
        CouiPreferenceGroup {
            CouiEditorField(stringResource(R.string.app_profile_template_name), template.name, actions.onNameChange, state.readOnly)
            if (state.isCreation) {
                Divider()
                CouiEditorField(stringResource(R.string.app_profile_template_id), template.id, actions.onIdChange, state.readOnly)
                if (state.idErrorHint.isNotBlank()) {
                    Text(text = state.idErrorHint, kind = CouiTextKind.ItemSummary,
                        color = if (CouiTheme.isDark) CouiColor.Night.RED else CouiColor.Day.RED,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
                }
            }
            Divider()
            CouiEditorField(stringResource(R.string.module_author), template.author, actions.onAuthorChange, state.readOnly)
            Divider()
            CouiEditorField(stringResource(R.string.app_profile_template_description), template.description,
                actions.onDescriptionChange, state.readOnly, minLines = 2, maxLines = 12)
        }
        RootProfileConfig(fixedName = true, enabled = !state.readOnly, profile = toNativeProfile(template),
            onProfileChange = actions.onProfileChange)
    }
}
