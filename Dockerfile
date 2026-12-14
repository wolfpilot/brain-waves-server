# Build stage: compile the app into a single "fat" jar with all dependencies
FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

# Copy the build setup first, so the dependencies layer is cached
# until build.gradle.kts or the version catalogue change
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle ./gradle

# Make gradlew executable
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null

COPY src ./src

RUN ./gradlew buildFatJar --no-daemon

# Run stage: only the JRE and the jar, excl. sources and build tools
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/build/libs/brain-waves-server-all.jar app.jar

# Listen on all interfaces since 127.0.0.1 default is unreachable from outside the container.
# DB credentials and allowed origins are passed at runtime, NOT baked into the image.
ENV HOST=0.0.0.0
ENV PORT=8080

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
