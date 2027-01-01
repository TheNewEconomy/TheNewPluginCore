plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    implementation(project(":TNPC-Core"))
    implementation(libs.tnml.paper)
    implementation(libs.tnil.paper)
    implementation(libs.lamp.bukkit)
    implementation(libs.bstats.bukkit)
    compileOnly(libs.placeholderapi)
    compileOnly(libs.paper.api)
}

tasks.jar {
    archiveClassifier.set("plain")
}

tasks.shadowJar {
    archiveClassifier.set("")
}
