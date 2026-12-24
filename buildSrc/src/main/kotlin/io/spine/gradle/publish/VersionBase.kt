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
import io.spine.gradle.Cli
import java.io.File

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
 * @param cli Executes commands in the project directory.
 */
internal class VersionBase(
    private val env: (String) -> String?,
    private val cli: Cli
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
            git("fetch", "--no-tags", "--depth=1", "origin", commit)
            resolve(commit)
        }
    }

    private fun pullRequestBase(): String? =
        env("GITHUB_BASE_REF")
            ?.takeIf { it.isNotBlank() }
            ?.let { resolve("refs/remotes/origin/$it") }

    private fun branchingPoint(): String? =
        git("for-each-ref", "--format=%(refname)", "refs/remotes/origin/")
            .orEmpty()
            .lines()
            .filter { isProtected(it) }
            .mapNotNull { git("merge-base", "HEAD", it)?.trim() }
            .distinct()
            .minByOrNull { distanceToHead(it) }

    private fun git(vararg args: String): String? = cli.executeOrNull("git", *args)

    private fun distanceToHead(commit: String): Int =
        git("rev-list", "--count", "$commit..HEAD")?.trim()?.toInt() ?: Int.MAX_VALUE

    private fun resolve(revision: String): String? =
        git("rev-parse", "--verify", "--quiet", "$revision^{commit}")?.trim()

    private companion object {

        val commitHash = Regex("[0-9a-f]{40}|[0-9a-f]{64}")

        /**
         * Matches a default or a release-line branch, such as `master` or `2.x-jdk8-master`.
         *
         * A topic branch, such as `fix-domain` or `rename-main`, must not match. Otherwise,
         * once pushed, it would serve as its own base.
         */
        val protectedBranch = Regex("refs/(heads|remotes/origin)/(\\d[^/]*-)?(master|main)")

        fun isProtected(ref: String): Boolean = protectedBranch.matches(ref)
    }
}
