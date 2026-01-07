# --- GIAI ĐOẠN 1: BUILD (Tạo file .jar) ---
# Dùng image Maven 3 với Java 17 để build code
FROM maven:3.8.5-openjdk-17 AS builder

# Đặt thư mục làm việc
WORKDIR /app

# Copy file pom.xml trước để tận dụng cache
COPY pom.xml .
# Tải dependencies
RUN mvn dependency:go-offline

# Copy toàn bộ code (src)
COPY src ./src

RUN mvn package -DskipTests


FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
