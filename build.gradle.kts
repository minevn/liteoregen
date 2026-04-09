plugins {
    kotlin("jvm") version "2.3.0"
    id("com.github.johnrengelman.shadow") version ("7.1.2")
}

group = "studio.minevn.oregen"
version = "1.0"

repositories {
    mavenCentral()
    mavenLocal()
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.minevn.net")

}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.20.4-R0.1-SNAPSHOT")
    compileOnly("me.clip:placeholderapi:2.12.2")
    compileOnly("net.minevn:minevnlib-plugin:1.2.2-beta")
    compileOnly(kotlin("stdlib"))
}

tasks {
    processResources {
        outputs.upToDateWhen { false }
        filesMatching(listOf("**/plugin.yml")) {
            expand(mapOf("version" to project.version.toString()))
            println("$name: set version to ${project.version}")
        }
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        filteringCharset = Charsets.UTF_8.name()
    }

    shadowJar {
        archiveFileName.set("LiteOreGen-${project.version}.jar")
    }

    assemble {
        dependsOn(processResources, shadowJar)
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}
