import net.scratch221171.mdk.build.platformArtifacts
import net.scratch221171.mdk.build.req

plugins {
    id("lexforge-legacy-mod-conventions")
    id("lexforge-legacy-config-conventions")
}

val configuredVersion = project.property("configuredVersion").toString()
val curiosVersion: String by project

// Mod Dependencies
dependencies {
    modRuntimeOnly(libs.configured, req(configuredVersion))
    modCompileOnly(libs.curios.forge) {
        version { require(curiosVersion) }
        artifact { classifier = "api" }
    }
    modImplementation(libs.curios.forge, req(curiosVersion))
    ciRuntimeMods(libs.curios.forge, req(curiosVersion))
}

platformArtifacts {
    publishingDependencies {
        optional("curios")
    }
}

val commonResources = project(":1.20.1-common").file("src/main/resources").absolutePath
val commonGeneratedResources = project(":1.20.1-common").file("src/generated/resources").absolutePath

legacyForge.runs.named("data") {
    programArguments = listOf(
        "--mod", project.property("modId").toString(),
        "--all",
        "--output", commonGeneratedResources,
        "--existing", commonResources,
    )
}
