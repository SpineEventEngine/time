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

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import io.spine.tools.gradle.lib.spineExtension
import io.spine.tools.meta.MavenArtifact
import org.gradle.api.Project
import org.gradle.api.artifacts.ExternalDependency
import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`TimeGradlePlugin` should")
internal class TimeGradlePluginSpec {

    @Test
    fun `be applied to a project by its ID`() {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply("io.spine.time")

        project.plugins.hasPlugin("io.spine.time").shouldBeTrue()
        project.plugins.hasPlugin(TimeGradlePlugin::class.java).shouldBeTrue()
    }

    @Test
    fun `keep the version constraint of a library declared in another configuration`() {
        val runtime = TimeLibrary.runtime
        val project = buildProject(
            declare = {
                val declared = dependencies.create("${runtime.group}:${runtime.name}")
                (declared as ExternalDependency).version {
                    it.strictly("[2.0, 3.0[")
                    it.prefer("2.0.0")
                    it.reject("2.0.1", "2.0.2")
                }
                dependencies.add("compileOnly", declared)
            }
        ) { }

        val added = project.configurations.getByName("implementation").dependencies
            .single { it.name == runtime.name } as ExternalDependency
        with(added.versionConstraint) {
            strictVersion shouldBe "[2.0, 3.0["
            preferredVersion shouldBe "2.0.0"
            rejectedVersions shouldBe listOf("2.0.1", "2.0.2")
        }
    }

    @Nested
    inner class `When 'useJavaExtensions' is` {

        @Test
        fun `true, adds implementation dependency on 'spine-time-java'`() {
            val project = buildProject { useJavaExtensions.set(true) }
            project.hasDependency(TimeLibrary.javaExtensions).shouldBeTrue()
        }

        @Test
        fun `false by default, adds no implementation dependency on 'spine-time-java'`() {
            val project = buildProject { }
            project.hasDependency(TimeLibrary.javaExtensions).shouldBeFalse()
        }
    }

    @Nested
    inner class `When 'useKotlinExtensions' is` {

        @Test
        fun `true, adds implementation dependency on 'spine-time-kotlin'`() {
            val project = buildProject { useKotlinExtensions.set(true) }
            project.hasDependency(TimeLibrary.kotlinExtensions).shouldBeTrue()
        }

        @Test
        fun `false by default, adds no implementation dependency on 'spine-time-kotlin'`() {
            val project = buildProject { }
            project.hasDependency(TimeLibrary.kotlinExtensions).shouldBeFalse()
        }
    }

    @Nested
    inner class `When 'useTestLib' is` {

        private val testImplementation = "testImplementation"

        @Test
        fun `true, adds testImplementation dependency on 'time-testlib'`() {
            val project = buildProject { useTestLib.set(true) }
            project.hasDependency(TimeLibrary.testLib, testImplementation).shouldBeTrue()
        }

        @Test
        fun `false by default, adds no testImplementation dependency on 'time-testlib'`() {
            val project = buildProject { }
            project.hasDependency(TimeLibrary.testLib, testImplementation).shouldBeFalse()
        }

        @Test
        fun `true, adds no dependency on 'time-testlib' if 'addLibraries' is 'false'`() {
            val project = buildProject {
                addLibraries.set(false)
                useTestLib.set(true)
            }
            project.hasDependency(TimeLibrary.testLib, testImplementation).shouldBeFalse()
        }

        @Test
        fun `true, adds 'time-testlib' with the declared version of 'spine-time'`() {
            val runtime = TimeLibrary.runtime
            val declared = "2.0.0"
            val project = buildProject(
                declare = {
                    dependencies.add(
                        "implementation", "${runtime.group}:${runtime.name}:$declared"
                    )
                }
            ) { useTestLib.set(true) }

            val testLib = project.configurations.getByName(testImplementation).dependencies
                .single { it.name == TimeLibrary.testLib.name }
            testLib.version shouldBe declared
        }
    }
}

/**
 * Creates a synthetic Gradle project with the `java` and [TimeGradlePlugin] plugins applied,
 * then evaluates it so that all `afterEvaluate` callbacks — including optional-dependency
 * resolution — are executed.
 */
private fun buildProject(
    declare: Project.() -> Unit = {},
    configure: TimeGradleExtension.() -> Unit
): Project {
    val project = ProjectBuilder.builder().build()
    project.plugins.apply("java")
    project.plugins.apply(TimeGradlePlugin::class.java)
    project.declare()
    project.spineExtension<TimeGradleExtension>().configure()
    @Suppress("UnstableApiUsage")
    (project as ProjectInternal).evaluate()
    return project
}

private fun Project.hasDependency(
    artifact: MavenArtifact,
    configuration: String = "implementation"
): Boolean =
    configurations.getByName(configuration).dependencies.any {
        it.group == artifact.group && it.name == artifact.name
    }
