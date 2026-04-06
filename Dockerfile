# ─── Stage 1: build the JAR with Spring AOT ────────────────────────
FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /build

# Copy wrapper + pom first for better layer caching on dep changes only
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -B

# The process-aot execution (in pom.xml) runs automatically in the
# prepare-package phase, so `package` produces a JAR that already
# contains Spring-AOT-generated code.
COPY src/ src/
RUN ./mvnw clean package -DskipTests -B

# ─── Stage 2: extract into layers ──────────────────────────────────
FROM eclipse-temurin:25-jre-alpine AS extractor
WORKDIR /extract
ARG JAR_FILE=/build/target/*.jar
COPY --from=builder ${JAR_FILE} application.jar

# --layers splits into dependencies/, spring-boot-loader/,
# snapshot-dependencies/, application/ for separate Docker layers.
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

# ─── Stage 3: AOT cache training ───────────────────────────────────
FROM eclipse-temurin:25-jre-alpine AS trainer
WORKDIR /train

COPY --from=extractor /extract/extracted/dependencies/ ./
COPY --from=extractor /extract/extracted/spring-boot-loader/ ./
COPY --from=extractor /extract/extracted/snapshot-dependencies/ ./
COPY --from=extractor /extract/extracted/application/ ./

# Training run creates the Java AOT cache (JEP 483 + JEP 515).
# 'build' profile activates application-build.yaml which overrides
# datasource placeholders with dummy values — no actual DB connection is made.
RUN java -XX:AOTCacheOutput=app.aot \
         -Dspring.profiles.active=build \
         -Dspring.context.exit=onRefresh \
         -Dspring.aot.enabled=true \
         -jar application.jar \
 && test -f app.aot

# ─── Stage 4: runtime image ────────────────────────────────────────
FROM eclipse-temurin:25-jre-alpine
WORKDIR /application
ENV JAVA_OPTIONS="-XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:AOTCache=app.aot -Dspring.aot.enabled=true"

COPY --from=extractor /extract/extracted/dependencies/ ./
COPY --from=extractor /extract/extracted/spring-boot-loader/ ./
COPY --from=extractor /extract/extracted/snapshot-dependencies/ ./
COPY --from=extractor /extract/extracted/application/ ./
COPY --from=trainer /train/app.aot ./

ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTIONS} -jar application.jar"]
