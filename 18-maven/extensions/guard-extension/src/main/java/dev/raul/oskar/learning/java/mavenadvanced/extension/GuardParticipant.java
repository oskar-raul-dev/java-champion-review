package dev.raul.oskar.learning.java.mavenadvanced.extension;

import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.AbstractMavenLifecycleParticipant;
import org.apache.maven.MavenExecutionException;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Dependency;
import org.apache.maven.project.MavenProject;

/**
 * Una <em>core extension</em> (se declara en {@code .mvn/extensions.xml}): Maven la carga antes de leer los
 * proyectos y llama a {@code afterProjectsRead} con el reactor ya armado. Esta cuenta los proyectos y, con
 * {@code -Dguard.releases=true}, rechaza dependencias SNAPSHOT o con rangos de versión antes de construir nada.
 * Sisu la encuentra por el índice {@code META-INF/sisu/javax.inject.Named}.
 */
@Named("guard")
@Singleton
public final class GuardParticipant extends AbstractMavenLifecycleParticipant {

    @Override
    public void afterProjectsRead(MavenSession session) throws MavenExecutionException {
        System.out.println("[guard] " + session.getProjects().size() + " proyecto(s) en el reactor");
        if (!Boolean.parseBoolean(session.getUserProperties().getProperty("guard.releases"))) {
            return;
        }
        for (MavenProject project : session.getProjects()) {
            for (Dependency d : project.getDependencies()) {
                String v = d.getVersion();
                if (v != null && (v.endsWith("-SNAPSHOT") || v.startsWith("[") || v.startsWith("("))) {
                    throw new MavenExecutionException("[guard] " + project.getArtifactId() + " depende de " + d.getGroupId()
                            + ":" + d.getArtifactId() + ":" + v + ", que no es una versión de release", project.getFile());
                }
            }
        }
    }

    @Override
    public void afterSessionEnd(MavenSession session) {
        System.out.println("[guard] fin de la sesión: " + (session.getResult().hasExceptions() ? "con errores" : "sin errores"));
    }
}
