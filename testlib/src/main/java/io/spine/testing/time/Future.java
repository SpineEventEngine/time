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
import com.google.protobuf.util.Timestamps;
import io.spine.base.Time;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.protobuf.util.Durations.fromSeconds;
import static com.google.protobuf.util.Timestamps.add;
import static io.spine.base.Time.currentTime;
import static io.spine.base.Time.systemTime;
import static io.spine.util.Preconditions2.checkPositive;

/**
 * Utility class for working with timestamps of the future.
 */
@VisibleForTesting
public final class Future {

    /**
     * Prevents instantiation of this utility class.
     */
    private Future() {
    }

    /**
     * Obtains a timestamp in the future a number of seconds from current time.
     *
     * @param seconds
     *         a positive number of seconds
     * @return the moment that is {@code seconds} from now
     */
    public static Timestamp secondsFromNow(long seconds) {
        checkPositive(seconds);
        var currentTime = currentTime();
        var result = add(currentTime, fromSeconds(seconds));
        return result;
    }

    /**
     * Verifies if the passed timestamp is in the future comparing it
     * with {@linkplain Time#systemTime() system time}.
     */
    public static boolean isFuture(Timestamp timestamp) {
        checkNotNull(timestamp);
        // Do not use `currentTime()` as we may use a custom `TimestampProvider` already.
        // Get time from metal.
        var currentSystemTime = systemTime();

        // NOTE: we have the risk of having these two timestamps too close to each other
        // so that the passed timestamp becomes "the past" around the time of this call.
        // To avoid this, select some time in the "distant" future.
        var result = Timestamps.comparator()
                               .compare(currentSystemTime, timestamp) < 0;
        return result;
    }
}
