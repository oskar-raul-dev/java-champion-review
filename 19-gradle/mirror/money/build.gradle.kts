plugins {
    `java-library`
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    // api: quien use money también ve rounding al compilar. implementation: rounding queda escondida.
    if (providers.gradleProperty("moneyApi").orNull == "true") {
        api(project(":rounding"))
    } else {
        implementation(project(":rounding"))
    }
    implementation(libs.slf4j) // SLF4J 2.0.20; checkout pide 1.7.36: el conflicto se ve en checkout

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
    testImplementation(libs.assertj)
}

tasks.test {
    useJUnitPlatform()
}
