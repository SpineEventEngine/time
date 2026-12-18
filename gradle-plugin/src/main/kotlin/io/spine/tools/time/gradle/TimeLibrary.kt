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

package io.spine.tools.time.gradle

import io.spine.tools.meta.MavenArtifact
import io.spine.tools.meta.Module

/**
 * Artifacts of the Spine Time library.
 */
internal object TimeLibrary {

    /**
     * The Maven artifact for the `io.spine:spine-time` module.
     */
    val runtime: MavenArtifact = Meta.dependency(Module("io.spine", "spine-time"))

    /**
     * The Maven artifact for the `io.spine:spine-time-java` module.
     */
    val javaExtensions: MavenArtifact = Meta.dependency(Module("io.spine", "spine-time-java"))

    /**
     * The Maven artifact for the `io.spine:spine-time-kotlin` module.
     */
    val kotlinExtensions: MavenArtifact = Meta.dependency(Module("io.spine", "spine-time-kotlin"))

    /**
     * The Maven artifact for the `io.spine.tools:time-testlib` module.
     */
    val testLib: MavenArtifact = Meta.dependency(Module("io.spine.tools", "time-testlib"))
}
