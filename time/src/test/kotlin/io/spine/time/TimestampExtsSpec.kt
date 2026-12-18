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

import com.google.protobuf.Timestamp
import com.google.protobuf.timestamp
import com.google.protobuf.util.Timestamps
import com.google.protobuf.util.Timestamps.between
import com.google.protobuf.util.Timestamps.toMicros
import com.google.protobuf.util.Timestamps.toMillis
import com.google.protobuf.util.Timestamps.toNanos
import io.kotest.matchers.shouldBe
import io.spine.time.given.ImportantTimes.future
import io.spine.time.given.ImportantTimes.inBetween
import io.spine.time.given.ImportantTimes.past
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`Timestamp` Kotlin extensions should")
internal class TimestampExtsSpec {

    private val past: Timestamp = past().toTimestamp()
    private val inBetween: Timestamp = inBetween().toTimestamp()
    private val future: Timestamp = future().toTimestamp()

    @Test
    fun `check if the instance is valid`() {
        val invalid = timestamp { nanos = -1 }
        invalid.isValid() shouldBe false
        future.isValid() shouldBe true
    }

    @Test
    fun `print to string`() {
        future.print() shouldBe Timestamps.toString(future)
    }

    @Nested
    inner class `Convert to` {

        @Test
        fun toMillis() {
            future.toMillis() shouldBe toMillis(future)
        }

        @Test
        fun toMicros() {
            future.toMicros() shouldBe toMicros(future)
        }

        @Test
        fun toNanos() {
            past.toNanos() shouldBe toNanos(past)
        }

    }

    @Nested
    inner class `Tell if this time is` {

        @Test
        fun `before another`() {
            past.isBefore(future) shouldBe true
            future.isBefore(past) shouldBe false
            past.isBefore(past) shouldBe false
        }

        @Test
        fun `after another`() {
            future.isAfter(past) shouldBe true
            past.isAfter(future) shouldBe false
            future.isAfter(future) shouldBe false
        }

        @Test
        fun `between two other`() {
            inBetween.isBetween(past, future) shouldBe true
            past.isBetween(inBetween, future) shouldBe false
        }
    }

    @Nested
    inner class `Provide operators` {

        @Test
        fun compareTo() {
            (past < future) shouldBe true
            (future > past) shouldBe true
            (past > future) shouldBe false
            (future < past) shouldBe false
            @Suppress("KotlinConstantConditions") // serves as documentation
            (future == future) shouldBe true
        }

        @Test
        fun `minus 'Timestamp' calculating distance`() {
            val distance = inBetween - past
            val expected = between(inBetween, past)
            distance shouldBe expected
        }

        @Test
        fun `plus 'Duration'`() {
            val distance = past - inBetween
            val timestamp = past + distance
            timestamp shouldBe inBetween
        }

        @Test
        fun `minus 'Duration'`() {
            val distance = past - future
            val timestamp = future - distance
            timestamp shouldBe past
        }
    }
}
