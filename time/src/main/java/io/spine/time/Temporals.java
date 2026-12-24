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

import com.google.protobuf.Message;
import com.google.protobuf.Timestamp;
import io.spine.annotation.Internal;
import io.spine.type.TypeName;

import java.time.Instant;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.time.JavaTimeExtensions.toTimestamp;
import static io.spine.util.Exceptions.newIllegalArgumentException;

/**
 * A factory of {@link Temporal} instances.
 */
@Internal
public final class Temporals {

    /**
     * Prevents the utility class instantiation.
     */
    private Temporals() {
    }

    /**
     * Produces an instance of {@code Temporal} from the given message.
     *
     * <p>If the given message is a {@link Timestamp}, produces a wrapper {@code Temporal} instance.
     * If the given message is a {@code Temporal}, returns it without a change. Otherwise, throws
     * an {@code IllegalArgumentException}.
     *
     * @param value
     *         message to convert
     * @return instance of {@code Temporal}
     */
    @SuppressWarnings("ChainOfInstanceofChecks") // Creating an abstraction over all the time types.
    public static Temporal<?> from(Message value) {
        checkNotNull(value);
        if (value instanceof Temporal) {
            return (Temporal<?>) value;
        } else if (value instanceof Timestamp timestamp) {
            return TimestampTemporal.from(timestamp);
        } else {
            throw newIllegalArgumentException(
                    "The type `%s` cannot represent a point in time.",
                    TypeName.of(value)
            );
        }
    }

    /**
     * Produces an instance of {@code Temporal} from the given {@link java.time.Instant}.
     *
     * @param instant
     *         the instance of {@code Instant} to convert into a {@code Temporal}
     * @return instance of {@code Temporal}
     * @implSpec Converts the given {@code Instant} into a {@code Timestamp} and generates
     *         a {@code Temporal} from the {@code Timestamp}
     */
    public static Temporal<?> from(Instant instant) {
        checkNotNull(instant);
        var timestamp = toTimestamp(instant);
        return from(timestamp);
    }
}
