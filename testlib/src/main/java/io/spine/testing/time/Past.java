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
import com.google.protobuf.Timestamp;

import static com.google.protobuf.util.Durations.fromMinutes;
import static com.google.protobuf.util.Timestamps.subtract;
import static io.spine.base.Time.currentTime;
import static io.spine.protobuf.Durations2.seconds;
import static io.spine.util.Preconditions2.checkPositive;

/**
 * Utility class for working with timestamps in the past.
 */
@VisibleForTesting
public final class Past {

    /**
     * Prevents instantiation of this utility class.
     */
    private Past() {
    }

    /**
     * The testing assistance utility, which returns a timestamp of the moment
     * of the passed number of minutes from now.
     *
     * @param value
     *         a positive number of minutes
     * @return a timestamp instance
     */
    public static Timestamp minutesAgo(int value) {
        checkPositive(value);
        var currentTime = currentTime();
        var result = subtract(currentTime, fromMinutes(value));
        return result;
    }

    /**
     * Obtains a timestamp in the past a number of seconds ago.
     *
     * @param value
     *         a positive number of seconds
     * @return the moment `value` seconds ago
     */
    public static Timestamp secondsAgo(long value) {
        checkPositive(value);
        var currentTime = currentTime();
        var result = subtract(currentTime, seconds(value));
        return result;
    }
}
