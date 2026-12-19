#!/bin/sh
# PawMart - entrypoint runtime trong Docker.
#
# Vấn đề cũ: dùng `sed` sửa server.xml gốc của image Tomcat. Nhưng file đó
# chứa placeholder mà Tomcat 9.0.65 không resolve đúng theo ngữ cảnh của
# Render -> port connector/shutdown bị thành giá trị rác (8085, 8006...)
# -> "Failed to initialize component [StandardServer[...]]" -> Catalina thoát.
#
# Cách mới (deterministic): tại thời điểm chạy, ta VIẾT LẠI hoàn toàn
# conf/server.xml bằng 1 file sạch với port HTTP = giá trị số của PORT
# (Render) hoặc 8080 (chạy local). Không còn placeholder, không còn sed.
set -e

TOMCAT_HOME="/usr/local/tomcat"
HTTP_PORT="${PORT:-8080}"

echo "[pawmart] Tomcat HTTP port = ${HTTP_PORT}"

cat > "${TOMCAT_HOME}/conf/server.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<Server port="8005" shutdown="SHUTDOWN">
  <Listener className="org.apache.catalina.startup.VersionLoggerListener" />
  <Listener className="org.apache.catalina.core.JreMemoryLeakPreventionListener" />
  <Listener className="org.apache.catalina.mbeans.GlobalResourcesLifecycleListener" />
  <Listener className="org.apache.catalina.core.ThreadLocalLeakPreventionListener" />

  <GlobalNamingResources>
    <Resource name="UserDatabase" auth="Container"
              type="org.apache.catalina.UserDatabase"
              description="User database that can be updated and saved"
              factory="org.apache.catalina.users.MemoryUserDatabaseFactory"
              pathname="conf/tomcat-users.xml" />
  </GlobalNamingResources>

  <Service name="Catalina">
    <Connector port="${HTTP_PORT}" protocol="HTTP/1.1"
               connectionTimeout="20000"
               redirectPort="8443"
               maxParameterCount="1000" />

    <Engine name="Catalina" defaultHost="localhost">
      <Realm className="org.apache.catalina.realm.LockOutRealm">
        <Realm className="org.apache.catalina.realm.UserDatabaseRealm"
               resourceName="UserDatabase" />
      </Realm>

      <Host name="localhost" appBase="webapps"
            unpackWARs="true" autoDeploy="true">
        <Valve className="org.apache.catalina.valves.AccessLogValve" directory="logs"
               prefix="localhost_access_log" suffix=".txt"
               pattern="%h %l %u %t &quot;%r&quot; %s %b" />
      </Host>
    </Engine>
  </Service>
</Server>
EOF

echo "[pawmart] server.xml written; connector port line:"
grep "Connector port" "${TOMCAT_HOME}/conf/server.xml"

exec "${TOMCAT_HOME}/bin/catalina.sh" run
