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
        git.init()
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
        git.commitAll()
        workingDir.resolve("committed.txt").writeText("new")
        workingDir.resolve("added.txt").writeText("new")

        git.show("HEAD", "committed.txt") shouldBe "old"
        // Git reports a missing file differently if it is in the working tree.
        git.show("HEAD", "added.txt") shouldBe null
        git.show("HEAD", "missing.txt") shouldBe null
        shouldThrow<IllegalStateException> { git.show("origin/master", "committed.txt") }
    }

    @Test
    fun `tell about each command before executing it`() {
        val commands = mutableListOf<String>()
        val telling = Git(workingDir) { commands.add(it) }

        telling.execute("symbolic-ref", "HEAD")
        telling.executeOrNull("rev-parse", "--verify", "HEAD")

        commands shouldBe listOf("git symbolic-ref HEAD", "git rev-parse --verify HEAD")
    }

    @Test
    fun `set options, and commit all changes`() {
        git.config("user.name", "Committer")
        git.config("user.email", "committer@example.com")
        git.config("commit.gpgsign", "false")
        git.config("core.hooksPath", "/dev/null")
        workingDir.resolve("file.txt").writeText("content")

        git.addAll()
        git.commit("Add a file.")
        git.show("HEAD", "file.txt") shouldBe "content"

        git.commit("Change nothing.")
        git.execute("log", "--format=%an: %s") shouldBe
                "Committer: Change nothing.\nCommitter: Add a file.\n"
    }

    @Test
    fun `clone a repository, and fetch from it`(@TempDir cloneDir: File) {
        git.commitStaged()
        val clone = Git(cloneDir)
        clone.clone(workingDir.path, listOf("--quiet", "--single-branch"))
        clone.head() shouldBe git.head()

        git.commitStaged()
        git.execute("branch", "other")
        clone.fetch()
        clone.execute("rev-parse", "origin/work").trim() shouldBe git.head()
        clone.executeOrNull("rev-parse", "--verify", "origin/other") shouldBe null

        clone.fetch("+refs/heads/other:refs/remotes/origin/other")
        clone.execute("rev-parse", "origin/other").trim() shouldBe git.head()
    }
}
