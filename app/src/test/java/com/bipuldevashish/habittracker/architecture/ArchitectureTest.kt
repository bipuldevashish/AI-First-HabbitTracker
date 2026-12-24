package com.bipuldevashish.habittracker.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Enforces the dependency rules of the android-module-structure skill on packages inside :app. */
class ArchitectureTest {
    private val files = Konsist.scopeFromProduction().files

    @Test
    fun `domain does not depend on Android or other frameworks`() {
        val frameworks = listOf("android.", "androidx.", "io.ktor.", "org.koin.")
        assertNoImports(layer("domain")) { _, import -> frameworks.any(import::startsWith) }
    }

    @Test
    fun `domain does not depend on data or presentation`() {
        assertNoImports(layer("domain")) { _, import -> import.isLayer("data") || import.isLayer("presentation") }
    }

    @Test
    fun `presentation does not depend on data`() {
        assertNoImports(layer("presentation")) { _, import -> import.isLayer("data") }
    }

    @Test
    fun `data does not depend on presentation`() {
        assertNoImports(layer("data")) { _, import -> import.isLayer("presentation") }
    }

    @Test
    fun `features do not depend on each other`() {
        assertNoImports(files.filter { feature(it.packageName) != null }) { file, import ->
            feature(import) != null && feature(import) != feature(file.packageName)
        }
    }

    @Test
    fun `core does not depend on features`() {
        assertNoImports(files.filter { it.packageName.startsWith("$ROOT.core.") }) { _, import ->
            feature(import) != null
        }
    }

    private val KoFileDeclaration.packageName get() = packagee?.name.orEmpty()

    private fun layer(name: String) = files.filter { it.packageName.isLayer(name) }

    private fun String.isLayer(name: String) = startsWith("$ROOT.") && name in removePrefix("$ROOT.").split(".")

    private fun feature(name: String): String? {
        val prefix = "$ROOT.feature."
        return if (name.startsWith(prefix)) name.removePrefix(prefix).substringBefore(".") else null
    }

    private fun assertNoImports(files: List<KoFileDeclaration>, forbidden: (KoFileDeclaration, String) -> Boolean) {
        val violations = files.flatMap { file ->
            file.imports.filter { forbidden(file, it.name) }.map { "${file.projectPath} imports ${it.name}" }
        }
        assertTrue(violations.isEmpty(), violations.joinToString("; "))
    }

    private companion object {
        const val ROOT = "com.bipuldevashish.habittracker"
    }
}
