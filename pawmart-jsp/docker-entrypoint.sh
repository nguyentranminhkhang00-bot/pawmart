#!/bin/sh
# PawMart - entrypoint trong Docker.
# Render cấp port qua biến môi trường PORT. Nếu PORT có giá trị,
# thay đúng connector HTTP trong conf/server.xml (file do project
# quản lý, chỉ chứa MỘT lần chuỗi port="8080") bằng PORT.
# Chạy local không có PORT thì giữ nguyên 8080.
set -e
if [ -n "$PORT" ]; then
  sed -i "s/port=\"8080\"/port=\"${PORT}\"/" /usr/local/tomcat/conf/server.xml
fi
exec /usr/local/tomcat/bin/catalina.sh run
