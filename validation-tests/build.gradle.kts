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

import io.spine.dependency.boms.BomsPlugin
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.Base
import io.spine.dependency.local.Compiler
import io.spine.dependency.local.Logging
import io.spine.dependency.local.Validation
import io.spine.gradle.report.license.LicenseReporter

plugins {
    kotlin("jvm")
    module
    id("module-testing")
    protobuf
    `java-test-fixtures`
    prototap
}
apply<BomsPlugin>()
LicenseReporter.generateReportIn(project)

dependencies {
    implementation(Validation.javaBundle)
    implementation(project(":validation"))

    testImplementation(Logging.testLib)?.because("We need `tapConsole`.")
    testImplementation(Compiler.testlib)

    testFixturesImplementation(Base.lib)?.because("The `io.spine.option` package is needed.")
    testFixturesImplementation(project(":time"))?.because("We need `TimeOptionsProto`.")
}

protobuf {
    protoc { artifact = Protobuf.compiler }
}
