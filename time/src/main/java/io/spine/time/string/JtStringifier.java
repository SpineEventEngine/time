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

package io.spine.time.string;

import io.spine.string.SerializableStringifier;
import io.spine.util.SerializableConverter;
import io.spine.util.SerializableFunction;

import java.io.Serial;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.util.Exceptions.illegalArgumentWithCauseOf;
import static java.util.Objects.requireNonNull;

/**
 * An abstract base for stringifiers that use Java Time types for conversion to string and parsing.
 *
 * @param <T>
 *         the type to stringify
 * @param <J>
 *         the Java Time type that corresponds to type {@code T}
 */
abstract class JtStringifier<T, J> extends SerializableStringifier<T> {

    @Serial
    private static final long serialVersionUID = 0L;

    private final SerializableConverter<J, T> converter;
    private final SerializableFunction<String, J> parser;

    JtStringifier(String identity,
                  SerializableFunction<String, J> parser,
                  SerializableConverter<J, T> converter) {
        super(identity);
        this.converter = checkNotNull(converter);
        this.parser = checkNotNull(parser);
    }

    @Override
    protected String toString(T value) {
        var javaTime = converter.reverse().convert(value);
        requireNonNull(javaTime);

        var result = javaTime.toString();
        return result;
    }

    @Override
    protected T fromString(String str) {
        T value;
        try {
            var parsed = parser.apply(str);
            value = converter.convert(parsed);
        } catch (RuntimeException e) {
            throw illegalArgumentWithCauseOf(e);
        }
        return requireNonNull(value);
    }
}
