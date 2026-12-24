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

git fetch origin --tags --force > /dev/null 2>&1
GITHUB_TAG="$(git tag --sort=-v:refname -l "v*" | head -n 1)"
export VERSION="${GITHUB_TAG:1}"

if [[ -z ${VERSION:-} ]]; then
  return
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
  -t ${IMAGE_URI} .

echo $PAT | docker login ghcr.io -u AtRayzor --password-stdin
docker push ${IMAGE_URI}
