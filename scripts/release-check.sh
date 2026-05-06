#!/usr/bin/env bash
# Commercial release gate for the active pengcheng-admin workspace.
# Usage: run from the repository root with `bash scripts/release-check.sh`.

set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

run() {
  echo
  echo "========== $* =========="
  "$@"
}

docker_compose() {
  if command -v docker-compose >/dev/null 2>&1; then
    docker-compose "$@"
  else
    docker compose "$@"
  fi
}

docker_compose_config() {
  local compose_file=$1
  local env_file=""

  if ! command -v docker >/dev/null 2>&1; then
    echo "跳过 Docker Compose 配置校验：未安装 docker"
    return 0
  fi

  if ! command -v docker-compose >/dev/null 2>&1 && ! docker compose version >/dev/null 2>&1; then
    echo "跳过 Docker Compose 配置校验：未安装 Docker Compose"
    return 0
  fi

  env_file="$(mktemp "${TMPDIR:-/tmp}/pengcheng-release-env.XXXXXX")"
  printf '%s\n' \
    'DB_USERNAME=pengcheng_app' \
    'DB_PASSWORD=release-check-password' \
    'DB_ROOT_PASSWORD=release-check-root-password' \
    'REDIS_PASSWORD=release-check-redis-password' \
    'PG_USERNAME=postgres' \
    'PG_PASSWORD=release-check-pg-password' \
    'DASHSCOPE_API_KEY=release-check-dashscope-key' \
    'ZHIPU_API_KEY=release-check-zhipu-key' \
    'MINIO_ACCESS_KEY=minioadmin' \
    'MINIO_SECRET_KEY=minioadmin' > "$env_file"

  run docker_compose --env-file "$env_file" -f "$compose_file" config -q
  rm -f "$env_file"
}

if [[ -z "${JAVA_HOME:-}" ]]; then
  echo "提示：未设置 JAVA_HOME，将使用当前默认 java；生产构建建议使用 JDK 17。"
fi

run bash scripts/verify-local.sh --full
run openspec validate --all --strict --json
run bash -n scripts/deploy-cloud.sh
run bash -n scripts/deploy-miniprogram.sh
docker_compose_config docker-compose.yml
docker_compose_config docker-compose.test.yml

echo
echo "Commercial release gate completed."
