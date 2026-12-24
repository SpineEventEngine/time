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

import groovy.util.Node
import io.spine.dependency.local.Compiler
import io.spine.dependency.local.Validation
import io.spine.gradle.publish.addSourceAndDocJars

plugins {
    protobuf
    module
    `maven-publish`
    id(coreJvmCompiler.pluginId)
}

// This module extends the Validation compiler, so it is neither a client nor a server.
// Discard the default `SERVER` kind, so that the plugin adds no CoreJvm library.
spine.coreJvm.module.kind.unsetConvention()

group = "io.spine.tools"

dependencies {
    implementation(Compiler.jvm)
    implementation(Validation.javaBundle)
    implementation(project(":time"))
}

configurations.all {
    resolutionStrategy.dependencySubstitution {
        substitute(module("io.spine:spine-time"))
            .using(project(":time"))
        substitute(module("io.spine:spine-time-java"))
            .using(project(":time-java"))
        substitute(module("io.spine:spine-time-kotlin"))
            .using(project(":time-kotlin"))
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            // `groupId`, `artifactId` and `version` are filled in by `CustomPublicationHandler`.
            artifact(tasks.named<Jar>("jar"))
            // Declare no dependencies because they are going to be available via the
            // classpath of the Validation Java plugin to which this module is plugged in
            // via the `ValidationOption` service API.
            pom.withXml {
                Node(asNode(), "dependencies")
            }
            addSourceAndDocJars(project)
        }
    }
}

spineCompilerRemoteDebug(enabled = false)
