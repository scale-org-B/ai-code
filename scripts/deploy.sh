#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if ! command -v docker >/dev/null 2>&1; then
  echo "Docker is required but was not found."
  exit 1
fi

if ! docker compose version >/dev/null 2>&1; then
  echo "Docker Compose v2 is required. Please install the docker compose plugin."
  exit 1
fi

if [ ! -f .env ]; then
  cp .env.template .env
  echo ".env was created from .env.template."
  echo "Fill MYSQL_ROOT_PASSWORD and AI_API_KEY, then run: bash scripts/deploy.sh"
  exit 1
fi

get_env_value() {
  local key="$1"
  grep -E "^${key}=" .env | tail -n 1 | cut -d '=' -f 2- || true
}

mysql_password="$(get_env_value MYSQL_ROOT_PASSWORD)"
ai_api_key="$(get_env_value AI_API_KEY)"
legacy_ai_api_key="$(get_env_value DEEPSEEK_API_KEY)"

if [ -z "$mysql_password" ] || [ "$mysql_password" = "change-me-please" ]; then
  echo "MYSQL_ROOT_PASSWORD is empty or still uses the template value."
  exit 1
fi

if [ -z "$ai_api_key" ] && [ -z "$legacy_ai_api_key" ]; then
  echo "AI_API_KEY is empty. Fill it in .env before deploying."
  exit 1
fi

docker compose --env-file .env config >/dev/null
docker compose --env-file .env up -d --build

echo
docker compose --env-file .env ps
echo
echo "Deploy finished. Run smoke check with: bash scripts/smoke.sh"
