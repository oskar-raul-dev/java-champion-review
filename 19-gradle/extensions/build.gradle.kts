// 19-gradle/extensions: un plugin binario de Gradle escrito en Java (la lección gradleadvanced), probado con TestKit.
plugins {
    `java-gradle-plugin` // empaqueta el plugin, genera su descriptor y deja el classpath listo para TestKit
}

group = "dev.raul.oskar.learning.java"
version = "0.1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

gradlePlugin {
    plugins {
        create("checksums") {
            id = "dev.raul.oskar.checksums"
            implementationClass = "dev.raul.oskar.learning.java.gradleadvanced.ChecksumPlugin"
            displayName = "Checksums de la Tienda"
            description = "Calcula un checksum por archivo, de forma incremental y cacheable"
        }
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.27.7")
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-Xlint:all")
}

tasks.test {
    useJUnitPlatform()
}
