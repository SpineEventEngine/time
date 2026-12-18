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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Year;

import static io.spine.base.Time.currentTimeZone;
import static io.spine.time.Asserts.assertDatesEqual;
import static io.spine.time.LocalDates.checkDate;
import static io.spine.testing.time.TimeTests.avoidDayEdge;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("`LocalDates` should")
class LocalDatesTest extends AbstractDateTimeUtilityTest<LocalDate, java.time.LocalDate> {

    LocalDatesTest() {
        super(LocalDates.class,
              Now::asLocalDate,
              LocalDates::toString,
              LocalDates::parse,
              LocalDates.converter());
    }

    @Override
    void addDefaults(NullPointerTester nullTester) {
        nullTester.setDefault(LocalDate.class, current())
                  .setDefault(int.class, 1);

    }

    @Test
    @DisplayName("obtain current date")
    void obtainCurrentDate() {
        avoidDayEdge();
        var today = current();
        var jt = java.time.LocalDate.now(currentTimeZone());
        assertDatesEqual(jt, today);
    }

    @Nested
    @DisplayName("create new instance by")
    class Create {

        @Test
        @DisplayName("year, month, and day")
        void byYearMonthDay() {
            var year = 2014;
            var month = Month.JULY;
            var day = 20;

            var localDate = LocalDates.of(year, month, day);

            assertEquals(year, localDate.getYear());
            assertEquals(month, localDate.getMonth());
            assertEquals(day, localDate.getDay());
        }

        @Test
        @DisplayName("Java Time value")
        void byJavaTime() {
            var jt = java.time.LocalDate.now(currentTimeZone());
            var value = LocalDates.of(jt);
            assertDatesEqual(jt, value);
        }
    }

    @Nested
    @DisplayName("check")
    class Check {

        @Test
        @DisplayName("lower year bound")
        void yearTooLow() {
            assertThrows(
                    ValidationException.class,
                    () -> checkDate(LocalDate.newBuilder()
                                             .setYear(Year.MIN_VALUE - 1)
                                             .build())
            );
        }

        @Test
        @DisplayName("year high bound")
        void yearTooHigh() {
            assertThrows(
                    ValidationException.class,
                    () -> checkDate(LocalDate.newBuilder()
                                             .setYear(Year.MAX_VALUE + 1)
                                             .build())
            );
        }
    }

    @Nested
    @DisplayName("reject")
    class Arguments {

        @Test
        @DisplayName("negative year value")
        void negativeYear() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> LocalDates.of(-1987, Month.AUGUST, 20)
            );
        }

        @Test
        @DisplayName("negative day value")
        void negativeDay() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> LocalDates.of(1987, Month.AUGUST, -20)
            );
        }

        @Test
        @DisplayName("default value in Java Time conversion")
        void defaultForConversion() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> LocalDates.toJavaTime(LocalDate.getDefaultInstance())
            );
        }

        @Test
        @DisplayName("default value in `String` conversion")
        void defaultForString() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> LocalDates.toString(LocalDate.getDefaultInstance())
            );
        }
    }
}
