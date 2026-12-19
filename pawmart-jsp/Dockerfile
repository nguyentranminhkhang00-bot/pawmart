# Build stage: dùng Maven để đóng gói file WAR
FROM maven:3.8.4-openjdk-11-slim AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Run stage: dùng Tomcat 9 để chạy ứng dụng.
# Image trước (tomcat:9.0-jdk11-openjdk-slim = JDK 11.0.16 Oracle) gặp bug cgroup v2
# (NullPointerException trong CgroupV2Subsystem.getInstance) trên host Render -> không start được.
# Temurin JDK 17 (LTS) đã vá bug này và vẫn chạy bytecode Java 11 từ stage build.
FROM tomcat:9.0.125-jdk17-temurin-noble
WORKDIR /usr/local/tomcat

# Xóa các webapp mặc định của Tomcat để tránh xung đột
RUN rm -rf webapps/*

# Copy file WAR từ stage build vào thư mục ROOT của Tomcat để chạy ở context /
COPY --from=build /app/target/*.war webapps/ROOT.war

# Thay server.xml gốc của image bằng server.xml tối giản do project quản lý
# (chỉ 1 connector HTTP port="8080"), để entrypoint thay port một cách an toàn.
COPY conf/server.xml conf/server.xml

# Script entrypoint: thay port="8080" thành PORT của Render (nếu có), rồi chạy Tomcat.
COPY docker-entrypoint.sh /usr/local/tomcat/docker-entrypoint.sh
RUN chmod +x /usr/local/tomcat/docker-entrypoint.sh

# Port mặc định của Tomcat (Render ghi đè qua biến môi trường PORT)
EXPOSE 8080

ENTRYPOINT ["/usr/local/tomcat/docker-entrypoint.sh"]
