import net.scratch221171.mdk.build.platformArtifacts
import net.scratch221171.mdk.build.req

plugins {
    id("fabric-loom-remap-mod-conventions")
    id("fabric-api-conventions")
    id("fabric-config-conventions")
}

val forgeconfigscreensVersion = project.property("forgeconfigscreensVersion").toString()
val modmenuVersion = project.property("modmenuVersion").toString()
val trinketsVersion = project.property("trinketsVersion").toString()

// Mod Dependencies
dependencies {
    modRuntimeOnly(libs.forgeconfigscreens, req(forgeconfigscreensVersion))
    modRuntimeOnly(libs.modmenu, req(modmenuVersion))
    modImplementation(libs.trinkets, req(trinketsVersion))
    ciRuntimeMods(libs.trinkets, req(trinketsVersion))
}

platformArtifacts {
    publishingDependencies {
        optional("trinkets")
    }
}
