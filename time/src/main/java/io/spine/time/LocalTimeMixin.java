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

import static io.spine.time.LocalTimes.converter;
import static java.util.Objects.requireNonNull;

/**
 * A mixin for extending behaviour of {@link LocalTime}.
 *
 * @apiNote This interface does not extend {@link TemporalMessage} because local time cannot
 * be converted to a point in time without additional information such as date and time-zone.
 */
@GeneratedMixin
interface LocalTimeMixin extends LocalTimeOrBuilder {

    /** Obtains an hour of this local time, from 0 to 23. */
    default int hour() {
        return getHour();
    }

    /** Obtains minutes of this local time, from 0 to 59. */
    default int minute() {
        return getMinute();
    }

    /** Obtains seconds of a minute, from 0 to 59. */
    default int second() {
        return getSecond();
    }

    /** Obtains fractions of a second from 0 to 999,999,999. */
    default int nano() {
        return getNano();
    }

    /** Converts this time to a Java Time instance. */
    default java.time.LocalTime toJavaTime() {
        @SuppressWarnings("ClassReferencesSubclass") // OK for mixin.
        var self = (LocalTime) this;
        var result = converter().reverse().convert(self);
        return requireNonNull(result);
    }
}
