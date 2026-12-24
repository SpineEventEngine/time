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

import com.fasterxml.jackson.databind.ObjectMapper
import java.io.File
import org.gradle.api.provider.ProviderFactory

/**
 * Finds the commit with which the versions of a build are compared to tell if they advance.
 *
 * It is:
 *  - for a push to a default or a release-line branch in GitHub Actions, the commit at which
 *    the branch was before the push. It is fetched, if missing in a shallow checkout;
 *  - for a pull request in GitHub Actions, the tip of the base branch, if it is fetched;
 *  - for a local build, the commit at which the current branch departed from such a branch of
 *    `origin`. If there are several, the one closest to `HEAD` is used.
 *
 * @param env Obtains the value of an environment variable.
 * @param git Runs Git commands in the project directory.
 */
internal class VersionBase(
    private val env: (String) -> String?,
    private val git: Git
) {

    /**
     * Obtains the hash of the commit, or `null` if it is not known.
     */
    fun find(): String? = when {
        env("GITHUB_EVENT_NAME") == "push" -> beforePush()
        env("GITHUB_EVENT_NAME") == "pull_request" -> pullRequestBase()
        env("CI") == "true" -> null
        else -> branchingPoint()
    }

    private fun beforePush(): String? {
        val ref = env("GITHUB_REF").orEmpty()
        if (!ref.startsWith("refs/heads/") || !isProtected(ref)) {
            return null
        }
        val event = env("GITHUB_EVENT_PATH")?.let { File(it) }?.takeIf { it.exists() }
            ?: return null
        val commit = ObjectMapper().readTree(event).path("before").asText()
        // All zeros mean that the push created the branch.
        if (!commitHash.matches(commit) || commit.all { it == '0' }) {
            return null
        }
        return resolve(commit) ?: run {
            git.run("fetch", "--no-tags", "--depth=1", "origin", commit)
            resolve(commit)
        }
    }

    private fun pullRequestBase(): String? =
        env("GITHUB_BASE_REF")
            ?.takeIf { it.isNotBlank() }
            ?.let { resolve("refs/remotes/origin/$it") }

    private fun branchingPoint(): String? =
        git.run("for-each-ref", "--format=%(refname)", "refs/remotes/origin/")
            .orEmpty()
            .lines()
            .filter { isProtected(it) }
            .mapNotNull { git.run("merge-base", "HEAD", it)?.trim() }
            .distinct()
            .minByOrNull { distanceToHead(it) }

    private fun distanceToHead(commit: String): Int =
        git.run("rev-list", "--count", "$commit..HEAD")?.trim()?.toInt() ?: Int.MAX_VALUE

    private fun resolve(revision: String): String? =
        git.run("rev-parse", "--verify", "--quiet", "$revision^{commit}")?.trim()

    private companion object {

        val commitHash = Regex("[0-9a-f]{40}|[0-9a-f]{64}")

        /**
         * Tells if the branch is a default or a release-line one, as in
         * [IncrementGuard.shouldCheckVersion].
         */
        fun isProtected(branch: String): Boolean =
            branch.endsWith("master") || branch.endsWith("main")
    }
}

/**
 * Runs Git commands in the given directory.
 *
 * The commands run via [ProviderFactory.exec] because Gradle does not support starting
 * processes directly at configuration time when the configuration cache is on.
 */
internal class Git(private val providers: ProviderFactory, private val dir: File) {

    /**
     * Runs the command with the given arguments.
     *
     * @return the output of the command, or `null` if it failed.
     */
    fun run(vararg args: String): String? {
        val execution = providers.exec {
            workingDir = dir
            commandLine(listOf("git") + args)
            isIgnoreExitValue = true
        }
        return execution.standardOutput.asText.get()
            .takeIf { execution.result.get().exitValue == 0 }
    }
}
