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

import io.spine.protobuf.AnyPacker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.truth.extensions.proto.ProtoTruth.assertThat;

/**
 * The implementation base for test suites covering {@link io.spine.time.Temporal}
 * implementations.
 *
 * @param <T>
 *         the type of {@link io.spine.time.Temporal}
 */
abstract class TemporalMessageTest<T extends TemporalMessage<T>> {

    private final Class<T> type;

    /**
     * Constructs the test suite.
     *
     * @param type
     *         the exact runtime type of {@link io.spine.time.Temporal} under the test
     */
    protected TemporalMessageTest(Class<T> type) {
        this.type = checkNotNull(type);
    }

    /**
     * Creates a new non-default valid instance of {@link io.spine.time.Temporal}.
     *
     * <p>A typical implementation obtains the current time value.
     */
    abstract T create();

    @Test
    @DisplayName("convert self to a `Timestamp`")
    void toTimestamp() {
        var temporal = create();
        var timestamp = temporal.toTimestamp();
        var assertTimestamp = assertThat(timestamp);
        assertTimestamp.isNotNull();
        assertTimestamp.isNotEqualToDefaultInstance();
    }

    @Test
    @DisplayName("pack self to Any")
    void toAny() {
        var temporal = create();
        var any = temporal.packed();
        var assertAny = assertThat(any);
        assertAny.isNotNull();
        assertAny.isNotEqualToDefaultInstance();

        var unpacked = AnyPacker.unpack(any);
        assertThat(unpacked).isInstanceOf(type);
    }
}
