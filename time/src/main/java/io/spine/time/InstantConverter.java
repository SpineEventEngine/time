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

import com.google.common.base.Converter;
import com.google.protobuf.Timestamp;
import io.spine.annotation.Internal;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Converts {@code Timestamp} to {@code Instant}.
 */
@Internal
public final class InstantConverter extends Converter<Instant, Timestamp>
        implements Serializable {

    @Serial
    private static final long serialVersionUID = 0L;
    private static final InstantConverter INSTANCE = new InstantConverter();

    public static Converter<Instant, Timestamp> instance() {
        return INSTANCE;
    }

    public static Converter<Timestamp, Instant> reversed() {
        return instance().reverse();
    }

    @Override
    protected Timestamp doForward(Instant value) {
        checkNotNull(value);
        var result = Timestamp.newBuilder()
                .setSeconds(value.getEpochSecond())
                .setNanos(value.getNano())
                .build();
        return result;
    }

    @Override
    protected Instant doBackward(Timestamp value) {
        checkNotNull(value);
        var result = Instant.ofEpochSecond(value.getSeconds(), value.getNanos());
        return result;
    }

    @Serial
    private Object readResolve() {
        return INSTANCE;
    }
}
