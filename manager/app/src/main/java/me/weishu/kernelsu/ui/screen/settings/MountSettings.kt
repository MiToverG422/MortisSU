package me.weishu.kernelsu.ui.screen.settings

import android.widget.Toast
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
import me.weishu.kernelsu.ui.util.execKsud
import me.weishu.kernelsu.ui.util.getKsuDaemonPath
import me.weishu.kernelsu.ui.util.getRootShell
import me.weishu.kernelsu.ui.util.shellQuote
import org.json.JSONObject

internal data class MountRow(val id: String, val name: String, val mode: String)
internal data class MountPolicy(
    val mode: String,
    val external: String?,
    val modules: List<MountRow>,
    val report: MountReport? = null,
)

internal data class MountReport(
    val state: String,
    val detail: String = "",
    val overlay: List<String> = emptyList(),
    val magic: List<String> = emptyList(),
    val fallback: List<String> = emptyList(),
)

private fun JSONObject.partitions(key: String): List<String> {
    val paths = optJSONArray(key) ?: return emptyList()
    return List(paths.length()) { "/" + paths.getString(it) }
}

private fun readPolicy(): MountPolicy {
    val result = getRootShell().newJob()
        .add("${getKsuDaemonPath()} module mount-config").to(ArrayList<String>(), null).exec()
    check(result.isSuccess)
    val json = JSONObject(result.out.joinToString("\n"))
    val rows = json.getJSONArray("modules")
    val modules = List(rows.length()) {
        val item = rows.getJSONObject(it)
        MountRow(item.getString("id"), item.getString("name"), item.getString("mode"))
    }
    val report = json.optJSONObject("report")?.let {
        MountReport(
            state = it.getString("state"),
            detail = it.optString("error", it.optString("owner")),
            overlay = it.partitions("ofs"),
            magic = it.partitions("mm"),
            fallback = it.partitions("fallback"),
        )
    }
    val external = json.optString("external").takeUnless { json.isNull("external") }
    return MountPolicy(json.getString("mode"), external, modules, report)
}

@Composable
private fun mountSummary(report: MountReport?): String {
    val lines = mutableListOf<String>()
    when (report?.state) {
        "off" -> lines.add(stringResource(R.string.mount_off))
        "empty" -> lines.add(stringResource(R.string.mount_empty))
        "external" -> lines.add(stringResource(R.string.mount_owner, report.detail))
        "failed" -> lines.add(stringResource(R.string.mount_failure, report.detail))
        "mounted" -> {
            if (report.overlay.isNotEmpty()) lines.add("OverlayFS · " + report.overlay.joinToString())
            if (report.magic.isNotEmpty()) lines.add("Magic Mount · " + report.magic.joinToString())
            if (report.fallback.isNotEmpty()) lines.add(stringResource(R.string.mount_fallback, report.fallback.joinToString()))
        }
        else -> lines.add(stringResource(R.string.mount_unknown))
    }
    return stringResource(R.string.mount_this_boot, lines.joinToString("\n"))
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
        val loaded = withContext(Dispatchers.IO) { runCatching { readPolicy() } }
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
    val current = mountSummary(policy.report)
    if (policy.external != null) {
        MountChoice(title, current + "\n" + stringResource(R.string.mount_external), listOf(policy.external), 0, false) {}
        return
    }
    val modes = listOf("hybrid", "ofs", "mm", "off")
    val names = listOf(stringResource(R.string.mount_hybrid), "OverlayFS", "Magic Mount", stringResource(R.string.mount_off))
    val hint = if (policy.mode == "hybrid") R.string.mount_summary else R.string.reboot_to_apply
    MountChoice(title, current + "\n" + stringResource(hint), names, modes.indexOf(policy.mode).coerceAtLeast(0), !saving) {
        onChange(null, modes[it])
    }
    if (policy.mode == "off") return
    val perModule = listOf("inherit", "ofs", "mm", "off")
    val options = listOf(stringResource(R.string.mount_inherit)) + names.drop(1)
    policy.modules.forEach { row ->
        key(row.id) {
            MountChoice(row.name, row.id, options, perModule.indexOf(row.mode).coerceAtLeast(0), !saving) {
                onChange(row.id, perModule[it])
            }
        }
    }
}

@Composable
private fun MountChoice(
    title: String,
    summary: String,
    labels: List<String>,
    index: Int,
    enabled: Boolean,
    select: (Int) -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedColumn(Modifier.padding(horizontal = 16.dp).padding(bottom = 13.dp)) {
            item {
                SegmentedDropdownItem(title = title, summary = summary, items = labels, selectedIndex = index,
                    enabled = enabled, onItemSelected = select)
            }
        }
        UiMode.Miuix -> Card(Modifier.padding(top = 12.dp).fillMaxWidth()) {
            GlassDropdownPreference(title = title, summary = summary, items = labels, selectedIndex = index,
                backdrop = LocalPageBackdrop.current, enabled = enabled, onSelectedIndexChange = select)
        }
        UiMode.Coui -> CouiPreferenceGroup {
            CouiPreferenceChoice(title = title, summary = summary, items = labels, selectedIndex = index,
                enabled = enabled, onItemSelected = select)
        }
    }
}
