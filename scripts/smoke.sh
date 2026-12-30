#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

app_port="8080"
if [ -f .env ]; then
  configured_port="$(grep -E '^APP_PORT=' .env | tail -n 1 | cut -d '=' -f 2- || true)"
  if [ -n "$configured_port" ]; then
    app_port="$configured_port"
  fi
fi

base_url="http://127.0.0.1:${app_port}"

echo "Checking ${base_url}/ ..."
curl -fsS "${base_url}/" >/dev/null

echo "Checking ${base_url}/api/health/ ..."
curl -fsS "${base_url}/api/health/" | grep -q '"ok"'

echo "Smoke check passed: ${base_url}"
