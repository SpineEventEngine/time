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

package io.spine.tools.time.validation.java

import com.google.protobuf.util.Timestamps
import io.spine.validation.test.Player
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`(when)` rule should")
internal class WhenRuleITest {

    @Test
    fun `prohibit invalid timestamp`() {
        val startWhen = Timestamps.fromSeconds(4792687200L) // 15 Nov 2121
        val player = Player.newBuilder()
            .setStartedCareerIn(startWhen)
        assertValidationException(player)
    }

    @Test
    fun `allow valid timestamp`() {
        val timestamp = Timestamps.fromSeconds(59086800L) // 15 Nov 1971
        val player = Player.newBuilder()
            .setStartedCareerIn(timestamp)
        assertNoException(player)
    }
}
