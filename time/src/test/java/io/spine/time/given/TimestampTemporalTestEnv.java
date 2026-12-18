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

import com.google.protobuf.Timestamp;
import io.spine.time.Temporal;
import io.spine.time.Temporals;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class TimestampTemporalTestEnv {

    /**
     * Prevents the utility class instantiation.
     */
    private TimestampTemporalTestEnv() {
    }

    public static void assertEqual(Temporal<?> temporal, Instant instant) {
        assertEquals(temporal.toInstant(), instant);
    }

    public static void assertEqual(Timestamp timestamp, Instant instant) {
        assertEqual(Temporals.from(timestamp), instant);
    }
}
