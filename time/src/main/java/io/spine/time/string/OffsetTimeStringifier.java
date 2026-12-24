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

package io.spine.time.string;

import java.io.Serial;

/**
 * Default stringifier for {@link io.spine.time.OffsetTime}.
 *
 * @deprecated please use {@link ZonedDateTimeStringifier}.
 */
@Deprecated
final class OffsetTimeStringifier
        extends JtStringifier<io.spine.time.OffsetTime, java.time.OffsetTime> {

    @Serial
    private static final long serialVersionUID = 0L;
    private static final OffsetTimeStringifier INSTANCE = new OffsetTimeStringifier();

    private OffsetTimeStringifier() {
        super("TimeStringifiers.forOffsetTime()",
              java.time.OffsetTime::parse,
              io.spine.time.OffsetTimes.converter());
    }

    static OffsetTimeStringifier instance() {
        return INSTANCE;
    }

    @Serial
    private Object readResolve() {
        return INSTANCE;
    }
}
