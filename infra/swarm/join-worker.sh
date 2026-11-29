#!/usr/bin/env bash
set -euo pipefail

: "${SWARM_MANAGER_ADDR:?Set SWARM_MANAGER_ADDR}"
: "${SWARM_JOIN_TOKEN:?Set SWARM_JOIN_TOKEN from docker swarm join-token worker}"
docker swarm join --token "$SWARM_JOIN_TOKEN" "$SWARM_MANAGER_ADDR:2377"
