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

import com.google.protobuf.Message;
import com.google.protobuf.Timestamp;
import io.spine.util.Preconditions2;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.util.Exceptions.newIllegalArgumentException;
import static io.spine.util.Preconditions2.checkNotDefaultArg;

/**
 * Precondition routines specific to date/time.
 */
final class DtPreconditions {

    /** Prevents instantiation of this utility class. */
    private DtPreconditions() {
    }

    /**
     * Ensures that the passed value is greater than zero.
     */
    static void checkPositive(long value) {
        if (value <= 0) {
            throw newIllegalArgumentException("value (%d) must be positive", value);
        }
    }

    /**
     * Ensures that a target value is in between passed bounds.
     */
    static void checkBounds(int value, String paramName, int lowBound, int highBound) {
        checkNotNull(paramName);
        if (!isBetween(value, lowBound, highBound)) {
            throw newIllegalArgumentException("%s (%d) should be in bounds [%d, %d] inclusive",
                                              paramName, value, lowBound, highBound);
        }
    }

    private static boolean isBetween(int value, int lowBound, int highBound) {
        return lowBound <= value && value <= highBound;
    }

    /**
     * Ensures that the passed message, which is a method argument, is neither
     * {@code null} nor default.
     *
     * @throws NullPointerException
     *         if the passed message is {@code null}
     * @throws IllegalArgumentException
     *         if the passed message is a default instance
     */
    static void checkNotDefault(Message dateTimeValue) {
        checkNotNull(dateTimeValue);
        checkNotDefaultArg(dateTimeValue,
                           "Date-time value of class `%s` cannot have a default value.",
                           dateTimeValue.getClass()
                                        .getName());
    }

    /**
     * Ensures that the passed message, which represents the state of an object,
     * is neither {@code null} nor default.
     *
     * @throws NullPointerException
     *         if the passed message is {@code null}
     * @throws IllegalStateException
     *         if the passed message is a default instance
     */
    static void checkNotDefaultState(Message dateTimeValue) {
        checkNotNull(dateTimeValue);
        Preconditions2.checkNotDefaultState(
                dateTimeValue,
                "Date-time value of class `%s` cannot be in the default state.",
                dateTimeValue.getClass().getName()
        );
    }

    /**
     * Ensures that {@code periodStart < periodEnd}.
     */
    static <T extends Comparable<T>> void checkPeriod(T periodStart, T periodEnd) {
        var checkResult = periodStart.compareTo(periodEnd) < 0;
        checkArgument(checkResult,
                      "Period start `%s` must be earlier than period end `%s`.",
                      periodStart,
                      periodEnd);
    }

    /**
     * Ensures that {@code periodStart < periodEnd}.
     */
    static void checkPeriod(Timestamp periodStart, Timestamp periodEnd) {
        var start = TimestampTemporal.from(periodStart);
        var end = TimestampTemporal.from(periodEnd);
        checkPeriod(start, end);
    }

    static <T extends Temporal<?>> void checkSameType(T first, T second) {
        Class<?> firstClass = first.getClass();
        Class<?> otherClass = second.getClass();
        checkArgument(firstClass.equals(otherClass),
                      "Expected an instance of `%s` but got `%s`.",
                      firstClass.getCanonicalName(),
                      otherClass.getCanonicalName());
    }
}
