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

import java.time.LocalDate;

import static io.spine.base.Time.currentTimeZone;
import static io.spine.time.Months.checkMonth;
import static io.spine.time.Months.toJavaTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("`Months` should")
class MonthsTest extends AbstractDateTimeUtilityTest<Month, java.time.Month> {

    MonthsTest() {
        super(Months.class,
              Now::asMonth,
              Months::toString,
              Months::parse,
              Months.converter());
    }

    @Override
    void addDefaults(NullPointerTester nullTester) {
        // None.
    }

    @Nested
    @DisplayName("create an instance")
    class Create {

        @Test
        @DisplayName("by `java.time.LocalDate`")
        void fromJavaTimeLocalDate() {
            var today = LocalDate.now(currentTimeZone());
            var month = Months.of(today);

            assertEquals(today.getMonthValue(), month.getNumber());
        }

        @Test
        @DisplayName("by month number")
        void fromNumber() {
            for (var month = java.time.Month.JANUARY.getValue();
                 month <= java.time.Month.DECEMBER.getValue();
                 month++) {
                 assertEquals(month, Months.of(month).getNumber());
            }
        }
    }

    @Nested
    @DisplayName("reject")
    class Arguments {

        @Test
        @DisplayName("invalid month value")
        void outOfBoundsMonth() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> checkMonth(0)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> checkMonth(13)
            );
        }

        @Test
        @DisplayName("invalid `Month` instance")
        void invalidMonth() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> toJavaTime(Month.MONTH_UNDEFINED)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> toJavaTime(Month.UNRECOGNIZED)
            );
        }
    }
}
