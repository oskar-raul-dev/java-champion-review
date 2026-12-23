// La raíz no tiene código: solo lo que comparten los proyectos, sin allprojects/subprojects (un antipatrón).
// Cada proyecto aplica el plugin que necesita.

// Fase de configuración: el cuerpo del script corre en CADA build, se pida lo que se pida
println("[configuración] el cuerpo del script corre en cada build")

// tasks.register es perezoso: su bloque de configuración solo corre si alguien necesita la tarea
tasks.register("lazyTask") {
    println("[configuración perezosa] solo si alguien pide lazyTask")
    doLast {
        println("[ejecución] lazyTask") // el trabajo de verdad va en doLast (fase de ejecución)
    }
}
