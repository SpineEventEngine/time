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

package io.spine.tools.time.validation.java

import io.spine.base.FieldPath
import io.spine.server.query.select
import io.spine.string.Placeholder
import io.spine.time.validation.Time.FUTURE
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.ast.isMap
import io.spine.tools.compiler.ast.isRepeatedMessage
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.jvm.CodeBlock
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.JavaValueConverter
import io.spine.tools.compiler.jvm.ReadVar
import io.spine.tools.compiler.jvm.StringLiteral
import io.spine.tools.compiler.jvm.call
import io.spine.tools.compiler.jvm.field
import io.spine.tools.time.validation.TimeFieldType.TFT_TEMPORAL
import io.spine.tools.time.validation.TimeFieldType.TFT_TIMESTAMP
import io.spine.tools.time.validation.WhenField
import io.spine.tools.validation.java.expression.EmptyFieldCheck
import io.spine.tools.validation.java.expression.JsonExtensionsClass
import io.spine.tools.validation.java.expression.SpineTime
import io.spine.tools.validation.java.expression.TimestampsClass
import io.spine.tools.validation.java.expression.constraintViolation
import io.spine.tools.validation.java.expression.joinToString
import io.spine.tools.validation.java.expression.orElse
import io.spine.tools.validation.java.expression.resolve
import io.spine.tools.validation.java.expression.stringify
import io.spine.tools.validation.java.expression.templateString
import io.spine.tools.validation.java.generate.MessageScope.message
import io.spine.tools.validation.java.generate.OptionGeneratorWithConverter
import io.spine.tools.validation.java.generate.SingleOptionCode
import io.spine.tools.validation.java.generate.ValidateScope.parentName
import io.spine.tools.validation.java.generate.ValidateScope.parentPath
import io.spine.tools.validation.java.generate.ValidateScope.violations
import io.spine.validation.ConstraintViolation
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.FIELD_TYPE
import io.spine.validation.StandardPlaceholder.FIELD_VALUE
import io.spine.validation.StandardPlaceholder.PARENT_TYPE
import io.spine.validation.StandardPlaceholder.WHEN_IN

/**
 * The generator for the `(when)` option.
 */
internal class WhenGenerator : OptionGeneratorWithConverter() {

    /**
     * All `(when)` fields in the current compilation process.
     */
    private val allWhenFields by lazy {
        querying.select<WhenField>()
            .all()
    }

    override fun codeFor(type: TypeName): List<SingleOptionCode> =
        allWhenFields
            .filter { it.id.type == type }
            .map { GenerateWhen(it, converter).code() }
}

/**
 * Generates code for a single application of the `(when)` option
 * represented by the [view].
 */
private class GenerateWhen(
    private val view: WhenField,
    override val converter: JavaValueConverter
) : EmptyFieldCheck {

    private val field = view.subject
    private val fieldType = field.type
    private val declaringType = field.declaringType
    private val fieldValue = message.field(field).getter<Any>()

    /**
     * Returns the generated code.
     */
    fun code(): SingleOptionCode = when {
        fieldType.isMessage -> validateTime(fieldValue)
        fieldType.isRepeatedMessage ->
            CodeBlock(
                """
                for (var element : $fieldValue) {
                    ${validateTime(ReadVar("element"))}
                }
                """.trimIndent()
            )

        fieldType.isMap ->
            CodeBlock(
                """
                for (var element : $fieldValue.values()) {
                    ${validateTime(ReadVar("element"))}
                }
                """.trimIndent()
            )

        else -> unsupportedFieldType()
    }.run { SingleOptionCode(this) }

    /**
     * Yields an expression to check if the provided [fieldValue] matches
     * the time [restriction][WhenField.getBound].
     *
     * The reported violations are appended to the [violations] list, if any.
     *
     * Depending on the field type, the method uses either Protobuf's
     * [Timestamps.compare()][com.google.protobuf.util.Timestamps.compare]
     * or Spine's [Temporal.isInPast()][io.spine.time.Temporal.isInPast] and
     * [Temporal.isInFuture()][io.spine.time.Temporal.isInFuture] methods.
     */
    private fun validateTime(fieldValue: Expression<Any>): CodeBlock {
        val isTimeOutOfBound = when (view.type) {
            TFT_TIMESTAMP -> {
                val operator = if (view.bound == FUTURE) "<" else ">"
                "$TimestampsClass.compare($fieldValue, $SpineTime.currentTime()) $operator 0"
            }

            TFT_TEMPORAL -> {
                val checkBound = if (view.bound == FUTURE) "isInPast" else "isInFuture"
                "$fieldValue.$checkBound()"
            }

            else -> unsupportedFieldType()
        }
        return CodeBlock(
            """
            if (!${field.hasDefaultValue()} && $isTimeOutOfBound) {
                var fieldPath = ${parentPath.resolve(field.name)};
                var typeName =  ${parentName.orElse(declaringType)};
                var violation = ${violation(ReadVar("fieldPath"), ReadVar("typeName"), fieldValue)};
                $violations.add(violation);
            }
            """.trimIndent()
        )
    }

    private fun violation(
        fieldPath: Expression<FieldPath>,
        typeName: Expression<io.spine.type.TypeName>,
        fieldValue: Expression<*>,
    ): Expression<ConstraintViolation> {
        val typeNameStr = typeName.stringify()
        val placeholders = supportedPlaceholders(fieldPath, typeNameStr, fieldValue)
        val errorMessage = templateString(view.errorMessage, placeholders, WhenOption.NAME)
        return constraintViolation(errorMessage, typeNameStr, fieldPath, fieldValue)
    }

    private fun supportedPlaceholders(
        fieldPath: Expression<FieldPath>,
        typeName: Expression<String>,
        fieldValue: Expression<*>,
    ): Map<Placeholder, Expression<String>> = mapOf(
        FIELD_PATH.value to fieldPath.joinToString(),
        FIELD_VALUE.value to JsonExtensionsClass.call("toCompactJson", fieldValue),
        FIELD_TYPE.value to StringLiteral(fieldType.name),
        PARENT_TYPE.value to typeName,
        WHEN_IN.value to StringLiteral("${view.bound}".lowercase())
    )

    private fun unsupportedFieldType(): Nothing =
        error(
            "The field type `${field.type.name}` is not supported by `${this::class.simpleName}`." +
                    " Please ensure that the supported field types in this generator match those" +
                    " used by the reaction, which verified `${view::class.simpleName}`."
        )
}
