plugins {
    id("com.gradleup.shadow")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:${findProperty("paperApi") ?: "1.21.4-R0.1-SNAPSHOT"}")
    implementation(project(":core"))
}

tasks {
    shadowJar {
        archiveFileName.set("BetterEnderchests-Paper.jar")
        relocate("org.bstats", "io.github.theprodogy.bec.bstats")
    }

    jar {
        archiveClassifier.set("plain")
    }

    build {
        dependsOn(shadowJar)
    }
}
