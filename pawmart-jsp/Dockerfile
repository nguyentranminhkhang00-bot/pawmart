# Build stage: dùng Maven để đóng gói file WAR
FROM maven:3.8.4-openjdk-11-slim AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Run stage: dùng Tomcat 9 để chạy ứng dụng
FROM tomcat:9.0-jdk11-openjdk-slim
WORKDIR /usr/local/tomcat

# Xóa các webapp mặc định của Tomcat để tránh xung đột
RUN rm -rf webapps/*

# Copy file WAR từ stage build vào thư mục ROOT của Tomcat để chạy ở context /
COPY --from=build /app/target/*.war webapps/ROOT.war

# Port mặc định của Tomcat
EXPOSE 8080

# Render cấp port qua biến môi trường $PORT nên thay port 8080 của Tomcat bằng $PORT khi khởi động
ENTRYPOINT ["/bin/sh", "-c", "sed -i \"s/8080/${PORT}/g\" conf/server.xml && exec catalina.sh run"]
