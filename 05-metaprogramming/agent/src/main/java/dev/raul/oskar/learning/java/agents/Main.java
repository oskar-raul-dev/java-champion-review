package dev.raul.oskar.learning.java.agents;

/** Recorrido de la lección {@code agents}: los agentes se ven en JVMs hijas; aquí, cómo correr uno a mano. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("Un agente es un JAR con Premain-Class en el manifiesto: java -javaagent:agente.jar=paquete …");
        System.out.println("Agente de la lección: " + CountingAgent.class.getName());
        System.out.println("Pruébalo: ./mvnw -f 05-metaprogramming/pom.xml -pl agent test -Dtest='AgentsTest'");
    }
}
