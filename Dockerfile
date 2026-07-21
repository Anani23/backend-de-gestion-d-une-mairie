# --- Étape 1 : build du jar avec Maven ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# Télécharge les dépendances séparément pour profiter du cache Docker entre les builds
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

# --- Étape 2 : image d'exécution légère ---
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Les fichiers uploadés (PDF, images) sont écrits ici en chemin relatif ("uploads/").
# Montez un volume persistant sur /app/uploads chez votre hébergeur pour qu'ils
# survivent aux redéploiements, sinon ils seront perdus à chaque redéploiement.
RUN mkdir -p /app/uploads

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
