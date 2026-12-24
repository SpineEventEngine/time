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

import io.spine.time.LocalDate;
import io.spine.time.LocalDates;

import java.io.Serial;

/**
 * The default stringifier for {@link io.spine.time.LocalDate LocalDate} instances.
 */
final class LocalDateStringifier extends JtStringifier<LocalDate, java.time.LocalDate> {

    @Serial
    private static final long serialVersionUID = 0L;
    private static final LocalDateStringifier INSTANCE = new LocalDateStringifier();

    private LocalDateStringifier() {
        super("TimeStringifiers.forLocalDate()",
              java.time.LocalDate::parse,
              LocalDates.converter());
    }

    static LocalDateStringifier instance() {
        return INSTANCE;
    }

    @Serial
    private Object readResolve() {
        return INSTANCE;
    }
}
