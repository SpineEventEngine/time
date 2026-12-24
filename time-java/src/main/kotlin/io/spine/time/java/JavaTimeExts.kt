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

package io.spine.time.java

import com.google.protobuf.Duration
import com.google.protobuf.Timestamp
import io.spine.protobuf.Durations2.toJavaTime
import io.spine.time.InstantConverter
import java.time.Instant

/**
 * Converts this `Timestamp` to `Instant`.
 */
public fun Timestamp.toInstant(): Instant = InstantConverter.reversed().convert(this)!!

/**
 * Converts this `Duration` to a Java Time `Duration`.
 */
public fun Duration.toJavaTime(): java.time.Duration = toJavaTime(this)
