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
import com.google.protobuf.Timestamp;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.base.Time.currentTime;
import static io.spine.protobuf.AnyPacker.pack;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("`TimestampTemporal` should")
class TimestampTemporalTest {

    @Test
    @DisplayName("not allow `null` arguments")
    void nullity() {
        var tester = new NullPointerTester()
                .setDefault(TimestampTemporal.class, now())
                .setDefault(Temporal.class, now())
                .setDefault(Timestamp.class, now().toTimestamp())
                .setDefault(Instant.class, now().toInstant());
        tester.testAllPublicStaticMethods(TimestampTemporal.class);
        tester.testAllPublicInstanceMethods(now());
    }

    @Test
    @DisplayName("be instantiable from a plain `Timestamp`")
    void fromTimestamp() {
        var timestamp = currentTime();
        var temporal = Temporals.from(timestamp);
        assertThat(temporal).isInstanceOf(TimestampTemporal.class);
        assertEquals(timestamp, temporal.toTimestamp());
    }

    @Test
    @DisplayName("convert the value to `Any`")
    void convertToAny() {
        var timestamp = currentTime();
        var temporal = Temporals.from(timestamp);
        assertEquals(pack(timestamp), temporal.packed());
    }

    private static TimestampTemporal now() {
        return TimestampTemporal.from(currentTime());
    }
}
