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

import com.google.common.testing.NullPointerTester;
import com.google.protobuf.Timestamp;
import io.spine.base.Time;
import io.spine.time.given.InstantTemporal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.google.common.collect.BoundType.CLOSED;
import static com.google.common.collect.BoundType.OPEN;
import static com.google.common.collect.Range.range;
import static com.google.common.truth.Truth.assertThat;
import static io.spine.testing.Assertions.assertIllegalArgument;
import static io.spine.time.given.ImportantTimes.future;
import static io.spine.time.given.ImportantTimes.inBetween;
import static io.spine.time.given.ImportantTimes.past;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("`Temporal` should")
class TemporalTest {

    @Test
    @DisplayName("not accept `null`s for comparison")
    void nullTest() {
        new NullPointerTester()
                .setDefault(TimestampTemporal.class, future())
                .setDefault(Instant.class, future().toInstant())
                .setDefault(Timestamp.class, future().toTimestamp())
                .testAllPublicInstanceMethods(future());
    }

    @Nested
    @DisplayName("compare to")
    class CompareTo {

        @Test
        @DisplayName("an instance of same type")
        void sameType() {
            var greater = future();
            var lesser = past();
            var comparisonResult = greater.compareTo(lesser);
            assertThat(comparisonResult).isGreaterThan(0);
        }

        @Test
        @DisplayName("failing to compare to a different type of `Temporal`")
        @SuppressWarnings("unchecked") // Supposed to fail.
        void failWithDifferentTypes() {
            var instant = Instant.now();
            @SuppressWarnings("rawtypes")
            Temporal instantTemporal = new InstantTemporal(instant);
            @SuppressWarnings("rawtypes")
            Temporal timestampTemporal = Temporals.from(instant);

            assertIllegalArgument(() -> instantTemporal.compareTo(timestampTemporal));
        }

        @Test
        @DisplayName("other point in time")
        void anInstant() {
            var future = future();
            var past = past();

            assertThat(future.compareTo(past.toInstant()))
                    .isGreaterThan(0);
            assertThat(future.compareTo(past.toTimestamp()))
                    .isGreaterThan(0);

            assertThat(past.compareTo(future.toInstant()))
                    .isLessThan(0);
            assertThat(past.compareTo(future.toTimestamp()))
                    .isLessThan(0);
        }
    }

    @Nested
    @DisplayName("compare two points in time with")
    class EarlierOrLater {

        private final TimestampTemporal later = future();
        private final TimestampTemporal earlier = past();

        @Test
        @DisplayName("`isEarlierThan`")
        void earlierThan() {
            assertFalse(later.isBefore(earlier));
            assertFalse(later.isBefore(earlier.toInstant()));
            assertFalse(later.isBefore(earlier.toTimestamp()));

            assertTrue(earlier.isBefore(later));
            assertTrue(earlier.isBefore(later.toInstant()));
            assertTrue(earlier.isBefore(later.toTimestamp()));
        }

        @Test
        @DisplayName("`isEarlierOrSame`")
        void earlierOrSame() {
            assertFalse(later.isBeforeOrSameAs(earlier));
            assertFalse(later.isBeforeOrSameAs(earlier.toInstant()));
            assertFalse(later.isBeforeOrSameAs(earlier.toTimestamp()));

            assertTrue(earlier.isBeforeOrSameAs(later));
            assertTrue(earlier.isBeforeOrSameAs(later.toInstant()));
            assertTrue(earlier.isBeforeOrSameAs(later.toTimestamp()));

            assertTrue(earlier.isBeforeOrSameAs(earlier));
            assertTrue(earlier.isBeforeOrSameAs(earlier.toInstant()));
            assertTrue(earlier.isBeforeOrSameAs(earlier.toTimestamp()));
        }

