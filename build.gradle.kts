import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.4.0"
    id("fabric-loom") version "1.17.17"
}

val minecraft = providers.gradleProperty("minecraft").get()

group = "de.bixilon"
version = "2.0.0"

// Two Minecraft versions must not overwrite each other's classes.
layout.buildDirectory = layout.projectDirectory.dir("build/$minecraft")

repositories {
    mavenCentral()
}

sourceSets.main {
    kotlin.srcDir("src/mc$minecraft/kotlin")
    resources.srcDir("src/mc$minecraft/resources")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    mappings(loom.officialMojangMappings())

    implementation("de.bixilon:mbf-kotlin:1.0.3")
    implementation("org.objenesis:objenesis:3.5")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.20.0")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

kotlin {
    compilerOptions.jvmTarget = JvmTarget.JVM_21
}

// Minosoft looks in the same place, so nothing has to be copied or published.
val store = providers.environmentVariable("PIXLYZER_DATA").getOrElse("${System.getProperty("user.home")}/.local/share/pixlyzer")

tasks.register<JavaExec>("generate") {
    group = "pixlyzer"
    description = "Writes the data of the chosen Minecraft version to the local data store"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "de.bixilon.pixlyzer.PixLyzer"
    workingDir = layout.buildDirectory.dir("run").get().asFile
    args(store)
    doFirst { workingDir.mkdirs() }
}

tasks.register<JavaExec>("checkReports") {
    group = "pixlyzer"
    description = "Compares the generated data with the reports of Minecraft's data generator: -Preports=<directory>"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "de.bixilon.pixlyzer.Check"
    args(store, minecraft, providers.gradleProperty("reports").getOrElse("reports"))
}
