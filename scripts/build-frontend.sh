#!/bin/bash
# Build NovelMate Frontend Docker Image

set -e

IMAGE_NAME="novelmate-frontend"
IMAGE_TAG="${BUILD_NUMBER:-latest}"
REGISTRY="${DOCKER_REGISTRY:-registry.example.com}"
FULL_IMAGE="${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"

echo "Building NovelMate Frontend Docker Image: ${FULL_IMAGE}"

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

cd "${PROJECT_ROOT}/novelmate-frontend"

docker build \
    -t ${IMAGE_NAME}:${IMAGE_TAG} \
    -t ${IMAGE_NAME}:latest \
    -t ${FULL_IMAGE} \
    .

echo "Build completed: ${FULL_IMAGE}"