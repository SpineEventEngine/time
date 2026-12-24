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

import io.spine.annotation.GeneratedMixin;

import static io.spine.time.DtPreconditions.checkNotDefaultState;
import static io.spine.time.ZoneIds.converter;
import static java.util.Objects.requireNonNull;

/**
 * Mixin interface for extending {@link ZoneId}.
 */
@GeneratedMixin
interface ZoneIdMixin extends ZoneIdOrBuilder {

    /**
     * Converts this zone ID object to a Java Time instance.
     *
     * <p>This value must not be a {@linkplain ZoneId#getDefaultInstance() default
     * instance}: a default {@code ZoneId} has an empty {@code value}, which does not
     * identify any zone, and therefore cannot be represented as a
     * {@link java.time.ZoneId}.
     *
     * @throws IllegalStateException
     *         if this value is a default instance
     */
    default java.time.ZoneId toJavaTime() {
        @SuppressWarnings("ClassReferencesSubclass") // OK for mixin.
        var self = (ZoneId) this;
        checkNotDefaultState(self);
        var result = converter().reverse().convert(self);
        return requireNonNull(result);
    }
}
