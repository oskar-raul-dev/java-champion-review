plugins {
    application
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

application {
    mainClass = "dev.raul.oskar.learning.java.gradle.checkout.Checkout"
}

dependencies {
    implementation(project(":money"))
    if (providers.gradleProperty("pinSlf4j").orNull == "true") {
        // strictly: esta versión y ninguna otra, aunque una dependencia transitiva pida una más alta
        implementation(libs.slf4j.legacy) {
            version { strictly(libs.versions.slf4j.legacy.get()) }
            because("una librería de producción aún no soporta SLF4J 2")
        }
    } else {
        implementation(libs.slf4j.legacy) // 1.7.36 aquí, 2.0.20 por money: Gradle elige la más alta
    }

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
    testImplementation(libs.assertj)
}

// Un source set aparte con código que usa rounding directamente: compila solo si money la expone con api
sourceSets.create("direct") {
    compileClasspath += sourceSets.main.get().compileClasspath + sourceSets.main.get().output
}

tasks.test {
    useJUnitPlatform()
}
