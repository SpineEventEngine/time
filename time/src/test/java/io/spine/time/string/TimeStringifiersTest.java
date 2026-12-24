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

import io.spine.string.Stringifier;
import io.spine.string.StringifierRegistry;
import io.spine.testing.UtilityClassTest;
import io.spine.time.LocalDate;
import io.spine.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.time.string.TimeStringifiers.forLocalDate;
import static io.spine.time.string.TimeStringifiers.forLocalTime;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("`TimeStringifiers` should")
class TimeStringifiersTest extends UtilityClassTest<TimeStringifiers> {

    TimeStringifiersTest() {
        super(TimeStringifiers.class);
    }

    @Test
    @DisplayName("register stringifiers for standard types")
    void registerStringifiers() {
        assertStringifier(LocalDate.class, forLocalDate());
        assertStringifier(LocalTime.class, forLocalTime());

        assertDeprecatedStringifiersToo();
    }

    @SuppressWarnings("deprecation")
    private static void assertDeprecatedStringifiersToo() {
        assertStringifier(io.spine.time.ZoneOffset.class,
                          TimeStringifiers.forZoneOffset());
        assertStringifier(io.spine.time.OffsetDateTime.class,
                          TimeStringifiers.forOffsetDateTime());
        assertStringifier(io.spine.time.OffsetTime.class,
                          TimeStringifiers.forOffsetTime());
    }

    private static <T> void assertStringifier(Class<T> dataClass, Stringifier<T> stringifier) {
        Stringifier<?> current = stringifierOf(dataClass);
        assertEquals(stringifier, current);
    }

    private static Stringifier<Object> stringifierOf(Class<?> cls) {
        var stringifier = StringifierRegistry.instance().find(cls);
        assertThat(stringifier).isPresent();
        return stringifier.get();
    }
}
