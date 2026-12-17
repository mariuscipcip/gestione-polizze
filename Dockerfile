# ===== FASE 1: build con Maven =====
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# 1. Prima solo il pom.xml: scarico le dipendenze
COPY pom.xml .
RUN mvn dependency:go-offline -B



# 2. Poi il codice sorgente: compilo e creo il JAR
COPY src ./src
RUN mvn package -DskipTests -B

# ===== FASE 2: esecuzione con la sola JRE =====
FROM eclipse-temurin:21-jre
WORKDIR /app

# Utente non root, per sicurezza
RUN useradd --system --create-home appuser
USER appuser

# Copio solo il JAR dalla fase di build
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]