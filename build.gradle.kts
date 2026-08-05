plugins {
    java
    id("com.gradleup.shadow") version "9.5.0" apply false
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

pluginManager.apply("com.gradleup.shadow")

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.1.2.build.+")

    compileOnly("com.velocitypowered:velocity-api:4.1.0-SNAPSHOT")
    annotationProcessor("com.velocitypowered:velocity-api:4.1.0-SNAPSHOT")

    implementation("org.slf4j:slf4j-log4j12:2.0.13")
    implementation("org.redisson:redisson:3.37.0")
    implementation("com.fasterxml.jackson.core:jackson-core:2.22.1")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.0")
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.18.0")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.18.0")

    implementation("io.github.cdimascio:dotenv-java:3.2.0")

    implementation("fr.mrmicky:fastboard:2.2.1")
}

tasks {
    processResources {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        val props = mapOf("version" to version)
        filesMatching("plugin.yml") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
            expand(props)
        }
        filesMatching("velocity-plugin.json") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
            expand(props)
        }
    }

    named<Jar>("jar") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }

    named<Jar>("shadowJar") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        archiveClassifier.set("")
    }

    build {
        dependsOn("shadowJar")
    }
}

val localServers = mapOf(
    "Proxy" to "/Users/ly/mc/srv/event/proxy/plugins",
    "Lobby" to "/Users/ly/mc/srv/event/lobby/plugins",
    "zm" to "/Users/ly/mc/srv/event/zm/plugins",
)

localServers.forEach { (serverName, path) ->
    tasks.register<Copy>("deploy_$serverName") {
        group = "deployment"
        description = "Deploys plugin to $serverName server"

        dependsOn("shadowJar")
        from(tasks.named<Jar>("shadowJar").flatMap { it.archiveFile })
        into(path)
    }
}

tasks.register("deployAll") {
    group = "deployment"
    description = "Deploys plugin to all local servers"

    dependsOn(localServers.keys.map { "deploy_$it" })
}
