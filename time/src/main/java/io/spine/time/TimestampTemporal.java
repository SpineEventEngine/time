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

import com.google.protobuf.Any;
import com.google.protobuf.Timestamp;
import io.spine.annotation.Internal;
import io.spine.protobuf.AnyPacker;

import java.time.Instant;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.protobuf.util.Timestamps.checkValid;
import static java.util.Objects.requireNonNull;

/**
 * An implementation of {@link Temporal} for the Protobuf {@link Timestamp}.
 */
@Internal
public final class TimestampTemporal implements Temporal<TimestampTemporal> {

    private final Timestamp value;

    private TimestampTemporal(Timestamp value) {
        this.value = value;
    }

    /**
     * Creates a new instance with the given {@code Timestamp}.
     *
     * <p>The given value must be valid in terms of {@code Timestamps.checkValid(..)}. Otherwise,
     * an {@code IllegalStateException} is thrown.
     */
    public static TimestampTemporal from(Timestamp value) {
        checkNotNull(value);
        checkValid(value);
        return new TimestampTemporal(value);
    }

    @Override
    public Instant toInstant() {
        var converter = InstantConverter.instance().reverse();
        var result = converter.convert(value);
        return requireNonNull(result);
    }

    @Override
    public Timestamp toTimestamp() {
        return value;
    }

    @Override
    public Any packed() {
        return AnyPacker.pack(value);
    }
}
