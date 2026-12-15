package com.example.agenticstarter.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.verify.assertFalse
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Rules the module graph cannot express. Pure Kotlin modules (core:model, common, domain) already reject Android
 * types at compile time, and a module can only import what its build file depends on; these tests guard what a
 * single new dependency line in a build file would otherwise let through.
 */
class ArchitectureTest {
    // Derived from this file's own package so it survives the package rename done by mobile-app-config.
    private val root = ArchitectureTest::class.java.packageName.removeSuffix(".architecture")
    private val dataPackages = listOf("core.data", "core.database", "core.datastore", "core.network")

    @Test
    fun `features never import the data layer`() {
        filesIn("feature").assertFalse { file ->
            file.imports.any { import -> dataPackages.any { import.name.startsWith("$root.$it.") } }
        }
    }

    @Test
    fun `features reach each other only through api modules`() {
        val features = features()
        features.forEach { feature ->
            filesIn("feature.$feature").assertFalse { file ->
                file.imports.any { import ->
                    (features - feature).any { import.name.startsWith("$root.feature.$it.impl.") }
                }
            }
        }
    }

    @Test
    fun `no feature build file depends on another feature impl`() {
        val builds = File(projectRoot, "feature").walkTopDown().filter { it.name == "build.gradle.kts" }.toList()
        assertTrue("No feature build files found", builds.isNotEmpty())
        val featureImpl = Regex("""projects\.feature\.(\w+)\.impl""")
        val offenders = builds.filter { build ->
            val own = build.parentFile.parentFile.name
            featureImpl.findAll(build.readText()).any { it.groupValues[1] != own }
        }
        assertEquals("Depend on the other feature's api module instead", emptyList<File>(), offenders)
    }

    @Test
    fun `app code should read time from an injected Clock`() {
        Konsist.scopeFromProduction().files.assertFalse { file -> "System.currentTimeMillis()" in file.text }
    }

    @Test
    fun `only ErrorHandler catches exceptions`() {
        // try/catch, Flow.catch, stdlib runCatching and Either.catch; `errors.runCatching` (ErrorHandler) is the way.
        val catching = Regex("""\bcatch\s*[({]|(?<!\.)\brunCatching\s*\{|Either\.catch""")
        Konsist.scopeFromProduction().files
            .filterNot { it.name == "ErrorHandler" }
            .assertFalse { file -> catching.containsMatchIn(file.text) }
    }

    private val projectRoot: File =
        generateSequence(File(checkNotNull(System.getProperty("user.dir"))).absoluteFile) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }

    private fun features(): Set<String> = filesIn("feature")
        .mapNotNull { it.packagee?.name?.removePrefix("$root.feature.")?.substringBefore('.') }
        .toSet()
        .also { assertTrue("Expected at least two features to compare", it.size >= 2) }

    private fun filesIn(subPackage: String): List<KoFileDeclaration> {
        val files = Konsist.scopeFromProduction().files.filter {
            it.packagee?.name?.startsWith("$root.$subPackage.") == true
        }
        assertTrue("No files found in $root.$subPackage; did the package move?", files.isNotEmpty())
        return files
    }
}
