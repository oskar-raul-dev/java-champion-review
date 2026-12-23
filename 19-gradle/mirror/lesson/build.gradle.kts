// El espejo: la lección unittesting de 01-unit-testing (Maven) compilada y probada con Gradle.
// syncLesson copia las fuentes; verifyMirror compara cuántas pruebas corrió cada build (mismo formato XML de JUnit).
plugins {
    java
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

val mavenSection = rootDir.resolve("../../01-unit-testing")
val synced = layout.buildDirectory.dir("synced")

val syncLesson = tasks.register<Sync>("syncLesson") {
    description = "Copia main y test de la lección unittesting desde 01-unit-testing"
    from(mavenSection.resolve("src")) {
        include("main/java/dev/raul/oskar/learning/java/unittesting/**", "test/java/dev/raul/oskar/learning/java/unittesting/**")
        exclude("**/*.md")
    }
    into(synced)
}

sourceSets {
    main { java.setSrcDirs(listOf(synced.map { it.dir("main/java") })) }
    test { java.setSrcDirs(listOf(synced.map { it.dir("test/java") })) }
}

tasks.compileJava { dependsOn(syncLesson) }
tasks.compileTestJava { dependsOn(syncLesson) }
tasks.withType<JavaCompile>().configureEach { options.compilerArgs.add("-Xlint:all") }

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
    testImplementation(libs.assertj)
}

tasks.test {
    useJUnitPlatform()
}

fun countTests(dir: File): Int =
    dir.listFiles { f -> f.name.startsWith("TEST-") && f.name.endsWith(".xml") }.orEmpty()
        .filter { it.name.contains(".unittesting.") }
        .sumOf { Regex("""tests="(\d+)"""").find(it.readText())!!.groupValues[1].toInt() }

tasks.register("verifyMirror") {
    description = "Comprueba que Gradle corrió las mismas pruebas que Maven (corre antes ./mvnw -f 01-unit-testing/pom.xml test)"
    dependsOn(tasks.test)
    val mavenReports = mavenSection.resolve("target/surefire-reports")
    val gradleReports = layout.buildDirectory.dir("test-results/test")
    doLast {
        check(mavenReports.isDirectory) { "faltan los reportes de Maven: corre ./mvnw -f 01-unit-testing/pom.xml test" }
        val maven = countTests(mavenReports)
        val gradle = countTests(gradleReports.get().asFile)
        check(maven == gradle) { "Maven corrió $maven pruebas y Gradle $gradle" }
        println("Espejo verificado: Maven y Gradle corrieron $gradle pruebas de unittesting")
    }
}
