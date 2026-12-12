plugins {
    id("com.gradleup.shadow")
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:${findProperty("spigotApi") ?: "1.21.4-R0.1-SNAPSHOT"}")
    compileOnly("org.jetbrains:annotations:26.0.2")
    implementation(project(":core"))
    implementation("net.kyori:adventure-text-minimessage:5.2.0")
    implementation("net.kyori:adventure-text-serializer-legacy:5.2.0")
}

tasks {
    shadowJar {
        archiveFileName.set("BetterEnderchests-Spigot.jar")
        relocate("org.bstats", "io.github.theprodogy.bec.bstats")
        relocate("net.kyori", "io.github.theprodogy.bec.lib.kyori")
        dependencies {
            exclude(dependency("org.jetbrains:annotations"))
            exclude(dependency("org.jspecify:jspecify"))
        }
    }

    jar {
        archiveClassifier.set("plain")
    }

    build {
        dependsOn(shadowJar)
    }
}
