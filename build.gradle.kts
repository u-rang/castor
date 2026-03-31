plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.10"
    id("org.jetbrains.intellij.platform") version "2.11.0"
    id("org.jmailen.kotlinter") version "5.4.2"
    id("org.jetbrains.kotlinx.kover") version "0.9.7" // Code coverage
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
    testImplementation("io.kotest:kotest-runner-junit5:6.1.3")
    testImplementation("io.kotest:kotest-assertions-core:6.1.3")
    testImplementation("io.kotest:kotest-property:6.1.3")
    testImplementation("io.mockk:mockk:1.14.9")
    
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
            <ul>
                <li><b>Modernized Plugin Infrastructure:</b> Resolved deprecated API usages in <code>StatusBarWidget</code> and <code>TerminalToolWindowManager</code> to ensure compatibility with IntelliJ IDEA 2025.x+.</li>
                <li><b>Enhanced Terminal Integration:</b> Improved error handling and reliability for terminal session monitoring and initialization.</li>
                <li><b>Code Quality Improvements:</b> Fully refactored and formatted codebase according to the latest project standards and rigorous unit testing.</li>
            </ul>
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
