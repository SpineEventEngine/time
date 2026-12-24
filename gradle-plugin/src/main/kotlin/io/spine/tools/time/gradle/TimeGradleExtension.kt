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

import javax.inject.Inject
import org.gradle.api.Project
import org.gradle.api.provider.Property

/**
 * The extension added by [TimeGradlePlugin] to configure the Spine Time library.
 */
public abstract class TimeGradleExtension @Inject public constructor(project: Project) {

    /**
     * Tells if the plugin should add the Time libraries to the project.
     *
     * If `false`, the plugin adds neither `spine-time` nor the libraries enabled by
     * [useJavaExtensions], [useKotlinExtensions], and [useTestLib], whatever their values are.
     * The dependencies declared by the project itself are not affected.
     *
     * Turn this property off in a module that does not use Spine Time, so that the library
     * does not get into the published POM of the module.
     *
     * Default value is `true`.
     */
    public val addLibraries: Property<Boolean> =
        project.objects.property(Boolean::class.java)

    /**
     * Tells if the `spine-time-java` module should be added as a dependency.
     *
     * Default value is `false`.
     */
    public val useJavaExtensions: Property<Boolean> =
        project.objects.property(Boolean::class.java)

    /**
     * Tells if the `spine-time-kotlin` module should be added as a dependency.
     *
     * Default value is `false`.
     */
    public val useKotlinExtensions: Property<Boolean> =
        project.objects.property(Boolean::class.java)

    /**
     * Tells if the `time-testlib` module should be added as a `testImplementation`
     * dependency.
     *
     * Default value is `false`.
     */
    public val useTestLib: Property<Boolean> =
        project.objects.property(Boolean::class.java)

    init {
        addLibraries.convention(true)
        useJavaExtensions.convention(false)
        useKotlinExtensions.convention(false)
        useTestLib.convention(false)
    }

    public companion object {

        /**
         * The name of the extension as it appears in the Gradle DSL.
         */
        public const val NAME: String = "time"
    }
}
