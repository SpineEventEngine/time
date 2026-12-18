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

import com.google.protobuf.Timestamp;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.base.Time.currentTime;
import static io.spine.time.string.TimeStringifiers.forTimestampWebSafe;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("`WebSafeTimestampStringifier` should")
class WebSafeTimestampStringifierTest extends AbstractStringifierTest<Timestamp> {

    WebSafeTimestampStringifierTest() {
        super(forTimestampWebSafe(), Timestamp.class);
    }

    @Override
    protected Timestamp createObject() {
        return currentTime();
    }

    @Test
    @Override
    @DisplayName("be obtained directly via `TimeStringifiers.forTimestampWebSafe()`")
    void isRegistered() {
        // Do not test since this stringifier is not registered.
        // It should be obtained directly via TimeStringifiers.forTimestampWebSafe().
    }

    @Test
    @DisplayName("Throw IllegalArgumentException when parsing unsupported format")
    void parsingError() {
        var webSafeStringifier = stringifier();
        var webSafe = webSafeStringifier.convert(currentTime());
        var corrupt = "XX" + webSafe.substring(2);
        assertThrows(
                IllegalArgumentException.class,
                () -> webSafeStringifier.reverse()
                                        .convert(corrupt)
        );
    }

    @Test
    @DisplayName("replaces colons with dashes")
    void webSafety() {
        var webSafeStringifier = stringifier();
        var webSafe = webSafeStringifier.convert(currentTime());
        var assertOutput = assertThat(webSafe);
        assertOutput.doesNotContain(":");
        assertOutput.contains("-");
    }
}
