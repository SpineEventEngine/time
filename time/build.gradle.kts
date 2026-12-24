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

import io.spine.dependency.lib.AutoServiceKsp
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.Base
import io.spine.dependency.local.TestLib
import io.spine.dependency.local.Validation
import io.spine.gradle.publish.IncrementGuard

plugins {
    protobuf
    module
    id(coreJvmCompiler.pluginId)
}

apply<IncrementGuard>()

// This module provides data types only, so it is neither a client nor a server.
// Discard the default `SERVER` kind, so that the plugin adds no CoreJvm library.
spine.coreJvm.module.kind.unsetConvention()

dependencies {
    ksp(AutoServiceKsp.processor)
    api(Base.lib)
    implementation(Validation.runtime)

    testImplementation(TestLib.lib)
    testImplementation(project(":testlib"))
}

configurations {
    all {
        resolutionStrategy {
            // Force the compiler only in this module because
            // the `time-js` module has its own Protobuf compiler.
            force(Protobuf.compiler)
        }
    }
    excludeProtobufLite()
}
