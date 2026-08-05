# Bước 1: Build file JAR bằng Maven
FROM maven:3.8.5-openjdk-21 AS build
WORKDIR /app
COPY . .
RUN ./mvnw clean package -DskipTests

# Bước 2: Chạy ứng dụng Java
FROM openjdk:21-jdk-slim
WORKDIR /app
# Chỉ chép file JAR chính, loại trừ file plain.jar
COPY --from=build /app/target/*[!plain].jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]