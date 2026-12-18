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
import com.google.protobuf.Timestamp;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static io.spine.base.Time.currentTime;
import static io.spine.testing.TestValues.random;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("`OffsetTimes` should")
@SuppressWarnings("deprecation")
class OffsetTimesTest extends AbstractOffsetTimeTest<OffsetTime, java.time.OffsetTime> {

    /** The count of nanoseconds in one second. */
    @SuppressWarnings("NumericCastThatLosesPrecision") // Known to fit.
    private static final int NANOS_PER_SECOND = (int) TimeUnit.SECONDS.toNanos(1);
    /** The count of seconds in one minute. */
    @SuppressWarnings("NumericCastThatLosesPrecision") // Known to fit.
    private static final int SECONDS_PER_MINUTE = (int) TimeUnit.MINUTES.toSeconds(1);
    /** The count of minutes in one hour. */
    @SuppressWarnings("NumericCastThatLosesPrecision") // Known to fit.
    private static final int MINUTES_PER_HOUR = (int) TimeUnit.HOURS.toMinutes(1);
    /** The count of hours per day. */
    @SuppressWarnings("NumericCastThatLosesPrecision") // Known to fit.
    private static final int HOURS_PER_DAY = (int) TimeUnit.DAYS.toHours(1);

    OffsetTimesTest() {
        super(OffsetTimes.class,
              Now::asOffsetTime,
              OffsetTimes::toString,
              OffsetTimes::parse,
              OffsetTimes.converter());
    }

    @Override
    protected void assertConversionAt(ZoneOffset zoneOffset) {
        var now = Now.get(ZoneOffsets.toJavaTime(zoneOffset));
        var offsetTime = now.asOffsetTime();
        var str = OffsetTimes.toString(offsetTime);
        var parsed = OffsetTimes.parse(str);
        assertEquals(offsetTime, parsed);
    }

    @Override
    void addDefaults(NullPointerTester nullTester) {
        nullTester.setDefault(Timestamp.class, currentTime())
                  .setDefault(OffsetTime.class, OffsetTime.getDefaultInstance())
                  .setDefault(ZoneOffset.class, zoneOffset())
                  .setDefault(LocalTime.class, LocalTime.getDefaultInstance());
    }

    @Nested
    @DisplayName("create values with")
    class Create {

        @Test
        @DisplayName("current time at offset")
        void nowAtOffset() {
            var zone = ZoneOffsets.toJavaTime(zoneOffset());
            var now = Now.get(zone).asOffsetTime();
            assertEquals(zoneOffset(), now.getOffset());
        }
        @Test
        @DisplayName("local time at offset")
        void localTimeAtOffset() {
            var localTime = generateLocalTime();
            var distantTime = OffsetTimes.of(localTime, zoneOffset());

            assertEquals(localTime, distantTime.getTime());
            assertEquals(zoneOffset(), distantTime.getOffset());
        }
    }

    private static LocalTime generateLocalTime() {
        var hours = random(HOURS_PER_DAY);
        var minutes = random(MINUTES_PER_HOUR);
        var seconds = random(SECONDS_PER_MINUTE);
        var nanos = random(NANOS_PER_SECOND);
        return LocalTimes.of(hours, minutes, seconds, nanos);
    }
}
