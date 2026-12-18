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

import io.spine.test.tools.validate.anySpineTemporals
import io.spine.test.tools.validate.futureSpineTemporals
import io.spine.test.tools.validate.pastSpineTemporals
import io.spine.tools.time.validation.java.TemporalFixtures.futureTime
import io.spine.tools.time.validation.java.TemporalFixtures.pastTime
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("If used with repeated `Temporal`, `(when)` constraint should")
internal class TemporalRepeatedWhenSpec {

    @Nested inner class
    `denoting only the past` {

        private val severalPastTimes = listOf(pastTime(), pastTime(), pastTime())

        @Test
        fun `throw, if restricted to be in future`() = assertValidationFails {
            futureSpineTemporals {
                value.addAll(severalPastTimes)
            }
        }

        @Test
        fun `pass, if restricted to be in past`() = assertValidationPasses {
            pastSpineTemporals {
                value.addAll(severalPastTimes)
            }
        }

        @Test
        fun `pass, if not restricted at all`() = assertValidationPasses {
            anySpineTemporals {
                value.addAll(severalPastTimes)
            }
        }
    }

    @Nested inner class
    `denoting only the future` {

        private val severalFutureTimes = listOf(futureTime(), futureTime(), futureTime())

        @Test
        fun `throw, if restricted to be in past`() = assertValidationFails {
            pastSpineTemporals {
                value.addAll(severalFutureTimes)
            }
        }

        @Test
        fun `pass, if restricted to be in future`() = assertValidationPasses {
            futureSpineTemporals {
                value.addAll(severalFutureTimes)
            }
        }

        @Test
        fun `pass, if not restricted at all`() = assertValidationPasses {
            anySpineTemporals {
                value.addAll(severalFutureTimes)
            }
        }
    }

    @Nested inner class
    `with a single past time within the future times` {

        private val severalFutureAndPast = listOf(futureTime(), pastTime(), futureTime())

        @Test
        fun `throw, if restricted to be in future`() = assertValidationFails {
            futureSpineTemporals {
                value.addAll(severalFutureAndPast)
            }
        }

        @Test
        fun `throw, if restricted to be in past`() = assertValidationFails {
            pastSpineTemporals {
                value.addAll(severalFutureAndPast)
            }
        }

        @Test
        fun `pass, if not restricted at all`() = assertValidationPasses {
            anySpineTemporals {
                value.addAll(severalFutureAndPast)
            }
        }
    }

    @Nested inner class
    `with a single future time within the past times` {

        private val severalPastAndFuture = listOf(pastTime(), futureTime(), pastTime())

        @Test
        fun `throw, if restricted to be in future`() = assertValidationFails {
            futureSpineTemporals {
                value.addAll(severalPastAndFuture)
            }
        }

        @Test
        fun `throw, if restricted to be in past`() = assertValidationFails {
            pastSpineTemporals {
                value.addAll(severalPastAndFuture)
            }
        }

        @Test
        fun `pass, if not restricted at all`() = assertValidationPasses {
            anySpineTemporals {
                value.addAll(severalPastAndFuture)
            }
        }
    }
}
