# Build stage
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# (Optional but recommended) cache dependencies first
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

# copy sources and build
COPY src ./src
RUN mvn -DskipTests clean package

# Runtime stage (smaller than JDK)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy the exact jar name from your snapshot output
COPY --from=build /app/target/song-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]