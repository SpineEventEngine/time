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
import io.spine.base.Time;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * The provider of current time, which is always the same.
 *
 * <p>Use this {@code Timestamps.Provider} in time-related tests that are
 * sensitive to bounds of minutes, hours, days, etc.
 */
@VisibleForTesting
public class FrozenMadHatterParty implements Time.Provider {

    private final Timestamp frozenTime;

    /**
     * Creates a new party with the given time.
     */
    public FrozenMadHatterParty(Timestamp frozenTime) {
        this.frozenTime = checkNotNull(frozenTime);
    }

    /** Returns the value passed to the constructor. */
    @Override
    public Timestamp currentTime() {
        return frozenTime;
    }
}
