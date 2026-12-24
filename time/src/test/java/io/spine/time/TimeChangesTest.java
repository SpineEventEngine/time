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
import io.spine.testing.UtilityClassTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("`TimeChanges` should")
class TimeChangesTest extends UtilityClassTest<TimeChanges> {

    TimeChangesTest() {
        super(TimeChanges.class);
    }

    @Override
    protected void configure(NullPointerTester tester) {
        super.configure(tester);
        tester.setDefault(LocalDate.class, LocalDate.getDefaultInstance())
              .setDefault(LocalTime.class, LocalTime.getDefaultInstance());
        setDefaultsForDeprecatedToo(tester);
    }

    @SuppressWarnings("deprecation")
    private static void setDefaultsForDeprecatedToo(NullPointerTester tester) {
        tester.setDefault(OffsetTime.class, OffsetTime.getDefaultInstance())
              .setDefault(OffsetDateTime.class, OffsetDateTime.getDefaultInstance());
    }

    @Nested
    @DisplayName("fail to create a change for equal values")
    class RejectEqual {

        @Test
        @DisplayName("`LocalDate`")
        void localDates() {
            var today = Now.get().asLocalDate();
            assertThrows(IllegalArgumentException.class, () -> TimeChanges.of(today, today));
        }

        @Test
        @DisplayName("`LocalTime`")
        void localTimes() {
            var now = Now.get().asLocalTime();
            assertThrows(IllegalArgumentException.class, () -> TimeChanges.of(now, now));
        }

        @Test
        @DisplayName("`OffsetTime`")
        @SuppressWarnings("deprecation")
        void offsetTimes() {
            var inLuxembourg = ZoneOffsets.ofHours(1);
            var now = Now.get(inLuxembourg).asOffsetTime();
            assertThrows(IllegalArgumentException.class, () -> TimeChanges.of(now, now));
        }

        @Test
        @DisplayName("`OffsetDateTime`")
        @SuppressWarnings("deprecation")
        void offsetDateTimes() {
            var inLuxembourg = ZoneOffsets.ofHours(1);
            var now = Now.get(inLuxembourg).asOffsetDateTime();
            assertThrows(IllegalArgumentException.class, () -> TimeChanges.of(now, now));
        }
    }

    @Nested
    @DisplayName("create a value of type")
    class Create {

        private LocalTime now;
        private Now inKiev;
        private Now inLuxembourg;

        @BeforeEach
        void setUp() {
            now = Now.get().asLocalTime();
            // Assume it's Summer now.
            inKiev = Now.get(java.time.ZoneId.of("GMT+3"));
            inLuxembourg = Now.get(java.time.ZoneId.of("GMT+2"));
        }

        @Test
        @DisplayName("`LocalDate`")
        void forLocalDates() {
            var today = Now.get().asLocalDate();
            var tomorrow = LocalDates.of(today.toJavaTime().plusDays(1));

            var result = TimeChanges.of(today, tomorrow);

            assertEquals(today, result.getPreviousValue());
            assertEquals(tomorrow, result.getNewValue());
        }

        @Test
        @DisplayName("`LocalTime`")
        void forLocalTimes() {
            var inFiveHours = LocalTimes.of(now.toJavaTime().plusHours(5));

            var result = TimeChanges.of(now, inFiveHours);

            assertEquals(now, result.getPreviousValue());
            assertEquals(inFiveHours, result.getNewValue());
        }

        @Test
        @DisplayName("`OffsetTime`")
        @SuppressWarnings("deprecation")
        void forOffsetTimes() {
            var previousTime = inKiev.asOffsetTime();
            var newTime = inLuxembourg.asOffsetTime();

            var result = TimeChanges.of(previousTime, newTime);

            assertEquals(previousTime, result.getPreviousValue());
            assertEquals(newTime, result.getNewValue());
        }

        @Test
        @DisplayName("`OffsetDateTime`")
        @SuppressWarnings("deprecation")
        void forOffsetDateTimes() {
            var previousDateTime = inKiev.asOffsetDateTime();
            var newDateTime = inLuxembourg.asOffsetDateTime();

            var result = TimeChanges.of(previousDateTime, newDateTime);

            assertEquals(previousDateTime, result.getPreviousValue());
            assertEquals(newDateTime, result.getNewValue());
        }
    }
}
