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

package io.spine.time.given;

import io.spine.string.Stringifiers;
import io.spine.time.Temporals;
import io.spine.time.TimestampTemporal;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public final class ImportantTimes {

    /** Prevents instantiation of this utility class. */
    private ImportantTimes() {
    }

    public static TimestampTemporal past() {
        return parse("1879-03-14T00:00:00Z");
    }

    public static TimestampTemporal inBetween() {
        return parse("2079-03-14T00:00:00Z");
    }

    public static TimestampTemporal future() {
        return parse("2879-03-14T00:00:00Z");
    }

    private static TimestampTemporal parse(String rfcString) {
        var timestamp = Stringifiers.forTimestamp()
                                    .reverse()
                                    .convert(rfcString);
        assertNotNull(timestamp);
        var temporal = Temporals.from(timestamp);
        return (TimestampTemporal) temporal;
    }
}
