#!/usr/bin/env bash
# Registers the outbox Debezium connectors with the Kafka Connect REST API.
# Run after `docker compose up -d` once kafka-connect is healthy:
#   ./services/kafka-connect/register-connectors.sh

set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
CONNECT_URL="${CONNECT_URL:-http://localhost:8085}"
CONNECT_TIMEOUT_SECONDS="${CONNECT_TIMEOUT_SECONDS:-60}"

echo "Waiting for Kafka Connect at $CONNECT_URL ..."
start_time=$(date +%s)
while ! curl -fsS "$CONNECT_URL/connectors" >/dev/null 2>&1; do
  now=$(date +%s)
  elapsed=$((now - start_time))

  if [ "$elapsed" -ge "$CONNECT_TIMEOUT_SECONDS" ]; then
    echo "Kafka Connect did not become ready within ${CONNECT_TIMEOUT_SECONDS}s."
    echo "Make sure the services are started with: docker compose up -d --build"
    echo "Then retry: ./services/kafka-connect/register-connectors.sh"
    exit 1
  fi

  sleep 2
done

for f in connect-wallet-outbox.json connect-transaction-outbox.json connect-payment-outbox.json; do
  json_path="$SCRIPT_DIR/$f"
  if [ ! -f "$json_path" ]; then
    echo "Missing connector definition: $json_path"
    exit 1
  fi

  connector_name=$(jq -r '.name' "$json_path")
  if [ -z "$connector_name" ] || [ "$connector_name" = "null" ]; then
    echo "Connector definition $f is missing a valid name field."
    exit 1
  fi

  echo "Registering $connector_name from $f"
  http_code=$(curl -sS -o /tmp/connector_response.json -w "%{http_code}" \
    -X POST \
    -H "Content-Type: application/json" \
    --data @"$json_path" \
    "$CONNECT_URL/connectors" || true)

  if [ "$http_code" = "200" ] || [ "$http_code" = "201" ]; then
    jq . /tmp/connector_response.json
  elif [ "$http_code" = "409" ]; then
    echo "Connector $connector_name already exists; skipping."
    curl -sS "$CONNECT_URL/connectors/$connector_name" 2>/dev/null | jq . || true
  else
    echo "Failed to register $connector_name (HTTP $http_code)"
    jq . /tmp/connector_response.json 2>/dev/null || cat /tmp/connector_response.json
    exit 1
  fi
done

echo "Done. Check status with:"
echo "  curl $CONNECT_URL/connectors"
echo "  curl $CONNECT_URL/connectors/wallet-outbox-connector/status"
