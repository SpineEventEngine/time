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
import static java.time.temporal.ChronoField.MONTH_OF_YEAR;
import static java.util.Objects.requireNonNull;

/**
 * Utilities for working with calendar months.
 */
public final class Months {

    /** Prevents instantiation of this utility class. */
    private Months() {
    }

    static void checkMonth(int month) {
        try {
            MONTH_OF_YEAR.checkValidValue(month);
        } catch (DateTimeException e) {
            throw illegalArgumentWithCauseOf(e);
        }
    }

    /**
     * Creates an instance by the passed number.
     */
    public static Month of(int month) {
        checkMonth(month);
        var result = Month.forNumber(month);
        return requireNonNull(result);
    }

    /**
     * Obtains the month of the passed date.
     */
    public static Month of(java.time.LocalDate date) {
        checkNotNull(date);
        var result = converter().convert(date.getMonth());
        return requireNonNull(result);
    }

    /**
     * Converts the passed Java Time value.
     */
    public static Month of(java.time.Month month) {
        checkNotNull(month);
        var result = converter().convert(month);
        return requireNonNull(result);
    }

    /**
     * Converts the passed instance to the Java Time value.
     *
     * <p>The passed value must be a defined month. {@link Month#MONTH_UNDEFINED}
     * (the default enum value) does not correspond to any {@link java.time.Month}
     * and therefore cannot be converted.
     *
     * @throws IllegalArgumentException
     *         if the passed value is {@code MONTH_UNDEFINED}
     */
    public static java.time.Month toJavaTime(Month value) {
        checkNotNull(value);
        checkMonth(value.getNumber());
        var result = converter().reverse().convert(value);
        return requireNonNull(result);
    }

    /**
     * Obtains the instance of Java Time converter.
     */
    public static SerializableConverter<java.time.Month, Month> converter() {
        return JtConverter.INSTANCE;
    }

    /**
     * Obtains string representation of the passed month.
     *
     * <p>The returned string is an internal representation, and should not be used in
     * the user interface.
     *
     * <p>For displaying a month, please use
     * {@link java.time.Month#getDisplayName(java.time.format.TextStyle, java.util.Locale)
     * java.time.Month.getDisplayName(TextStyle, Locale)}.
     *
     * @see #parse(String)
     */
    public static String toString(Month value) {
        checkNotNull(value);
        var result = TimeStringifiers.forMonth().convert(value);
        return requireNonNull(result);
    }

    /**
     * Parses a month from an internal representation string.
     *
     * @see #toString(Month)
     */
    public static Month parse(String str) {
        checkNotNull(str);
        var converter = TimeStringifiers.forMonth().reverse();
        var result = converter.convert(str);
        return requireNonNull(result);
    }

    /**
     * Converts from Java Time and back.
     */
    private static final class JtConverter extends AbstractConverter<java.time.Month, Month> {

        @Serial
        private static final long serialVersionUID = 0L;
        private static final JtConverter INSTANCE = new JtConverter();

        private JtConverter() {
            super("Months.converter()");
        }

        @Override
        protected Month doForward(java.time.Month month) {
            var result = Month.forNumber(month.getValue());
            return requireNonNull(result);
        }

        @Override
        protected java.time.Month doBackward(Month month) {
            return java.time.Month.of(month.getNumber());
        }

        @Serial
        private Object readResolve() {
            return INSTANCE;
        }
    }
}
