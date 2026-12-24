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

package io.spine.gradle.publish

import io.spine.gradle.Build
import io.spine.gradle.SpineTaskGroup
import io.spine.gradle.VersionGradleFile
import io.spine.gradle.github.pages.TaskName.publishApiDocs
import org.gradle.api.Project
import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven
import org.gradle.api.publish.maven.tasks.PublishToMavenLocal
import org.gradle.kotlin.dsl.extra
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType

/**
 * The modules of a project which share a version, and are published together.
 *
 * @property versionProperty The name of the property with the version of the group. It must be
 *   set by `version.gradle.kts` as an `extra` property.
 * @property modules The names of the modules of the group.
 * @property uses The [versionProperty] of another group, the artifacts of which are used by
 *   the published modules of this one, if any.
 */
data class VersionGroup(
    val versionProperty: String,
    val modules: Set<String>,
    val uses: String? = null
)

/**
 * Assigns independent versions to the given [groups] of modules of this root project.
 *
 * Use this function instead of [IncrementGuard] if `version.gradle.kts` declares several versions:
 *
 * ```kotlin
 * versionGroups(
 *     VersionGroup("runtimeVersion", modules = setOf("lib")),
 *     VersionGroup("pluginsVersion", modules = setOf("gradle-plugin"), uses = "runtimeVersion")
 * )
 * ```
 *
 * Call it after `version.gradle.kts` is applied to this project. The project itself gets
 * the version of the first group.
 *
 * ### What is published
 *
 * A group is published only if its version differs from the one in `version.gradle.kts` of
 * the [base commit][VersionBase]. Otherwise, all the publishing tasks of its modules are disabled,
 * including those for Maven Local, because the version is published already.
 *
 * If the base commit is not known, e.g., in a shallow checkout of a pull request, all the groups
 * are published. A version that exists already is then rejected by [PublicationState].
 *
 * ### What is checked
 *
 * The [CheckVersionGroups] task of this project verifies that the version of a group advances if
 * its code changes. The task has the same name as that of [IncrementGuard], so that
 * the `Version Guard` workflow runs it. It also runs before publishing to Maven Local.
 */
fun Project.versionGroups(vararg groups: VersionGroup) {
    require(this == rootProject) { "Version groups must be declared in the root project." }
    require(groups.isNotEmpty()) { "At least one version group must be declared." }

    val git = Git(providers, rootDir)
    val base = VersionBase({ providers.environmentVariable(it).orNull }, git).find()
    val baseContent = base?.let { git.run("show", "$it:${VersionGradleFile.NAME}") }
    val states = groups.map { group ->
        GroupState(
            property = group.versionProperty,
            version = extra[group.versionProperty] as String,
            baseVersion = baseContent
                ?.let { VersionGradleFile.valueForKey(it, group.versionProperty) },
            sources = group.modules.flatMap { sourcesOf(it) },
            uses = group.uses
        )
    }

    version = states.first().version
    val check = registerCheck(base, groups.toList(), states)
    groups.zip(states).forEach { (group, state) ->
        group.modules.map { project(it) }.forEach { module ->
            module.version = state.version
            module.tasks.withType<PublishToMavenLocal>().configureEach { dependsOn(check) }
            if (!state.advanced) {
                module.disablePublishing()
            }
        }
        if (!state.advanced) {
            logger.info(
                "`${group.versionProperty}` stays `${state.version}`." +
                        " Not publishing: ${group.modules.joinToString { "`$it`" }}."
            )
        }
    }
}

/**
 * Obtains the paths to the files that make up the published code of the given [module],
 * relative to this root project.
 */
private fun Project.sourcesOf(module: String): List<String> {
    val dir = project(module).projectDir.relativeTo(rootDir).invariantSeparatorsPath
    return listOf("$dir/src/main", "$dir/build.gradle.kts")
}

private fun Project.registerCheck(
    base: String?,
    groups: List<VersionGroup>,
    states: List<GroupState>
) = tasks.register<CheckVersionGroups>(IncrementGuard.taskName) {
    group = SpineTaskGroup.name
    description = "Verifies that the version of each changed group of modules was incremented"
    val underGuard = System.getenv("VERSION_GUARD") == "true"
    rootDir.set(this@registerCheck.rootDir)
    repositories.set(CloudArtifactRegistry.repository.targets())
    if (base != null) {
        baseCommit.set(base)
    }
    baseRequired.set(underGuard)
    this.states.set(provider {
        // The coordinates of publications are configured in `afterEvaluate` blocks.
        groups.zip(states).map { (group, state) ->
            val artifacts = group.modules
                .flatMap { project(it).mavenPublications() }
                .map { it.repositoryPath }
            state.copy(artifacts = artifacts)
        }
    })
    // Only the `Version Guard` workflow fetches the base branch of a pull request. The other
    // CI builds have nothing to compare with, and must not fail on versions published already.
    onlyIf("the build is local or runs in the `Version Guard` workflow") {
        !Build.ci || underGuard
    }
}

/**
 * Disables the tasks that publish the artifacts and the API documentation of this module.
 *
 * It must be `enabled = false` rather than `onlyIf`. See "Publishing a module to Maven Local only"
 * in [SpinePublishing].
 */
private fun Project.disablePublishing() {
    tasks.withType<AbstractPublishToMaven>().configureEach { enabled = false }
    tasks.named { it == PluginPortal.uploadTaskName || it == publishApiDocs }
        .configureEach { enabled = false }
}
