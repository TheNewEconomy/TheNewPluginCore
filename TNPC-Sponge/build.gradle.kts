plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    implementation(project(":TNPC-Core"))
    implementation(libs.tnml.sponge)
    implementation(libs.tnil.sponge)
    implementation(libs.lamp.sponge)
    implementation(libs.bstats.sponge)
    compileOnly(libs.sponge.api)
    compileOnly(libs.luckperms.api)
}

tasks.jar {
    archiveClassifier.set("plain")
}

tasks.shadowJar {
    archiveClassifier.set("")
}
