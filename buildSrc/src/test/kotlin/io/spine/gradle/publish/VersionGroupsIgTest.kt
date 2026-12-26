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

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.spine.gradle.git.Git
import io.spine.gradle.git.commitAll
import io.spine.gradle.git.commitStaged
import io.spine.gradle.git.head
import io.spine.gradle.git.init
import io.spine.gradle.git.setRemoteBranch
import java.io.File
import java.util.zip.ZipFile
import org.gradle.testkit.runner.GradleRunner
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Publishes a build with two version groups from a real Git repository.
 *
 * The `lib` module belongs to one group, and `plugin` to another one. The base version of
 * both is in the directory serving as the remote Maven repository. The `docs` module publishes
 * nothing, and is listed as unpublished.
 *
 * The builds run without the `CI` variable. See [IncrementGuardIgTest] for why it must be so.
 */
@DisplayName("`versionGroups` should")
internal class VersionGroupsIgTest {

    @TempDir
    lateinit var workDir: File

    private val projectDir get() = workDir.resolve("project")
    private val git get() = Git(projectDir)
    private val remote get() = workDir.resolve("remote")
    private val releases get() = workDir.resolve("releases")
    private val mavenLocal get() = workDir.resolve("m2")

    @BeforeEach
    fun createProject() {
        listOf("lib", "plugin").forEach {
            write("$it/src/main/resources/code.txt", "old")
            write("$it/build.gradle.kts", "")
            list(module = it, version = OLD, repository = remote)
        }
        write("settings.gradle.kts", """
            rootProject.name = "grouped"
            include("lib", "plugin", "docs")
            """)
        write("docs/build.gradle.kts", "")
        write(".gitignore", ".gradle\nbuild\n")
        write("build.gradle.kts", buildScript())
        setVersions(lib = OLD, plugin = OLD)
        git.init()
        git.commitAll()
        git.setRemoteBranch("master")
    }

