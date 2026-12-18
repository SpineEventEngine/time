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
import io.spine.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static io.spine.base.Time.currentTimeZone;
import static io.spine.time.Asserts.assertTimesEqual;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("`LocalTimes` should")
class LocalTimesTest extends AbstractDateTimeUtilityTest<LocalTime, java.time.LocalTime> {

    /** The count of nanoseconds in one second. */
    @SuppressWarnings("NumericCastThatLosesPrecision") // Known to fit.
    private static final int NANOS_PER_SECOND = (int) TimeUnit.SECONDS.toNanos(1);

    private java.time.LocalTime javaTimeNow;

    LocalTimesTest() {
        super(LocalTimes.class,
              Now::asLocalTime,
              LocalTimes::toString,
              LocalTimes::parse,
              LocalTimes.converter());
    }

    @Override
    void addDefaults(NullPointerTester nullTester) {
        // None.
    }

    @BeforeEach
    void initLocalTimeNow() {
        javaTimeNow = java.time.LocalTime.now(currentTimeZone());
    }

    @Test
    @DisplayName("convert to Java Time value")
    void convertToJavaTime() {
        var now = LocalTimes.of(13, 15);
        var javaTime = now.toJavaTime();

        assertTimesEqual(javaTime, now);
    }

    @Nested
    @DisplayName("create new instance by")
    class Create {

        @Test
        @DisplayName("Java Time value")
        void byJavaTime() {
            var javaTime = java.time.LocalTime.now(currentTimeZone());
            var now = LocalTimes.of(javaTime);

            assertTimesEqual(javaTime, now);
        }

        @Test
        @DisplayName("hours and minutes")
        void createByHoursAndMinutes() {
            var test = LocalTimes.of(javaTimeNow.getHour(),
                                     javaTimeNow.getMinute());

            assertEquals(javaTimeNow.getHour(), test.getHour());
            assertEquals(javaTimeNow.getMinute(), test.getMinute());
        }

        @Test
        @DisplayName("hours, minutes, and seconds")
        void createByHoursMinutesAndSeconds() {
            var test = LocalTimes.of(javaTimeNow.getHour(),
                                     javaTimeNow.getMinute(),
                                     javaTimeNow.getSecond());
            assertEquals(javaTimeNow.getHour(), test.getHour());
            assertEquals(javaTimeNow.getMinute(), test.getMinute());
            assertEquals(javaTimeNow.getSecond(), test.getSecond());
        }

        @Test
        @DisplayName("hours, minutes, seconds, and nanos")
        void createWithNanoPrecision() {
            var test = LocalTimes.of(javaTimeNow.getHour(),
                                     javaTimeNow.getMinute(),
                                     javaTimeNow.getSecond(),
                                     javaTimeNow.getNano());

            assertTimesEqual(javaTimeNow, test);
        }

    }

    @Nested
    @DisplayName("reject")
    class Arguments {

        @Nested
        @DisplayName("hour value which is")
        class Hour {

            @Test
            void negative() {
                assertThrows(
                        ValidationException.class,
                        () -> LocalTimes.of(-2, 20)
                );
            }

            @Test
            @DisplayName("out of 0..23 bounds")
            void outOfBounds() {
                assertThrows(
                        ValidationException.class,
                        () -> LocalTimes.of(24, 0)
                );
            }
        }

        @Nested
        @DisplayName("minutes value which is")
        class Minutes {

            @Test
            @DisplayName("negative")
            void negative() {
                assertThrows(
                        ValidationException.class,
                        () -> LocalTimes.of(0, -20)
                );
            }

            @Test
            @DisplayName("out of 0..59 bounds")
            void outOfBounds() {
                assertThrows(
                        ValidationException.class,
                        () -> LocalTimes.of(0, 60)
                );
            }
        }

        @Nested
        @DisplayName("seconds value which is")
        class Seconds {

            @Test
            @DisplayName("negative")
            void negative() {
                assertThrows(
                        ValidationException.class,
                        () -> LocalTimes.of(0, 0, -50)
                );
            }

            @Test
            @DisplayName("out of 0..59 bounds")
            void outOfBounds() {
                assertThrows(
                        ValidationException.class,
                        () -> LocalTimes.of(0, 0, 60)
                );
            }
        }

        @Nested
        @DisplayName("nano value which is")
        class Nanos {

            @Test
            @DisplayName("negative")
            void negative() {
                assertThrows(
                        ValidationException.class,
                        () -> LocalTimes.of(0, 0, 0, -1)
                );
            }

            @Test
            @DisplayName("out of bounds")
            void outOfBounds() {
                assertThrows(
                        ValidationException.class,
                        () -> LocalTimes.of(0, 0, 0, NANOS_PER_SECOND)
                );
            }
        }
    }

    @Test
    @DisplayName("parse midnight string")
    void midnightString() {
        assertEquals(LocalTime.getDefaultInstance(), LocalTimes.parse("00:00"));
        assertEquals(LocalTime.getDefaultInstance(), LocalTimes.parse("00:00:00"));
    }

    @Test
    @DisplayName("builds a midnight date")
    void buildMidnight() {
        var time = LocalTime.newBuilder()
                .setHour(0)
                .setMinute(0)
                .setSecond(0)
                .build();
        assertEquals(0, time.getHour());
        assertEquals(0, time.getMinute());
        assertEquals(0, time.getSecond());
    }
}
