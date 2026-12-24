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

import io.spine.annotation.GeneratedMixin;

import java.time.Instant;

import static io.spine.time.DtPreconditions.checkNotDefaultState;
import static io.spine.time.LocalDateTimes.converter;
import static java.time.ZoneOffset.UTC;
import static java.util.Objects.requireNonNull;

/**
 * An implementation of {@link Temporal} based on {@link LocalDateTime}.
 */
@GeneratedMixin
interface LocalDateTimeTemporal extends TemporalMessage<LocalDateTime>, LocalDateTimeOrBuilder {

    @Override
    default Instant toInstant() {
        var instant = java.time.LocalDateTime
                .of(getDate().toJavaTime(), getTime().toJavaTime())
                .toInstant(UTC);
        return instant;
    }

    /** Obtains the date part of this date/time instance. */
    default LocalDate date() {
        return getDate();
    }

    /** Obtains the time part of this date/time instance. */
    default LocalTime time() {
        return getTime();
    }

    /**
     * Converts this date/time object to a Java Time instance.
     *
     * <p>This value must not be a {@linkplain LocalDateTime#getDefaultInstance()
     * default instance}: a default {@code LocalDateTime} has no meaningful date, and
     * therefore cannot be represented as a {@link java.time.LocalDateTime}.
     *
     * @throws IllegalStateException
     *         if this value is a default instance
     */
    default java.time.LocalDateTime toJavaTime() {
        @SuppressWarnings("ClassReferencesSubclass") // OK for mixins
        var self = (LocalDateTime) this;
        checkNotDefaultState(self);
        var result = converter().reverse().convert(self);
        return requireNonNull(result);
    }
}
