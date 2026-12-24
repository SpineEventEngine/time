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

/**
 * An implementation of {@link io.spine.time.Temporal} based on {@link ZonedDateTime}.
 */
@GeneratedMixin
interface ZonedDateTimeTemporal extends TemporalMessage<ZonedDateTime>, ZonedDateTimeOrBuilder {

    /** Obtains the local date and time. */
    default LocalDateTime dateTime() {
        return getDateTime();
    }

    /** Obtains the zone of this date/time. */
    default ZoneId zone() {
        return getZone();
    }

    @Override
    default Instant toInstant() {
        var instant = java.time.ZonedDateTime
                .of(dateTime().toJavaTime(), zone().toJavaTime())
                .toInstant();
        return instant;
    }
}
