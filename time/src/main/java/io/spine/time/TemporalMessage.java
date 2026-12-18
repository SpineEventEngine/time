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

import com.google.protobuf.Any;
import com.google.protobuf.Message;
import io.spine.annotation.Internal;
import io.spine.protobuf.AnyPacker;

/**
 * A {@link Temporal} implemented with a message.
 *
 * <p>Messages marked with the {@code Temporal} interface should use this type instead of using
 * the {@code Temporal} directly.
 *
 * <p>To create a temporal message type:
 * <ol>
 *     <li>create a new interface derived from this one;
 *     <li>specify the target message type as the type parameter;
 *     <li>implement leftover abstract methods inherited from {@link Temporal};
 *     <li>mark the target message with the {@code (is)} option.
 * </ol>
 *
 * <p>Interfaces derived from this one are meant to be implemented only by the corresponding
 * message type defined by the generic parameter {@code <T>}. As such, they should not add any
 * abstract methods because it would break the generated code.
 *
 * @param <T>
 *         the type of itself
 */
@Internal
public interface TemporalMessage<T extends TemporalMessage<T>> extends Temporal<T>, Message {

    /**
     * Packs this message into an {@code Any}.
     *
     * @return this message as an {@code Any}
     */
    @Override
    default Any packed() {
        var any = AnyPacker.pack(this);
        return any;
    }
}
