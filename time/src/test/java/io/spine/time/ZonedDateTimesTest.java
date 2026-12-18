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

package io.spine.time;

import com.google.common.testing.NullPointerTester;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.spine.base.Time.currentTimeZone;
import static io.spine.protobuf.Messages.isNotDefault;
import static io.spine.time.Asserts.assertDatesEqual;
import static io.spine.time.ZonedDateTimes.toJavaTime;
import static io.spine.testing.time.TimeTests.avoidDayEdge;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("`ZonedDateTimes` should")
class ZonedDateTimesTest
        extends AbstractDateTimeUtilityTest<ZonedDateTime, java.time.ZonedDateTime> {

    ZonedDateTimesTest() {
        super(ZonedDateTimes.class,
              Now::asZonedDateTime,
              ZonedDateTimes::toString,
              ZonedDateTimes::parse,
              ZonedDateTimes.converter());
    }

    @Override
    void addDefaults(NullPointerTester nullTester) {
        nullTester.setDefault(ZoneId.class, ZoneIds.systemDefault())
                  .setDefault(LocalDateTime.class, Now.get().asLocalDateTime());

    }

    @Nested
    @DisplayName("create new instance")
    class Create {

        @Test
        @DisplayName("for the current date-time")
        void forCurrentDateTime() {
            avoidDayEdge();
            var now = current();
            var jt = java.time.ZonedDateTime.now(currentTimeZone());

            // Compare only dates as time would be different.
            var ldt = now.getDateTime();
            assertDatesEqual(jt.toLocalDate(), ldt.getDate());

            assertTrue(isNotDefault(ldt.getTime()));
        }

        @Test
        @DisplayName("by Java Time value")
        void byJavaTime() {
            var expected = current();
            assertEquals(expected, ZonedDateTimes.of(toJavaTime(expected)));
        }

        @Test
        @DisplayName("for local date/time and time-zone")
        void byDateTimeAndOffset() {
            var expectedTime = Now.get().asLocalDateTime();
            var expectedZone = ZoneIds.systemDefault();

            var value = ZonedDateTimes.of(expectedTime, expectedZone);
            assertEquals(expectedTime, value.getDateTime());
            assertEquals(expectedZone, value.getZone());
        }
    }

    @Nested
    @DisplayName("reject")
    class Arguments {

        @Test
        @DisplayName("default values")
        void defaultValues() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ZonedDateTimes.of(LocalDateTime.getDefaultInstance(),
                                            ZoneIds.systemDefault())
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> ZonedDateTimes.of(Now.get().asLocalDateTime(),
                                            ZoneId.getDefaultInstance())
            );
        }
    }
}
