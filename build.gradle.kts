import com.diffplug.gradle.spotless.SpotlessExtension

plugins {
    java
    alias(libs.plugins.spotless) apply false
}

group = "net.tnemc"
version = "2.0.0.0-SNAPSHOT-1"

allprojects {
    group = rootProject.group
    version = rootProject.version
}

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "com.diffplug.spotless")

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion.set(JavaLanguageVersion.of(21))
        sourceSets.named("main") {
            when (project.name) {
                "TNPC-API" -> java.setSrcDirs(listOf("src/main/java"))
                "TNPC-Core" -> java.setSrcDirs(listOf("src"))
                else -> java.setSrcDirs(
                    listOf(
                        if (project.name.startsWith("TNPC-Storage-")) {
                            "src/main/java"
                        } else {
                            "src"
                        },
                    ),
                )
            }
            if (project.name in listOf("TNPC-Bukkit", "TNPC-Paper", "TNPC-Sponge")) {
                resources.setSrcDirs(listOf("resources"))
            }
        }
    }

    extensions.configure<SpotlessExtension> {
        java {
            target("src/**/*.java")
            target("src/main/java/**/*.java")
            targetExclude("**/build/**", "**/generated/**")
            googleJavaFormat("1.28.0")
            trimTrailingWhitespace()
            endWithNewline()
        }
    }

    dependencies {
        "compileOnly"(libs.annotations)
        "compileOnly"(libs.guava)
        "compileOnly"(libs.adventure.minimessage)
        "implementation"(libs.hikari)
        "implementation"(libs.json.simple)
        "runtimeOnly"(libs.slf4j.simple)
    }
}

