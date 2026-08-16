#!/usr/bin/env bash
# Registers the outbox Debezium connectors with the Kafka Connect REST API.
# Run after `docker compose up -d` once kafka-connect is healthy:
#   ./kafka-connect/register-connectors.sh

set -euo pipefail
CONNECT_URL="${CONNECT_URL:-http://localhost:8083}"

echo "Waiting for Kafka Connect at $CONNECT_URL ..."
until curl -s "$CONNECT_URL/connectors" > /dev/null; do sleep 2; done

for f in connect-wallet-outbox.json connect-transaction-outbox.json; do
  echo "Registering $f"
  curl -s -X POST -H "Content-Type: application/json" \
    --data @"$(dirname "$0")/$f" \
    "$CONNECT_URL/connectors" | jq . || true
done

echo "Done. Check status: curl $CONNECT_URL/connectors/wallet-outbox-connector/status"
