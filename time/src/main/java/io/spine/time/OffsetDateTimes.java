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

import io.spine.time.string.TimeStringifiers;
import io.spine.util.SerializableConverter;

import java.io.Serial;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.time.DtPreconditions.checkNotDefault;
import static java.util.Objects.requireNonNull;

/**
 * Routines for working with {@link io.spine.time.OffsetDateTime}.
 *
 * @deprecated please use {@link ZonedDateTimes} instead.
 */
@Deprecated
public final class OffsetDateTimes {

    /** Prevents instantiation of this utility class. */
    private OffsetDateTimes() {
    }

    /**
     * Creates a new instance with the passed values.
     */
    public static OffsetDateTime of(LocalDate date, LocalTime time, ZoneOffset offset) {
        checkNotNull(date);
        checkNotNull(time);
        checkNotNull(offset);
        return create(date, time, offset);
    }

    /**
     * Creates a new instance based on the passed Java Time value.
     */
    public static OffsetDateTime of(java.time.OffsetDateTime value) {
        checkNotNull(value);
        var result = converter().convert(value);
        return requireNonNull(result);
    }

    private static OffsetDateTime create(LocalDate date, LocalTime time, ZoneOffset offset) {
        var result = OffsetDateTime.newBuilder()
                .setDateTime(LocalDateTimes.of(date, time))
                .setOffset(offset)
                .build();
        return result;
    }

    /**
     * Converts the passed value to a Java Time instance.
     *
     * <p>The passed value must not be a {@linkplain OffsetDateTime#getDefaultInstance()
     * default instance}: a default {@code OffsetDateTime} has no meaningful date, and
     * therefore cannot be represented as a {@link java.time.OffsetDateTime}.
     *
     * @throws IllegalArgumentException
     *         if the passed value is a default instance
     */
    public static java.time.OffsetDateTime toJavaTime(OffsetDateTime value) {
        checkNotDefault(value);
        var result = converter().reverse().convert(value);
        return requireNonNull(result);
    }

    /**
     * Returns an ISO-8601 date/time string corresponding to the passed value.
     *
     * @deprecated please use {@link java.time.OffsetDateTime#toString()} instead.
     */
    @Deprecated
    public static String toString(OffsetDateTime value) {
        checkNotNull(value);
        var result = TimeStringifiers.forOffsetDateTime().convert(value);
        return requireNonNull(result);
    }

    /**
     * Parses from an ISO-8601 date/time string to {@code OffsetDateTime}.
     *
     * @deprecated please use {@link java.time.OffsetDateTime#parse(CharSequence)} instead.
     */
    @Deprecated
    public static OffsetDateTime parse(String value) {
        checkNotNull(value);
        var converter = TimeStringifiers.forOffsetDateTime().reverse();
        var result = converter.convert(value);
        return requireNonNull(result);
    }

    /**
     * Obtains the converter from Java Time and back.
     */
    public static SerializableConverter<java.time.OffsetDateTime, OffsetDateTime> converter() {
        return JtConverter.INSTANCE;
    }

    /**
     * Converts from Java Time and back.
     */
    private static final class JtConverter
            extends AbstractConverter<java.time.OffsetDateTime, OffsetDateTime> {

        @Serial
        private static final long serialVersionUID = 0L;
        private static final JtConverter INSTANCE = new JtConverter();

        private JtConverter() {
            super("OffsetDateTimes.converter()");
        }

        @Override
        protected OffsetDateTime doForward(java.time.OffsetDateTime value) {
            var ld = value.toLocalDate();
            var lt = value.toLocalTime();
            var zo = value.toZonedDateTime().getOffset();
            return create(LocalDates.of(ld),
                          LocalTimes.of(lt),
                          ZoneOffsets.of(zo));
        }

        @Override
        protected java.time.OffsetDateTime doBackward(OffsetDateTime value) {
            var result = java.time.OffsetDateTime.of(
                    LocalDateTimes.toJavaTime(value.getDateTime()),
                    ZoneOffsets.toJavaTime(value.getOffset())
            );
            return result;
        }

        @Serial
        private Object readResolve() {
            return INSTANCE;
        }
    }
}
