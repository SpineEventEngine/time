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

import io.spine.string.Stringifier;
import io.spine.string.StringifierRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static com.google.common.testing.SerializableTester.reserializeAndAssert;
import static com.google.common.truth.Truth.assertThat;
import static io.spine.testing.Assertions.assertHasPrivateParameterlessCtor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The abstract base for stringifier tests.
 *
 * @param <T>
 *         the type of stringifier objects
 */
abstract class AbstractStringifierTest<T> {

    private final Stringifier<T> stringifier;
    private final Class<T> dataClass;

    AbstractStringifierTest(Stringifier<T> stringifier, Class<T> dataClass) {
        this.stringifier = stringifier;
        this.dataClass = dataClass;
    }

    protected abstract T createObject();

    Stringifier<T> stringifier() {
        return stringifier;
    }

    @Test
    @DisplayName("have private singleton constructor")
    void privateCtor() {
        assertHasPrivateParameterlessCtor(stringifier().getClass());
    }

    @Test
    @DisplayName("convert forward and backward")
    void convert() {
        var obj = createObject();

        final var str = stringifier.convert(obj);
        final var convertedBack = stringifier.reverse().convert(str);

        assertEquals(obj, convertedBack);
    }

    @Test
    @DisplayName("prohibit empty string input")
    void prohibitEmptyString() {
        assertThrows(
                IllegalArgumentException.class,
                () -> stringifier.reverse()
                                 .convert("")
        );
    }

    @Test
    @DisplayName("serialize")
    void serialize() {
        var expected = stringifier();
        var stringifier = reserializeAndAssert(expected);
        assertSame(expected, stringifier);
    }

    @Test
    @DisplayName("be registered")
    void isRegistered() {
        var registry = StringifierRegistry.instance();
        assertThat(registry.find(dataClass))
                .isPresent();
    }

    @Test
    @DisplayName("be a `final` class")
    void isFinalClass() {
        assertTrue(Modifier.isFinal(stringifier.getClass().getModifiers()));
    }
}
