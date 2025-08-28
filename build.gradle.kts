plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlin.plugin.serialization)
}

group = "com.zain.api"
version = "0.0.1"

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

dependencies {

    implementation("org.litote.kmongo:kmongo:5.5.1")
    implementation("org.litote.kmongo:kmongo-serialization:5.5.1")
    implementation("org.litote.kmongo:kmongo-coroutine-serialization:5.5.1")

    // Ktor server
    implementation("io.ktor:ktor-server-netty:2.3.0") // update to latest if possible
    implementation("io.ktor:ktor-server-content-negotiation:2.3.0")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")

    // Kotlin serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.5.0")

    implementation("io.ktor:ktor-server-auth:3.2.3")
    implementation("io.ktor:ktor-server-auth-jwt:3.2.3")
    implementation("org.mindrot:jbcrypt:0.4")

    implementation("io.github.cdimascio:dotenv-kotlin:6.4.1")

    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.server.host.common)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.call.logging)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.netty)
    implementation(libs.logback.classic)
    implementation(libs.ktor.server.config.yaml)
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test.junit)
}
