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
import org.gradle.api.artifacts.ExternalDependency
import org.gradle.api.tasks.SourceSetContainer

/**
 * Gradle plugin that configures the Spine Time library in a project.
 *
 * After the project is evaluated, the plugin:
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
 * whether it is made before or after the plugin is applied:
 *  - A library declared in the target configuration, or in a configuration it extends
 *    (e.g. `api` for `implementation`), is not added again. The declaration may have no version,
 *    if a BOM provides it.
 *  - A library declared only in another configuration that forms the compile or runtime
 *    classpath of a source set (e.g. `compileOnly`) is added with the declared version,
 *    including its constraints, such as `strictly`.
 *    If such declarations have different versions, the source set of the target configuration
 *    takes precedence, and then the other source sets go in the order of their names.
 *    A declaration without a version is ignored in this case because the BOM may not be
 *    available to the target configuration.
 *
 * An optional library that the project does not declare gets the version of `spine-time`.
 * Otherwise, its transitive dependency on a newer `spine-time` would override the declared one.
 * The plugin does not read versions from a BOM. If a BOM provides the version of `spine-time`,
 * declare each enabled optional library without a version too.
 *
 * If no version is found this way, the plugin adds the version it was built with.
 *
 * The following are not declarations, and do not affect the dependencies added by the plugin:
 *  - Dependency constraints, and a BOM without a declaration of the library itself.
 *  - Versions passed to `resolutionStrategy.force(...)`.
 *  - Dependencies in other configurations, such as `annotationProcessor`.
 *  - Dependencies added in an `afterEvaluate` block registered after the plugin is applied.
 *
 * **Prerequisite:** unless [TimeGradleExtension.addLibraries] is `false`, a JVM language plugin
 * (e.g. `java`, `java-library`, or `kotlin("jvm")`) must be applied to the target project,
 * so that the target configurations exist when the project is evaluated.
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

private const val TEST_IMPLEMENTATION = "testImplementation"

/**
 * Adds the Time libraries after the project is evaluated, so that the declarations made in
 * the `dependencies` block and the values set in [TimeGradleExtension] are taken into account.
 */
private fun Project.configureTime() {
    afterEvaluate {
        addTimeLibraries()
    }
}

/**
 * Adds the Time libraries selected in [TimeGradleExtension] to the dependencies of this project.
 *
 * Does nothing if [TimeGradleExtension.addLibraries] is `false`.
 *
 * The runtime library goes first because the versions of the optional ones may depend on it.
 *
 * This function must be called when the project is already evaluated. Otherwise, it may miss
 * the settings of the extension and the libraries declared by the project.
 */
private fun Project.addTimeLibraries() {
    if (!timeExtension.addLibraries.get()) {
        return
    }
    addDependency(TimeLibrary.runtime)
    if (timeExtension.useJavaExtensions.get()) {
        addDependency(TimeLibrary.javaExtensions)
    }
    if (timeExtension.useKotlinExtensions.get()) {
        addDependency(TimeLibrary.kotlinExtensions)
    }
    if (timeExtension.useTestLib.get()) {
        addDependency(TimeLibrary.testLib, TEST_IMPLEMENTATION)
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
 * Prefers the version declared by the project for the [artifact], then the version of
 * the runtime library found by [findDeclaration], and then the version of the [artifact].
 *
 * The constraints of the version, such as `strictly`, are kept only if the [artifact] itself
 * is declared. Those of the runtime library may not suit another artifact.
 */
private fun Project.addDependency(
    artifact: MavenArtifact,
    configuration: String = "implementation"
) {
    val config = configurations.findByName(configuration)
        ?: error(
            "Configuration '$configuration' not found in project '$path'. " + when (configuration) {
                TEST_IMPLEMENTATION ->
                    "Ensure a test source set is present, or set `useTestLib = false`."
                else ->
                    "Apply a JVM language plugin along with 'io.spine.time'."
            }
        )
    if (config.allDependencies.any { it.isFor(artifact) }) {
        return
    }
    val declaration = findDeclaration(artifact, config)
    val version = (declaration ?: findDeclaration(TimeLibrary.runtime, config))?.version
        ?: artifact.version
    val dependency = dependencies.create("${artifact.group}:${artifact.name}:$version")
    if (declaration is ExternalDependency && dependency is ExternalDependency) {
        dependency.copyVersionConstraint(declaration)
    }
    config.dependencies.add(dependency)
}

/**
 * Makes this dependency have the same version constraint as the [source].
 *
 * The [source] itself is not reused because it may refer to a classifier or a capability.
 */
@Suppress("SpreadOperator") // Each call to `reject` replaces the previously rejected versions.
private fun ExternalDependency.copyVersionConstraint(source: ExternalDependency) {
    val constraint = source.versionConstraint
    version { target ->
        // `strictly` and `require` reset the other values, so they go first.
        if (constraint.strictVersion.isNotEmpty()) {
            target.strictly(constraint.strictVersion)
        } else {
            target.require(constraint.requiredVersion)
        }
        if (constraint.preferredVersion.isNotEmpty()) {
            target.prefer(constraint.preferredVersion)
        }
        target.reject(*constraint.rejectedVersions.toTypedArray())
    }
}

/**
 * Finds the declaration of the [artifact] with a version in the [target] configuration, in those
 * it extends, or in the configurations of the source sets, in this order.
 *
 * Other configurations, such as the classpath of a code generator, are not searched because
 * they tell what the build tools use, not what the project uses.
 */
private fun Project.findDeclaration(
    artifact: MavenArtifact,
    target: Configuration
): Dependency? =
    (target.hierarchy + sourceSetConfigurations(target))
        .flatMap { it.dependencies }
        .firstOrNull { it.isFor(artifact) && !it.version.isNullOrEmpty() }

/**
 * Obtains the configurations that form the classpaths of the source sets of this project.
 *
 * Those of the source set to which the [target] configuration belongs go first.
 */
private fun Project.sourceSetConfigurations(target: Configuration): Set<Configuration> {
    val sourceSets = extensions.findByType(SourceSetContainer::class.java) ?: return emptySet()
    return sourceSets
        .sortedByDescending { it.implementationConfigurationName == target.name }
        .flatMap {
            listOf(it.compileClasspathConfigurationName, it.runtimeClasspathConfigurationName)
        }
        .flatMap { configurations.getByName(it).hierarchy }
        .toSet()
}

private fun Dependency.isFor(artifact: MavenArtifact): Boolean =
    group == artifact.group && name == artifact.name
