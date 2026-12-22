# ==============================================================================
# Stage 1: Build Angular 21 Frontend
# ==============================================================================
FROM node:22-alpine AS frontend-build
WORKDIR /app/frontend

COPY frontend/package*.json ./
RUN if [ -f package-lock.json ]; then npm ci; else npm install; fi

COPY frontend/ ./
RUN npm run build

# ==============================================================================
# Stage 2: Build Spring Boot Backend (Java 21 / Maven)
# ==============================================================================
FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /app/backend

COPY backend/pom.xml ./
RUN mvn dependency:go-offline -B

COPY backend/src ./src

# Copy Angular build output into Spring Boot static resources
# Angular 17+ application builder outputs to dist/<project>/browser
RUN mkdir -p src/main/resources/static
COPY --from=frontend-build /app/frontend/dist/kafka-wrap/browser/ src/main/resources/static/

RUN mvn clean package -DskipTests -B

# ==============================================================================
# Stage 3: Final Runtime Image (Java 21 JRE + Apache Kafka CLI)
# ==============================================================================
FROM eclipse-temurin:21-jre-jammy AS runtime

ARG KAFKA_VERSION=3.9.0
ARG SCALA_VERSION=2.13

ENV KAFKA_HOME=/opt/kafka
ENV PATH="${KAFKA_HOME}/bin:${PATH}"
ENV KAFKA_BOOTSTRAP_SERVERS=kafka:9092

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl ca-certificates tar \
    && curl -fsSL "https://archive.apache.org/dist/kafka/${KAFKA_VERSION}/kafka_${SCALA_VERSION}-${KAFKA_VERSION}.tgz" \
       -o /tmp/kafka.tgz \
    && mkdir -p "${KAFKA_HOME}" \
    && tar -xzf /tmp/kafka.tgz -C "${KAFKA_HOME}" --strip-components=1 \
    && rm -f /tmp/kafka.tgz \
    && apt-get purge -y --auto-remove curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=backend-build /app/backend/target/kafka-wrap-*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
