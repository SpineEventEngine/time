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
import static io.spine.testing.time.TimeTests.avoidDayEdge;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("`YearMonths` should")
class YearMonthsTest extends AbstractDateTimeUtilityTest<YearMonth, java.time.YearMonth> {

    YearMonthsTest() {
        super(YearMonths.class,
              Now::asYearMonth,
              YearMonths::toString,
              YearMonths::parse,
              YearMonths.converter());
    }

    @Override
    void addDefaults(NullPointerTester nullTester) {
        // None.
    }

    private static void assertMonthsEqual(java.time.YearMonth jt, YearMonth value) {
        assertEquals(jt.getYear(), value.getYear());
        assertEquals(jt.getMonthValue(), value.getMonthValue());
    }

    @Nested
    @DisplayName("create new instances")
    class Create {

        @Test
        @DisplayName("for current month")
        void currentMonth() {
            avoidDayEdge();
            assertMonthsEqual(java.time.YearMonth.now(currentTimeZone()), current());
        }

        @Test
        @DisplayName("by year and month")
        void yearMonth() {
            var ym = java.time.YearMonth.now(currentTimeZone());
            assertMonthsEqual(ym, YearMonths.of(ym.getYear(), ym.getMonthValue()));
        }
    }
}
