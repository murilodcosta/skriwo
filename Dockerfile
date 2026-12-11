# ==============================================================================
# Stage 1: Build Spring Boot executable JAR (compatible with amd64 & arm64)
# ==============================================================================
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

# Copy Maven wrapper and pom.xml first to maximize Docker layer caching
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && sed -i 's/\r$//' mvnw && ./mvnw dependency:go-offline -B

# Copy source code and build JAR (tests run separately in CI / Maven)
COPY src/ src/
RUN ./mvnw clean package -DskipTests -B

# ==============================================================================
# Stage 2: Minimal JRE 21 Alpine runtime with non-root user
# ==============================================================================
FROM eclipse-temurin:21-jre-alpine AS runtime

RUN addgroup -S skriwo && adduser -S skriwo -G skriwo

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar
RUN chown skriwo:skriwo app.jar

USER skriwo

# Limit JVM heap to coexist comfortably with PostgreSQL on a single VM
ENV JAVA_OPTS="-XX:+UseContainerSupport -Xmx512m -Xms256m -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
