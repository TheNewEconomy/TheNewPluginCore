pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "TheNewPluginCore"

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
        maven("https://repo.codemc.io/repository/creatorfromhell/") {
            name = "TNEMC"
            content {
                includeGroup("net.tnemc")
            }
        }
        maven("https://repo.papermc.io/repository/maven-public/") {
            name = "PaperMC"
            content {
                includeGroup("io.papermc.paper")
            }
        }
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/") {
            name = "SpigotMC"
            content {
                includeGroup("org.spigotmc")
            }
        }
        maven("https://repo.spongepowered.org/maven") {
            name = "Sponge"
            content {
                includeGroup("org.spongepowered")
            }
        }
        maven("https://repo.extendedclip.com/releases/") {
            name = "PlaceholderAPI"
            content {
                includeGroup("me.clip")
            }
        }
        maven("https://repo.lucko.me/") {
            name = "LuckPerms"
            content {
                includeGroup("net.luckperms")
            }
        }
        maven("https://repo.carm.cc/repository/maven-public/") {
            name = "EasySQL"
            content {
                includeGroup("cc.carm.lib")
            }
        }
    }
}

include(
    "TNPC-API",
    "TNPC-Core",
    "TNPC-Bukkit",
    "TNPC-Paper",
    "TNPC-Sponge",
    "TNPC-Storage-SQL",
    "TNPC-Storage-MySQL",
    "TNPC-Storage-MariaDB",
    "TNPC-Storage-PostgreSQL",
    "TNPC-Storage-SQLite",
    "TNPC-Storage-H2",
    "TNPC-Storage-MongoDB",
    "TNPC-Storage-YAML",
)

project(":TNPC-Core").projectDir = file("Core")
