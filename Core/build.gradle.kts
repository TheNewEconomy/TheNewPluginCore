plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    api(project(":TNPC-API"))
    implementation(libs.tnil.core)
    implementation(libs.tnml.core)
    implementation(libs.lamp.common)
    implementation(libs.boosted.yaml)
    implementation(libs.jedis)
    implementation(libs.commons.pool)
    compileOnly(libs.cassandra.driver)
    compileOnly(libs.mongodb.driver)
}

tasks.jar {
    archiveBaseName.set("TNPC-Core")
    archiveClassifier.set("plain")
}

tasks.shadowJar {
    archiveBaseName.set("TNPC-Core")
    archiveClassifier.set("")
}
