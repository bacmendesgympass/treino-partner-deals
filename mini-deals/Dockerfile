# Fase 1 (Builder): Compila o código Kotlin num único ficheiro executável (.jar)
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY . .
RUN chmod +x gradlew && ./gradlew bootJar --no-daemon

# Fase 2 (Runtime): Cria a imagem final leve só com o Java Runtime (sem código-fonte nem compilador)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/*-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]