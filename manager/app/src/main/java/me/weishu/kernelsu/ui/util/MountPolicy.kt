package me.weishu.kernelsu.ui.util

import org.json.JSONObject

internal data class MountRow(val id: String, val name: String, val mode: String, val enabled: Boolean = true)
internal data class MountPolicy(
    val mode: String,
    val external: String?,
    val modules: List<MountRow>,
    val report: MountReport? = null,
) {
    val requiredModules: Int
        get() = when {
            external != null || mode == "external" -> modules.count { it.enabled }
            mode == "off" -> 0
            else -> modules.count { it.enabled && it.mode != "off" }
        }
}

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

internal fun readMountPolicy(): MountPolicy {
    val result = getRootShell().newJob()
        .add("${getKsuDaemonPath()} module mount-config").to(ArrayList<String>(), null).exec()
    check(result.isSuccess)
    val json = JSONObject(result.out.joinToString("\n"))
    val rows = json.getJSONArray("modules")
    val modules = List(rows.length()) {
        val item = rows.getJSONObject(it)
        MountRow(item.getString("id"), item.getString("name"), item.getString("mode"), item.optBoolean("enabled", true))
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
