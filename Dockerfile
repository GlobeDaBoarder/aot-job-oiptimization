# ─── Stage 1: build the JAR  ────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /build

# Copy wrapper + pom first for better layer caching on dep changes only
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -B

COPY src/ src/
RUN ./mvnw clean package -DskipTests -B

# ─── Stage 4: runtime image ────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

ARG JAR_FILE=/build/target/*.jar
ENV JAVA_OPTIONS=""

COPY --from=builder ${JAR_FILE} application.jar

ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTIONS} -jar application.jar"]
