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

package io.spine.gradle.git

/**
 * Creates a repository with the current branch called `work`.
 */
internal fun Git.init() {
    execute("init", "--quiet", "--initial-branch=work")
}

/**
 * Commits the staged changes, if any, regardless of the Git configuration of the user.
 */
internal fun Git.commitStaged(message: String = "Test") {
    execute(
        "-c", "user.name=Test", "-c", "user.email=test@example.com",
        "-c", "commit.gpgsign=false", "-c", "core.hooksPath=/dev/null",
        "commit", "--quiet", "--allow-empty", "--message=$message"
    )
}

/**
 * Stages and [commits][commitStaged] all the changes.
 */
internal fun Git.commitAll(message: String = "Test") {
    addAll()
    commitStaged(message)
}

/**
 * Obtains the hash of the current commit.
 */
internal fun Git.head(): String = execute("rev-parse", "HEAD").trim()

/**
 * Makes the current commit look like the tip of the [branch] fetched from `origin`.
 */
internal fun Git.setRemoteBranch(branch: String) {
    execute("update-ref", "refs/remotes/origin/$branch", "HEAD")
}
