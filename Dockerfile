
# ==============================
# 1. Maven 构建阶段
# ==============================
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# 配置 Maven 镜像
RUN mkdir -p /root/.m2

RUN printf '%s\n' \
'<?xml version="1.0" encoding="UTF-8"?>' \
'<settings xmlns="http://maven.apache.org/SETTINGS/1.2.0">' \
'  <mirrors>' \
'    <mirror>' \
'      <id>google-central</id>' \
'      <mirrorOf>central</mirrorOf>' \
'      <name>Google Cloud Maven Central Mirror</name>' \
'      <url>https://maven-central.storage-download.googleapis.com/maven2</url>' \
'    </mirror>' \
'  </mirrors>' \
'</settings>' \
> /root/.m2/settings.xml

# 复制父项目 POM
COPY pom.xml ./pom.xml

# 复制业务模块
COPY erop ./erop

# 构建业务模块
RUN mvn -B clean package -pl erop -am -DskipTests

# ==============================
# 2. Java 运行阶段
# ==============================
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/erop/target/*.jar app.jar

EXPOSE 8899

ENTRYPOINT ["java", "-jar", "app.jar"]
