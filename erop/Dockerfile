# 第一阶段：构建 Java 项目
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

COPY pom.xml .

COPY src ./src

RUN mvn clean package -DskipTests

# 第二阶段：运行 Spring Boot
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8899

ENTRYPOINT ["java", "-Xms128m", "-Xmx256m", "-jar", "app.jar"]