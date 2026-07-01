# =============================================================================
# Stage 1: Build
# Uses Eclipse Temurin JDK 25 on Alpine for minimal build image size.
# The Maven build is performed here and produces the fat JAR.
# =============================================================================
FROM eclipse-temurin:25-jdk-alpine AS build

WORKDIR /workspace

# Copy dependency descriptor first for layer-cache efficiency
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .
RUN chmod +x mvnw

# Download dependencies in a separate layer (re-used unless pom.xml changes)
RUN ./mvnw dependency:go-offline -B -q

# Copy source and build, skipping quality gates for the Docker build stage
# (gates are enforced in CI before the image is built)
COPY src/ src/
RUN ./mvnw package -B -q \
      -DskipTests \
      -Dcheckstyle.skip=true \
      -Dspotbugs.skip=true \
      -Dpmd.skip=true \
      -Dspotless.check.skip=true \
      -Ddependency-check.skip=true

# Extract layered JAR for optimal Docker cache utilisation
RUN java -Djarmode=layertools -jar target/*.jar extract --destination target/extracted

# =============================================================================
# Stage 2: Runtime
# Minimal JRE image; runs as a non-root user for security.
# =============================================================================
FROM eclipse-temurin:25-jre-alpine AS runtime

LABEL org.opencontainers.image.title="${{ values.serviceName }}" \
      org.opencontainers.image.description="${{ values.description }}" \
      org.opencontainers.image.source="https://github.com/${{ values.githubOrg }}/${{ values.serviceName }}" \
      org.opencontainers.image.vendor="${{ values.owner }}"

# Non-root user for least-privilege principle
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

WORKDIR /app

# Copy layered JAR content from build stage (ordered by change frequency)
COPY --from=build --chown=appuser:appgroup /workspace/target/extracted/dependencies/ ./
COPY --from=build --chown=appuser:appgroup /workspace/target/extracted/spring-boot-loader/ ./
COPY --from=build --chown=appuser:appgroup /workspace/target/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=appuser:appgroup /workspace/target/extracted/application/ ./

EXPOSE ${{ values.applicationPort }}
EXPOSE 8081

ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8081/actuator/health/liveness || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher"]
