#!/usr/bin/env bash
set -euo pipefail

: "${STACK_ENV_FILE:?Set STACK_ENV_FILE to a file containing non-secret deployment variables}"
docker secret inspect db_password >/dev/null 2>&1 || {
  : "${DB_PASSWORD:?Set DB_PASSWORD only in the shell, never in Git}"
  printf '%s' "$DB_PASSWORD" | docker secret create db_password -
}
docker compose --env-file "$STACK_ENV_FILE" --file docker-stack.yml config | \
  docker stack deploy --with-registry-auth --compose-file - salescloud
docker stack services salescloud
