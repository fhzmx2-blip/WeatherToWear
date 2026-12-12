# 1. Gradle 빌드 환경
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

COPY . .

# Gradle Wrapper 실행 권한 부여 및 JAR 빌드
RUN chmod +x ./gradlew \
    && ./gradlew bootJar -x test \
    && cp "$(find build/libs -maxdepth 1 -name '*.jar' ! -name '*-plain.jar' | head -n 1)" app.jar

# 2. 실제 실행 환경
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/app.jar app.jar

EXPOSE 8090

ENTRYPOINT ["java", "-jar", "app.jar"]
