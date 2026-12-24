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
import com.google.protobuf.util.Timestamps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import static io.spine.base.Time.currentTime;
import static io.spine.protobuf.Durations2.hours;
import static io.spine.protobuf.Durations2.hoursAndMinutes;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("`ZoneOffsets` should")
@SuppressWarnings("deprecation")
class ZoneOffsetsTest extends AbstractDateTimeUtilityTest<ZoneOffset, java.time.ZoneOffset> {

    /** The count of milliseconds in one second. */
    @SuppressWarnings("NumericCastThatLosesPrecision") // Known to fit.
    private static final int MILLIS_PER_SECOND = (int) TimeUnit.SECONDS.toMillis(1);

    ZoneOffsetsTest() {
        super(ZoneOffsets.class,
              now -> ZoneOffsets.getDefault(),
              ZoneOffsets::toString,
              ZoneOffsets::parse,
              ZoneOffsets.converter());
    }

    @Override
    void addDefaults(NullPointerTester nullTester) {
        // None.
    }

    @Nested
    @DisplayName("create an instance")
    class Create {

        @Test
        @DisplayName("for the current time zone")
        void currentTimeZone() {
            var timeZone = TimeZone.getDefault();
            var zoneOffset = ZoneOffsets.getDefault();

            var now = currentTime();
            var date = Timestamps.toMillis(now);
            var offsetSeconds = timeZone.getOffset(date) / MILLIS_PER_SECOND;

            assertEquals(offsetSeconds, zoneOffset.getAmountSeconds());
        }

        @Test
        @DisplayName("by hour offset")
        void byHourOffset() {
            var twoHours = hours(2);
            assertEquals(twoHours.getSeconds(), ZoneOffsets.ofHours(2).getAmountSeconds());
        }

        @Test
        @DisplayName("by a positive offset of hours and minutes")
        void byHoursAndMinutes() {
            assertEquals(hoursAndMinutes(8, 45).getSeconds(),
                         ZoneOffsets.ofHoursMinutes(8, 45).getAmountSeconds());
        }

        @Test
        @DisplayName("by a negative offset of hours and minutes")
        void byNegativeHoursAndMinutes() {
            assertEquals(hoursAndMinutes(-4, -50).getSeconds(),
                         ZoneOffsets.ofHoursMinutes(-4, -50).getAmountSeconds());
        }
    }

    @Test
    @DisplayName("return UTC for zero offset")
    void zeroOffset() {
        assertSame(ZoneOffsets.utc(), ZoneOffsets.ofSeconds(0));
    }

    @Nested
    @DisplayName("do not accept")
    class Arguments {

        @Test
        @DisplayName("negative hour with positive minutes")
        void negativeHourPositiveMinutes() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ZoneOffsets.ofHoursMinutes(-1, 10)
            );
        }

        @Test
        @DisplayName("positive hour and negative minutes")
        void positiveHourNegativeMinutes() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ZoneOffsets.ofHoursMinutes(1, -10)
            );
        }

        @Test
        @DisplayName("more than 18 hours")
        void over18Hours() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ZoneOffsets.ofHours(18 + 1)
            );
        }

        @Test
        @DisplayName("less than -18 hours")
        void overMinus18Hours() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ZoneOffsets.ofHours(-18 - 1)
            );
        }

        @Test
        @DisplayName("more than 60 minutes")
        void over60Minutes() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ZoneOffsets.ofHoursMinutes(10, 60 + 1)
            );
        }

    }

    @Nested
    @DisplayName("convert to `String`")
    class Stringify {

        @Test
        @DisplayName("positive offset")
        void positive() {
            var positive = ZoneOffsets.ofHoursMinutes(5, 48);
            assertEquals(positive, ZoneOffsets.parse(ZoneOffsets.toString(positive)));
        }

        @Test
        @DisplayName("negative offset")
        void negative() {
            var negative = ZoneOffsets.ofHoursMinutes(-3, -36);
            assertEquals(negative, ZoneOffsets.parse(ZoneOffsets.toString(negative)));
        }
    }

    @Nested
    @DisplayName("parse offset formats")
    class Parse {

        @Test
        @DisplayName("+hhmm")
        void noSeparator() {
            assertEquals(ZoneOffsets.ofHoursMinutes(4, 30), ZoneOffsets.parse("+0430"));
        }

        @Test
        @DisplayName("+hh:mm")
        void withSeparator() {
            assertEquals(ZoneOffsets.ofHoursMinutes(4, 30), ZoneOffsets.parse("+04:30"));
        }

        @Test
        @DisplayName("-hhmm")
        void negativeNoSeparator() {
            assertEquals(ZoneOffsets.ofHoursMinutes(-2, -45), ZoneOffsets.parse("-0245"));
        }

        @Test
        @DisplayName("-hh:mm")
        void negativeWithSeparator() {
            assertEquals(ZoneOffsets.ofHoursMinutes(-2, -45), ZoneOffsets.parse("-02:45"));
        }

        @Test
        @DisplayName("and fail when sign char missing")
        void signCharMissing() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ZoneOffsets.parse("x03:00")
            );
        }
    }
}
