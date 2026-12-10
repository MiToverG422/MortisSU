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
val releaseTag = gitOutput("tag", "--list", "v[0-9]*", "--points-at", "HEAD", "--sort=-version:refname")
    .lineSequence().firstOrNull().orEmpty()
extra["managerVersionCode"] = managerVersionCode
extra["managerVersionName"] = releaseTag.ifEmpty { managerVersionCode.toString() }

fun gitOutput(vararg args: String): String = providers.exec {
    workingDir(rootDir)
    commandLine("git", *args)
}.standardOutput.asText.get().trim()
