# 使用 Maven 官方镜像作为构建环境
FROM maven:3.9-eclipse-temurin-19 AS builder

WORKDIR /app

# 复制项目文件
COPY pom.xml .
COPY src ./src

# 构建 Maven 项目
RUN mvn clean package -DskipTests

# 使用更小的运行时镜像
FROM eclipse-temurin:19-jre-alpine

WORKDIR /app

# 从构建阶段复制 JAR 文件
COPY --from=builder /app/target/Student-Management-System-1.0.0.jar app.jar

# 暴露端口
EXPOSE 8080

# 设置时区
ENV TZ=Asia/Shanghai

# 运行应用
ENTRYPOINT ["java", "-jar", "app.jar"]
