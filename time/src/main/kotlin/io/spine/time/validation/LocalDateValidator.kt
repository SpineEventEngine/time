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

package io.spine.time.validation

import com.google.auto.service.AutoService
import io.spine.base.FieldPath
import io.spine.string.templateString
import io.spine.time.LocalDate
import io.spine.time.Month
import io.spine.validation.DetectedViolation
import io.spine.validation.FieldViolation
import io.spine.validation.MessageValidator
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.RANGE_VALUE
import java.time.Year
import java.time.YearMonth

/**
 * Validates [LocalDate] messages.
 *
 * Ensures that the day of a month is within the range allowed for the given month.
 * This takes into account the number of days in February in leap years.
 */
@AutoService(MessageValidator::class)
public class LocalDateValidator : MessageValidator<LocalDate> {

    @Suppress("ReturnCount")
    override fun validate(message: LocalDate): List<DetectedViolation> {
        val year = message.year
        val month = message.month
        val day = message.day

        if (month == Month.MONTH_UNDEFINED || month == Month.UNRECOGNIZED) {
             // There is nothing we can do in such a situation because `Month` is an enum.
             // We do not restrict enum field values because it does not have much sense
             // from the domain language point of view.
            return emptyList()
        }

        if (year < Year.MIN_VALUE || year > Year.MAX_VALUE) {
            // This is a safety net for the `YearMonth.of()` call that fails
            // when the year is out of range defined by Java Time.
            // We return an empty list because we have an option-based constraint
            // on the `year` field for these values, and validation will fail in the generated code.
            // We do not want to duplicate the error message for the `year` being out of range.
            return emptyList()
        }

        val daysInMonth = YearMonth.of(year, month.number).lengthOfMonth()
        if (day > daysInMonth) {
            return listOf(invalidDay(day, daysInMonth))
        }
        return emptyList()
    }
}

/**
 * Creates a violation for an invalid day of the month.
 *
 * @param day the invalid day value.
 * @param maxDays the maximum allowed days for the month.
 */
private fun invalidDay(day: Int, maxDays: Int): FieldViolation = FieldViolation(
    message = templateString {
        withPlaceholders = "The ${FIELD_PATH.value.placed} value is out of range" +
                " (${RANGE_VALUE.value.placed}): $day."
        placeholderValue.put(FIELD_PATH.value.name, "day")
        placeholderValue.put(RANGE_VALUE.value.name, "1..$maxDays")
    },
    fieldPath = FieldPath.newBuilder()
        .addFieldName("day")
        .build(),
    fieldValue = day
)
