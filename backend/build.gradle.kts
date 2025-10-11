plugins {
    kotlin("jvm") version "1.9.21"
    application
    kotlin("plugin.serialization") version "1.9.21"
}

group = "com.tourguidepro"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.ktor:ktor-server-core:2.3.0")
    implementation("io.ktor:ktor-server-netty:2.3.0")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
    implementation("io.ktor:ktor-server-content-negotiation:2.3.0")
    implementation("io.ktor:ktor-server-cors:2.3.0")
    implementation("org.litote.kmongo:kmongo:4.10.0")
    implementation("com.stripe:stripe-java:24.16.0")
    implementation("software.amazon.awssdk:s3:2.20.162")
    implementation("com.google.firebase:firebase-admin:9.2.0")
    implementation("com.sendgrid:sendgrid-java:4.9.3")
    implementation("ch.qos.logback:logback-classic:1.4.7")
    implementation("at.favre.lib:bcrypt:0.10.2")
    implementation(project(":shared"))

    // JWT support
    implementation("io.ktor:ktor-server-auth-jwt:2.3.0")

    // Environment configuration
    implementation("io.github.cdimascio:dotenv-kotlin:6.4.0")

    // Testing
    testImplementation("io.ktor:ktor-server-test-host:2.3.0")
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("com.tourguidepro.backend.ApplicationKt")
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(21)
}
