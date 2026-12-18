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

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Utility class for working with date-time changes.
 */
public final class TimeChanges {

    /** Prevents instantiation of this utility class. */
    private TimeChanges() {
    }

    /**
     * Creates a {@link LocalDateChange} object for the passed previous and new field values of
     * local date.
     *
     * <p>Passed values cannot be equal.
     */
    public static LocalDateChange of(LocalDate previousValue, LocalDate newValue) {
        checkNotEqual(previousValue, newValue);

        var result = LocalDateChange.newBuilder()
                .setPreviousValue(previousValue)
                .setNewValue(newValue)
                .build();
        return result;
    }

    /**
     * Creates a {@link LocalTimeChange} object for the passed previous and new field values of
     * local time.
     *
     * <p>Passed values cannot be equal.
     */
    public static LocalTimeChange of(LocalTime previousValue, LocalTime newValue) {
        checkNotEqual(previousValue, newValue);

        var result = LocalTimeChange.newBuilder()
                .setPreviousValue(previousValue)
                .setNewValue(newValue)
                .build();
        return result;
    }

    /**
     * Creates an {@link OffsetTimeChange} object for the passed previous and new field values of
     * offset time.
     *
     * <p>Passed values cannot be equal.
     *
     * @deprecated please use {@link ZonedDateTime} with a custom change type instead.
     */
    @Deprecated
    public static OffsetTimeChange of(OffsetTime previousValue, OffsetTime newValue) {
        checkNotEqual(previousValue, newValue);

        var result = OffsetTimeChange.newBuilder()
                .setPreviousValue(previousValue)
                .setNewValue(newValue)
                .build();
        return result;
    }

    /**
     * Creates an {@link OffsetDateTimeChange} object for the passed previous and new field values
     * of offset date-time.
     *
     * <p>Passed values cannot be equal.
     *
     * @deprecated please use {@link ZonedDateTime} with a custom change type instead.
     */
    @Deprecated
    public static OffsetDateTimeChange of(OffsetDateTime previousValue, OffsetDateTime newValue) {
        checkNotEqual(previousValue, newValue);

        var result = OffsetDateTimeChange.newBuilder()
                .setPreviousValue(previousValue)
                .setNewValue(newValue)
                .build();
        return result;
    }

    /**
     * Ensures that parameters are not equal.
     *
     * @throws IllegalArgumentException
     *         in case if values are equal
     */
    private static <T> void checkNotEqual(T previousValue, T newValue) {
        checkNotNull(previousValue);
        checkNotNull(newValue);
        checkArgument(!newValue.equals(previousValue),
                      "newValue cannot be equal to previousValue");
    }
}
