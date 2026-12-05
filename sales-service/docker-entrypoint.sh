#!/usr/bin/env sh
set -eu
if [ -f "${DB_PASSWORD_FILE:-}" ]; then
  export DB_PASSWORD="$(cat "$DB_PASSWORD_FILE")"
fi
exec java -XX:MaxRAMPercentage=75 -jar /app/app.jar
