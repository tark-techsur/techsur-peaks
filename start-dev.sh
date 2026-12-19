#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$ROOT_DIR/backend/peaks"
FRONTEND_DIR="$ROOT_DIR/frontend"
BACKEND_PID=""

cleanup() {
    if [[ -n "$BACKEND_PID" ]] && kill -0 "$BACKEND_PID" 2>/dev/null; then
        case "$(uname -s)" in
            MINGW*|MSYS*|CYGWIN*)
                taskkill //PID "$BACKEND_PID" //T //F >/dev/null 2>&1 || kill "$BACKEND_PID" 2>/dev/null || true
                ;;
            *)
                pkill -TERM -P "$BACKEND_PID" 2>/dev/null || true
                kill "$BACKEND_PID" 2>/dev/null || true
                ;;
        esac
        wait "$BACKEND_PID" 2>/dev/null || true
    fi
}
trap cleanup EXIT
trap 'exit 130' INT TERM

[[ -f "$BACKEND_DIR/.env" ]] || { echo 'Missing backend/peaks/.env' >&2; exit 1; }
[[ -d "$FRONTEND_DIR/node_modules" ]] || { echo 'Install frontend dependencies first: cd frontend && npm install' >&2; exit 1; }
command -v npm >/dev/null || { echo 'npm is required.' >&2; exit 1; }
command -v curl >/dev/null || { echo 'curl is required.' >&2; exit 1; }

# Export local settings for the backend and keep Vite on the same Auth branch.
set -a
source "$BACKEND_DIR/.env"
set +a
for variable in DB_URL DB_USERNAME DB_PASSWORD NEON_AUTH_URL; do
    if [[ -z "${!variable:-}" ]]; then
        echo "Missing $variable in backend/peaks/.env" >&2
        exit 1
    fi
done
export VITE_NEON_AUTH_URL="$NEON_AUTH_URL"

if curl -s --max-time 2 -o /dev/null http://localhost:8080/api/missions; then
    echo 'A server is already responding on port 8080. Stop it before starting.' >&2
    exit 1
fi

BACKEND_LOG="$(mktemp "${TMPDIR:-/tmp}/techsur-backend.XXXXXX")"
echo "Starting backend; log: $BACKEND_LOG"
(
    cd "$BACKEND_DIR"
    exec bash ./mvnw spring-boot:run
) >"$BACKEND_LOG" 2>&1 &
BACKEND_PID=$!

for ((attempt = 0; attempt < 120; attempt++)); do
    if curl -s --max-time 2 -o /dev/null http://localhost:8080/api/missions; then
        echo 'Backend is ready.'
        break
    fi
    if ! kill -0 "$BACKEND_PID" 2>/dev/null; then
        echo "Backend exited during startup. Check $BACKEND_LOG" >&2
        exit 1
    fi
    if ((attempt == 119)); then
        echo "Backend did not become ready. Check $BACKEND_LOG" >&2
        exit 1
    fi
    sleep 1
done

echo 'Starting frontend. Open the local URL printed below; press Ctrl+C to stop both.'
cd "$FRONTEND_DIR"
npm run dev
