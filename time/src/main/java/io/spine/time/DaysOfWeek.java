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
import java.time.DateTimeException;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.util.Exceptions.illegalArgumentWithCauseOf;
import static java.time.temporal.ChronoField.DAY_OF_WEEK;
import static java.util.Objects.requireNonNull;

/**
 * Utilities for working with {@link io.spine.time.DayOfWeek DayOfWeek} instances.
 */
public final class DaysOfWeek {

    /** Prevents instantiation of this utility class. */
    private DaysOfWeek() {
    }

    /**
     * Obtains the week day corresponding to the passed Java Time value.
     */
    public static DayOfWeek of(java.time.DayOfWeek day) {
        checkNotNull(day);
        var result = converter().convert(day);
        return requireNonNull(result);
    }

    private static void checkDay(int day) {
        try {
            DAY_OF_WEEK.checkValidValue(day);
        } catch (DateTimeException e) {
            throw illegalArgumentWithCauseOf(e);
        }
    }

    /**
     * Converts the passed instance to the Java Time value.
     *
     * <p>The passed value must be a defined day. {@link DayOfWeek#DOW_UNDEFINED}
     * (the default enum value) does not correspond to any {@link java.time.DayOfWeek}
     * and therefore cannot be converted.
     *
     * @throws IllegalArgumentException
     *         if the passed value is {@code DOW_UNDEFINED}
     */
    public static java.time.DayOfWeek toJavaTime(DayOfWeek day) {
        checkNotNull(day);
        checkDay(day.getNumber());
        var result = converter().reverse().convert(day);
        return requireNonNull(result);
    }

    /**
     * Obtains string representation of the passed day of week.
     *
     * <p>The returned string is an internal representation, and should not be used
     * in the user interface.
     *
     * <p>For displaying a day of week, please use
     * {@link java.time.DayOfWeek#getDisplayName(java.time.format.TextStyle, java.util.Locale)
     *  java.time.DayOfWeek.getDisplayName(TextStyle, Locale)}.
     *
     * @see #parse(String)
     */
    public static String toString(DayOfWeek value) {
        checkNotNull(value);
        var result = TimeStringifiers.forDayOfWeek().convert(value);
        return requireNonNull(result);
    }

    /**
     * Parses a day of week value from an internal representation string.
     *
     * @see #toString(DayOfWeek)
     */
    public static DayOfWeek parse(String str) {
        checkNotNull(str);
        var converter = TimeStringifiers.forDayOfWeek().reverse();
        return requireNonNull(converter.convert(str));
    }

    /**
     * Obtains the converter from Java Time.
     */
    public static SerializableConverter<java.time.DayOfWeek, DayOfWeek> converter() {
        return JtConverter.INSTANCE;
    }

    /**
     * Converts from Java Time and back.
     */
    private static final class JtConverter
            extends AbstractConverter<java.time.DayOfWeek, DayOfWeek> {

        @Serial
        private static final long serialVersionUID = 0L;
        private static final JtConverter INSTANCE = new JtConverter();

        private JtConverter() {
            super("DaysOfWeek.converter()");
        }

        @Override
        protected DayOfWeek doForward(java.time.DayOfWeek day) {
            var result = DayOfWeek.forNumber(day.getValue());
            return requireNonNull(result);
        }

        @Override
        protected java.time.DayOfWeek doBackward(DayOfWeek day) {
            var result = java.time.DayOfWeek.of(day.getNumber());
            return result;
        }

        @Serial
        private Object readResolve() {
            return INSTANCE;
        }
    }
}
