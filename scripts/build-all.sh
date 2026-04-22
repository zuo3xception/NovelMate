#!/bin/bash
# Build All NovelMate Docker Images

set -e

echo "NovelMate Full Project Docker Image Build"

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

bash "${SCRIPT_DIR}/build-backend.sh"
bash "${SCRIPT_DIR}/build-frontend.sh"

echo "All builds completed!"