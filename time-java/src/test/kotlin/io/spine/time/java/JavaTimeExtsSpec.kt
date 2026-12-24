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

package io.spine.time.java

import com.google.protobuf.Duration
import com.google.protobuf.timestamp
import io.kotest.matchers.shouldBe
import io.spine.protobuf.Durations2.add
import io.spine.protobuf.Durations2.nanos
import io.spine.protobuf.Durations2.seconds
import io.spine.protobuf.Durations2.toJavaTime
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.time.Instant

@DisplayName("Java Time conversion extensions should")
internal class JavaTimeExtsSpec {

    @Nested
    inner class DurationConversions {
        @Test
        fun toJavaTime() {
            val duration: Duration = add(
                seconds(1234),
                nanos(567_000_000)
            )
            duration.toJavaTime() shouldBe toJavaTime(duration)
        }
    }

    @Nested
    inner class TimestampConversions {
        @Test
        fun instant() {
            val seconds = 1_234L
            val nanos = 567_000_000
            val ts = timestamp {
                this.seconds = seconds
                this.nanos = nanos
            }
            ts.toInstant() shouldBe Instant.ofEpochSecond(seconds, nanos.toLong())
        }
    }
}
