/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

package io.spine.tools.time.gradle

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.spine.tools.meta.MavenArtifact
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.gradle.testkit.runner.GradleRunner
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element

/**
 * Runs real builds and checks the Time libraries in the POM files they generate.
 *
 * The builds do not resolve the libraries, so the declared versions may not exist.
 */
@DisplayName("With `TimeGradlePlugin`, a published POM should")
internal class PublishedPomIgTest {

    @TempDir
    lateinit var projectDir: File

    private val runtime = TimeLibrary.runtime
    private val javaExtensions = TimeLibrary.javaExtensions

    @Test
    fun `have the version recorded in the plugin, if the project does not declare the library`() {
        val pom = generatePom("")

        pom.entriesOf(runtime) shouldContainExactly
                listOf(PomEntry(runtime.version, "runtime"))
        pom.entriesOf(javaExtensions).shouldBeEmpty()
    }

    @Nested
    inner class `have the version declared in` {

        @Test
        fun `'implementation' after the plugin is applied`() {
            val pom = generatePom("""
                dependencies {
                    implementation("${runtime.declared()}")
                }
                """)
            pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(DECLARED, "runtime"))
        }

        @Test
        fun `'implementation' before the plugin is applied`() {
            val pom = generatePom(
                beforePlugin = """
                dependencies {
                    implementation("${runtime.declared()}")
                }
                """,
                afterPlugin = ""
            )
            pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(DECLARED, "runtime"))
        }

        @Test
        fun `'api', keeping the scope`() {
            val pom = generatePom("""
                dependencies {
                    api("${runtime.declared()}")
                }
                """)
            pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(DECLARED, "compile"))
        }

        @Test
        fun `a configuration not extended by 'implementation'`() {
            val pom = generatePom("""
                dependencies {
                    testImplementation("${runtime.declared()}")
                }
                """)
            pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(DECLARED, "runtime"))
        }

        @Test
        fun `'implementation', if other configurations declare other versions`() {
            val pom = generatePom("""
                dependencies {
                    compileOnly("${runtime.declared("1.0.0")}")
                    implementation("${runtime.declared()}")
                    testImplementation("${runtime.declared("3.0.0")}")
                }
                """)
            pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(DECLARED, "runtime"))
        }

        @Test
        fun `the source set of 'implementation', if other source sets declare other versions`() {
            // The name of the added source set precedes `main` alphabetically.
            val pom = generatePom("""
                sourceSets.create("additional")
                dependencies {
                    "additionalImplementation"("${runtime.declared("1.0.0")}")
                    compileOnly("${runtime.declared()}")
                }
                """)
            pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(DECLARED, "runtime"))
        }

        @Test
        fun `another configuration as a strict version`() {
            val pom = generatePom("""
                dependencies {
                    compileOnly("${runtime.group}:${runtime.name}") {
                        version { strictly("$DECLARED") }
                    }
                }
                """)
            pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(DECLARED, "runtime"))
        }

        @Test
        fun `the project for an optional module`() {
            val pom = generatePom("""
                spine {
                    time {
                        useJavaExtensions.set(true)
                    }
                }
                dependencies {
                    implementation("${javaExtensions.declared()}")
                }
                """)
            pom.entriesOf(javaExtensions) shouldContainExactly
                    listOf(PomEntry(DECLARED, "runtime"))
            pom.entriesOf(runtime) shouldContainExactly
                    listOf(PomEntry(runtime.version, "runtime"))
        }
    }

    @Nested
    inner class `have an undeclared optional module with the version of 'spine-time'` {

        @Test
        fun `declared in 'implementation'`() {
            val pom = generatePom("""
                $enableExtensions
                dependencies {
                    compileOnly("${runtime.declared("1.0.0")}")
                    implementation("${runtime.declared()}")
                }
                """)
            pom.shouldHaveExtensions(DECLARED)
        }

        @Test
        fun `declared in another configuration`() {
            val pom = generatePom("""
                $enableExtensions
                dependencies {
                    compileOnly("${runtime.declared()}")
                }
                """)
            pom.shouldHaveExtensions(DECLARED)
        }

        @Test
        fun `recorded in the plugin, if the project does not declare it`() {
            val pom = generatePom(enableExtensions)
            pom.shouldHaveExtensions(runtime.version)
        }

        private val enableExtensions =
            "spine { time { useJavaExtensions.set(true); useKotlinExtensions.set(true) } }"

        private fun File.shouldHaveExtensions(version: String) {
            val expected = listOf(PomEntry(version, "runtime"))
            entriesOf(runtime) shouldContainExactly expected
            entriesOf(javaExtensions) shouldContainExactly expected
            entriesOf(TimeLibrary.kotlinExtensions) shouldContainExactly expected
        }
    }

    @Nested
    inner class `if the library is declared without a version` {

        private val versionless = "${runtime.group}:${runtime.name}"

        @Test
        fun `leave the version to the BOM`() {
            val pom = generatePom("""
                dependencies {
                    implementation(platform("com.example:bom:1.0.0"))
                    implementation("$versionless")
                }
                """)
            pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(null, "runtime"))
        }

        @Test
        fun `have the recorded version, if 'implementation' does not have the declaration`() {
            val pom = generatePom("""
                dependencies {
                    testImplementation(platform("com.example:bom:1.0.0"))
                    testImplementation("$versionless")
                }
                """)
            pom.entriesOf(runtime) shouldContainExactly
                    listOf(PomEntry(runtime.version, "runtime"))
        }
    }

    @Nested
    inner class `if 'addLibraries' is 'false'` {

        @Test
        fun `have no Time libraries, even if they are enabled by other flags`() {
            val pom = generatePom("""
                spine {
                    time {
                        addLibraries.set(false)
                        useJavaExtensions.set(true)
                        useKotlinExtensions.set(true)
                    }
                }
                """)
            pom.entriesOf(runtime).shouldBeEmpty()
            pom.entriesOf(javaExtensions).shouldBeEmpty()
            pom.entriesOf(TimeLibrary.kotlinExtensions).shouldBeEmpty()
        }

        @Test
        fun `keep the library declared by the project`() {
            val pom = generatePom("""
                spine {
                    time {
                        addLibraries.set(false)
                    }
                }
                dependencies {
                    implementation("${runtime.declared()}")
                }
                """)
            pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(DECLARED, "runtime"))
        }
    }

    @Test
    fun `ignore the version used only by a build tool`() {
        val pom = generatePom("""
            val generator by configurations.creating
            dependencies {
                generator("${runtime.declared()}")
            }
            """)
        pom.entriesOf(runtime) shouldContainExactly
                listOf(PomEntry(runtime.version, "runtime"))
    }

    /**
     * Generates the POM of a project with the given fragments of the build script placed
     * before and after the plugin is applied.
     */
    private fun generatePom(afterPlugin: String, beforePlugin: String = ""): File {
        projectDir.resolve("settings.gradle.kts").writeText(
            """rootProject.name = "sample""""
        )
        projectDir.resolve("build.gradle.kts").writeText(
            buildScript(beforePlugin.trimIndent(), afterPlugin.trimIndent())
        )
        GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("generatePomFileForMavenPublication", "--stacktrace")
            .build()
        return projectDir.resolve("build/publications/maven/pom-default.xml")
    }
}

