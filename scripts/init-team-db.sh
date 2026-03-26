#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
DEFAULT_CUSTOM_SQL="$ROOT_DIR/db/aaa.sql"
CUSTOM_SQL_PATH="${1:-${CUSTOM_SQL_PATH:-$DEFAULT_CUSTOM_SQL}}"

MYSQL_CONTAINER="${MYSQL_CONTAINER:-pig-mysql}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-root}"

info() {
  printf '[init-team-db] %s\n' "$1"
}

fail() {
  printf '[init-team-db] %s\n' "$1" >&2
  exit 1
}

require_file() {
  local file_path="$1"
  [[ -f "$file_path" ]] || fail "未找到文件: $file_path"
}

wait_for_mysql() {
  local retries=60

  info "等待 MySQL 容器就绪: $MYSQL_CONTAINER"
  until docker exec "$MYSQL_CONTAINER" mysqladmin ping -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" --silent >/dev/null 2>&1; do
    retries=$((retries - 1))
    if [[ "$retries" -le 0 ]]; then
      fail "MySQL 启动超时，请先检查 Docker Desktop 和容器状态"
    fi
    sleep 2
  done
}

run_sql_file() {
  local sql_file="$1"
  info "导入 SQL: $sql_file"
  docker exec -i "$MYSQL_CONTAINER" mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" < "$sql_file"
}

run_sql_into_pig() {
  local sql_file="$1"
  info "导入自定义 SQL 到 pig 库: $sql_file"
  docker exec -i "$MYSQL_CONTAINER" mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" pig < "$sql_file"
}

require_file "$ROOT_DIR/db/pig.sql"
require_file "$ROOT_DIR/db/pig_config.sql"
require_file "$ROOT_DIR/db/custom-admin-seed.sql"
require_file "$CUSTOM_SQL_PATH"

cd "$ROOT_DIR"

info "启动基础容器"
docker compose up -d pig-mysql pig-redis

wait_for_mysql

run_sql_file "$ROOT_DIR/db/pig.sql"
run_sql_file "$ROOT_DIR/db/pig_config.sql"
run_sql_into_pig "$CUSTOM_SQL_PATH"
run_sql_into_pig "$ROOT_DIR/db/custom-admin-seed.sql"

info "启动其余服务"
docker compose up -d pig-register pig-gateway pig-auth pig-upms pig-monitor pig-codegen pig-quartz

info "初始化完成，建议执行以下检查命令："
printf '%s\n' \
  "  docker compose ps" \
  "  curl -s http://127.0.0.1:8848/nacos/actuator/health" \
  "  curl -i http://127.0.0.1:9999/actuator/health"
