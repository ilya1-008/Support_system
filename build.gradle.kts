plugins {
    java
    application

    id("org.javamodularity.moduleplugin") version "1.8.15"
    id("org.openjfx.javafxplugin") version "0.0.13"
    id("org.beryx.jlink") version "2.25.0"
}

group = "net.IOT_systems"
version = "1.1"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

application {
    mainModule.set("net.iot_systems.support_system")
    mainClass.set("net.iot_systems.support_system.Launcher")
}

javafx {
    version = "21.0.6"

    modules = listOf(
        "javafx.controls",
        "javafx.fxml",
        "javafx.web",
        "javafx.swing"
    )
}

dependencies {
    implementation("org.controlsfx:controlsfx:11.2.1")

    implementation("com.dlsc.formsfx:formsfx-core:11.6.0") {
        exclude(group = "org.openjfx")
    }

    implementation("eu.hansolo:tilesfx:21.0.9") {
        exclude(group = "org.openjfx")
    }

    implementation("org.xerial:sqlite-jdbc:3.55.0.0")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()

    testLogging {
        events(
            "passed",
            "skipped",
            "failed",
            "standardOut",
            "standardError"
        )

        exceptionFormat =
            org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL

        showStackTraces = true
        showExceptions = true
    }
}

jlink {
    options = listOf(
        "--strip-debug",
        "--compress", "2",
        "--no-header-files",
        "--no-man-pages"
    )

    launcher {
        name = "Support_system"
        noConsole = true
    }

    jpackage {
        imageName = "Support_system"
        appVersion = "1.1"
    }
}