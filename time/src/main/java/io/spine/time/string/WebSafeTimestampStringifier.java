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
import com.google.protobuf.util.Timestamps;
import io.spine.string.SerializableStringifier;

import java.io.Serial;
import java.text.ParseException;
import java.util.regex.Pattern;

import static com.google.common.base.Preconditions.checkArgument;
import static io.spine.util.Exceptions.newIllegalArgumentException;

/**
 * The stringifier for web-safe representation of timestamps.
 *
 * <p>The stringifier replaces colons in the time part of an RFC 3339 date string
 * with dashes when converting a timestamp to a string. It also restores the colons
 * back during the backward conversion.
 */
final class WebSafeTimestampStringifier extends SerializableStringifier<Timestamp> {

    @Serial
    private static final long serialVersionUID = 0L;
    private static final WebSafeTimestampStringifier INSTANCE = new WebSafeTimestampStringifier();

    private static final char COLON = ':';
    private static final Pattern PATTERN_COLON = Pattern.compile(String.valueOf(COLON));
    private static final String DASH = "-";

    /**
     * The index of a character separating hours and minutes.
     */
    private static final int HOUR_SEPARATOR_INDEX = 13;
    /**
     * The index of a character separating minutes and seconds.
     */
    private static final int MINUTE_SEPARATOR_INDEX = 16;

    private WebSafeTimestampStringifier() {
        super("TimeStringifiers.forTimestampWebSafe()");
    }

    static WebSafeTimestampStringifier instance() {
        return INSTANCE;
    }

    /**
     * Converts the passed timestamp string into a web-safe string, replacing colons to dashes.
     */
    private static String toWebSafe(String str) {
        final var result = PATTERN_COLON.matcher(str)
                                        .replaceAll(DASH);
        return result;
    }

    /**
     * Converts the passed web-safe timestamp representation to the RFC 3339 date string format.
     */
    private static String fromWebSafe(String webSafe) {
        checkArgument(webSafe.length() > MINUTE_SEPARATOR_INDEX + 2,
                      "The passed string  is not in web-safe date/time format: \"%s\".",
                      webSafe);
        var chars = webSafe.toCharArray();
        chars[HOUR_SEPARATOR_INDEX] = COLON;
        chars[MINUTE_SEPARATOR_INDEX] = COLON;
        return String.valueOf(chars);
    }

    @Override
    protected String toString(Timestamp value) {
        var result = Timestamps.toString(value);
        result = toWebSafe(result);
        return result;
    }

    @Override
    protected Timestamp fromString(String webSafe) {
        try {
            var rfcStr = fromWebSafe(webSafe);
            return Timestamps.parse(rfcStr);
        } catch (ParseException e) {
            throw newIllegalArgumentException(e.getMessage(), e);
        }
    }

    @Serial
    private Object readResolve() {
        return INSTANCE;
    }
}
