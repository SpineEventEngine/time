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
import io.spine.tools.meta.MavenArtifact
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.Dependency
import org.gradle.api.tasks.SourceSetContainer

/**
 * Gradle plugin that configures the Spine Time library in a project.
 *
 * When the project is evaluated, the plugin:
 *  1. Adds `io.spine:spine-time` as an `implementation` dependency.
 *  2. Adds `io.spine:spine-time-java` if [TimeGradleExtension.useJavaExtensions] is `true`.
 *  3. Adds `io.spine:spine-time-kotlin` if [TimeGradleExtension.useKotlinExtensions] is `true`.
 *  4. Adds `io.spine.tools:time-testlib` as a `testImplementation` dependency
 *     if [TimeGradleExtension.useTestLib] is `true`.
 *
 * If [TimeGradleExtension.addLibraries] is `false`, the plugin adds none of these libraries.
 *
 * ### Versions of the added libraries
 *
 * If the project declares one of these libraries, the plugin respects the declaration,
 * no matter if it is made before or after the plugin is applied:
 *  - A library declared in the target configuration, or in a configuration it extends
 *    (e.g. `api` for `implementation`), is not added again. The declaration may have no version,
 *    if a BOM provides it.
 *  - A library declared only in another configuration of a source set (e.g. `compileOnly`) is
 *    added with the declared version. A declaration without a version is ignored in this case
 *    because the BOM may not be available to the target configuration.
 *
 * Otherwise, the plugin adds the version it was built with.
 *
 * Versions passed to `resolutionStrategy.force(...)` are not declarations. They do not affect
 * the dependencies added by the plugin, and do not get into the published POM.
 *
 * **Prerequisite:** a JVM language plugin (e.g. `java`, `java-library`, or `kotlin("jvm")`)
 * must be applied to the target project, so that the `implementation` and `testImplementation`
 * configurations exist when the project is evaluated.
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

/**
 * Adds the dependencies after the project is evaluated, so that the declarations made in
 * the `dependencies` block and the values set in [TimeGradleExtension] are taken into account.
 */
private fun Project.configureTime() {
    afterEvaluate {
        if (!timeExtension.addLibraries.get()) {
            return@afterEvaluate
        }
        addDependency(TimeLibrary.runtime)
        if (timeExtension.useJavaExtensions.get()) {
            addDependency(TimeLibrary.javaExtensions)
        }
        if (timeExtension.useKotlinExtensions.get()) {
            addDependency(TimeLibrary.kotlinExtensions)
        }
        if (timeExtension.useTestLib.get()) {
            addDependency(TimeLibrary.testLib, "testImplementation")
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

/**
 * Adds the given [artifact] to the [configuration], unless the configuration already has it.
 *
 * Prefers the version declared by the project to the version of the [artifact].
 */
private fun Project.addDependency(
    artifact: MavenArtifact,
    configuration: String = "implementation"
) {
    val config = configurations.findByName(configuration)
        ?: error(
            "Configuration '$configuration' not found in project '$path'. " + when (configuration) {
                "testImplementation" ->
                    "Ensure a test source set is present, or set `useTestLib = false`."
                else ->
                    "Apply a JVM language plugin along with 'io.spine.time'."
            }
        )
    if (config.allDependencies.any { it.isFor(artifact) }) {
        return
    }
    val coordinates = findDeclaredVersion(artifact)
        ?.let { version -> "${artifact.group}:${artifact.name}:$version" }
        ?: artifact.coordinates
    config.dependencies.add(dependencies.create(coordinates))
}

/**
 * Finds the version of the [artifact] declared in the configurations of the source sets.
 *
 * Other configurations, such as the classpath of a code generator, are not searched because
 * they tell what the build tools use, and not what the project uses.
 */
private fun Project.findDeclaredVersion(artifact: MavenArtifact): String? =
    sourceSetConfigurations()
        .flatMap { it.dependencies }
        .filter { it.isFor(artifact) }
        .firstNotNullOfOrNull { dependency -> dependency.version?.ifEmpty { null } }

/**
 * Obtains the configurations that form the classpaths of the source sets of this project.
 */
private fun Project.sourceSetConfigurations(): Set<Configuration> {
    val sourceSets = extensions.findByType(SourceSetContainer::class.java) ?: return emptySet()
    return sourceSets
        .flatMap {
            listOf(it.compileClasspathConfigurationName, it.runtimeClasspathConfigurationName)
        }
        .flatMap { configurations.getByName(it).hierarchy }
        .toSet()
}

private fun Dependency.isFor(artifact: MavenArtifact): Boolean =
    group == artifact.group && name == artifact.name
