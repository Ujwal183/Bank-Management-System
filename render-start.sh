#!/bin/sh
set -eu

if [ -n "${DATABASE_URL:-}" ]; then
  case "$DATABASE_URL" in
    postgresql://*) export DB_URL="jdbc:${DATABASE_URL}" ;;
    jdbc:postgresql://*) export DB_URL="$DATABASE_URL" ;;
    *) echo "DATABASE_URL must be a PostgreSQL connection URL" >&2; exit 1 ;;
  esac
fi

exec java -XX:MaxRAMPercentage=75 -jar /app/app.jar
