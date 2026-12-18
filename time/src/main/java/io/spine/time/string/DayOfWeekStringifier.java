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

import io.spine.string.SerializableStringifier;
import io.spine.string.Stringifier;
import io.spine.time.DayOfWeek;

import java.io.Serial;

import static io.spine.string.Stringifiers.newForEnum;

/**
 * The default stringifier for {@link io.spine.time.DayOfWeek DayOfWeek} instances.
 */
final class DayOfWeekStringifier extends SerializableStringifier<DayOfWeek> {

    @Serial
    private static final long serialVersionUID = 0L;
    private static final DayOfWeekStringifier INSTANCE = new DayOfWeekStringifier();

    private final Stringifier<DayOfWeek> delegate = newForEnum(DayOfWeek.class);

    private DayOfWeekStringifier() {
        super("TimeStringifiers.forDayOfWeek()");
    }

    @Override
    protected String toString(DayOfWeek dayOfWeek) {
        return delegate.convert(dayOfWeek);
    }

    @Override
    protected DayOfWeek fromString(String s) {
        return delegate.reverse()
                       .convert(s);
    }

    static DayOfWeekStringifier instance() {
        return INSTANCE;
    }

    @Serial
    private Object readResolve() {
        return INSTANCE;
    }
}
