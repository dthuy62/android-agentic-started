package com.example.agenticstarter.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchitectureTest {
    // Derived from this file's own package so it survives the package rename done by mobile-app-config.
    private val root = ArchitectureTest::class.java.packageName.removeSuffix(".architecture")
    private val sharedUiPackages = setOf("theme", "error")

    @Test
    fun `ui layer should not import from data layer`() {
        filesIn("ui").assertFalse { file -> file.imports.any { it.name.startsWith("$root.data.") } }
    }

    @Test
    fun `domain layer should not import Android framework types`() {
        filesIn("domain").assertFalse { file ->
            file.imports.any { import ->
                import.name.startsWith("android.") ||
                    import.name.startsWith("androidx.room.") ||
                    import.name.startsWith("androidx.room3.") ||
                    import.name.startsWith("androidx.datastore.")
            }
        }
    }

    @Test
    fun `ui features should not import from each other`() {
        val features = uiFeatures()
        assertTrue("No ui features found; is the package layout still ui/<feature>?", features.isNotEmpty())

        features.forEach { feature ->
            val others = features - feature
            filesIn("ui.$feature").assertFalse { file ->
                file.imports.any { import -> others.any { import.name.startsWith("$root.ui.$it.") } }
            }
        }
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

    @Test
    fun `every UserDataStore is bound into the set SessionManager clears`() {
        // SessionManager clears only the stores bound into its set; one that is not bound keeps a user's data.
        val stores = Konsist.scopeFromProduction().classes()
            .filter { cls -> cls.parents().any { it.name == "UserDataStore" } }
            .map { it.name }
        assertTrue("No UserDataStore found; did it move?", stores.isNotEmpty())
        val bound = Konsist.scopeFromProduction().functions()
            .filter { it.hasAnnotationWithName("IntoSet") && it.returnType?.name == "UserDataStore" }
            .flatMap { fn -> fn.parameters.map { it.type.name } }
            .toSet()
        assertEquals("Bind these with @Binds @IntoSet", emptyList<String>(), stores.filterNot { it in bound })
    }

    @Test
    fun `repositories hold user data, so they never run work in the app scope`() {
        filesIn("data.repository").assertFalse { file -> file.imports.any { it.name.endsWith(".ApplicationScope") } }
    }

    private fun filesIn(subPackage: String): List<KoFileDeclaration> {
        val files = Konsist.scopeFromPackage("$root.$subPackage..").files
        assertTrue("No files found in $root.$subPackage; did the package move?", files.isNotEmpty())
        return files
    }

    private fun uiFeatures(): Set<String> = filesIn("ui")
        .mapNotNull { it.packagee?.name }
        .filter { it.startsWith("$root.ui.") }
        .map { it.removePrefix("$root.ui.").substringBefore('.') }
        .filterNot { it in sharedUiPackages }
        .toSet()
}
