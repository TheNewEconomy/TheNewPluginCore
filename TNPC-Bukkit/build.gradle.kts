plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    implementation(project(":TNPC-Core"))
    implementation(libs.tnml.bukkit)
    implementation(libs.tnil.bukkit)
    implementation(libs.lamp.bukkit)
    implementation(libs.bstats.bukkit)
    compileOnly(libs.placeholderapi)
    compileOnly(libs.spigot.api)
}

tasks.jar {
    archiveClassifier.set("plain")
}

tasks.shadowJar {
    archiveClassifier.set("")
}
