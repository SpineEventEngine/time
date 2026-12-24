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

import io.spine.gradle.Cli
import java.io.File
import org.gradle.api.provider.ProviderFactory

/**
 * Executes Git commands in the given directory.
 *
 * The commands are passed without the leading `git`:
 *
 * ```kotlin
 * val commit = Git(rootDir).execute("rev-parse", "HEAD").trim()
 * ```
 *
 * Common commands, such as `clone` and `commit`, have their own methods.
 *
 * @param workingDir The directory in which the commands are executed.
 * @param providers Must be given when executing commands at configuration time. See [Cli].
 * @param beforeExecute Accepts the text of each command, such as `git fetch origin`, before
 *   the command is executed.
 */
class Git(
    workingDir: File,
    providers: ProviderFactory? = null,
    private val beforeExecute: (String) -> Unit = {}
) {

    private val cli = Cli(workingDir, providers)

    /**
     * Executes the Git command with the given arguments.
     *
     * @return the standard output as Git wrote it, line breaks included.
     * @throws IllegalStateException if the execution fails.
     */
    fun execute(vararg args: String): String = execute(args.asList())

    /**
     * Executes the Git command with the given arguments.
     *
     * Works like the `vararg` overload, for arguments assembled as a list.
     *
     * @return the standard output as Git wrote it, line breaks included.
     * @throws IllegalStateException if the execution fails.
     */
    fun execute(args: List<String>): String {
        val command = listOf(COMMAND) + args
        beforeExecute(command.joinToString(" "))
        return cli.execute(command)
    }

    /**
     * Executes the Git command which is allowed to fail.
     *
     * @return the standard output as Git wrote it, or `null` if the execution fails.
     * @see Cli.executeOrNull
     */
    fun executeOrNull(vararg args: String): String? {
        beforeExecute("$COMMAND ${args.joinToString(" ")}")
        return cli.executeOrNull(COMMAND, *args)
    }

    /**
     * Clones the repository into the working directory, which must be empty.
     *
     * @param url The URL of the repository, or the path to it.
     * @param options The options of the `git clone` command.
     * @throws IllegalStateException if the execution fails.
     */
    fun clone(url: String, options: List<String> = emptyList()) {
        execute(listOf("clone") + options + listOf("--", url, "."))
    }

    /**
     * Fetches from the `origin` remote.
     *
     * @param refspec What to fetch. If `null`, the branches configured for the remote are fetched.
     * @throws IllegalStateException if the execution fails.
     */
    fun fetch(refspec: String? = null) {
        execute(listOf("fetch", "origin") + listOfNotNull(refspec))
    }

    /**
     * Sets the configuration option of this repository.
     *
     * @throws IllegalStateException if the execution fails.
     */
    fun config(name: String, value: String) {
        execute("config", name, value)
    }

    /**
     * Stages all the changes in the working tree, including new and deleted files.
     *
     * @throws IllegalStateException if the execution fails.
     */
    fun addAll() {
        execute("add", "--all")
    }

    /**
     * Commits the staged changes. If there are none, creates an empty commit.
     *
     * @throws IllegalStateException if the execution fails.
     */
    fun commit(message: String) {
        execute("commit", "--allow-empty", "--message=$message")
    }

    /**
     * Reads the file at the given [revision].
     *
     * @param revision The commit, or a name resolved to it, such as `origin/master`.
     * @param path The path to the file relative to the root of the repository.
     * @return the content of the file, or `null` if there is no such file at the [revision].
     * @throws IllegalStateException if the file cannot be read for any other reason, e.g.,
     *   if the [revision] is not known.
     */
    fun show(revision: String, path: String): String? =
        try {
            execute("show", "$revision:$path")
        } catch (e: IllegalStateException) {
            val message = e.message.orEmpty()
            // `git show` reports a missing path with these phrasings.
            val missingPath = message.contains("does not exist") ||
                    message.contains("exists on disk, but not in")
            if (!missingPath) {
                throw e
            }
            null
        }

    private companion object {
        const val COMMAND = "git"
    }
}
