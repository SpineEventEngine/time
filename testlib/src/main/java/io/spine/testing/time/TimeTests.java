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

package io.spine.testing.time;

import com.google.common.annotations.VisibleForTesting;
import io.spine.base.Time;

import java.time.LocalTime;

import static io.spine.base.Time.currentTime;
import static io.spine.base.Time.currentTimeZone;

/**
 * Utility class for working with time-related tests.
 */
@VisibleForTesting
public final class TimeTests {

    /**
     * Prevents instantiation of this utility class.
     */
    private TimeTests() {
    }

    /**
     * Returns the {@linkplain Time#currentTime() current time} in seconds.
     *
     * @return a seconds value
     */
    public static long currentTimeSeconds() {
        var secs = currentTime().getSeconds();
        return secs;
    }

    /**
     * Waits till a new day to come, if it's the last day second.
     *
     * <p>This method is useful for tests that obtain current date/time values
     * and need to avoid the day edge for correctness of the test values.
     */
    @SuppressWarnings("StatementWithEmptyBody")
    public static void avoidDayEdge() {
        var lastDaySecond = LocalTime.MAX.withNano(0);
        do {
            // Wait.
        } while (LocalTime.now(currentTimeZone())
                          .isAfter(lastDaySecond));
    }
}
