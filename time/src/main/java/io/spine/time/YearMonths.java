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
 * Utilities for working with {@code YearMonth} values.
 */
public final class YearMonths {

    /** Prevents instantiation of this utility class. */
    private YearMonths() {
    }

    /**
     * Creates an instance with the passed year and month.
     */
    public static YearMonth of(int year, int month) {
        return create(year, month);
    }

    private static YearMonth create(int year, int month) {
        Months.checkMonth(month);
        var result = YearMonth.newBuilder()
                .setYear(year)
                .setMonth(Months.of(month))
                .build();
        return result;
    }

    /**
     * Converts the passed Java Time value.
     */
    public static YearMonth of(java.time.YearMonth value) {
        checkNotNull(value);
        var result = converter().convert(value);
        return requireNonNull(result);
    }

    /**
     * Converts the passed value to a Java Time instance.
     *
     * <p>The passed value must not be a {@linkplain YearMonth#getDefaultInstance()
     * default instance}: a default {@code YearMonth} has no meaningful month, and
     * therefore cannot be represented as a {@link java.time.YearMonth}.
     *
     * @throws IllegalArgumentException
     *         if the passed value is a default instance
     */
    public static java.time.YearMonth toJavaTime(YearMonth value) {
        checkNotDefault(value);
        var result = converter().reverse().convert(value);
        return requireNonNull(result);
    }

    /**
     * Obtains the converter from Java Time and back.
     */
    public static SerializableConverter<java.time.YearMonth, YearMonth> converter() {
        return JtConverter.INSTANCE;
    }

    /**
     * Parses a year-month from the passed string.
     *
     * @see #toString(YearMonth)
     */
    public static YearMonth parse(String str) {
        checkNotNull(str);
        var converter = TimeStringifiers.forYearMonth().reverse();
        var result = converter.convert(str);
        return requireNonNull(result);
    }

    /**
     * Converts the passed value into an ISO-8601 year-month string, such as {@code "2018-06"}.
     *
     * @see #parse(String)
     */
    public static String toString(YearMonth value) {
        checkNotNull(value);
        checkNotDefault(value);
        var result = TimeStringifiers.forYearMonth().convert(value);
        return requireNonNull(result);
    }

    /**
     * Converts from Java Time and back.
     */
    private static final class JtConverter
            extends AbstractConverter<java.time.YearMonth, YearMonth> {

        @Serial
        private static final long serialVersionUID = 0L;
        private static final JtConverter INSTANCE = new JtConverter();

        private JtConverter() {
            super("YearMonths.converter()");
        }

        @Override
        protected YearMonth doForward(java.time.YearMonth value) {
            var result = create(value.getYear(), value.getMonthValue());
            return result;
        }

        @Override
        protected java.time.YearMonth doBackward(YearMonth value) {
            var result = java.time.YearMonth
                    .of(value.getYear(), value.getMonthValue());
            return result;
        }

        @Serial
        private Object readResolve() {
            return INSTANCE;
        }
    }
}
