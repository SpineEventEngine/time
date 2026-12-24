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

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("`ZoneIds` should")
class ZoneIdsTest extends AbstractDateTimeUtilityTest<ZoneId, java.time.ZoneId> {

    ZoneIdsTest() {
        super(ZoneIds.class,
              now -> ZoneIds.systemDefault(),
              ZoneIds::toString,
              ZoneIds::parse,
              ZoneIds.converter());
    }

    @Override
    void addDefaults(NullPointerTester nullTester) {
        // None.
    }

    @Nested
    @DisplayName("Create new instance")
    class Create {

        @Test
        @DisplayName("for the current time-zone")
        void forCurrentTimeZone() {
            assertEquals(java.time.ZoneId.systemDefault()
                                         .getId(),
                         ZoneIds.systemDefault()
                                .getValue());
        }

        @Test
        @DisplayName("by an ID value")
        void byValue() {
            for (var id : java.time.ZoneId.getAvailableZoneIds()) {
                assertEquals(id, ZoneIds.of(id).getValue());
            }
        }

        @Test
        @DisplayName("by Java Time value")
        void byJavaTime() {
            var expected = ZoneIds.systemDefault();
            assertEquals(expected, ZoneIds.of(expected.toJavaTime()));
        }
    }
}
