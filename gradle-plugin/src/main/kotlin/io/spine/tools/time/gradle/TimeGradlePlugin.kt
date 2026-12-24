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

import io.spine.tools.compiler.gradle.api.addUserClasspathDependency
import io.spine.tools.gradle.DslSpec
import io.spine.tools.gradle.lib.LibraryPlugin
import io.spine.tools.gradle.lib.spineExtension
import org.gradle.api.Project

/**
 * Gradle plugin that configures the Spine Time library in a project.
 *
 * When applied, the plugin:
 *  1. Adds `io.spine:spine-time` as an `implementation` dependency.
 *  2. Adds `io.spine:spine-time-java` if [TimeGradleExtension.useJavaExtensions] is `true`.
 *  3. Adds `io.spine:spine-time-kotlin` if [TimeGradleExtension.useKotlinExtensions] is `true`.
 *  4. Adds `io.spine.tools:time-testlib` as a `testImplementation` dependency
 *     if [TimeGradleExtension.useTestLib] is `true`.
 *
 * **Prerequisite:** a JVM language plugin (e.g. `java`, `java-library`, or `kotlin("jvm")`)
 * must be applied to the target project before this plugin, so that the `implementation`
 * and `testImplementation` configurations exist at the time the plugin runs.
 */
public class TimeGradlePlugin : LibraryPlugin<TimeGradleExtension>(
    DslSpec(TimeGradleExtension.NAME, TimeGradleExtension::class)
) {

    override fun apply(project: Project) {
        super.apply(project)
        project.configureTime()
        project.passValidationToCompiler()
    }
}

private fun Project.configureTime() {
    addDependency(TimeLibrary.runtime.coordinates)
    afterEvaluate {
        if (timeExtension.useJavaExtensions.get()) {
            addDependency(TimeLibrary.javaExtensions.coordinates)
        }
        if (timeExtension.useKotlinExtensions.get()) {
            addDependency(TimeLibrary.kotlinExtensions.coordinates)
        }
        if (timeExtension.useTestLib.get()) {
            addDependency(TimeLibrary.testLib.coordinates, "testImplementation")
        }
    }
}

private fun Project.passValidationToCompiler() {
    pluginManager.withPlugin(TimeValidation.validationPluginId) {
        addUserClasspathDependency(TimeValidation.artifact)
    }
}

private val Project.timeExtension: TimeGradleExtension
    get() = spineExtension<TimeGradleExtension>()

private fun Project.addDependency(coordinates: String, configuration: String = "implementation") {
    val config = configurations.findByName(configuration)
        ?: error(
            "Configuration '$configuration' not found in project '$path'. " + when (configuration) {
                "testImplementation" ->
                    "Ensure a test source set is present, or set `useTestLib = false`."
                else ->
                    "Apply a JVM language plugin before 'io.spine.time'."
            }
        )
    config.dependencies.add(dependencies.create(coordinates))
}
