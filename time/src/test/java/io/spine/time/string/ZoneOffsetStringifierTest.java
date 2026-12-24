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

package io.spine.time.string;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("`ZoneOffsetStringifier` should")
@SuppressWarnings("deprecation")
class ZoneOffsetStringifierTest extends AbstractStringifierTest<io.spine.time.ZoneOffset> {

    ZoneOffsetStringifierTest() {
        super(TimeStringifiers.forZoneOffset(), io.spine.time.ZoneOffset.class);
    }

    @Override
    protected io.spine.time.ZoneOffset createObject() {
        return io.spine.time.ZoneOffsets.ofHoursMinutes(7, 40);
    }

    @Test
    @DisplayName("Convert negative value")
    void convertNegative() {
        var stringifier = stringifier();
        var negative = io.spine.time.ZoneOffsets.ofHoursMinutes(-3, -45);
        assertEquals(negative, stringifier.reverse()
                                          .convert(stringifier.convert(negative)));
    }
}
