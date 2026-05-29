plugins {
    kotlin("jvm") version "2.3.0"
}

group = "org.iesra"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // Motor MongoDB para conexion con Atlas
    implementation("org.mongodb:mongodb-driver-sync:4.11.1")
    // Base de datos H2 (embebida)
    implementation("com.h2database:h2:2.2.224")
    // Gson para manejo de JSON en ficheros
    implementation("com.google.code.gson:gson:2.10.1")
    // Logger
    implementation("org.slf4j:slf4j-simple:2.0.9")

    // Tests con Kotest
    testImplementation(kotlin("test"))
    testImplementation("io.kotest:kotest-runner-junit5:5.8.0")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}