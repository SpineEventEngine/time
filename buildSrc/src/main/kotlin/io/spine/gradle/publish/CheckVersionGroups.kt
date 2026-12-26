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

import io.spine.gradle.VersionGradleFile
import io.spine.gradle.git.Git
import io.spine.gradle.isSnapshot
import java.io.Serializable
import java.net.URI
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.LocalState
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

/**
 * Verifies the versions of the [groups of modules][versionGroups] against the [baseCommit].
 *
 * @see GroupRules
 */
@DisableCachingByDefault(because = "Depends on the state of Git and of remote Maven repositories.")
abstract class CheckVersionGroups : DefaultTask() {

    /**
     * The root directory of the project, in which Git commands run.
     */
    @get:Internal
    abstract val rootDir: DirectoryProperty

    /**
     * The commit to compare the code with. If absent, the code is not compared.
     */
    @get:Input
    @get:Optional
    abstract val baseCommit: Property<String>

    /**
     * Tells whether the task must fail if there is no [baseCommit].
     */
    @get:Input
    abstract val baseRequired: Property<Boolean>

    /**
     * The URL of the Maven repository in which to look for published snapshots.
     */
    @get:Input
    abstract val snapshots: Property<String>

    /**
     * The URL of the Maven repository in which to look for published releases.
     */
    @get:Input
    abstract val releases: Property<String>

    /**
     * Tells whether the build publishes a commit that is merged already.
     *
     * @see GroupRules
     */
    @get:Input
    abstract val publishing: Property<Boolean>

    /**
     * The states of the version groups to check.
     */
    @get:Input
    internal abstract val states: ListProperty<GroupState>

    /**
     * The record of the last check passed against the remote repositories: the versions of
     * the groups, their base versions, their artifacts, and the URLs of the repositories.
     *
     * While these stay the same, the repositories are not queried again. If the property
     * is not set, the repositories are queried each time.
     */
    @get:LocalState
    @get:Optional
    abstract val verifiedVersions: RegularFileProperty

    /**
     * Fails the build if a group violates the [rules][GroupRules].
     */
    @TaskAction
    fun check() {
        val base = baseCommit.orNull
        if (base == null && baseRequired.get()) {
            throw GradleException(
                "Unable to find the commit to compare the versions with." +
                        " Ensure the workflow fetches the base branch before this check."
            )
        }
        val rules = GroupRules(
            changesIn = { paths -> base?.let { changedFiles(it, paths) }.orEmpty() },
            isPublished = ::isPublished,
            publishing = publishing.get()
        )
        val groups = states.get()
        val violations = rules.versionViolationsIn(groups)
            .ifEmpty { checkPublicationsOnce(groups, rules) }
        if (violations.isNotEmpty()) {
            throw GradleException(
                violations.joinToString("\n") +
                        "\n\nThe versions are declared in `${VersionGradleFile.NAME}`." +
                        " To disable this check, run Gradle with `-x $name`."
            )
        }
    }

    /**
     * Applies the [rules] that need the remote repositories, unless the [groups] have
     * passed them already.
     *
     * If no group advances, a local build makes no queries, so there is nothing to remember.
     */
    private fun checkPublicationsOnce(groups: List<GroupState>, rules: GroupRules): List<String> {
        val file = verifiedVersions.orNull?.asFile?.takeIf { groups.any { it.advanced } }
        val current = describe(groups)
        if (file != null && file.exists() && file.readText() == current) {
            return emptyList()
        }
        val violations = rules.publicationViolationsIn(groups)
        if (file != null && violations.isEmpty()) {
            file.parentFile.mkdirs()
            file.writeText(current)
        }
        return violations
    }

    /**
     * Lists everything that affects the outcome of the queries, except for what is published.
     *
     * The base versions are among them. When the base version reaches the current one, i.e.,
     * the changes are merged, the version is expected to be published rather than not to be.
     */
    private fun describe(groups: List<GroupState>): String {
        val repositories = "snapshots: ${snapshots.get()}\nreleases: ${releases.get()}\n"
        return repositories + groups.joinToString("\n") {
            "${it.property}: ${it.baseVersion} -> ${it.version}, uses ${it.uses}, ${it.artifacts}"
        }
    }

    /**
     * Obtains the files under the given [paths] that differ from the [base] commit,
     * including those not committed yet.
     */
    private fun changedFiles(base: String, paths: List<String>): List<String> {
        val git = Git(rootDir.get().asFile)
        val tracked = git.execute(listOf("diff", "--name-only", base, "--") + paths)
        val untracked = git.execute(
            listOf("ls-files", "--others", "--exclude-standard", "--") + paths
        )
        return (tracked.lines() + untracked.lines()).filter { it.isNotBlank() }
    }

