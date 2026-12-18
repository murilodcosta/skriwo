#!/usr/bin/env bash
# ==============================================================================
# Skriwo PostgreSQL Backup Script (Local + Cloudflare R2)
# Usage:
#   ./deploy/backup.sh
# Cron example on Oracle VM (daily at 03:00 UTC):
#   0 3 * * * cd /opt/skriwo && ./deploy/backup.sh >> /var/log/skriwo-backup.log 2>&1
# ==============================================================================
set -euo pipefail
export MSYS_NO_PATHCONV=1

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
BACKUP_DIR="${BACKUP_DIR:-${PROJECT_DIR}/backups}"
BACKUP_RETENTION_DAYS="${BACKUP_RETENTION_DAYS:-30}"

TIMESTAMP="$(date -u +"%Y%m%d-%H%M%S")"
FILENAME="skriwo-${DB_NAME}-${TIMESTAMP}.sql.gz"
BACKUP_PATH="${BACKUP_DIR}/${FILENAME}"

mkdir -p "${BACKUP_DIR}"

cleanup_on_error() {
  local exit_code=$?
  if [[ ${exit_code} -ne 0 && -f "${BACKUP_PATH}" ]]; then
    rm -f "${BACKUP_PATH}"
  fi
}
trap cleanup_on_error EXIT

echo "[$(date -u +%FT%TZ)] Starting PostgreSQL backup from container '${PG_CONTAINER}'..."

docker exec \
  -e PGPASSWORD="${DB_PASSWORD}" \
  "${PG_CONTAINER}" \
  pg_dump -U "${DB_USERNAME}" -d "${DB_NAME}" --clean --if-exists --no-owner --no-privileges \
  | gzip -9 > "${BACKUP_PATH}"

gzip -t "${BACKUP_PATH}"
if ! gunzip -c "${BACKUP_PATH}" | head -c 1 | grep -q .; then
  echo "[ERROR] Uncompressed backup payload is empty: ${BACKUP_PATH}" >&2
  exit 1
fi
FILE_SIZE="$(wc -c < "${BACKUP_PATH}" | tr -d ' ')"
echo "[$(date -u +%FT%TZ)] Backup verified locally: ${BACKUP_PATH} (${FILE_SIZE} bytes)"

# Upload to Cloudflare R2 when credentials are configured
if [[ -n "${R2_ACCOUNT_ID:-}" && -n "${R2_ACCESS_KEY_ID:-}" && -n "${R2_SECRET_ACCESS_KEY:-}" ]]; then
  R2_BUCKET="${R2_BUCKET:-skriwo-backups}"
  R2_ENDPOINT="https://${R2_ACCOUNT_ID}.r2.cloudflarestorage.com"
  DOCKER_BACKUP_DIR="$(command -v cygpath >/dev/null 2>&1 && cygpath -w "${BACKUP_DIR}" || echo "${BACKUP_DIR}")"

  echo "[$(date -u +%FT%TZ)] Uploading ${FILENAME} to Cloudflare R2 (s3://${R2_BUCKET}/postgres/)..."
  docker run --rm \
    -e AWS_ACCESS_KEY_ID="${R2_ACCESS_KEY_ID}" \
    -e AWS_SECRET_ACCESS_KEY="${R2_SECRET_ACCESS_KEY}" \
    -e AWS_DEFAULT_REGION="auto" \
    -v "${DOCKER_BACKUP_DIR}:/backups:ro" \
    amazon/aws-cli:latest \
    --endpoint-url "${R2_ENDPOINT}" \
    s3 cp "/backups/${FILENAME}" "s3://${R2_BUCKET}/postgres/${FILENAME}"

  echo "[$(date -u +%FT%TZ)] Upload to Cloudflare R2 completed."

  # Remove local copy after verified remote upload to save VM disk space
  rm -f "${BACKUP_PATH}"

  # Enforce remote retention policy (delete backups older than BACKUP_RETENTION_DAYS)
  CUTOFF_DATE="$(date -u -d "-${BACKUP_RETENTION_DAYS} days" +%Y-%m-%d 2>/dev/null || date -u -v-"${BACKUP_RETENTION_DAYS}"d +%Y-%m-%d)"
  echo "[$(date -u +%FT%TZ)] Cleaning R2 backups older than ${CUTOFF_DATE} (${BACKUP_RETENTION_DAYS} days)..."

  docker run --rm \
    -e AWS_ACCESS_KEY_ID="${R2_ACCESS_KEY_ID}" \
    -e AWS_SECRET_ACCESS_KEY="${R2_SECRET_ACCESS_KEY}" \
    -e AWS_DEFAULT_REGION="auto" \
    amazon/aws-cli:latest \
    --endpoint-url "${R2_ENDPOINT}" \
    s3 ls "s3://${R2_BUCKET}/postgres/" \
    | awk -v cutoff="${CUTOFF_DATE}" '$1 < cutoff && $4 != "" { print $4 }' \
    | while read -r old_file; do
        echo "  Deleting expired backup: ${old_file}"
        docker run --rm \
          -e AWS_ACCESS_KEY_ID="${R2_ACCESS_KEY_ID}" \
          -e AWS_SECRET_ACCESS_KEY="${R2_SECRET_ACCESS_KEY}" \
          -e AWS_DEFAULT_REGION="auto" \
          amazon/aws-cli:latest \
          --endpoint-url "${R2_ENDPOINT}" \
          s3 rm "s3://${R2_BUCKET}/postgres/${old_file}"
      done
else
  echo "[INFO] R2 credentials not set — keeping local backup at ${BACKUP_PATH}."
  find "${BACKUP_DIR}" -type f -name "skriwo-*.sql.gz" -mtime +"${BACKUP_RETENTION_DAYS}" -delete 2>/dev/null || true
fi

echo "[$(date -u +%FT%TZ)] Backup finished successfully."
