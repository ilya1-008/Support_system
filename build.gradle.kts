plugins {
    java
    application

    id("org.javamodularity.moduleplugin") version "1.8.15"
    id("org.openjfx.javafxplugin") version "0.0.13"
    id("com.gradleup.shadow") version "8.3.6"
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

tasks.shadowJar {
    archiveClassifier.set("all")

    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    mergeServiceFiles()

    filesNotMatching("META-INF/services/**") {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    manifest {
        attributes["Main-Class"] =
            "net.iot_systems.support_system.Launcher"
    }

    exclude("module-info.class")
    exclude("META-INF/versions/**/module-info.class")
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
}