/**
 * The version that differs from the one recorded in the plugin.
 */
private const val DECLARED = "2.0.0"

private fun MavenArtifact.declared(version: String = DECLARED): String = "$group:$name:$version"

/**
 * Composes the build script.
 *
 * The plugin is applied in the `plugins` block, unless there is a fragment to put before it.
 */
private fun buildScript(beforePlugin: String, afterPlugin: String): String {
    val applyLater = beforePlugin.isNotEmpty()
    return """
    |plugins {
    |    `java-library`
    |    `maven-publish`
    |    id("io.spine.time")${if (applyLater) " apply false" else ""}
    |}
    |group = "com.example"
    |version = "1.0.0"
    |
    |$beforePlugin
    |
    |${if (applyLater) "apply(plugin = \"io.spine.time\")" else ""}
    |
    |$afterPlugin
    |
    |publishing {
    |    publications {
    |        create<MavenPublication>("maven") {
    |            from(components["java"])
    |        }
    |    }
    |}
    """.trimMargin()
}

/**
 * The version and the scope of a dependency listed in a POM.
 */
private data class PomEntry(val version: String?, val scope: String?)

/**
 * Obtains all the entries for the given [artifact] in the dependencies of this POM file.
 */
private fun File.entriesOf(artifact: MavenArtifact): List<PomEntry> {
    val project = DocumentBuilderFactory.newInstance()
        .newDocumentBuilder()
        .parse(this)
        .documentElement
    return project.children("dependencies")
        .flatMap { it.children("dependency") }
        .filter { it.text("groupId") == artifact.group && it.text("artifactId") == artifact.name }
        .map { PomEntry(it.text("version"), it.text("scope")) }
}

private fun Element.children(tag: String): List<Element> =
    (0 until childNodes.length)
        .map { childNodes.item(it) }
        .filterIsInstance<Element>()
        .filter { it.tagName == tag }

private fun Element.text(tag: String): String? = children(tag).firstOrNull()?.textContent
