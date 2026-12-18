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
 * Utilities for working with {@code ZonedDateTime}.
 */
public final class ZonedDateTimes {

    /** Prevents instantiation of this utility class. */
    private ZonedDateTimes() {
    }

    /**
     * Obtains the zoned time for the local date-time at the passed time zone.
     */
    public static ZonedDateTime of(LocalDateTime dateTime, ZoneId zone) {
        checkNotDefault(dateTime);
        checkNotDefault(zone);
        return create(dateTime, zone);
    }

    private static ZonedDateTime create(LocalDateTime dateTime, ZoneId zone) {
        var result = ZonedDateTime.newBuilder()
                .setDateTime(dateTime)
                .setZone(zone)
                .build();
        return result;
    }

    /**
     * Creates the instance by the passed Java Time value.
     */
    public static ZonedDateTime of(java.time.ZonedDateTime value) {
        checkNotNull(value);
        var result = converter().convert(value);
        return requireNonNull(result);
    }

    /**
     * Converts the passed value to a Java Time instance.
     *
     * <p>The passed value must not be a {@linkplain ZonedDateTime#getDefaultInstance()
     * default instance}: a default {@code ZonedDateTime} has no meaningful date or
     * zone, and therefore cannot be represented as a {@link java.time.ZonedDateTime}.
     *
     * @throws IllegalArgumentException
     *         if the passed value is a default instance
     */
    public static java.time.ZonedDateTime toJavaTime(ZonedDateTime value) {
        checkNotDefault(value);
        var result = converter().reverse().convert(value);
        return requireNonNull(result);
    }

    /**
     * Converts the passed value to an ISO-8601 zoned date/time string.
     */
    public static String toString(ZonedDateTime value) {
        checkNotNull(value);
        var result = TimeStringifiers.forZonedDateTime().convert(value);
        return requireNonNull(result);
    }

    /**
     * Parses the ISO-8601 string representation of the zoned date-time value.
     */
    public static ZonedDateTime parse(String str) {
        checkNotNull(str);
        var converter = TimeStringifiers.forZonedDateTime().reverse();
        var result = converter.convert(str);
        return requireNonNull(result);
    }

    /**
     * Obtains the converter from Java Time and back.
     */
    public static SerializableConverter<java.time.ZonedDateTime, ZonedDateTime> converter() {
        return JtConverter.INSTANCE;
    }

    /**
     * Converts from Java Time and back.
     */
    private static final class JtConverter
            extends AbstractConverter<java.time.ZonedDateTime, ZonedDateTime> {

        @Serial
        private static final long serialVersionUID = 0L;
        private static final JtConverter INSTANCE = new JtConverter();

        private JtConverter() {
            super("ZonedDateTimes.converter()");
        }

        @Override
        protected ZonedDateTime doForward(java.time.ZonedDateTime value) {
            var dateTime = LocalDateTimes.of(value.toLocalDateTime());
            var zoneId = ZoneIds.of(value.getZone());
            return create(dateTime, zoneId);
        }

        @Override
        protected java.time.ZonedDateTime doBackward(ZonedDateTime value) {
            var dateTime = value.dateTime().toJavaTime();
            var zoneId = value.zone().toJavaTime();
            return java.time.ZonedDateTime.of(dateTime, zoneId);
        }

        @Serial
        private Object readResolve() {
            return INSTANCE;
        }
    }
}
