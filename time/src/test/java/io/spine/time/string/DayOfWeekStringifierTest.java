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

import io.spine.testing.TestValues;
import io.spine.time.DayOfWeek;
import org.junit.jupiter.api.DisplayName;

@DisplayName("`DayOfWeekStringifier` should")
class DayOfWeekStringifierTest extends AbstractStringifierTest<DayOfWeek> {

    DayOfWeekStringifierTest() {
        super(TimeStringifiers.forDayOfWeek(), DayOfWeek.class);
    }

    @Override
    protected DayOfWeek createObject() {
        var randomDay = TestValues.random(DayOfWeek.SUNDAY.getNumber() - 1) + 1;
        return DayOfWeek.forNumber(randomDay);
    }
}
