#!/usr/bin/env bash
set -euo pipefail

if [ $# -lt 2 ]; then
  echo "Usage: bash scripts/init-db.sh <user> <password> [host]"
  exit 1
fi

USER="$1"
PASS="$2"
HOST="${3:-127.0.0.1}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"

for f in "$ROOT"/sql/*.sql; do
  echo "  -> $(basename "$f")"
  mysql -h "$HOST" -u "$USER" -p"$PASS" --default-character-set=utf8mb4 < "$f"
done

mysql -h "$HOST" -u "$USER" -p"$PASS" -e \
  "SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema='campus_eat';"
