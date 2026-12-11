package me.weishu.kernelsu.ui.component.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.itos.coui.checkbox.Checkbox
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.sheet.BottomSheet
import com.itos.coui.sheet.CouiSheetButton
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.profile.Capabilities
import me.weishu.kernelsu.profile.Groups
import me.weishu.kernelsu.toRawFlags
import me.weishu.kernelsu.toRootProfileFlags
import me.weishu.kernelsu.ui.component.coui.CouiEditorField
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceChoice
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceLink
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceSwitch
import me.weishu.kernelsu.ui.util.isSepolicyValid
import me.weishu.kernelsu.ui.util.listAppProfileTemplates

@Composable
internal fun AppProfileConfigCoui(
    modifier: Modifier,
    fixedName: Boolean,
    enabled: Boolean,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    CouiPreferenceGroup(modifier) {
        if (!fixedName) {
            CouiEditorField(stringResource(R.string.profile_name), profile.name,
                { onProfileChange(profile.copy(name = it)) }, readOnly = !enabled)
            Divider()
        }
        CouiPreferenceSwitch(
            title = stringResource(R.string.profile_umount_modules),
            summary = stringResource(R.string.profile_umount_modules_summary),
            checked = if (enabled) profile.umountModules else Natives.isDefaultUmountModules(),
            enabled = enabled,
            onCheckedChange = { onProfileChange(profile.copy(umountModules = it, nonRootUseDefault = false)) },
        )
    }
}

@Composable
internal fun RootProfileConfigCoui(
    modifier: Modifier,
    fixedName: Boolean,
    enabled: Boolean,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    val groups = remember {
        val preferred = listOf(Groups.ROOT, Groups.SYSTEM, Groups.SHELL)
        preferred + (Groups.entries - preferred.toSet()).sortedBy { it.name }
    }
    val capabilities = remember { Capabilities.entries.sortedBy { it.display } }
    val flags = remember { Natives.Profile.RootProfileFlag.entries.sortedBy { it.display } }
    Column(modifier) {
        CouiPreferenceGroup {
            if (!fixedName) {
                CouiEditorField(stringResource(R.string.profile_name), profile.name,
                    { onProfileChange(profile.copy(name = it)) }, readOnly = !enabled)
                Divider()
            }
            ProfileIdField("UID", profile.uid, enabled) { onProfileChange(profile.copy(uid = it, rootUseDefault = false)) }
            Divider()
            ProfileIdField("GID", profile.gid, enabled) { onProfileChange(profile.copy(gid = it, rootUseDefault = false)) }
        }
        CouiPreferenceGroup {
            ProfileMultiSelect(
                stringResource(R.string.profile_groups), groups, groups.filter { it.gid in profile.groups },
                enabled, { it.display }, { it.desc }, maximum = 32,
            ) { onProfileChange(profile.copy(groups = it.map { group -> group.gid }, rootUseDefault = false)) }
            Divider()
            ProfileMultiSelect(
                stringResource(R.string.profile_capabilities), capabilities, capabilities.filter { it.cap in profile.capabilities },
                enabled, { it.display }, { it.desc },
            ) { onProfileChange(profile.copy(capabilities = it.map { cap -> cap.cap }, rootUseDefault = false)) }
            Divider()
            CouiPreferenceChoice(
                title = stringResource(R.string.profile_namespace),
                items = listOf(stringResource(R.string.profile_namespace_inherited), stringResource(R.string.profile_namespace_global),
                    stringResource(R.string.profile_namespace_individual)),
                selectedIndex = profile.namespace,
                enabled = enabled,
                onItemSelected = { onProfileChange(profile.copy(namespace = it, rootUseDefault = false)) },
            )
            Divider()
            ProfileMultiSelect(
                stringResource(R.string.profile_flags), flags, profile.flags.toRootProfileFlags(), enabled,
                { it.display }, { stringResource(it.desc) },
            ) { onProfileChange(profile.copy(flags = it.toRawFlags())) }
            Divider()
            ProfilePolicyEditor(enabled, profile, onProfileChange)
        }
    }
}

