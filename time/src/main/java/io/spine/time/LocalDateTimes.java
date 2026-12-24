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
import static io.spine.time.LocalDates.checkDate;
import static java.util.Objects.requireNonNull;

/**
 * Utilities for working with {@code LocalDateTime}.
 */
public final class LocalDateTimes {

    /** Prevents instantiation of this utility class. */
    private LocalDateTimes() {
    }

    /**
     * Creates an instance based on the passed Java Time value.
     */
    public static LocalDateTime of(java.time.LocalDateTime value) {
        checkNotNull(value);
        var result = converter().convert(value);
        return requireNonNull(result);
    }

    /**
     * Creates an instance with the passed date and time.
     */
    public static LocalDateTime of(LocalDate date, LocalTime time) {
        checkNotNull(date);
        checkNotNull(time);
        checkDate(date);
        return create(date, time);
    }

    private static LocalDateTime create(LocalDate date, LocalTime time) {
        var result = LocalDateTime.newBuilder()
                .setDate(date)
                .setTime(time)
                .build();
        return result;
    }

    /**
     * Converts the passed value to Java Time.
     *
     * @deprecated please use {@link LocalDateTime#toJavaTime()}
     */
    @Deprecated
    public static java.time.LocalDateTime toJavaTime(LocalDateTime value) {
        checkNotNull(value);
        return value.toJavaTime();
    }

    /**
     * Obtains the converter from Java Time.
     */
    public static SerializableConverter<java.time.LocalDateTime, LocalDateTime> converter() {
        return JtConverter.INSTANCE;
    }

    /**
     * Parses the date-time value from an ISO-8601 format string.
     *
     * @see #toString(LocalDateTime)
     */
    public static LocalDateTime parse(String str) {
        checkNotNull(str);
        var converter = TimeStringifiers.forLocalDateTime().reverse();
        return requireNonNull(converter.convert(str));
    }

    /**
     * Converts a local date-time value into an ISO-8601 format string.
     *
     * @see #parse(String)
     */
    public static String toString(LocalDateTime value) {
        checkNotNull(value);
        var result = TimeStringifiers.forLocalDateTime().convert(value);
        return requireNonNull(result);
    }

    /**
     * Converts from Java Time and back.
     */
    private static final class JtConverter
            extends AbstractConverter<java.time.LocalDateTime, LocalDateTime> {

        @Serial
        private static final long serialVersionUID = 0L;
        private static final JtConverter INSTANCE = new JtConverter();

        private JtConverter() {
            super("LocalDateTimes.converter()");
        }

        @Override
        protected LocalDateTime doForward(java.time.LocalDateTime value) {
            var date = LocalDates.of(value.toLocalDate());
            var time = LocalTimes.of(value.toLocalTime());
            return create(date, time);
        }

        @Override
        protected java.time.LocalDateTime doBackward(LocalDateTime value) {
            var date = value.date().toJavaTime();
            var time = value.time().toJavaTime();
            return java.time.LocalDateTime.of(date, time);
        }

        @Serial
        private Object readResolve() {
            return INSTANCE;
        }
    }
}
