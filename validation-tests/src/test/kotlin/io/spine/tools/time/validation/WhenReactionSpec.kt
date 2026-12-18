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

package io.spine.tools.time.validation

import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldInclude
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.protobuf.field
import io.spine.tools.time.validation.java.WhenOption
import io.spine.tools.validation.given.WhenBoolField
import io.spine.tools.validation.given.WhenInt32Field
import io.spine.tools.validation.given.WhenStringField
import io.spine.tools.validation.given.WhenWithInvalidPlaceholders
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`WhenReaction` should reject")
internal class WhenReactionSpec : CompilationErrorTest() {

    @Test
    fun `option on a boolean field`() {
        val message = WhenBoolField.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("value")
        error.message.run {
            shouldContain(field.type.name)
            shouldContain(field.qualifiedName)
            shouldContain("is not supported")
        }
    }

    @Test
    fun `option on an integer field`() {
        val message = WhenInt32Field.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("value")
        error.message.run {
            shouldContain(field.type.name)
            shouldContain(field.qualifiedName)
            shouldContain("is not supported")
        }
    }

    @Test
    fun `option on a string field`() {
        val message = WhenStringField.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("value")
        error.message.run {
            shouldContain(field.type.name)
            shouldContain(field.qualifiedName)
            shouldContain("is not supported")
        }
    }

    @Test
    fun `the error message with unsupported placeholders`() {
        val message = WhenWithInvalidPlaceholders.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("value")
        error.message.run {
            shouldContain(field.qualifiedName)
            shouldContain(WhenOption.NAME)
            shouldContain("unsupported placeholders")
            shouldInclude("[when]")
        }
    }
}
