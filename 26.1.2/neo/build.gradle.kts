import net.scratch221171.mdk.build.platformArtifacts
import net.scratch221171.mdk.build.req

plugins {
    id("neoforge-mod-conventions")
    id("neoforge-config-conventions")
}

val curiosVersion: String by project

// Mod Dependencies
dependencies {
    compileOnly(libs.curios.neoforge) {
        version { require(curiosVersion) }
        artifact { classifier = "api" }
    }
    implementation(libs.curios.neoforge, req(curiosVersion))
    ciRuntimeMods(libs.curios.neoforge, req(curiosVersion))
}

platformArtifacts {
    publishingDependencies {
        optional("curios")
    }
}

val commonResources = project(":26.1.2-common").file("src/main/resources").absolutePath
val commonGeneratedResources = project(":26.1.2-common").file("src/generated/resources").absolutePath

neoForge.runs.named("data") {
    programArguments = listOf(
        "--mod", project.property("modId").toString(),
        "--all",
        "--output", commonGeneratedResources,
        "--existing", commonResources,
    )
}
