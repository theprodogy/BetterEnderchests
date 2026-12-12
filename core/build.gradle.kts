plugins {
    `java-library`
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:${findProperty("spigotApi") ?: "1.21.4-R0.1-SNAPSHOT"}")
    compileOnly("org.jetbrains:annotations:26.0.2")
    api("org.bstats:bstats-bukkit:3.2.1")
}