    @Nested
    inner class `in a local build` {

        @Test
        fun `publish only the group with a new version to the remote repository`() {
            write("lib/src/main/resources/code.txt", "new")
            setVersions(lib = NEW, plugin = OLD)

            gradle("publishToMavenLocal", "publish").build()

            publishedIn(mavenLocal) shouldBe setOf("lib:$NEW", "plugin:$OLD")
            publishedIn(remote) shouldBe setOf("lib:$NEW")
        }

        @Test
        fun `publish only to Maven Local if no version changes`() {
            val output = gradle("publishToMavenLocal", "publish").build().output

            output shouldContain "Not publishing: `lib`"
            publishedIn(mavenLocal) shouldBe setOf("lib:$OLD", "plugin:$OLD")
            publishedIn(remote) shouldBe emptySet()
        }

        @Test
        fun `replace the artifacts of the same version in Maven Local`() {
            val dir = mavenLocal.resolve("io/spine/sample/lib/$OLD")
            dir.mkdirs()
            val jar = dir.resolve("lib-$OLD.jar")
            jar.writeText("stale")

            val output = gradle("publishToMavenLocal").build().output

            output shouldNotContain "Not publishing"
            ZipFile(jar).use { it.getEntry("code.txt") shouldNotBe null }
        }

        @Test
        fun `reject a changed group of the same version, committed or not`() {
            write("plugin/src/main/resources/added.txt", "new")
            setVersions(lib = NEW, plugin = OLD)

            val message = "`toolsVersion` must be incremented"
            gradle("publishToMavenLocal").buildAndFail().output shouldContain message
            git.commitAll()
            gradle("publishToMavenLocal").buildAndFail().output shouldContain message
        }

        @Test
        fun `look for a version only in the repository it is published to`() {
            list(module = "lib", version = NEW, repository = releases)
            setVersions(lib = NEW, plugin = OLD)
            gradle("checkVersionIncrement").build()

            list(module = "lib", version = RELEASE, repository = releases)
            setVersions(lib = RELEASE, plugin = OLD)
            gradle("checkVersionIncrement").buildAndFail().output shouldContain
                    "the version `$RELEASE` of `io/spine/sample/lib` is published already"
        }

        @Test
        fun `not look for the same versions again once they pass`() {
            setVersions(lib = OLD, plugin = NEW)
            list(module = "plugin", version = NEW, repository = remote)
            gradle("checkVersionIncrement").buildAndFail()

            // A failure is not remembered.
            list(module = "plugin", version = OLD, repository = remote)
            gradle("checkVersionIncrement").build()

            // The repository is not queried again, even if other code changes.
            list(module = "plugin", version = NEW, repository = remote)
            write("plugin/src/main/resources/code.txt", "new")
            gradle("checkVersionIncrement").build()

            // The CI builds query it always.
            gradle("checkVersionIncrement", env = mapOf("GITHUB_EVENT_NAME" to "pull_request"))
                .buildAndFail().output shouldContain "is published already"

            // A new version is looked for.
            list(module = "lib", version = NEW, repository = remote)
            setVersions(lib = NEW, plugin = NEW)
            gradle("checkVersionIncrement").buildAndFail().output shouldContain
                    "of `io/spine/sample/lib` is published already"
        }

        @Test
        fun `look for the same versions again if their base changes`() {
            setVersions(lib = NEW, plugin = NEW)
            gradle("checkVersionIncrement").build()

            // `lib` is merged, but not published.
            setVersions(lib = NEW, plugin = OLD)
            git.commitAll()
            git.setRemoteBranch("master")
            setVersions(lib = NEW, plugin = NEW)

            gradle("checkVersionIncrement").buildAndFail().output shouldContain
                    "`$NEW` of `io/spine/sample/lib`, which is not published"
        }

        @Test
        fun `look for the same versions again if the groups or repositories change`() {
            val script = projectDir.resolve("build.gradle.kts")
            val content = script.readText()
            list(module = "lib", version = "1.0.0", repository = remote)
            setVersions(lib = OLD, plugin = NEW)

            script.writeText(content.replace(", uses = \"runtimeVersion\"", ""))
            gradle("checkVersionIncrement").build()
            script.writeText(content)
            gradle("checkVersionIncrement").buildAndFail().output shouldContain
                    "`$OLD` of `io/spine/sample/lib`, which is not published"

            list(module = "lib", version = OLD, repository = remote)
            gradle("checkVersionIncrement").build()
            script.writeText(content.replace("snapshots.set(remote", "snapshots.set(releaseRepo"))
            gradle("checkVersionIncrement").buildAndFail().output shouldContain
                    "`$OLD` of `io/spine/sample/lib`, which is not published"
        }

        @Test
        fun `remember the versions that passed when there are no new ones`() {
            setVersions(lib = OLD, plugin = NEW)
            gradle("checkVersionIncrement").build()
            setVersions(lib = OLD, plugin = OLD)
            gradle("checkVersionIncrement").build()

            list(module = "plugin", version = NEW, repository = remote)
            setVersions(lib = OLD, plugin = NEW)
            gradle("checkVersionIncrement").build()
        }

        @Test
        fun `accept changes in a module which publishes nothing`() {
            write("docs/build.gradle.kts", "// New.")
            write("docs/src/main/resources/page.md", "new")
            git.commitAll()

            gradle("checkVersionIncrement").build()
        }

        @Test
        fun `take modules nested in an unpublished one for unpublished, unless in a group`() {
            write("settings.gradle.kts", """
                rootProject.name = "grouped"
                include("lib", "plugin", "docs", "docs:sample")
                """)
            write("docs/sample/build.gradle.kts", "")
            val script = projectDir.resolve("build.gradle.kts")
            val published = "subprojects.filter { it.name != \"docs\" }"
            val content = script.readText()

            script.writeText(
                content.replace(published, "listOf(project(\":lib\"), project(\":plugin\"))")
            )
            gradle("help").build()

            // The nested module is published now.
            script.writeText(
                content.replace("setOf(\"plugin\")", "setOf(\"plugin\", \"docs:sample\")")
            )
            gradle("help").build()
        }

        @Test
        fun `publish all groups if the base has no version file`() {
            git.execute("rm", "--quiet", "--cached", "version.gradle.kts")
            git.commitStaged()
            git.setRemoteBranch("master")
            setVersions(lib = NEW, plugin = NEW)

            gradle("publishToMavenLocal").build()

            publishedIn(mavenLocal) shouldBe setOf("lib:$NEW", "plugin:$NEW")
        }

        @Test
        fun `give the groups their versions, and other projects that of the first group`() {
            setVersions(lib = NEW, plugin = OLD)

            val output = gradle("printVersions").build().output

            output shouldContain "versions: grouped=$NEW, docs=$NEW, lib=$NEW, plugin=$OLD"
        }
    }

    @Nested
    inner class `in a local build of a topic branch` {

        /**
         * Commits a change with no new version, and pretends to push it to the given branches.
         */
        private fun pushChangeTo(vararg branches: String) {
            write("lib/src/main/resources/code.txt", "new")
            git.commitAll()
            branches.forEach { git.setRemoteBranch(it) }
        }

        @Test
        fun `not take the pushed branch for a protected one`() {
            pushChangeTo("fix-domain", "rename-main", "topic/2.x-master")

            val output = gradle("publishToMavenLocal").buildAndFail().output

            output shouldContain "`runtimeVersion` must be incremented"
        }

        @Test
        fun `compare with a release line`() {
            pushChangeTo("2.x-jdk8-master")

            gradle("publishToMavenLocal").build()

            publishedIn(mavenLocal) shouldBe setOf("lib:$OLD", "plugin:$OLD")
        }
    }

