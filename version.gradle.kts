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

/**
 * The version of the libraries that users have at run time and in tests:
 * `time`, `time-java`, `time-kotlin`, and `testlib`.
 *
 * Increment it when the code of these modules changes.
 */
extra.set("runtimeVersion", "2.0.0-M2-SNAPSHOT.002")

/**
 * The version of the build-time tools: `gradle-plugin` and `validation`.
 *
 * Increment it when the code of these modules changes. A release version requires
 * `runtimeVersion` to be a release version too.
 */
extra.set("pluginsVersion", "2.0.0-M2-SNAPSHOT.002")
