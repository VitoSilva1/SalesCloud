#!/usr/bin/env bash
set -euo pipefail

: "${ADVERTISE_ADDR:?Set ADVERTISE_ADDR to the manager private IP}"
docker swarm init --advertise-addr "$ADVERTISE_ADDR"
docker node ls
echo "Run 'docker swarm join-token worker' and provide the generated command to worker nodes."
