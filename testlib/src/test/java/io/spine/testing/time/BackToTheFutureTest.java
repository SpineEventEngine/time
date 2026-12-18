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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("BackToTheFuture should")
class BackToTheFutureTest {

    private BackToTheFuture timeProvider;

    @BeforeEach
    void setUp() {
        timeProvider = new BackToTheFuture();
    }

    @Test
    @DisplayName("provide time from the future")
    void futureTime() {
        assertTrue(Future.isFuture(timeProvider.currentTime()));
    }

    @Test
    @DisplayName("rewind time backward")
    void rewindBackward() {
        // Rewind to somewhere around present.
        assertNotEquals(timeProvider.currentTime(),
                        timeProvider.backward(BackToTheFuture.THIRTY_YEARS_IN_HOURS));

        // ... and back to 30 years in the past.
        timeProvider.backward(BackToTheFuture.THIRTY_YEARS_IN_HOURS);

        assertFalse(Future.isFuture(timeProvider.currentTime()));
    }

    @SuppressWarnings("MagicNumber")
    @Test
    @DisplayName("rewind time forward")
    void rewindForward() {
        // Rewind to somewhere around present.
        timeProvider.backward(BackToTheFuture.THIRTY_YEARS_IN_HOURS);

        timeProvider.forward(BackToTheFuture.THIRTY_YEARS_IN_HOURS + 24L);

        assertTrue(Future.isFuture(timeProvider.currentTime()));
    }
}
