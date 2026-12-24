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

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`Git` should")
internal class GitSpec {

    @TempDir
    lateinit var workingDir: File

    private lateinit var git: Git

    @BeforeEach
    fun initRepository() {
        git = Git(workingDir)
        git.execute("init", "--quiet", "--initial-branch=work")
    }

    @Test
    fun `execute commands in the given directory`() {
        git.execute("symbolic-ref", "HEAD") shouldBe "refs/heads/work\n"
        git.execute(listOf("symbolic-ref", "--short", "HEAD")) shouldBe "work\n"
    }

    @Test
    fun `execute commands via Gradle providers`() {
        val viaProviders = Git(workingDir, ProjectBuilder.builder().build().providers)

        viaProviders.execute("symbolic-ref", "--short", "HEAD") shouldBe "work\n"
    }

    @Test
    fun `report a failed command`() {
        // The repository has no commits yet.
        shouldThrow<IllegalStateException> { git.execute("rev-parse", "--verify", "HEAD") }
            .message shouldContain "`git rev-parse --verify HEAD`"
        git.executeOrNull("rev-parse", "--verify", "HEAD") shouldBe null
    }

    @Test
    fun `read a file at a revision`() {
        workingDir.resolve("committed.txt").writeText("old")
        git.execute("add", "--all")
        git.commit()
        workingDir.resolve("committed.txt").writeText("new")
        workingDir.resolve("added.txt").writeText("new")

        git.show("HEAD", "committed.txt") shouldBe "old"
        // Git reports a missing file differently if it is in the working tree.
        git.show("HEAD", "added.txt") shouldBe null
        git.show("HEAD", "missing.txt") shouldBe null
        shouldThrow<IllegalStateException> { git.show("origin/master", "committed.txt") }
    }
}

/**
 * Commits the staged changes regardless of the Git configuration of the user.
 */
internal fun Git.commit() {
    execute(
        "-c", "user.name=Test", "-c", "user.email=test@example.com",
        "-c", "commit.gpgsign=false", "-c", "core.hooksPath=/dev/null",
        "commit", "--quiet", "--allow-empty", "--message=Test"
    )
}
