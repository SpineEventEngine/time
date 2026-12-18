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
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.protobuf.Timestamp;
import io.spine.base.Time;

import static com.google.protobuf.util.Timestamps.add;
import static com.google.protobuf.util.Timestamps.subtract;
import static io.spine.base.Time.systemTime;
import static io.spine.protobuf.Durations2.hours;
import static io.spine.util.Preconditions2.checkPositive;

/**
 * The time provider that can rewind current time.
 *
 * <p>Created in the future, {@linkplain #THIRTY_YEARS_IN_HOURS 30 years} from
 * the {@link Time#systemTime() current system time}.
 */
@VisibleForTesting
public class BackToTheFuture implements Time.Provider {

    public static final long THIRTY_YEARS_IN_HOURS = 262800L;

    private Timestamp currentTime;

    public BackToTheFuture() {
        this.currentTime = add(systemTime(), hours(THIRTY_YEARS_IN_HOURS));
    }

    @Override
    public synchronized Timestamp currentTime() {
        return this.currentTime;
    }

    private synchronized void setCurrentTime(Timestamp currentTime) {
        this.currentTime = currentTime;
    }

    /**
     * Rewinds the {@linkplain #currentTime() "current time"} forward
     * by the passed amount of hours.
     */
    @CanIgnoreReturnValue
    public synchronized Timestamp forward(long hoursDelta) {
        checkPositive(hoursDelta);
        var newTime = add(this.currentTime, hours(hoursDelta));
        setCurrentTime(newTime);
        return newTime;
    }

    /**
     * Rewinds the {@linkplain #currentTime() "current time"} backward
     * by the passed amount of hours.
     */
    @CanIgnoreReturnValue
    public synchronized Timestamp backward(long hoursDelta) {
        checkPositive(hoursDelta);
        var newTime = subtract(this.currentTime, hours(hoursDelta));
        setCurrentTime(newTime);
        return newTime;
    }
}
