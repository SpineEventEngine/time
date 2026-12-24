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

import com.google.common.base.Converter;
import com.google.common.testing.NullPointerTester;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.function.Function;

import static com.google.common.testing.SerializableTester.reserializeAndAssert;
import static io.spine.testing.Assertions.assertHasPrivateParameterlessCtor;
import static io.spine.testing.DisplayNames.NOT_ACCEPT_NULLS;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Abstract base for tests of date-time utility classes.
 *
 * @param <T> the type with which the utility class works
 * @param <J> the Java Type that corresponds to the type {@code <T>}
 */
abstract class AbstractDateTimeUtilityTest<T, J> {

    private final Class<?> utilityClass;
    private final Converter<J, T> converter;
    private final Function<Now, T> current;
    private final Function<T, String> strOut;
    private final Function<String, T> parser;

    /**
     * Creates a new test suite.
     *
     * @param utilityClass
     *         the utility class to test
     * @param current
     *         the supplier value of the data type at the current time or location
     *         (e.g. for {@code ZoneOffset} or {@code ZoneId}).
     *         It could be a method reference of the utility class, or another supplier
     *         for such values if they are available elsewhere.
     * @param strOut
     *         a reference to a string output method
     * @param parser
     *         a reference to a parsing method
     * @param converter
     *         a converter from/to Java Time
     */
    AbstractDateTimeUtilityTest(Class<?> utilityClass,
                                Function<Now, T> current,
                                Function<T, String> strOut,
                                Function<String, T> parser,
                                Converter<J, T> converter) {
        this.utilityClass = utilityClass;
        this.current = current;
        this.strOut = strOut;
        this.parser = parser;
        this.converter = converter;
    }

    abstract void addDefaults(NullPointerTester nullTester);

    T current() {
        return current.apply(Now.get());
    }

    @Test
    @DisplayName("have utility constructor")
    void haveUtilityConstructor() {
        assertHasPrivateParameterlessCtor(utilityClass);
    }

    @Test
    @DisplayName(NOT_ACCEPT_NULLS)
    void rejectNulls() {
        var tester = new NullPointerTester();
        addDefaults(tester);
        tester.testAllPublicStaticMethods(utilityClass);
    }

    @Test
    @DisplayName("convert to `String` and parse back")
    void toFromString() {
        var expected = current();
        var str = strOut.apply(expected);
        var converted = parser.apply(str);
        assertEquals(expected, converted);
    }

    @Test
    @DisplayName("convert to Java Time and back")
    void toFromJavaTime() {
        var expected = current();
        var converted = converter.reverse().convert(expected);
        var back = converter.convert(converted);
        assertEquals(expected, back);
    }

    @Test
    @DisplayName("provide serializable `Converter` from/to Java Time")
    void converter() {
        reserializeAndAssert(converter);
    }
}
