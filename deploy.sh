#!/usr/bin/env bash
set -euo pipefail

APP_NAME="dynamicsearch"
TOMCAT_HOME="/Users/kjyothindrapavan/Apache/apache-tomcat-10.1.56"
DEBUG_PORT="8000"

echo "==> Building WAR with Maven..."
mvn clean package -DskipTests

echo "==> Removing old deployment (if any)..."
rm -rf "$TOMCAT_HOME/webapps/$APP_NAME" "$TOMCAT_HOME/webapps/${APP_NAME}.war"

echo "==> Copying WAR to Tomcat webapps..."
cp "target/${APP_NAME}.war" "$TOMCAT_HOME/webapps/"

if [ "${1:-}" = "--debug" ]; then
  echo "==> Starting Tomcat in DEBUG mode on port $DEBUG_PORT..."
  export JPDA_ADDRESS="*:$DEBUG_PORT"
  export JPDA_TRANSPORT="dt_socket"
  "$TOMCAT_HOME/bin/catalina.sh" jpda run
else
  echo "==> Starting Tomcat..."
  "$TOMCAT_HOME/bin/catalina.sh" run
fi
