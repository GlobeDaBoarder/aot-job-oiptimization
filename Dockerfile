# ─── Stage 1: build with Micronaut AOT ────────────────────────────
FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /build

# Copy wrapper + pom first for better layer caching on dep changes only
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -B

# pom.xml sets micronaut.aot.enabled=true, so the micronaut-maven-plugin
# runs AOT processing during the package phase automatically.
# maven-dependency-plugin copies runtime deps to target/dependency/ for
# layered Docker caching (Micronaut equivalent of Spring Boot layered JAR).
# The AOT-generated classes (target/aot/jit/generated/) are merged into
# target/classes/ and packaged into target/original-dr-db-job.jar.
COPY src/ src/
RUN ./mvnw clean package -DskipTests -B

# ─── Stage 2: AOT cache training ───────────────────────────────────
FROM eclipse-temurin:25-jre-alpine AS trainer
WORKDIR /train

COPY --from=builder /build/target/dependency/ ./libs/
COPY --from=builder /build/target/original-dr-db-job.jar application.jar

# Training run creates the Java AOT cache (JEP 483 + JEP 515).
# 'build' environment activates application-build.yaml which overrides
# the datasource with dummy values. ClusterInfoRunner is excluded in
# this env via @Requires(notEnv="build"), so no DB connection is made.
RUN java -XX:AOTCacheOutput=app.aot \
         -Dmicronaut.environments=build \
         -cp "application.jar:libs/*" \
         org.experiments.dr.db.job.Application \
 && test -f app.aot

# ─── Stage 3: runtime image ────────────────────────────────────────
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
ENV JAVA_OPTIONS="-XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:AOTCache=app.aot"

COPY --from=builder /build/target/dependency/ ./libs/
COPY --from=builder /build/target/original-dr-db-job.jar application.jar
COPY --from=trainer /train/app.aot ./

ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTIONS} -cp \"application.jar:libs/*\" org.experiments.dr.db.job.Application"]
