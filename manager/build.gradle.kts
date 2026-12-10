plugins {
    alias(libs.plugins.agp.app) apply false
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.compose.compiler) apply false
}

extra["androidMinSdkVersion"] = 29
extra["androidTargetSdkVersion"] = 37
extra["androidCompileSdkVersion"] = 37
extra["androidCompileSdkVersionMinor"] = 2
extra["androidBuildToolsVersion"] = "37.0.0"
extra["androidCompileNdkVersion"] = libs.versions.ndk.get()
extra["androidSourceCompatibility"] = JavaVersion.VERSION_21
extra["androidTargetCompatibility"] = JavaVersion.VERSION_21

val managerVersionCode = 30000 + gitOutput("rev-list", "--count", "HEAD").toInt()
extra["managerVersionCode"] = managerVersionCode
extra["managerVersionName"] = getManagerVersionName()

fun getManagerVersionName(): String {
    val described = gitOutput("describe", "--tags", "--match", "v[0-9]*", "--always")
    if (described.startsWith("v")) return described

    // Fork checkouts do not inherit KowSU's tags. Use the upstream tag commit
    // already in the shared history to keep the same format without fetching.
    val upstreamTag = "v3.3.0"
    val upstreamTagCommit = "932014ab5b2c9b74a3d11e2ec4d17dd10fc9442e"
    val tagInHistory = providers.exec {
        workingDir(rootDir)
        commandLine("git", "merge-base", "--is-ancestor", upstreamTagCommit, "HEAD")
        isIgnoreExitValue = true
    }.result.get().exitValue == 0
    if (!tagInHistory) return described

    val distance = gitOutput("rev-list", "--count", "$upstreamTagCommit..HEAD")
    return if (distance == "0") upstreamTag else "$upstreamTag-$distance-g$described"
}

fun gitOutput(vararg args: String): String = providers.exec {
    workingDir(rootDir)
    commandLine("git", *args)
}.standardOutput.asText.get().trim()
