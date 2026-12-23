// 19-gradle/mirror: build multiproyecto con DSL de Kotlin (la lección gradle).
//   rounding  → biblioteca interna
//   money     → biblioteca que usa rounding (api o implementation, según -PmoneyApi)
//   checkout  → aplicación que usa money; trae otra versión de SLF4J para ver el conflicto
//   lesson    → el espejo: compila y prueba la lección unittesting de 01-unit-testing con Gradle
rootProject.name = "gradle-mirror"

include("rounding", "money", "checkout", "lesson")

dependencyResolutionManagement {
    // los repositorios se declaran una vez aquí, no en cada proyecto
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}
