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
import static io.spine.time.LocalDates.checkDate;
import static io.spine.time.LocalDates.converter;
import static java.time.ZoneOffset.UTC;
import static java.util.Objects.requireNonNull;

/**
 * An implementation of {@link io.spine.time.Temporal Temporal} based on {@link LocalDate}.
 */
@GeneratedMixin
interface LocalDateTemporal extends TemporalMessage<LocalDate>, LocalDateOrBuilder {

    /**
     * Obtains the year part of this date.
     */
    default int year() {
        return getYear();
    }

    /**
     * Obtains the month part of this date.
     *
     * @see #monthNumber()
     */
    default Month month() {
        return getMonth();
    }

    /**
     * Obtains a number of the month of this date.
     *
     * @see #month()
     */
    default int monthNumber() {
        return getMonthValue();
    }

    @Override
    default Instant toInstant() {
        var localDate = java.time.LocalDate.of(year(), monthNumber(), day());
        var instant = localDate.atStartOfDay().toInstant(UTC);
        return instant;
    }

    /**
     * Obtains number of the day in month.
     *
     * <p>The returned value is from 1 to 31 and is valid for the year and month.
     */
    default int day() {
        return getDay();
    }

    /**
     * Converts this date to a Java Time instance.
     *
     * <p>This value must not be a {@linkplain LocalDate#getDefaultInstance() default
     * instance}: a default {@code LocalDate} has no meaningful month or day, and
     * therefore cannot be represented as a {@link java.time.LocalDate}.
     *
     * @throws IllegalStateException
     *         if this value is a default instance
     */
    default java.time.LocalDate toJavaTime() {
        @SuppressWarnings("ClassReferencesSubclass") // OK for mixins
        var self = (LocalDate) this;
        checkNotDefaultState(self);
        try {
            checkDate(self);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(e);
        }
        var result = converter().reverse().convert(self);
        return requireNonNull(result);
    }
}
