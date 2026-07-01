#!/bin/bash
set -e
cd /usr/local/git/apboa-next/docker

echo "=== BUILD START: $(date) ==="

# Step A: Execute node first
echo ">> Building execute node..."
cp .env.execute .env
docker compose -f docker-compose-execute.yml up -d --build 2>&1
echo ">> Execute node build complete: $(date)"

# Step B: Console node (after execute's .env was already read)
echo ">> Building console node..."
cp .env.console .env
docker compose -f docker-compose-console.yml up -d --build 2>&1
echo ">> Console node build complete: $(date)"

echo "=== BUILD DONE: $(date) ==="
echo ""
echo "Services:"
docker ps --format "table {.Names}\t{.Status}\t{.Ports}"
