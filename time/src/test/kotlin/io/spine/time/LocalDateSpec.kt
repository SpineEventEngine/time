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

package io.spine.time

import io.kotest.matchers.optional.shouldBePresent
import io.kotest.matchers.shouldBe
import io.spine.protobuf.TypeConverter
import io.spine.validation.ConstraintViolation
import java.time.Year.MAX_VALUE
import java.time.Year.MIN_VALUE
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("`LocalDate` should")
internal class LocalDateSpec {

    @Nested
    @DisplayName("validate `year` within range")
    inner class YearRange {

        @ParameterizedTest
        @ValueSource(ints = [MIN_VALUE, 0, 2024, MAX_VALUE])
        fun `allow valid year values`(yearValue: Int) {
            assertDoesNotThrow {
                localDate {
                    year = yearValue
                    month = Month.JANUARY
                    day = 1
                }
            }
        }

        @Test
        fun `detect year value below the minimum`() {
            val yearValue = MIN_VALUE - 1
            val date = LocalDate.newBuilder()
                .setYear(yearValue)
                .setMonth(Month.JANUARY)
                .setDay(1)
                .buildPartial()
            val error = date.validate()
            error.shouldBePresent()
            val violation = error.get().constraintViolationList[0]
            violation.matches(yearValue, "min.value", MIN_VALUE.toString())
        }

        @Test
        fun `detect year value above the maximum`() {
            val yearValue = MAX_VALUE + 1
            val date = LocalDate.newBuilder()
                .setYear(yearValue)
                .setMonth(Month.JANUARY)
                .setDay(1)
                .buildPartial()
            val error = date.validate()
            error.shouldBePresent()
            val violation = error.get().constraintViolationList[0]
            violation.matches(yearValue, "max.value", MAX_VALUE.toString())
        }
    }

    private fun ConstraintViolation.matches(
        yearValue: Int,
        limitKey: String,
        limitValue: String
    ) {
        fieldPath.getFieldName(0) shouldBe "year"
        val value = TypeConverter.toObject(fieldValue, Int::class.javaObjectType)
        value shouldBe yearValue
        message.placeholderValueMap[limitKey] shouldBe limitValue
    }
}
