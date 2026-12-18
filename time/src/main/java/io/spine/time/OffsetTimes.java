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
import static java.util.Objects.requireNonNull;

/**
 * Routines for working with {@link OffsetTime}.
 *
 * @deprecated please use {@link LocalTime} in combination with {@link ZoneId}.
 */
@Deprecated
public final class OffsetTimes {

    /** Prevents instantiation of this utility class. */
    private OffsetTimes() {
    }

    /**
     * Obtains offset time using {@code LocalTime} and {@code ZoneOffset}.
     */
    public static OffsetTime of(LocalTime time, ZoneOffset zoneOffset) {
        checkNotNull(time);
        checkNotNull(zoneOffset);
        return create(time, zoneOffset);
    }

    private static OffsetTime create(LocalTime time, ZoneOffset zoneOffset) {
        var result = OffsetTime
                .newBuilder()
                .setTime(time)
                .setOffset(zoneOffset)
                .build();
        return result;
    }

    /**
     * Creates a new instance by the passed Java Time value.
     */
    public static OffsetTime of(java.time.OffsetTime value) {
        checkNotNull(value);
        var result = converter().convert(value);
        return requireNonNull(result);
    }

    /**
     * Converts the passed value to a Java Time instance.
     */
    public static java.time.OffsetTime toJavaTime(OffsetTime value) {
        checkNotNull(value);
        var result = converter().reverse()
                                .convert(value);
        return requireNonNull(result);
    }

    /**
     * Returns an ISO-8601 time string corresponding to the passed value.
     *
     * @deprecated please use {@link java.time.OffsetTime#toString()} instead.
     */
    @Deprecated
    public static String toString(OffsetTime value) {
        checkNotNull(value);
        var result = TimeStringifiers.forOffsetTime().convert(value);
        return requireNonNull(result);
    }

    /**
     * Parses from an ISO-8601 string to {@code OffsetTime}.
     *
     * @deprecated please use {@link java.time.OffsetTime#parse(CharSequence)} instead.
     */
    @Deprecated
    public static OffsetTime parse(String str) {
        checkNotNull(str);
        var converter = TimeStringifiers.forOffsetTime().reverse();
        var result = converter.convert(str);
        return requireNonNull(result);
    }

    /**
     * Obtains the converter from Java Time.
     */
    public static SerializableConverter<java.time.OffsetTime, OffsetTime> converter() {
        return JtConverter.INSTANCE;
    }

    /**
     * Converts from Java Time and back.
     */
    private static final class JtConverter
            extends AbstractConverter<java.time.OffsetTime, OffsetTime> {

        @Serial
        private static final long serialVersionUID = 0L;
        private static final JtConverter INSTANCE = new JtConverter();

        private JtConverter() {
            super("OffsetTimes.converter()");
        }

        @Override
        protected OffsetTime doForward(java.time.OffsetTime value) {
            var lt = value.toLocalTime();
            var zo = value.getOffset();
            return of(LocalTimes.of(lt), ZoneOffsets.of(zo));
        }

        @Override
        protected java.time.OffsetTime doBackward(OffsetTime value) {
            var result = java.time.OffsetTime.of(
                    LocalTimes.toJavaTime(value.getTime()),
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