    @Test
    fun `support the configuration cache`() {
        val args = arrayOf("checkVersionIncrement", "--configuration-cache")
        gradle(*args).build()
        gradle(*args).build().output shouldContain "Reusing configuration cache"
    }

    @Nested
    inner class `reject a declaration` {

        @Test
        fun `not mentioning a module, and tell what to do`() =
            assertRejected("setOf(\"docs\")", "setOf()",
                "does not mention: `:docs`", "add it to `unpublished`")

        @Test
        fun `with a module mentioned twice`() {
            val message = "either in one version group, or in `unpublished`: `:lib`"
            assertRejected("setOf(\"plugin\")", "setOf(\"plugin\", \"lib\")", message)
            assertRejected("setOf(\"docs\")", "setOf(\"docs\", \"lib\")", message)
        }

        @Test
        fun `not matching the publications of modules`() {
            val script = projectDir.resolve("build.gradle.kts")
            script.writeText(
                script.readText()
                    .replace("setOf(\"lib\")", "setOf(\"docs\")")
                    .replace("unpublished = setOf(\"docs\")", "unpublished = setOf(\"lib\")")
            )
            gradle("help").buildAndFail().output shouldContain
                    "with Maven publications are in no version group: `:lib`"

            script.writeText(
                script.readText().replace("it.name != \"docs\"", "it.name == \"plugin\"")
            )
            gradle("help").buildAndFail().output shouldContain
                    "version groups have no Maven publications: `:docs`"
        }

        @Test
        fun `using an undeclared group`() =
            assertRejected("uses = \"runtimeVersion\"",
                "uses = \"runtime\"", "uses `runtime`, which is not declared")

        private fun assertRejected(
            original: String,
            replacement: String,
            vararg messages: String
        ) {
            val script = projectDir.resolve("build.gradle.kts")
            val content = script.readText()
            script.writeText(content.replace(original, replacement))
            val output = gradle("help").buildAndFail().output
            messages.forEach { output shouldContain it }
            script.writeText(content)
        }
    }

    @Nested
    inner class `in GitHub Actions` {

        @Test
        fun `fail publishing if changed code comes with the version of another merge`() {
            val before = git.head()
            write("lib/src/main/resources/code.txt", "new")
            git.commitAll()

            val output = gradle("publicationState", env = pushEvent(before)).buildAndFail().output

            output shouldContain "`runtimeVersion` must be incremented"
        }

        @Test
        fun `fail publishing if the version of an unchanged group is missing`() {
            remote.resolve("io/spine/sample/lib/maven-metadata.xml").delete()
            val before = git.head()
            setVersions(lib = OLD, plugin = NEW)
            git.commitAll()

            val output = gradle("publicationState", env = pushEvent(before)).buildAndFail().output

            output shouldContain "`$OLD` of `io/spine/sample/lib` is not published"
        }

        @Test
        fun `pass a repeated run of a push`() {
            val before = git.head()
            setVersions(lib = OLD, plugin = NEW)
            git.commitAll()
            val env = pushEvent(before)

            gradle("publicationState", "publish", env = env).build()
            gradle("publicationState", env = env).build().output shouldContain
                    "Not publishing: `lib`"
        }

        @Test
        fun `compare a push to 'master' with the commit before it`() {
            val before = git.head()
            setVersions(lib = OLD, plugin = NEW)
            git.commitAll()
            // More than one commit in the push.
            write("README.md", "new")
            git.commitAll()

            gradle("publish", env = pushEvent(before)).build()

            publishedIn(remote) shouldBe setOf("plugin:$NEW")
        }

        @Test
        fun `fetch the commit before the push, if the checkout is shallow`() {
            val before = git.head()
            git.config("uploadpack.allowAnySHA1InWant", "true")
            setVersions(lib = OLD, plugin = NEW)
            git.commitAll()
            val origin = workDir.resolve("origin")
            check(projectDir.renameTo(origin))
            // Unlike `File.toURI()`, it gives `file:///`, which Git requires.
            val url = origin.toPath().toUri().toString()
            projectDir.mkdir()
            git.clone(url, listOf("--quiet", "--depth=1"))

            gradle("publish", env = pushEvent(before)).build()

            publishedIn(remote) shouldBe setOf("plugin:$NEW")
        }

        @Test
        fun `not publish a group of the same version to Maven Local`() {
            val before = git.head()
            setVersions(lib = OLD, plugin = NEW)
            git.commitAll()

            gradle("publishToMavenLocal", env = pushEvent(before)).build()

            publishedIn(mavenLocal) shouldBe setOf("plugin:$NEW")
        }

        @Test
        fun `publish all groups if the previous commit is not known`() {
            gradle("publish", env = pushEvent("0".repeat(40))).build()

            publishedIn(remote) shouldBe setOf("lib:$OLD", "plugin:$OLD")
        }

        @Test
        fun `check a pull request against its base branch`() {
            write("lib/src/main/resources/code.txt", "new")
            git.commitAll()

            val output = gradle("checkVersionIncrement", env = pullRequest).buildAndFail().output

            output shouldContain "`runtimeVersion` must be incremented"
        }

        @Test
        fun `fail the check if the base branch is not fetched`() {
            git.execute("update-ref", "-d", "refs/remotes/origin/master")

            val output = gradle("checkVersionIncrement", env = pullRequest).buildAndFail().output

            output shouldContain "Ensure the workflow fetches the base branch"
        }

        private val pullRequest = mapOf(
            "GITHUB_EVENT_NAME" to "pull_request",
            "GITHUB_BASE_REF" to "master",
            "VERSION_GUARD" to "true"
        )

        private fun pushEvent(before: String): Map<String, String> {
            val event = workDir.resolve("event.json")
            event.writeText("""{ "before": "$before" }""")
            return mapOf(
                "GITHUB_EVENT_NAME" to "push",
                "GITHUB_REF" to "refs/heads/master",
                "GITHUB_EVENT_PATH" to event.absolutePath
            )
        }
    }

