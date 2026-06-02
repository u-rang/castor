plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.21"
    id("org.jetbrains.intellij.platform") version "2.16.0"
    id("org.jmailen.kotlinter") version "5.5.0"
    id("org.jetbrains.kotlinx.kover") version "0.9.8" // Code coverage
}

group = "com.urang.castor"
version = "1.0.3-SNAPSHOT"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdea("2025.3.3")
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)

        bundledPlugin("org.jetbrains.plugins.terminal")
        bundledPlugin("org.intellij.plugins.markdown")
    }
    
    // Add Kotest dependencies if you plan to use it (based on GEMINI.md)
    testImplementation("io.kotest:kotest-runner-junit5:6.1.11")
    testImplementation("io.kotest:kotest-assertions-core:6.1.11")
    testImplementation("io.kotest:kotest-property:6.1.11")
    testImplementation("io.mockk:mockk:1.14.11")
    
    // Fix NoClassDefFoundError: junit/framework/TestCase in IntelliJ Platform tests
    testImplementation("junit:junit:4.13.2")
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "253"
        }

        changeNotes =
            """
            Initial version
            """.trimIndent()
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }

    test {
        useJUnitPlatform()
        // Disable problematic IntelliJ listeners in pure unit tests
        systemProperty("junit.platform.launcher.interceptors.enabled", "false")
        systemProperty("intellij.platform.test.listener.enabled", "false")
        
        testLogging {
            events("passed", "skipped", "failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            showStandardStreams = true
        }
    }
}

tasks.getByName<org.jetbrains.intellij.platform.gradle.tasks.SignPluginTask>("signPlugin") {
    certificateChain.set(file(".cert/certificate.crt").readText())
    privateKey.set(file(".cert/private_key.pem").readText())
}

// Kover configuration
kover {
    reports {
        total {
            xml {
                onCheck = true
            }
            html {
                onCheck = true
            }
        }
    }
}