@Composable
private fun ProfileIdField(title: String, value: Int, enabled: Boolean, onChange: (Int) -> Unit) {
    var draft by rememberSaveable(value) { mutableStateOf(value.toString()) }
    CouiEditorField(title, draft, { input ->
        if (input.all { it in '0'..'9' }) {
            draft = input
            input.toIntOrNull()?.takeIf { it != value }?.let(onChange)
        }
    }, readOnly = !enabled, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
}

@Composable
private fun <T : Enum<T>> ProfileMultiSelect(
    title: String,
    options: List<T>,
    selected: List<T>,
    enabled: Boolean,
    label: (T) -> String,
    description: @Composable (T) -> String,
    maximum: Int = options.size,
    onSelectionChange: (List<T>) -> Unit,
) {
    val open = rememberSaveable { mutableStateOf(false) }
    var search by rememberSaveable { mutableStateOf("") }
    CouiPreferenceLink(title, selected.joinToString(", ", transform = label).ifEmpty { "—" }, enabled = enabled) {
        search = ""
        open.value = true
    }
    BottomSheet(
        visible = open,
        scrollableContent = false,
        titleContent = { Text(text = "$title (${selected.size}/$maximum)", kind = CouiTextKind.SheetTitle) },
        trailingButton = CouiSheetButton(label = stringResource(android.R.string.ok), onClick = { open.value = false }),
    ) {
        CouiEditorField(stringResource(android.R.string.search_go), search, { search = it })
        val descriptions = options.associateWith { description(it) }
        val matches = options.filter { label(it).contains(search, true) || descriptions.getValue(it).contains(search, true) }
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.48f).dp)) {
            items(matches, key = { it.name }) { item ->
                val checked = item in selected
                val available = checked || selected.size < maximum
                Item(
                    modifier = Modifier.semantics {
                        role = Role.Checkbox
                        toggleableState = ToggleableState(checked)
                    },
                    enabled = available,
                    summary = { Text(text = descriptions.getValue(item), kind = CouiTextKind.ItemSummary) },
                    trailing = { Checkbox(checked = checked, enabled = available) },
                    onClick = { onSelectionChange(if (checked) selected - item else selected + item) },
                ) { Text(text = label(item), kind = CouiTextKind.ItemTitle) }
            }
        }
    }
}

private val profileContextPattern = Regex("^[a-z_]+:[a-z0-9_]+:[a-z0-9_]+(:[a-z0-9_]+)?$")

@Composable
private fun ProfilePolicyEditor(enabled: Boolean, profile: Natives.Profile, onProfileChange: (Natives.Profile) -> Unit) {
    val open = rememberSaveable { mutableStateOf(false) }
    var domain by rememberSaveable { mutableStateOf("") }
    var rules by rememberSaveable { mutableStateOf("") }
    val title = stringResource(R.string.profile_selinux_context)
    CouiPreferenceLink(title, profile.context) {
        domain = profile.context
        rules = profile.rules
        open.value = true
    }
    var validatedRules by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(open.value, enabled, rules) {
        validatedRules = null
        if (open.value && enabled && withContext(Dispatchers.IO) { isSepolicyValid(rules) }) validatedRules = rules
    }
    BottomSheet(
        visible = open,
        titleContent = { Text(text = title, kind = CouiTextKind.SheetTitle) },
        leadingButton = CouiSheetButton(label = stringResource(android.R.string.cancel), onClick = { open.value = false }),
        trailingButton = if (!enabled) null else CouiSheetButton(label = stringResource(R.string.confirm),
            enabled = profileContextPattern.matches(domain) && validatedRules == rules, onClick = {
            onProfileChange(profile.copy(context = domain, rules = rules, rootUseDefault = false))
            open.value = false
        }),
    ) {
        CouiEditorField(stringResource(R.string.profile_selinux_domain), domain, { domain = it }, readOnly = !enabled)
        CouiEditorField(stringResource(R.string.profile_selinux_rules), rules, { rules = it },
            readOnly = !enabled, minLines = 3, maxLines = 10)
    }
}

@Composable
internal fun TemplateConfigCoui(
    modifier: Modifier,
    profile: Natives.Profile,
    onViewTemplate: (String) -> Unit,
    onManageTemplate: () -> Unit,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val templates by produceState(initialValue = emptyList<String>(), key1 = lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            value = withContext(Dispatchers.IO) { listAppProfileTemplates() }
        }
    }
    val selected = profile.rootTemplate
    CouiPreferenceGroup(modifier) {
        CouiPreferenceChoice(
            title = stringResource(R.string.profile_template), items = templates,
            selectedIndex = templates.indexOfFirst { it == selected },
            onItemSelected = { applyProfileTemplate(profile, templates[it], onProfileChange) },
        )
        if (!selected.isNullOrEmpty()) {
            Divider()
            CouiPreferenceLink(stringResource(R.string.app_profile_template_view)) { onViewTemplate(selected) }
        }
        Divider()
        CouiPreferenceLink(stringResource(R.string.settings_profile_template), onClick = onManageTemplate)
    }
}
