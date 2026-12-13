package me.weishu.kernelsu.ui.screen.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.itos.coui.layout.Divider
import com.itos.coui.text.CouiTextKind
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceChoice
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedDropdownItem
import me.weishu.kernelsu.ui.component.miuix.Card
import me.weishu.kernelsu.ui.component.miuix.GlassDropdownPreference
import me.weishu.kernelsu.ui.util.LocalPageBackdrop
import me.weishu.kernelsu.ui.util.MountPolicy
import me.weishu.kernelsu.ui.util.MountReport
import me.weishu.kernelsu.ui.util.execKsud
import me.weishu.kernelsu.ui.util.readMountPolicy
import me.weishu.kernelsu.ui.util.shellQuote

@Composable
private fun MountText(text: String, emphasis: Boolean = false) {
    when (LocalUiMode.current) {
        UiMode.Material -> androidx.compose.material3.Text(
            text, style = if (emphasis) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (emphasis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        UiMode.Miuix -> top.yukonga.miuix.kmp.basic.Text(
            text, fontSize = if (emphasis) 17.sp else 14.sp,
            fontWeight = if (emphasis) FontWeight.SemiBold else FontWeight.Normal,
            color = if (emphasis) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
        )
        UiMode.Coui -> com.itos.coui.text.Text(
            text = text, kind = if (emphasis) CouiTextKind.ItemTitle else CouiTextKind.ItemSummary,
            color = if (emphasis) CouiTheme.colorScheme.accentOnSurface else CouiTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MountOverview(policy: MountPolicy) {
    val report = policy.report
    val mode = when (report?.state) {
        "off" -> stringResource(R.string.mount_off)
        "empty" -> stringResource(R.string.mount_empty)
        "external" -> stringResource(R.string.mount_meta_mode)
        "external_missing" -> stringResource(R.string.mount_meta_missing)
        "failed" -> stringResource(R.string.mount_failed_short)
        "mounted" -> {
            val engine = when {
                report.overlay.isNotEmpty() && report.magic.isNotEmpty() -> stringResource(R.string.home_mount_hybrid)
                report.overlay.isNotEmpty() -> "OverlayFS"
                report.magic.isNotEmpty() -> "Magic Mount"
                else -> null
            }
            engine?.let { stringResource(R.string.home_builtin_mount, it) } ?: stringResource(R.string.mount_unknown)
        }
        else -> stringResource(R.string.mount_unknown)
    }
    MountCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1.25f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MountText(stringResource(R.string.mount_mode))
                MountText(mode, true)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MountText(stringResource(R.string.mount_required))
                MountText(policy.requiredModules.toString(), true)
            }
        }
    }
}

@Composable
private fun MountDetails(policy: MountPolicy) {
    val report = policy.report
    MountCard {
        MountText(stringResource(R.string.mount_details), true)
        when (report?.state) {
            "mounted" -> {
                val partitions = (report.overlay + report.magic).distinct()
                MountText(stringResource(R.string.mount_partitions) + " · " + partitions.size)
                if (report.overlay.isNotEmpty()) MountText("OverlayFS · " + report.overlay.joinToString())
                if (report.magic.isNotEmpty()) MountText("Magic Mount · " + report.magic.joinToString())
                if (report.fallback.isNotEmpty()) MountText(stringResource(R.string.mount_fallback, report.fallback.joinToString()))
            }
            "external" -> MountText(stringResource(R.string.mount_owner, report.detail))
            "failed" -> MountText(stringResource(R.string.mount_failure, report.detail))
            "off" -> MountText(stringResource(R.string.mount_off))
            "empty" -> MountText(stringResource(R.string.mount_empty))
            "external_missing" -> MountText(stringResource(R.string.mount_meta_missing))
            else -> MountText(stringResource(R.string.mount_unknown))
        }
        if (policy.external != null && (report?.state != "external" || policy.external != report.detail)) {
            MountText(policy.external)
        } else if (policy.external == null && policy.mode == "external") {
            MountText(stringResource(R.string.mount_meta_hint))
        }
    }
}

@Composable
private fun MountCard(body: @Composable () -> Unit) {
    val content: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            body()
        }
    }
    when (LocalUiMode.current) {
        UiMode.Material -> Surface(
            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 13.dp),
            shape = RoundedCornerShape(LocalCardCornerRadius.current ?: 24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            content = content,
        )
        UiMode.Miuix -> Card(Modifier.padding(top = 12.dp).fillMaxWidth()) { content() }
        UiMode.Coui -> CouiPreferenceGroup { content() }
    }
}

