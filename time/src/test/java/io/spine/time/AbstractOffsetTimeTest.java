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

import com.google.common.base.Converter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.function.Function;

import static io.spine.testing.TestValues.random;
import static java.lang.Math.abs;

/**
 * Abstract base for test of time with offset.
 *
 * @param <T>
 *         the type with which the utility class works
 * @param <J>
 *         the Java Type that corresponds to the type {@code <T>}
 */
@SuppressWarnings("deprecation")
public abstract class AbstractOffsetTimeTest<T, J> extends AbstractDateTimeUtilityTest<T, J> {

    private ZoneOffset zoneOffset;

    AbstractOffsetTimeTest(Class<?> utilityClass,
                           Function<Now, T> current,
                           Function<T, String> strOut,
                           Function<String, T> parser,
                           Converter<J, T> converter) {
        super(utilityClass, current, strOut, parser, converter);
    }

    protected abstract void assertConversionAt(ZoneOffset zoneOffset);

    private static ZoneOffset generateOffset() {
        // Reduce the hour range by one assuming minutes are also generated.
        var hours = random(hours().min() + 1, hours().max() - 1);
        var minutes = random(minutes().min(), minutes().max());
        // Make minutes of the same sign with hours.
        minutes = hours >= 0
                  ? abs(minutes)
                  : -abs(minutes);
        return ZoneOffsets.ofHoursMinutes(hours, minutes);
    }

    private static ZoneOffsets.Parameter hours() {
        return ZoneOffsets.Parameter.HOURS;
    }

    private static ZoneOffsets.Parameter minutes() {
        return ZoneOffsets.Parameter.MINUTES;
    }

    protected ZoneOffset zoneOffset() {
        return this.zoneOffset;
    }

    @BeforeEach
    public void setUp() {
        zoneOffset = generateOffset();
    }

    @SuppressWarnings("unused") // is used when running descending test suites
    @Nested
    @DisplayName("convert values at")
    class Convert {

        @Test
        @DisplayName("UTC")
        void utc() {
            assertConversionAt(ZoneOffsets.utc());
        }

        @Test
        @DisplayName("current time zone")
        void currentTimeZone() {
            var zoneOffset = ZoneOffsets.getDefault();
            assertConversionAt(zoneOffset);
        }

        @Test
        @DisplayName("negative offset")
        void atNegativeOffset() {
            assertConversionAt(ZoneOffsets.ofHoursMinutes(-5, -30));
        }

        @Test
        @DisplayName("positive offset")
        void atPositiveOffset() {
            assertConversionAt(ZoneOffsets.ofHoursMinutes(7, 40));
        }
    }
}
