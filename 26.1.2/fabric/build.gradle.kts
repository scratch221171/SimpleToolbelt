import net.scratch221171.mdk.build.platformArtifacts
import net.scratch221171.mdk.build.req

plugins {
    id("fabric-loom-mod-conventions")
    id("fabric-api-conventions")
    id("fabric-config-conventions")
}

val modmenuVersion = project.property("modmenuVersion").toString()
val trinketsVersion = project.property("trinketsVersion").toString()

// Mod Dependencies
dependencies {
    runtimeOnly(libs.modmenu, req(modmenuVersion))
    implementation(libs.trinkets.updated, req(trinketsVersion))
    ciRuntimeMods(libs.trinkets.updated, req(trinketsVersion))
}

platformArtifacts {
    publishingDependencies {
        optional("trinkets-updated")
    }
}
