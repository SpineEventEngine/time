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

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import java.time.LocalTime as JtLocalTime
import java.time.OffsetTime as JtOffsetTime
import java.time.ZoneOffset as JtZoneOffset
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("Conversion of a default value to Java Time should")
internal class DefaultValueConversionSpec {

    /**
     * The instance conversions (mixin interfaces) reject a default receiver,
     * which is an illegal object state, with an [IllegalStateException].
     */
    @Nested
    inner class `reject a default receiver` {

        @Test
        fun localDate() {
            shouldThrow<IllegalStateException> {
                LocalDate.getDefaultInstance().toJavaTime()
            }
        }

        @Test
        fun localDateTime() {
            shouldThrow<IllegalStateException> {
                LocalDateTime.getDefaultInstance().toJavaTime()
            }
        }

        @Test
        fun zoneId() {
            shouldThrow<IllegalStateException> {
                ZoneId.getDefaultInstance().toJavaTime()
            }
        }
    }

    /**
     * The utility conversions reject a default argument, which is an illegal
     * argument, with an [IllegalArgumentException].
     */
    @Nested
    inner class `reject a default argument` {

        @Test
        fun yearMonth() {
            shouldThrow<IllegalArgumentException> {
                YearMonths.toJavaTime(YearMonth.getDefaultInstance())
            }
        }

        @Test
        fun month() {
            shouldThrow<IllegalArgumentException> {
                Months.toJavaTime(Month.MONTH_UNDEFINED)
            }
        }

        @Test
        fun dayOfWeek() {
            shouldThrow<IllegalArgumentException> {
                DaysOfWeek.toJavaTime(DayOfWeek.DOW_UNDEFINED)
            }
        }

        @Test
        @Suppress("DEPRECATION") // `OffsetDateTime` is superseded by `ZonedDateTime`.
        fun offsetDateTime() {
            shouldThrow<IllegalArgumentException> {
                OffsetDateTimes.toJavaTime(OffsetDateTime.getDefaultInstance())
            }
        }

        @Test
        fun zonedDateTime() {
            shouldThrow<IllegalArgumentException> {
                ZonedDateTimes.toJavaTime(ZonedDateTime.getDefaultInstance())
            }
        }
    }

    /**
     * These conversions are meaningful even for a default value: it maps onto
     * midnight or the UTC zero offset, so the converter is expected to succeed.
     */
    @Nested
    inner class `convert a meaningful default` {

        @Test
        fun `LocalTime to midnight`() {
            LocalTime.getDefaultInstance().toJavaTime() shouldBe JtLocalTime.MIDNIGHT
        }

        @Test
        @Suppress("DEPRECATION") // `ZoneOffsets` is superseded by `ZoneIds`.
        fun `ZoneOffset to UTC`() {
            ZoneOffsets.toJavaTime(ZoneOffset.getDefaultInstance()) shouldBe JtZoneOffset.UTC
        }

        @Test
        @Suppress("DEPRECATION") // `OffsetTimes` is superseded by `LocalTime` + `ZoneId`.
        fun `OffsetTime to midnight at UTC`() {
            OffsetTimes.toJavaTime(OffsetTime.getDefaultInstance()) shouldBe
                    JtOffsetTime.of(JtLocalTime.MIDNIGHT, JtZoneOffset.UTC)
        }
    }
}
