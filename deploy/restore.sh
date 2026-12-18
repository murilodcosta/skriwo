#!/usr/bin/env bash
# ==============================================================================
# Skriwo PostgreSQL Restore Script (Local .sql.gz or Cloudflare R2)
# Usage:
#   ./deploy/restore.sh ./backups/skriwo-skriwo_db-20261215-030000.sql.gz
#   ./deploy/restore.sh r2:skriwo-skriwo_db-20261215-030000.sql.gz
#   ./deploy/restore.sh ./backups/file.sql.gz --yes
# ==============================================================================
set -euo pipefail
export MSYS_NO_PATHCONV=1

if [[ $# -lt 1 ]]; then
  echo "Usage: $0 <path-to-backup.sql.gz | r2:filename.sql.gz> [--yes]" >&2
  exit 1
fi

SOURCE_ARG="$1"
AUTO_CONFIRM="${2:-}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
ENV_FILE="${ENV_FILE:-${PROJECT_DIR}/.env}"

if [[ -f "${ENV_FILE}" ]]; then
  set -a
  # shellcheck disable=SC1090
  source <(tr -d '\r' < "${ENV_FILE}")
  set +a
fi

PG_CONTAINER="${PG_CONTAINER:-skriwo-postgres}"
DB_NAME="${DB_NAME:-skriwo_db}"
DB_USERNAME="${DB_USERNAME:?DB_USERNAME must be set in .env}"
DB_PASSWORD="${DB_PASSWORD:?DB_PASSWORD must be set in .env}"

TEMP_DOWNLOAD=""
cleanup() {
  if [[ -n "${TEMP_DOWNLOAD}" && -f "${TEMP_DOWNLOAD}" ]]; then
    rm -f "${TEMP_DOWNLOAD}"
  fi
}
trap cleanup EXIT

if [[ "${SOURCE_ARG}" == r2:* ]]; then
  REMOTE_FILE="${SOURCE_ARG#r2:}"
  R2_ACCOUNT_ID="${R2_ACCOUNT_ID:?R2_ACCOUNT_ID must be set in .env}"
  R2_BUCKET="${R2_BUCKET:-skriwo-backups}"
  R2_ACCESS_KEY_ID="${R2_ACCESS_KEY_ID:?R2_ACCESS_KEY_ID must be set in .env}"
  R2_SECRET_ACCESS_KEY="${R2_SECRET_ACCESS_KEY:?R2_SECRET_ACCESS_KEY must be set in .env}"
  R2_ENDPOINT="https://${R2_ACCOUNT_ID}.r2.cloudflarestorage.com"

  mkdir -p "${PROJECT_DIR}/backups"
  TEMP_DOWNLOAD="${PROJECT_DIR}/backups/${REMOTE_FILE}"
  DOCKER_BACKUP_DIR="$(command -v cygpath >/dev/null 2>&1 && cygpath -w "${PROJECT_DIR}/backups" || echo "${PROJECT_DIR}/backups")"

  echo "[$(date -u +%FT%TZ)] Downloading ${REMOTE_FILE} from Cloudflare R2..."
  docker run --rm \
    -e AWS_ACCESS_KEY_ID="${R2_ACCESS_KEY_ID}" \
    -e AWS_SECRET_ACCESS_KEY="${R2_SECRET_ACCESS_KEY}" \
    -e AWS_DEFAULT_REGION="auto" \
    -v "${DOCKER_BACKUP_DIR}:/backups" \
    amazon/aws-cli:latest \
    --endpoint-url "${R2_ENDPOINT}" \
    s3 cp "s3://${R2_BUCKET}/postgres/${REMOTE_FILE}" "/backups/${REMOTE_FILE}"

  LOCAL_FILE="${TEMP_DOWNLOAD}"
else
  LOCAL_FILE="${SOURCE_ARG}"
fi

if [[ ! -f "${LOCAL_FILE}" ]]; then
  echo "[ERROR] Backup file not found: ${LOCAL_FILE}" >&2
  exit 1
fi

echo "[$(date -u +%FT%TZ)] Verifying gzip integrity of ${LOCAL_FILE}..."
gzip -t "${LOCAL_FILE}"

if [[ "${AUTO_CONFIRM}" != "--yes" ]]; then
  echo ""
  echo "WARNING: This will OVERWRITE database '${DB_NAME}' inside container '${PG_CONTAINER}'."
  read -r -p "Type 'RESTORE' to continue: " CONFIRM
  if [[ "${CONFIRM}" != "RESTORE" ]]; then
    echo "Restore cancelled."
    exit 0
  fi
fi

echo "[$(date -u +%FT%TZ)] Restoring ${LOCAL_FILE} into '${DB_NAME}'..."
gunzip -c "${LOCAL_FILE}" | docker exec -i \
  -e PGPASSWORD="${DB_PASSWORD}" \
  "${PG_CONTAINER}" \
  psql -U "${DB_USERNAME}" -d "${DB_NAME}" -v ON_ERROR_STOP=1

echo "[$(date -u +%FT%TZ)] Database restore completed successfully."
