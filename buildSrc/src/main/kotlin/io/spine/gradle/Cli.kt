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

@file:Suppress("unused")

package io.spine.gradle

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.StringWriter
import java.lang.ProcessBuilder.Redirect.PIPE
import org.gradle.api.GradleException
import org.gradle.api.logging.Logger
import org.gradle.api.logging.Logging
import org.gradle.api.provider.ProviderFactory

/**
 * Executes a process from Gradle code.
 *
 * @param workingFolder The directory in which the commands are executed.
 * @param providers If given, the commands are executed via [ProviderFactory.exec]. Pass it when
 *   executing commands at configuration time, because Gradle does not support starting processes
 *   directly at that time if the configuration cache is on.
 */
class Cli(private val workingFolder: File, private val providers: ProviderFactory? = null) {

    /**
     * Executes the given terminal command and retrieves the command output.
     *
     * Runs the given command, the program followed by its arguments, in
     * the [workingFolder].
     *
     * If the execution is successful, returns the command output.
     * Throws an [IllegalStateException] otherwise.
     *
     * @param command the command to execute.
     * @return the standard output as the command wrote it, line breaks included,
     *   decoded as UTF-8.
     * @throws IllegalStateException if the execution fails.
     */
    fun execute(vararg command: String): String = execute(command.asList())

    /**
     * Executes the given terminal command and retrieves the command output.
     *
     * Works like the `vararg` overload, for a command assembled as a list.
     *
     * @param command the command to execute, the program followed by its arguments.
     * @return the standard output as the command wrote it, line breaks included,
     *   decoded as UTF-8.
     * @throws IllegalStateException if the execution fails.
     */
    fun execute(command: List<String>): String {
        val result = if (providers != null) {
            executeVia(providers, command)
        } else {
            executeDirectly(command)
        }
        if (result.exitCode == 0) {
            return result.output
        }
        val commandLine = command.joinToString(" ")
        val nl = System.lineSeparator()
        val errorMsg = "Command `$commandLine` finished with exit code ${result.exitCode}:" +
                "$nl${result.error.trimEnd()}" +
                "$nl${result.output.trimEnd()}."
        throw IllegalStateException(errorMsg)
    }

    /**
     * Executes the given terminal command, which is allowed to fail.
     *
     * The failure is logged at the `info` level.
     *
     * @param command the command to execute, the program followed by its arguments.
     * @return the standard output as the command wrote it, or `null` if the execution fails.
     */
    fun executeOrNull(vararg command: String): String? =
        try {
            execute(*command)
        } catch (e: IllegalStateException) {
            logger.info(e.message)
            null
        }

    private fun executeVia(providers: ProviderFactory, command: List<String>): Result {
        val execution = providers.exec {
            workingDir = workingFolder
            commandLine(command)
            isIgnoreExitValue = true
        }
        return try {
            Result(
                exitCode = execution.result.get().exitValue,
                // `asText` would use the default charset of the JVM.
                output = execution.standardOutput.asBytes.get().toString(Charsets.UTF_8),
                error = execution.standardError.asBytes.get().toString(Charsets.UTF_8)
            )
        } catch (e: GradleException) {
            throw cannotStart(command, e)
        }
    }

    private fun executeDirectly(command: List<String>): Result {
        val outWriter = StringWriter()
        val errWriter = StringWriter()

        val builder = ProcessBuilder(command).apply {
            directory(workingFolder)
            redirectOutput(PIPE)
            redirectError(PIPE)
        }
        val process = try {
            builder.start()
        } catch (e: IOException) {
            throw cannotStart(command, e)
        }

        val outReader = process.inputStream!!.pourTo(outWriter)
        val errReader = process.errorStream!!.pourTo(errWriter)
        val exitCode = process.waitFor()
        // `waitFor()` returns on process exit but does not wait for the reader
        // threads to finish draining the pipes; join them so the buffers hold
        // the complete output before it is read below.
        outReader.join()
        errReader.join()

        return Result(exitCode, output = outWriter.toString(), error = errWriter.toString())
    }

    private fun cannotStart(command: List<String>, cause: Exception) =
        IllegalStateException("Unable to start the command `${command.joinToString(" ")}`.", cause)

    /**
     * The outcome of a command.
     */
    private class Result(val exitCode: Int, val output: String, val error: String)

    private companion object {
        val logger: Logger = Logging.getLogger(Cli::class.java)
    }
}

/**
 * Starts a background thread that reads all of this [InputStream] and appends it
 * to [dest], returning the thread so the caller can [join][Thread.join] it once
 * the process has exited, ensuring the buffer holds the complete output.
 *
 * The text is appended as the process wrote it, line breaks included, so that
 * a multi-line output can be split into lines.
 */
private fun InputStream.pourTo(dest: StringWriter): Thread =
    Thread {
        bufferedReader().use { dest.append(it.readText()) }
    }.also { it.start() }
