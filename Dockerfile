
# 1. Maven 构建阶段
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

COPY erop/pom.xml .
COPY erop ./erop

# 从父项目构建业务子模块
RUN mvn clean package -pl erop -am -DskipTests

# 2. Java 运行阶段
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/erop/target/erop-0.0.1-SNAPSHOT.jar app.jar

# Render 默认端口为 10000
EXPOSE 10000

ENTRYPOINT ["sh", "-c", "java -Xms128m -Xmx256m -Dserver.port=${PORT:-10000} -jar app.jar"]