    /**
     * Tells if the [artifact] has the given [version] published.
     *
     * Queries only one repository, as the version tells which one it is published to.
     */
    private fun isPublished(artifact: String, version: String): Boolean {
        val repository = if (version.isSnapshot()) snapshots.get() else releases.get()
        val url = URI.create("$repository/$artifact/${MavenMetadata.FILE_NAME}").toURL()
        val metadata = MavenMetadata.fetchAndParse(url)
        return metadata != null && version in metadata.versioning.versions
    }
}

/**
 * The state of a [VersionGroup] in the current build.
 *
 * @property property The name of the property with the version of the group.
 * @property version The current version of the group.
 * @property baseVersion The version at the base commit, or `null` if the commit is not known,
 *   or does not declare the [property].
 * @property sources The paths to the code of the group.
 * @property uses The [property] of the group used by this one, if any.
 * @property artifacts The paths to the artifacts of the group in a Maven repository.
 */
internal data class GroupState(
    val property: String,
    val version: String,
    val baseVersion: String?,
    val sources: List<String>,
    val uses: String? = null,
    val artifacts: List<String> = emptyList()
) : Serializable {

    /**
     * Tells if the version of the group differs from the one at the base commit.
     */
    val advanced: Boolean
        get() = version != baseVersion

    private companion object {
        const val serialVersionUID = 1L
    }
}

/**
 * The rules for the versions of groups of modules.
 *
 *  1. If the code of a group changes, its version advances.
 *  2. A version that advances is greater than the one at the base commit.
 *     It is not published yet, unless the build is [publishing], as its run may be repeated.
 *  3. If a group advances, the group it uses either advances too, or is published.
 *     If the build is [publishing], every group that does not advance is published.
 *  4. If a group advances to a release version, the group it uses has a release version too.
 *     Otherwise, the released artifacts would refer to a snapshot.
 *
 * @param changesIn Obtains the changed files under the given paths.
 * @param isPublished Tells if the artifact with the given path has the given version published.
 * @param publishing Tells if the build publishes a commit that is merged already.
 */
internal class GroupRules(
    private val changesIn: (List<String>) -> List<String>,
    private val isPublished: (artifact: String, version: String) -> Boolean,
    private val publishing: Boolean = false
) {

    /**
     * Obtains the descriptions of violations that do not depend on what is published,
     * or an empty list if there are none.
     */
    fun versionViolationsIn(groups: List<GroupState>): List<String> = groups.flatMap { group ->
        if (group.advanced) {
            violationsOfIncrement(group) + violationsOfRelease(group, groups.usedBy(group))
        } else {
            violationsOfCode(group)
        }
    }

    /**
     * Obtains the descriptions of violations found by looking for published artifacts,
     * or an empty list if there are none.
     */
    fun publicationViolationsIn(groups: List<GroupState>): List<String> = groups.flatMap { group ->
        when {
            publishing && !group.advanced -> violationsOfPublishing(group)
            !publishing && group.advanced ->
                violationsOfNovelty(group) + violationsOfUse(group, groups.usedBy(group))
            else -> emptyList()
        }
    }

    private fun List<GroupState>.usedBy(group: GroupState): GroupState? =
        find { it.property == group.uses }

    private fun violationsOfCode(group: GroupState): List<String> {
        val changes = changesIn(group.sources)
        if (changes.isEmpty()) {
            return emptyList()
        }
        return listOf(
            "`${group.property}` must be incremented from `${group.version}`" +
                    " because the code of its modules has changed:\n" +
                    changes.joinToString("\n") { " - $it" }
        )
    }

    private fun violationsOfIncrement(group: GroupState): List<String> {
        val base = group.baseVersion
        if (base == null || IncrementGuard.isIncrement(group.version, base)) {
            return emptyList()
        }
        return listOf(
            "`${group.property}` must be greater than `$base`, but it is `${group.version}`."
        )
    }

    private fun violationsOfRelease(group: GroupState, used: GroupState?): List<String> {
        if (used == null || group.version.isSnapshot() || !used.version.isSnapshot()) {
            return emptyList()
        }
        return listOf(
            "`${group.property}` is a release version `${group.version}`, but its modules use" +
                    " the snapshot `${used.version}` set by `${used.property}`."
        )
    }

    private fun violationsOfPublishing(group: GroupState): List<String> =
        unpublished(group).map {
            "`${group.property}` does not advance, but its version `${group.version}`" +
                    " of `$it` is not published. Re-run the failed `Publish` workflow of" +
                    " the commit that set the version, or increment the version."
        }

    private fun violationsOfNovelty(group: GroupState): List<String> =
        group.artifacts.filter { isPublished(it, group.version) }.map {
            "`${group.property}`: the version `${group.version}` of `$it` is published already."
        }

    private fun violationsOfUse(group: GroupState, used: GroupState?): List<String> {
        if (used == null || used.advanced) {
            return emptyList()
        }
        return unpublished(used).map {
            "`${group.property}` advances, but its modules use the version" +
                    " `${used.version}` of `$it`, which is not published."
        }
    }

    private fun unpublished(group: GroupState): List<String> =
        group.artifacts.filterNot { isPublished(it, group.version) }
}
