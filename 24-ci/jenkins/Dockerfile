# El Jenkins de la lección jenkins: controller con JDK 21, plugins declarados y configuración como código (JCasC).
# Sin asistente de instalación: todo lo que haría alguien a mano en la interfaz está en plugins.txt y casc.yaml.
FROM jenkins/jenkins:2.580.3-lts-jdk21

# runSetupWizard=false: sin asistente; ALLOW_LOCAL_CHECKOUT: permite clonar el repo montado en /repo (file://)
ENV JAVA_OPTS="-Djenkins.install.runSetupWizard=false -Dhudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true"
ENV CASC_JENKINS_CONFIG=/usr/share/jenkins/ref/casc.yaml

COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt

# La caché de Maven (wrapper y repositorio) fuera de JENKINS_HOME, en un directorio del usuario jenkins: un volumen
# montado aquí hereda ese dueño (montado sobre un directorio que no existe, sería de root)
USER root
RUN mkdir -p /opt/m2 && chown jenkins:jenkins /opt/m2
USER jenkins
ENV MAVEN_USER_HOME=/opt/m2

# El repo montado pertenece a otro usuario: git lo rechazaría por "dubious ownership"
RUN git config --global --add safe.directory '*'

COPY casc.yaml /usr/share/jenkins/ref/casc.yaml
