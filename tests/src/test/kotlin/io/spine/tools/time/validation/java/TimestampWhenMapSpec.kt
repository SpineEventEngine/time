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

import io.spine.test.tools.validate.anyProtoTimestampMap
import io.spine.test.tools.validate.futureProtoTimestampMap
import io.spine.test.tools.validate.pastProtoTimestampMap
import io.spine.tools.time.validation.java.TimestampFixtures.futureTime
import io.spine.tools.time.validation.java.TimestampFixtures.pastTime
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("If used with a map of Protobuf `Timestamp` values, `(when)` constraint should")
internal class TimestampWhenMapSpec {

    @Nested inner class
    `when given a map with timestamps denoting` {

        @Nested inner class
        `only the past` {

            private val severalPastTimes = mapOf("a" to pastTime(), "b" to pastTime())

            @Test
            fun `throw, if restricted to be in future`() = assertValidationFails {
                futureProtoTimestampMap {
                    value.putAll(severalPastTimes)
                }
            }

            @Test
            fun `pass, if restricted to be in past`() = assertValidationPasses {
                pastProtoTimestampMap {
                    value.putAll(severalPastTimes)
                }
            }

            @Test
            fun `pass, if not restricted at all`() = assertValidationPasses {
                anyProtoTimestampMap {
                    value.putAll(severalPastTimes)
                }
            }
        }

        @Nested inner class
        `only the future` {

            private val severalFutureTimes = mapOf("a" to futureTime(), "b" to futureTime())

            @Test
            fun `throw, if restricted to be in past`() = assertValidationFails {
                pastProtoTimestampMap {
                    value.putAll(severalFutureTimes)
                }
            }

            @Test
            fun `pass, if restricted to be in future`() = assertValidationPasses {
                futureProtoTimestampMap {
                    value.putAll(severalFutureTimes)
                }
            }

            @Test
            fun `pass, if not restricted at all`() = assertValidationPasses {
                anyProtoTimestampMap {
                    value.putAll(severalFutureTimes)
                }
            }
        }

        @Nested inner class
        `a mix of past and future` {

            private val mixedTimes = mapOf("a" to futureTime(), "b" to pastTime())

            @Test
            fun `throw, if restricted to be in future`() = assertValidationFails {
                futureProtoTimestampMap {
                    value.putAll(mixedTimes)
                }
            }

            @Test
            fun `throw, if restricted to be in past`() = assertValidationFails {
                pastProtoTimestampMap {
                    value.putAll(mixedTimes)
                }
            }

            @Test
            fun `pass, if not restricted at all`() = assertValidationPasses {
                anyProtoTimestampMap {
                    value.putAll(mixedTimes)
                }
            }
        }
    }
}
