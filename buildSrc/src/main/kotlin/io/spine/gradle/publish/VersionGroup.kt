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
import io.spine.gradle.git.Git
import io.spine.gradle.github.pages.TaskName.publishApiDocs
import org.gradle.api.GradleException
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
 *     VersionGroup("toolsVersion", modules = setOf("gradle-plugin"), uses = "runtimeVersion"),
 *     unpublished = setOf("docs", "tests")
 * )
 * ```
 *
 * Call it after `version.gradle.kts` is applied to this project.
 *
 * Every module with a build file must be either in one of the groups, or in [unpublished].
 * Otherwise, the build fails, so that nobody forgets to decide on a newly added module.
 *
 * Changes of unpublished modules do not require a new version. Such modules, and this project
 * itself, get the version of the first group.
 *
 * ### What is published
 *
 * A group is published only if its version differs from the one in `version.gradle.kts` of
 * the [base commit][VersionBase]. Otherwise, the publishing tasks of its modules are disabled,
 * because the version is expected to be published already.
 *
 * A local build still publishes all the groups to Maven Local, so that the current code can be
 * debugged in other projects without a new version. The check below ensures that the code of
 * a group with the same version has not changed.
 *
 * If the base commit is not known, e.g., in a shallow checkout of a pull request, all the groups
 * are published. In the `Publish` workflow, [PublicationState] still rejects a version published
 * from another commit.
 *
 * ### What is checked
 *
 * The [CheckVersionGroups] task of this project verifies that the version of a group advances if
 * its code changes, i.e., the files under `src/main` or the `build.gradle.kts` of its modules.
 * The task has the same name as that of [IncrementGuard], so that the `Version Guard` workflow
 * runs it. The task also runs:
 *
 *  - before publishing to Maven Local in a local build;
 *  - before [PublicationState] in a build of a push, so that `Publish` fails instead of leaving
 *    changed code unpublished. This happens if two pull requests set the same version.
 *
 * The task also verifies that new versions are not published yet, and that the versions
 * they use are. A build of a push checks instead that the versions that do not advance are
 * published. A local build does not query the remote repository again until something in
 * the last passed check changes, such as a version. To make it query again, delete
 * `.gradle/spine/verified-versions.txt`. The CI builds always query.
 *
 * @param groups The groups of the published modules.
 * @param unpublished The names of the modules without Maven publications, such as those with
 *   documentation or integration tests. A name covers the modules nested in the named one too,
 *   unless they are in one of the [groups].
 * @throws IllegalArgumentException if this is not the root project, if no group is given,
 *   if a module is mentioned several times, or is not mentioned, or if a group
 *   [uses][VersionGroup.uses] an undeclared one.
 * @throws IllegalStateException if `version.gradle.kts` cannot be read from the base commit
 *   for a reason other than its absence there.
 * @throws GradleException once the projects are evaluated, if a module of a group has no Maven
 *   publications, or if an unpublished one has them.
 */
fun Project.versionGroups(vararg groups: VersionGroup, unpublished: Set<String> = emptySet()) {
    require(this == rootProject) { "Version groups must be declared in the root project." }
    require(groups.isNotEmpty()) { "At least one version group must be declared." }
    checkUses(groups.toList())
    checkModules(groups.toList(), unpublished)

    val git = Git(rootDir, providers)
    val base = VersionBase({ providers.environmentVariable(it).orNull }, git).find()
    val baseContent = base?.let { git.show(revision = it, path = VersionGradleFile.NAME) }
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

    allprojects { version = states.first().version }
    val check = registerCheck(base, groups.toList(), states)
    groups.zip(states).forEach { (group, state) ->
        group.modules.map { project(it) }.forEach { module ->
            module.version = state.version
            // The CI builds publishing to Maven Local must not fail on versions published already.
            if (isLocalBuild) {
                module.tasks.withType<PublishToMavenLocal>().configureEach { dependsOn(check) }
            }
            if (!state.advanced) {
                module.disablePublishing()
            }
        }
        if (!state.advanced) {
            reportNotPublishing(group, state)
        }
    }
    if (onPush) {
        tasks.withType<PublicationState>().configureEach { dependsOn(check) }
    }
}

private fun checkUses(groups: List<VersionGroup>) {
    val declared = groups.map { it.versionProperty }
    groups.forEach { group ->
        require(group.uses == null || group.uses in declared) {
            "The version group `${group.versionProperty}` uses `${group.uses}`," +
                    " which is not declared."
        }
    }
}

/**
 * Verifies that each module is either in one of the [groups], or [unpublished].
 */
private fun Project.checkModules(groups: List<VersionGroup>, unpublished: Set<String>) {
    val grouped = groups.flatMap { it.modules }.map { project(it).path }
    val excluded = unpublished.map { project(it).path }
    val repeated = (grouped + excluded).groupingBy { it }.eachCount().filterValues { it > 1 }.keys
    require(repeated.isEmpty()) {
        "Modules must be either in one version group, or in `unpublished`: ${repeated.quoted()}."
    }
    val undecided = subprojects.filter { it.buildFile.exists() }
        .map { it.path }
        .filter { path ->
            path !in grouped && excluded.none { path == it || path.startsWith("$it:") }
        }
    require(undecided.isEmpty()) {
        """
        `versionGroups` in the root `build.gradle.kts` does not mention: ${undecided.quoted()}.
        For each of these modules, do one of the following:
         - If the module is published, add it to `modules` of one of the version groups:
           ${groups.map { it.versionProperty }.quoted()}. Also, configure its publishing.
         - If it is not published, e.g., has only tests or documentation, add it to `unpublished`.
        """.trimIndent()
    }
    checkPublications(grouped.toSet())
}

/**
 * Verifies that the modules with the [grouped] paths, and only they, have Maven publications.
 */
private fun Project.checkPublications(grouped: Set<String>) {
    // The publications may be added in `afterEvaluate` blocks.
    gradle.projectsEvaluated {
        val published = subprojects.filter { it.mavenPublications().isNotEmpty() }
            .map { it.path }
            .toSet()
        val unexpected = published - grouped
        if (unexpected.isNotEmpty()) {
            throw GradleException(
                "Modules with Maven publications are in no version group: ${unexpected.quoted()}." +
                        " Move them from `unpublished` to a group, or do not configure" +
                        " their publishing."
            )
        }
        val missing = grouped - published
        if (missing.isNotEmpty()) {
            throw GradleException(
                "Modules of version groups have no Maven publications: ${missing.quoted()}." +
                        " Configure their publishing, e.g., in `spinePublishing`," +
                        " or list them as `unpublished`."
            )
        }
    }
}

private fun Iterable<String>.quoted(): String = joinToString { "`$it`" }

/**
 * Tells whether this is a GitHub Actions build of a push.
 */
private val Project.onPush: Boolean
    get() = providers.environmentVariable("GITHUB_EVENT_NAME").orNull == "push"

/**
 * Tells whether this build runs on a computer of a developer rather than on CI.
 */
private val Project.isLocalBuild: Boolean
    get() = !Build.ci && !providers.environmentVariable("GITHUB_EVENT_NAME").isPresent

/**
 * Logs that the [group] is not published, if the build was asked to run a disabled publishing
 * task of the group, or to look up the [state of the publications][PublicationState].
 */
private fun Project.reportNotPublishing(group: VersionGroup, state: GroupState) {
    val paths = group.modules.map { project(it).path }.toSet()
    gradle.taskGraph.whenReady {
        val asked = allTasks.any {
            it is PublicationState ||
                    (it is AbstractPublishToMaven && !it.enabled && it.project.path in paths)
        }
        if (asked) {
            logger.lifecycle(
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
    rootDir.set(this@registerCheck.rootDir)
    snapshots.set(CloudArtifactRegistry.repository.target(snapshots = true))
    releases.set(CloudArtifactRegistry.repository.target(snapshots = false))
    if (base != null) {
        baseCommit.set(base)
    }
    baseRequired.set(System.getenv("VERSION_GUARD") == "true")
    publishing.set(onPush)
    // The CI builds always query the repositories.
    if (isLocalBuild) {
        verifiedVersions.set(layout.projectDirectory.file(VERIFIED_VERSIONS))
    }
    this.states.set(provider {
        // The coordinates of publications are configured in `afterEvaluate` blocks.
        groups.zip(states).map { (group, state) ->
            val artifacts = group.modules
                .flatMap { project(it).mavenPublications() }
                .map { it.repositoryPath }
            state.copy(artifacts = artifacts)
        }
    })
}

/**
 * Disables the tasks that publish the artifacts and the API documentation of this module,
 * except for publishing to Maven Local in a [local build][isLocalBuild].
 *
 * It must be `enabled = false` rather than `onlyIf`. See "Publishing a module to Maven Local only"
 * in [SpinePublishing].
 */
private fun Project.disablePublishing() {
    val keepMavenLocal = isLocalBuild
    tasks.withType<AbstractPublishToMaven>()
        .matching { !(keepMavenLocal && it is PublishToMavenLocal) }
        .configureEach { enabled = false }
    tasks.named { it == PluginPortal.uploadTaskName || it == publishApiDocs }
        .configureEach { enabled = false }
}

/**
 * The path to the [record][CheckVersionGroups.verifiedVersions] of the last passed check.
 */
private const val VERIFIED_VERSIONS = ".gradle/spine/verified-versions.txt"
