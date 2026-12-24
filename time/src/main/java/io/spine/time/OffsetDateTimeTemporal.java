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

import java.time.Instant;

/**
 * An implementation of {@link io.spine.time.Temporal} based on {@link OffsetDateTime}.
 *
 * <p>This interface is designed to be implemented by {@code io.spine.time.OffsetDateTime}
 * exclusively. The interface does not add any abstract methods to its message counterpart.
 *
 * @deprecated please use {@link ZonedDateTimeTemporal} instead.
 */
@Deprecated
interface OffsetDateTimeTemporal extends TemporalMessage<OffsetDateTime>, OffsetDateTimeOrBuilder {

    @Override
    default Instant toInstant() {
        var instant = java.time.OffsetDateTime
                .of(getDateTime().toJavaTime(),
                    ZoneOffsets.toJavaTime(getOffset()))
                .toInstant();
        return instant;
    }
}