        @Test
        @DisplayName("`isSameAs`")
        void sameAs() {
            assertTrue(earlier.isSameAs(earlier));
            assertTrue(earlier.isSameAs(earlier.toInstant()));
            assertTrue(earlier.isSameAs(earlier.toTimestamp()));

            assertFalse(earlier.isSameAs(later));
            assertFalse(earlier.isSameAs(later.toInstant()));
            assertFalse(earlier.isSameAs(later.toTimestamp()));
        }

        @Test
        @DisplayName("`isLaterThan`")
        void laterThan() {
            assertTrue(later.isAfter(earlier));
            assertTrue(later.isAfter(earlier.toInstant()));
            assertTrue(later.isAfter(earlier.toTimestamp()));

            assertTrue(later.isAfterOrSameAs(earlier));
            assertTrue(later.isAfterOrSameAs(earlier.toInstant()));
            assertTrue(later.isAfterOrSameAs(earlier.toTimestamp()));

            assertFalse(earlier.isAfter(later));
            assertFalse(earlier.isAfter(later.toInstant()));
            assertFalse(earlier.isAfter(later.toTimestamp()));

            assertFalse(earlier.isAfterOrSameAs(later));
            assertFalse(earlier.isAfterOrSameAs(later.toInstant()));
            assertFalse(earlier.isAfterOrSameAs(later.toTimestamp()));

            assertTrue(earlier.isAfterOrSameAs(earlier));
            assertTrue(earlier.isAfterOrSameAs(earlier.toInstant()));
            assertTrue(earlier.isAfterOrSameAs(earlier.toTimestamp()));

            assertTrue(earlier.isAfterOrSameAs(earlier));
            assertTrue(earlier.isAfterOrSameAs(earlier.toInstant()));
            assertTrue(earlier.isAfterOrSameAs(earlier.toTimestamp()));
        }
    }

    @Nested
    @DisplayName("see if the point is in the range")
    class InRange {

        @Test
        @DisplayName("of the given bounds")
        void bounds() {
            var past = past();
            var inBetween = inBetween();
            var future = future();

            assertThat(inBetween).isIn(range(past, OPEN, future, CLOSED));

            assertTrue(inBetween.isBetween(past, future));
            assertTrue(inBetween.isBetween(past.toInstant(), future.toInstant()));
            assertTrue(inBetween.isBetween(past.toTimestamp(), future.toTimestamp()));

            assertFalse(past.isBetween(inBetween, future));
            assertFalse(past.isBetween(inBetween.toInstant(), future.toInstant()));
            assertFalse(past.isBetween(inBetween.toTimestamp(), future.toTimestamp()));

            assertFalse(future.isBetween(past, inBetween));
            assertFalse(future.isBetween(past.toInstant(), inBetween.toInstant()));
            assertFalse(future.isBetween(past.toTimestamp(), inBetween.toTimestamp()));

            assertFalse(past.isBetween(past, future));
            assertFalse(past.isBetween(past.toInstant(), future.toInstant()));
            assertFalse(past.isBetween(past.toTimestamp(), future.toTimestamp()));

            assertTrue(future.isBetween(past, future));
            assertTrue(future.isBetween(past.toInstant(), future.toInstant()));
            assertTrue(future.isBetween(past.toTimestamp(), future.toTimestamp()));
        }

        @Test
        @DisplayName("checking that the first bound is lower")
        void correctBounds() {
            var temporal = inBetween();
            assertIllegalArgument(() -> temporal.isBetween(future(), past()));
            assertIllegalArgument(() -> temporal.isBetween(future(), future()));
        }
    }

    @Nested
    @DisplayName("compare to current time and")
    class RelativeTime {

        @BeforeEach
        void setUp() {
            var frozenTime = inBetween().toTimestamp();
            Time.setProvider(() -> frozenTime);
        }

        @AfterEach
        void tearDown() {
            Time.resetProvider();
        }

        @Test
        @DisplayName("tell if in the future")
        void tellFuture() {
            assertTrue(future().isInFuture());
        }

        @Test
        @DisplayName("tell if in the past")
        void tellPast() {
            assertTrue(past().isInPast());
        }
    }
}
