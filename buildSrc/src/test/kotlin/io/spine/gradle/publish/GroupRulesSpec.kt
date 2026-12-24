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

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`GroupRules` should")
internal class GroupRulesSpec {

    private val changed = mutableSetOf<String>()
    private val published = mutableSetOf("runtime:$OLD", "tools:$OLD")

    @Nested
    inner class accept {

        @Test
        fun `unchanged groups of the same versions`() {
            check(runtime(OLD), tools(OLD)).shouldBeEmpty()
        }

        @Test
        fun `a changed group with a new version, next to an unchanged one`() {
            changed.add("runtime")
            check(runtime(NEW), tools(OLD)).shouldBeEmpty()

            changed.clear()
            changed.add("tools")
            check(runtime(OLD), tools(NEW)).shouldBeEmpty()
        }

        @Test
        fun `a new version of an unchanged group`() {
            check(runtime(OLD), tools(NEW)).shouldBeEmpty()
        }

        @Test
        fun `a release of the group catching up with the released group it uses`() {
            published.add("runtime:$RELEASE")
            check(runtime(RELEASE, base = RELEASE), tools(RELEASE)).shouldBeEmpty()
        }
    }

    @Nested
    inner class reject {

        @Test
        fun `a changed group of the same version`() {
            changed.add("runtime")
            changed.add("tools")

            val violations = check(runtime(NEW), tools(OLD))

            violations shouldHaveSize 1
            violations.first() shouldContain "`toolsVersion` must be incremented from `$OLD`"
        }

        @Test
        fun `a version lower than the base one`() {
            val violations = check(runtime(OLD), tools("2.0.0-M2-SNAPSHOT.000"))

            violations shouldHaveSize 1
            violations.first() shouldContain "must be greater than `$OLD`"
        }

        @Test
        fun `a new version which is published already`() {
            published.add("tools:$NEW")

            val violations = check(runtime(OLD), tools(NEW))

            violations shouldHaveSize 1
            violations.first() shouldContain "published already"
        }

        @Test
        fun `a new version of a group using an unpublished one`() {
            published.remove("runtime:$OLD")

            val violations = check(runtime(OLD), tools(NEW))

            violations shouldHaveSize 1
            violations.first() shouldContain "`$OLD` of `runtime`, which is not published"
        }

        @Test
        fun `a release version of a group using a snapshot`() {
            val violations = check(runtime(OLD), tools(RELEASE))

            violations shouldHaveSize 1
            violations.first() shouldContain "use the snapshot `$OLD` set by `runtimeVersion`"
        }
    }

    @Nested
    inner class `when publishing` {

        @Test
        fun `accept a new version which is published already, as a run may be repeated`() {
            published.add("tools:$NEW")
            publish(runtime(OLD), tools(NEW)).shouldBeEmpty()
        }

        @Test
        fun `reject a changed group of the same version`() {
            changed.add("runtime")

            val violations = publish(runtime(OLD), tools(NEW))

            violations shouldHaveSize 1
            violations.first() shouldContain "`runtimeVersion` must be incremented from `$OLD`"
        }

        @Test
        fun `reject a group which does not advance, but is not published`() {
            published.remove("runtime:$OLD")

            listOf(OLD, NEW).forEach { version ->
                val violations = publish(runtime(OLD), tools(version))

                violations shouldHaveSize 1
                violations.first() shouldContain "`$OLD` of `runtime` is not published"
            }
        }
    }

    private fun check(vararg groups: GroupState): List<String> = violationsIn(groups, false)

    private fun publish(vararg groups: GroupState): List<String> = violationsIn(groups, true)

    private fun violationsIn(groups: Array<out GroupState>, publishing: Boolean): List<String> {
        val rules = GroupRules(
            changesIn = { sources -> sources.filter { it in changed } },
            isPublished = { artifact, version -> "$artifact:$version" in published },
            publishing = publishing
        )
        return groups.toList().let {
            rules.versionViolationsIn(it) + rules.publicationViolationsIn(it)
        }
    }
}

private const val OLD = "2.0.0-M2-SNAPSHOT.001"
private const val NEW = "2.0.0-M2-SNAPSHOT.002"
private const val RELEASE = "2.0.0-M2"

private fun runtime(version: String, base: String = OLD) = GroupState(
    property = "runtimeVersion",
    version = version,
    baseVersion = base,
    sources = listOf("runtime"),
    artifacts = listOf("runtime")
)

private fun tools(version: String) = GroupState(
    property = "toolsVersion",
    version = version,
    baseVersion = OLD,
    sources = listOf("tools"),
    uses = "runtimeVersion",
    artifacts = listOf("tools")
)
