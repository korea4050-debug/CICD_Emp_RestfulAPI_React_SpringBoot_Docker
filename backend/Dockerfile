# 1. JDK 17 이미지를 기반으로 빌드 환경 구성
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /app
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
COPY src src
RUN chmod +x gradlew
RUN ./gradlew clean build -x test

# 2. 실제 실행 환경 구성
FROM eclipse-temurin:17-jdk
COPY --from=builder /app/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]