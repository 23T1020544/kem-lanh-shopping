#!/bin/sh
# Render cap bien PORT (thuong la 10000). Tomcat mac dinh chay 8080 nen phai doi
# cong theo PORT luc container khoi dong, truoc khi chay catalina.
set -e
if [ -n "$PORT" ]; then
  sed -i "s/port=\"8080\"/port=\"$PORT\"/" /usr/local/tomcat/conf/server.xml
fi
exec /usr/local/tomcat/bin/catalina.sh run
