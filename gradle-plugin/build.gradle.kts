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

import io.spine.dependency.local.Compiler
import io.spine.dependency.local.Time
import io.spine.dependency.local.ToolBase
import io.spine.gradle.publish.addSourceAndDocJars
import org.gradle.api.publish.maven.MavenPublication

plugins {
    module
    `maven-publish`
    id("io.spine.artifact-meta")
    `java-gradle-plugin`
}

group = "io.spine.tools"

val moduleArtifactId = "time-gradle-plugin"

val runtimeVersion = extra["runtimeVersion"] as String
val pluginsVersion = extra["pluginsVersion"] as String

artifactMeta {
    artifactId.set(moduleArtifactId)
    addDependencies(
        Time.lib(runtimeVersion),
        Time.javaExtensions(runtimeVersion),
        Time.kotlinExtensions(runtimeVersion),
        Time.testLib(runtimeVersion),
        Time.validation(pluginsVersion),
    )
    excludeConfigurations {
        containing(*buildToolConfigurations)
    }
}

gradlePlugin {
    website.set("https://spine.io/")
    vcsUrl.set("https://github.com/SpineEventEngine/time.git")
    plugins {
        val pluginTags = listOf(
            "time",
            "ddd",
            "java",
            "kotlin",
            "jvm"
        )
        create("spineTime") {
            id = "io.spine.time"
            implementationClass = "io.spine.tools.time.gradle.TimeGradlePlugin"
            displayName = "Spine Time Gradle Plugin"
            description = "Configures the Spine Time library in a Gradle project."
            tags.set(pluginTags)
        }
    }
}

dependencies {
    compileOnly(gradleKotlinDsl())
    implementation(Compiler.gradleApi)
    implementation(ToolBase.gradlePluginApi)
    implementation(ToolBase.jvmTools)
}

afterEvaluate {
    publishing {
        publications {
            named<MavenPublication>("pluginMaven") {
                artifactId = moduleArtifactId
                addSourceAndDocJars(project)
            }
        }
    }
    // The `io.spine.artifact-meta` attempts to add the dependency between
    // `sourcesJar` and `writeArtifactMeta` tasks automatically.
    // However, the `sourcesJar` task is added in the `afterEvaluate` block
    // that handles the custom publishing above.
    // The above `publishing` block is executed after `ArtifactMetaPlugin` attempts to add
    // the dependency in the `afterEvaluate` block the plugin adds itself.
    // Therefore, we have to arrange the dependency manually below.
    val sourcesJar = tasks.getByName<Jar>("sourcesJar")
    val writeArtifactMeta = tasks.getByName("writeArtifactMeta")
    sourcesJar.dependsOn(writeArtifactMeta)
}
