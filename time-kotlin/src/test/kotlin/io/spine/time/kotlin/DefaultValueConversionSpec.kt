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

@file:OptIn(kotlin.time.ExperimentalTime::class)

package io.spine.time.kotlin

import com.google.protobuf.Duration
import com.google.protobuf.Timestamp
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.spine.time.LocalDate
import io.spine.time.LocalDateTime
import io.spine.time.LocalTime
import io.spine.time.ZoneId
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import io.spine.time.Month as ProtoMonth
import io.spine.time.YearMonth as ProtoYearMonth
import kotlin.time.Duration as KtDuration
import kotlin.time.Instant as KtInstant
import kotlinx.datetime.LocalTime as KtLocalTime

@DisplayName("Conversion of a default value to KotlinX should")
internal class DefaultValueConversionSpec {

    /**
     * These conversions are impossible because a default value carries no
     * meaningful month, date, or zone, so the converter rejects it.
     */
    @Nested
    inner class `reject the default of` {

        @Test
        fun localDate() {
            shouldThrow<IllegalStateException> {
                LocalDate.getDefaultInstance().toKotlinLocalDate()
            }
        }

        @Test
        fun localDateTime() {
            shouldThrow<IllegalStateException> {
                LocalDateTime.getDefaultInstance().toKotlinLocalDateTime()
            }
        }

        @Test
        fun yearMonth() {
            shouldThrow<IllegalStateException> {
                ProtoYearMonth.getDefaultInstance().toKotlinYearMonth()
            }
        }

        @Test
        fun zoneId() {
            shouldThrow<IllegalStateException> {
                ZoneId.getDefaultInstance().toKotlinTimeZone()
            }
        }

        @Test
        fun month() {
            shouldThrow<IllegalStateException> {
                ProtoMonth.MONTH_UNDEFINED.toKotlinMonth()
            }
        }
    }

    /**
     * These conversions are meaningful even for a default value: it maps onto
     * the epoch, a zero duration, or midnight, so the converter is expected to
     * succeed.
     */
    @Nested
    inner class `convert the default of` {

        @Test
        fun `Timestamp to the epoch`() {
            Timestamp.getDefaultInstance().toInstant() shouldBe KtInstant.fromEpochSeconds(0, 0)
        }

        @Test
        fun `Duration to zero`() {
            Duration.getDefaultInstance().toKotlinDuration() shouldBe KtDuration.ZERO
        }

        @Test
        fun `LocalTime to midnight`() {
            LocalTime.getDefaultInstance().toKotlinLocalTime() shouldBe KtLocalTime(0, 0)
        }
    }
}