@Composable
internal fun MountSettings() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var policy by remember { mutableStateOf<MountPolicy?>(null) }
    var failed by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var revision by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        revision++
        onPauseOrDispose {}
    }
    LaunchedEffect(revision) {
        val loaded = withContext(Dispatchers.IO) { runCatching { readMountPolicy() } }
        policy = loaded.getOrNull()
        failed = loaded.isFailure
    }
    MountChoices(policy, failed, saving) { id, mode ->
        if (!saving) {
            saving = true
            scope.launch {
                try {
                    val saved = withContext(Dispatchers.IO) {
                        val target = id?.let { " --id ${it.shellQuote()}" }.orEmpty()
                        runCatching { execKsud("module mount-config --mode $mode$target") }.getOrDefault(false)
                    }
                    Toast.makeText(context, if (saved) R.string.reboot_to_apply else R.string.mount_save_error, Toast.LENGTH_SHORT).show()
                    revision++
                } finally {
                    saving = false
                }
            }
        }
    }
}

@Composable
internal fun MountChoices(policy: MountPolicy?, failed: Boolean, saving: Boolean, onChange: (String?, String) -> Unit) {
    val title = stringResource(R.string.mount_backend)
    if (failed) {
        MountChoice(title, stringResource(R.string.mount_read_error), listOf("—"), 0, false) {}
        return
    }
    if (policy == null) return
    MountOverview(policy)
    MountDetails(policy)
    val modes = listOf("hybrid", "ofs", "mm", "external", "off")
    val names = listOf(
        stringResource(R.string.mount_hybrid), "OverlayFS", "Magic Mount",
        stringResource(R.string.mount_meta_mode), stringResource(R.string.mount_off),
    )
    val mode = if (policy.external != null) "external" else policy.mode
    MountChoice(
        stringResource(R.string.mount_default_mode), null, names, modes.indexOf(mode).coerceAtLeast(0),
        !saving && policy.external == null,
    ) { onChange(null, modes[it]) }
    if (mode != "off" && mode != "external") {
        MountRules(policy, saving, onChange)
    }
}

@Composable
private fun MountRules(policy: MountPolicy, saving: Boolean, onChange: (String?, String) -> Unit) {
    val perModule = listOf("inherit", "ofs", "mm", "off")
    val options = listOf(stringResource(R.string.mount_inherit), "OverlayFS", "Magic Mount", stringResource(R.string.mount_off))
    MountGroup(policy.modules, { it.id }) { row ->
        MountDropdown(row.name, row.id, options, perModule.indexOf(row.mode).coerceAtLeast(0), !saving) {
            onChange(row.id, perModule[it])
        }
    }
}

@Composable
private fun <T> MountGroup(rows: List<T>, rowKey: (T) -> Any, content: @Composable (T) -> Unit) {
    if (rows.isEmpty()) return
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedColumn(Modifier.padding(horizontal = 16.dp).padding(bottom = 13.dp)) {
            rows.forEach { row -> item(key = rowKey(row)) { content(row) } }
        }
        UiMode.Miuix -> Card(Modifier.padding(top = 12.dp).fillMaxWidth()) {
            rows.forEach { row -> key(rowKey(row)) { content(row) } }
        }
        UiMode.Coui -> CouiPreferenceGroup {
            rows.forEachIndexed { index, row ->
                if (index > 0) Divider()
                key(rowKey(row)) { content(row) }
            }
        }
    }
}

@Composable
private fun MountChoice(
    title: String,
    summary: String?,
    labels: List<String>,
    index: Int,
    enabled: Boolean,
    select: (Int) -> Unit,
) {
    MountGroup(listOf(title), { it }) {
        MountDropdown(title, summary, labels, index, enabled, select)
    }
}

@Composable
private fun MountDropdown(
    title: String,
    summary: String?,
    labels: List<String>,
    index: Int,
    enabled: Boolean,
    select: (Int) -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedDropdownItem(
            title = title, summary = summary, items = labels, selectedIndex = index,
            enabled = enabled, onItemSelected = select,
        )
        UiMode.Miuix -> GlassDropdownPreference(
            title = title, summary = summary, items = labels, selectedIndex = index,
            backdrop = LocalPageBackdrop.current, enabled = enabled, onSelectedIndexChange = select,
        )
        UiMode.Coui -> CouiPreferenceChoice(
            title = title, summary = summary, items = labels, selectedIndex = index,
            enabled = enabled, onItemSelected = select,
        )
    }
}
