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

import io.spine.util.SerializableConverter;

import java.io.Serial;

/**
 * Abstract base for converters from Java Time.
 *
 * @param <T> a Java Time type
 * @param <P> either a Protobuf {@code Message} or {@code ProtocolMessageEnum}
 */
abstract class AbstractConverter<T, P> extends SerializableConverter<T, P> {

    @Serial
    private static final long serialVersionUID = 0L;

    private final String identify;

    protected AbstractConverter(String identity) {
        super();
        this.identify = identity;
    }

    /**
     * Returns the converter identity.
     */
    @Override
    public String toString() {
        return identify;
    }
}
