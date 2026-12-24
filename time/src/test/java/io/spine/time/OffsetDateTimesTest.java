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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.spine.time.Asserts.assertDatesEqual;
import static io.spine.time.Asserts.assertTimesEqual;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SuppressWarnings("deprecation")
@DisplayName("`OffsetDateTimes` should")
public class OffsetDateTimesTest
        extends AbstractOffsetTimeTest<OffsetDateTime, java.time.OffsetDateTime> {

    private LocalDate date;
    private LocalTime time;

    OffsetDateTimesTest() {
        super(OffsetDateTimes.class,
              Now::asOffsetDateTime,
              OffsetDateTimes::toString,
              OffsetDateTimes::parse,
              OffsetDateTimes.converter());
    }

    @Override
    protected void assertConversionAt(ZoneOffset zoneOffset) {
        var now = Now.get(ZoneOffsets.toJavaTime(zoneOffset));
        var offsetDateTime = now.asOffsetDateTime();
        var str = OffsetDateTimes.toString(offsetDateTime);
        var parsed = OffsetDateTimes.parse(str);

        assertEquals(offsetDateTime, parsed);
    }

    @Override
    void addDefaults(NullPointerTester nullTester) {
        nullTester.setDefault(LocalTime.class, LocalTime.getDefaultInstance())
                  .setDefault(ZoneOffset.class, ZoneOffsets.getDefault())
                  .setDefault(LocalDate.class, LocalDate.getDefaultInstance());

    }

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        var now = Now.get();
        date = now.asLocalDate();
        time = now.asLocalTime();
    }

    @Nested
    @DisplayName("Create new instance with")
    class Create {

        @Test
        @DisplayName("current date/time")
        void currentDateTime() {
            var now = current();
            var jn = io.spine.time.OffsetDateTimes.toJavaTime(now);
            assertEqualDateTime(jn, now);
        }

        @Test
        @DisplayName("date/time at offset")
        void dateTimeAtOffset() {
            var offsetDateTime = OffsetDateTimes.of(date, time, zoneOffset());

            var date = offsetDateTime.getDateTime().getDate();
            LocalDates.checkDate(date);
            var time = offsetDateTime.getDateTime().getTime();
            assertEquals(OffsetDateTimesTest.this.date, date);
            assertEquals(OffsetDateTimesTest.this.time, time);
            assertEquals(zoneOffset(), offsetDateTime.getOffset());
        }
    }

    private static void assertEqualDateTime(java.time.OffsetDateTime jt, OffsetDateTime ot) {
        var dateTime = ot.getDateTime();
        assertDatesEqual(jt.toLocalDate(), dateTime.getDate());
        assertTimesEqual(jt.toLocalTime(), dateTime.getTime());
    }
}
