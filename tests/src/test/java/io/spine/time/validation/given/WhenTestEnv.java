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

package io.spine.time.validation.given;

import com.google.protobuf.Duration;
import com.google.protobuf.Timestamp;
import io.spine.base.Time;

import static com.google.protobuf.util.Timestamps.add;
import static com.google.protobuf.util.Timestamps.subtract;
import static io.spine.base.Time.currentTime;

public final class WhenTestEnv {

    /**
     * Prevents the utility class instantiation.
     */
    private WhenTestEnv() {
    }

    public static final int FIFTY_NANOSECONDS = 50;
    public static final int ZERO_NANOSECONDS = 0;

    private static final int SECONDS_IN_MINUTE = 60;
    private static final int SECONDS_IN_5_MINUTES = 5 * SECONDS_IN_MINUTE;

    /**
     * Freezes time for the current thread by setting the time provider to a
     * {@link ConstantTimeProvider}.
     *
     * @param time
     *         time to be returned upon {@link Time#currentTime()} call.
     */
    public static void freezeTime(Timestamp time) {
        Time.setProvider(() -> time);
    }

    public static Timestamp future() {
        var future = add(currentTime(), newDuration(SECONDS_IN_5_MINUTES));
        return future;
    }

    public static Timestamp past() {
        var past = subtract(currentTime(), newDuration(SECONDS_IN_5_MINUTES));
        return past;
    }

    public static Timestamp currentTimeWithNanos(int nanos) {
        var result = timeWithNanos(currentTime(), nanos);
        return result;
    }

    public static Timestamp timeWithNanos(Timestamp time, int nanos) {
        var result = time.toBuilder()
                .setNanos(nanos)
                .build();
        return result;
    }

    public static Duration newDuration(int seconds) {
        var result = Duration.newBuilder()
                .setSeconds(seconds)
                .build();
        return result;
    }
}
