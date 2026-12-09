plugins {
    java
}

// Build metadata (PremiumVanish version, patched targets) comes from
// tools/scripts/build-info.sh — this file only orchestrates. providers.exec
// runs the script at configuration time; a non-zero exit fails the build.
fun scriptOutput(vararg args: String): String =
    providers.exec {
        commandLine(listOf("bash", file("tools/scripts/build-info.sh").absolutePath, *args))
    }.standardOutput.asText.get().trim()

val detectedVersion = scriptOutput("version")
version = detectedVersion
val originalJar = file("libs/premiumvanish/PremiumVanish-$detectedVersion.jar")
require(originalJar.exists()) { "PremiumVanish jar not found: ${originalJar.absolutePath} (build-info.sh validated exactly one jar in libs/premiumvanish/)" }
val patchedJarName = "PremiumVanish-${detectedVersion}-folia-patched.jar"

val extractDir = layout.buildDirectory.dir("extracted")
val patchedClassesDir = layout.buildDirectory.dir("classes/java/main")

// ─── Dependencies ───
// Public libraries come from Maven (Gradle resolves transitives).
// Local jars:
//   - libs/premiumvanish/PremiumVanish-<VER>.jar (auto-detected above)
repositories {
    mavenCentral()
    maven("https://maven.canvasmc.io/releases")
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.essentialsx.net/releases/") // EssentialsX API (compile-only)
}

dependencies {
    // Server API (Canvas — Folia fork; 26.1.2 line)
    compileOnly(libs.canvas.api)
    compileOnly(libs.bungeecord.chat)
    compileOnly(libs.jetbrains.annotations)
    compileOnly(libs.guava)

    // Decompiled sources may retain Lombok annotations.
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    // Hook APIs referenced by patched core classes (PlaceholderMgr,
    // EssentialsHook, PremiumVanish main). Runtime providers are the
    // respective plugins themselves when installed.
    compileOnly(files("libs/vault/VaultAPI.jar")) // vendored: no Maven artifact (JitPack build of MilkBowl/VaultAPI 1.7.1)
    compileOnly(libs.essentialsx) { isTransitive = false } // API classes only; transitives (paper-api) conflict with canvas-api capability
    // MVdW PlaceholderAPI stub (compile-only, never packaged — see tools/stub-src)
    compileOnly(files("libs/stubs/mvdw-placeholderapi-stub.jar"))

    // PacketEvents API (compile-only, vendored official 2.14.0 jar matching
    // the server runtime; never packaged — runtime provider is the
    // PacketEvents plugin itself)
    compileOnly(files("libs/packetevents/packetevents-spigot-2.14.0.jar"))

    // Original PremiumVanish jar (local, proprietary — internal classes we reference)
    compileOnly(files(originalJar))
}

// Target source paths touched by patches (from build-info.sh)
val patchedFiles = scriptOutput("patched-files").lines().filter { it.isNotBlank() }

// Removed classes — original-jar copies excluded from Layer 1 entirely (feature removed)
val removedFiles = scriptOutput("removed-files").lines().filter { it.isNotBlank() }

// Resource override paths (Layer 3) — excluded from Layer 1 so overrides actually win
val resourceOverrides = scriptOutput("resource-overrides").lines().filter { it.isNotBlank() }.toSet()

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))

    sourceSets.main {
        java {
            srcDir("work/patched")
            patchedFiles.forEach { include(it) }
        }
    }
}

// ─── Compile Java ───
tasks.named<JavaCompile>("compileJava") {
    options.encoding = "UTF-8"
    inputs.files(fileTree("patches"))
}

// ─── Extract original JAR ───
val extractOriginalJar = tasks.register<Copy>("extractOriginalJar") {
    from(zipTree(originalJar))
    into(extractDir)
}

// ─── Standard Jar Task (Patched) ───
tasks.named<Jar>("jar") {
    dependsOn(extractOriginalJar)
    inputs.dir("patches")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    archiveFileName.set(patchedJarName)

    // Layer 1: Original JAR minus patched/removed classes
    from(extractDir) {
        resourceOverrides.forEach { exclude(it) }
        (patchedFiles + removedFiles).forEach {
            val classPath = it.replace(".java", ".class")
            exclude(classPath)
            exclude(classPath.replace(".class", "\$*.class"))
        }
    }

    // Layer 2: Patched classes (compiled versions override originals)
    from(patchedClassesDir)

    // Layer 3: Resource overrides (only if resources/ exists)
    from("resources")
}
