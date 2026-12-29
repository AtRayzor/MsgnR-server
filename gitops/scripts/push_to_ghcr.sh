#!/usr/bin/env bash

set -euo pipefail

BUILD_CONFIG="Staging"


if [[ -z ${PAT:-} ]]; then
  echo "The required PAT argument was not provided" >&2
  exit 1;
fi

if [[ -z ${DOCKERFILE:-} ]]; then
  echo "The required dockerfile argument was not provided" >&2
  exit 1;
fi

if [[ -z ${REPO_URI:-} ]]; then
  echo "The required image URI argument was not provided." >&2
  exit 1
fi

if [[ -z ${VERSION:-} ]]; then
  exit 0
fi

REPO_URI="${REPO_URI,,}"
IMAGE_URI="${REPO_URI}:${VERSION}"

if docker manifest inspect "$IMAGE_URI" > /dev/null 2>&1; then
  echo "An image alread exists for '${REPO_URI}'." >&2
  return
fi

docker build -f ${DOCKERFILE} \
  --progress plain \
  --build-arg BUILD_CONFIG="${BUILD_CONFIG}" \ 
  --build-arg VERSION=${VERSION}
  -t ${IMAGE_URI} .

echo $PAT | docker login ghcr.io -u AtRayzor --password-stdin
docker push ${IMAGE_URI}
