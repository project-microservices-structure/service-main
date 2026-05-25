FROM maven:3.9-eclipse-temurin-25

WORKDIR /app

# Copier uniquement le pom pour cache dépendances
COPY pom.xml .
# go-offline retiré (voir service-ia)

# Copier le reste
COPY src ./src

EXPOSE 8083
EXPOSE 5005

ENV SPRING_PROFILES_ACTIVE=docker
ENV SPRING_DEVTOOLS_RESTART_ENABLED=true
ENV SPRING_DEVTOOLS_LIVERELOAD_ENABLED=true

CMD ["mvn", "spring-boot:run", "-Dspring-boot.run.addResources=true", "-Dspring-boot.run.jvmArguments=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 -Dspring.devtools.restart.enabled=true"]
