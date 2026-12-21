#!/bin/sh
set -eu

if [ -n "${DATABASE_URL:-}" ]; then
  case "$DATABASE_URL" in
    postgresql://*)
      # PostgreSQL JDBC URLs do not accept username/password in the URL authority.
      connection="${DATABASE_URL#postgresql://}"
      credentials="${connection%%@*}"
      host_and_database="${connection#*@}"
      DB_USERNAME="${credentials%%:*}"
      DB_PASSWORD="${credentials#*:}"
      host="${host_and_database%%/*}"
      database="${host_and_database#*/}"
      export DB_USERNAME DB_PASSWORD
      export DB_URL="jdbc:postgresql://${host}/${database}"
      ;;
    jdbc:postgresql://*) export DB_URL="$DATABASE_URL" ;;
    *) echo "DATABASE_URL must be a PostgreSQL connection URL" >&2; exit 1 ;;
  esac
fi

exec java -XX:MaxRAMPercentage=75 -jar /app/app.jar
