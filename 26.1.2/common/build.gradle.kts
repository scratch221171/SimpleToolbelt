import net.scratch221171.mdk.build.addConfigClasspath
import net.scratch221171.mdk.build.requireConfigSourceSet

plugins {
    id("neoforge-common-conventions")
    id("neoforge-common-config-conventions")
}

sourceSets.main {
    addConfigClasspath(
        sourceSets["config"],
        requireConfigSourceSet(":common", "the main source set", "common-config-conventions"),
    )
    resources {
        srcDir("src/generated/resources")
        exclude("**/.cache/**")
    }
}
