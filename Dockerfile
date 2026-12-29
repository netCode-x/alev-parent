# ==============================
# 1. Maven 构建阶段
# ==============================
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# 复制父项目 POM
COPY pom.xml ./pom.xml

# 复制业务子模块
COPY erop ./erop

# 构建 erop 模块及其依赖
RUN mvn clean package -pl erop -am -DskipTests

# ==============================
# 2. Java 运行阶段
# ==============================
FROM eclipse-temurin:21-jre

WORKDIR /app

# 复制构建好的 Spring Boot Jar
COPY --from=builder /app/erop/target/*.jar app.jar

# Render 会通过 PORT 环境变量分配端口
EXPOSE 8899

ENTRYPOINT ["java", "-jar", "app.jar"]