    private fun buildScript(): String {
        val classpath = requireNotNull(System.getProperty("buildSrc.classpath"))
            .split(File.pathSeparator)
            .joinToString { "\"${File(it).invariantSeparatorsPath}\"" }
        return """
            buildscript {
                dependencies { classpath(files($classpath)) }
            }

            import io.spine.gradle.publish.CheckVersionGroups
            import io.spine.gradle.publish.PublicationState
            import io.spine.gradle.publish.VersionGroup
            import io.spine.gradle.publish.versionGroups

            apply(from = "version.gradle.kts")
            val remote = uri("${remote.toURI()}")
            val releaseRepo = uri("${releases.toURI()}")

            configure(subprojects.filter { it.name != "docs" }) {
                group = "io.spine.sample"
                apply(plugin = "java-library")
                apply(plugin = "maven-publish")
                afterEvaluate {
                    configure<PublishingExtension> {
                        publications {
                            create<MavenPublication>("maven") { from(components["java"]) }
                        }
                        repositories.maven { url = remote }
                    }
                }
            }

            versionGroups(
                VersionGroup("runtimeVersion", modules = setOf("lib")),
                VersionGroup("toolsVersion", modules = setOf("plugin"), uses = "runtimeVersion"),
                unpublished = setOf("docs")
            )

            tasks.register<PublicationState>("publicationState") {
                hasDisabled.set(true)
                stateFile.set(layout.buildDirectory.file("state.txt"))
                reportFile.set(layout.buildDirectory.file("report.txt"))
            }

            tasks.withType<CheckVersionGroups>().configureEach {
                snapshots.set(remote.toString().removeSuffix("/"))
                releases.set(releaseRepo.toString().removeSuffix("/"))
            }

            tasks.register("printVersions") {
                val versions = allprojects.joinToString { it.name + "=" + it.version }
                doLast { println("versions: " + versions) }
            }
            """
    }

    private fun setVersions(lib: String, plugin: String) = write("version.gradle.kts", """
        extra.set("runtimeVersion", "$lib")
        extra.set("toolsVersion", "$plugin")
        """)

    private fun write(path: String, content: String) {
        projectDir.resolve(path).run {
            parentFile.mkdirs()
            writeText(content.trimIndent())
        }
    }

    /**
     * Makes the Maven metadata of the [module] in the [repository] list only the [version].
     */
    private fun list(module: String, version: String, repository: File) {
        val metadata = repository.resolve("io/spine/sample/$module/maven-metadata.xml")
        metadata.parentFile.mkdirs()
        metadata.writeText(
            "<metadata><versioning><versions><version>$version</version></versions>" +
                    "</versioning></metadata>"
        )
    }

    /**
     * Lists the modules and versions with JARs in the given repository.
     */
    private fun publishedIn(repository: File): Set<String> =
        repository.walk()
            .filter { it.extension == "jar" }
            .map { "${it.parentFile.parentFile.name}:${it.parentFile.name}" }
            .toSet()

    private fun gradle(vararg tasks: String, env: Map<String, String> = emptyMap()): GradleRunner {
        val inherited = System.getenv()
            .filterKeys { it != "CI" && it != "VERSION_GUARD" && !it.startsWith("GITHUB_") }
        return GradleRunner.create()
            .withProjectDir(projectDir)
            .withEnvironment(inherited + env)
            .withArguments(*tasks, "-Dmaven.repo.local=${mavenLocal.absolutePath}", "--stacktrace")
    }
}

private const val OLD = "2.0.0-M2-SNAPSHOT.001"
private const val NEW = "2.0.0-M2-SNAPSHOT.002"
private const val RELEASE = "2.0.0-M2"
