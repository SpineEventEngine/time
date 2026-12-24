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

import com.google.protobuf.Empty;
import io.spine.base.Time;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static io.spine.time.given.TimestampTemporalTestEnv.assertEqual;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("`Temporal` factory should")
class TemporalsTest {

    @Test
    @DisplayName("create a `Temporal` from a `Timestamp`")
    void timestamp() {
        var timestamp = Time.currentTime();
        var temporal = Temporals.from(timestamp);
        assertEquals(timestamp, temporal.toTimestamp());
    }

    @Test
    @DisplayName("create a `Temporal` from a temporal message")
    void message() {
        TemporalMessage<?> msg = LocalDates.of(1961, Month.APRIL, 12);
        var temporal = Temporals.from(msg);
        assertSame(msg, temporal);
    }

    @Test
    @DisplayName("fail for unknown types")
    void failOtherwise() {
        assertThrows(IllegalArgumentException.class,
                     () -> Temporals.from(Empty.getDefaultInstance()));
    }

    @Test
    @DisplayName("create a `Temporal` from an `Instant`")
    void createFromInstant() {
        var instant = Instant.now();
        var timestamp = Temporals.from(instant);

        assertEqual(timestamp, instant);
    }
}
