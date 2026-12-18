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

@file:JvmName("JavaTimeExtensions")

package io.spine.time

import com.google.protobuf.Timestamp
import java.time.Instant

// This file contains only essential extension functions for converting Java Time types
// to our API. These functions are needed for features of this module.
// For other conversion functions, please see the `java-time` module.

/**
 * Converts this instant to [Timestamp].
 */
public fun Instant.toTimestamp(): Timestamp = InstantConverter.instance().convert(this)!!
