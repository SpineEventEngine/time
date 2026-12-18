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

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Assertion utilities for date/time tests.
 */
class Asserts {

    /** Prevents instantiation of this utility class. */
    private Asserts() {
    }

    static void assertTimesEqual(java.time.LocalTime jt, LocalTime lt) {
        assertEquals(jt.getHour(), lt.getHour());
        assertEquals(jt.getMinute(), lt.getMinute());
        assertEquals(jt.getSecond(), lt.getSecond());
        assertEquals(jt.getNano(), lt.getNano());
    }

    static void assertDatesEqual(java.time.LocalDate jt, LocalDate ld) {
        assertEquals(jt.getYear(), ld.getYear());
        assertEquals(jt.getMonthValue(), ld.getMonth()
                                           .getNumber());
        assertEquals(jt.getDayOfMonth(), ld.getDay());
    }
}
