#!/usr/bin/env bash

set -euo pipefail

BUILD_CONFIG="Staging"

if [[ -z DOCKERFILE ]]; then
  echo "The required dockerfile argument was not provided"
  exit 1;
fi

if [[ -z $REPO_URI ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

git fetch origin --tags --force > /dev/null 2>&1
GITHUB_TAG="$(git tag --sort=-v:refname -l "v*" | head -n 1)"
VERSION="${GITHUB_TAG:1}"

if [[ -z $VERSION ]]; then
  exit 0
fi

REPO_URI ="${REPO_URI,,}"
IMAGE_URI="${REPO_URI}:${VERSION}"

if docker manifest inspect "$REPO_URI" > /dev/null 2>&1; then
  echo "An image alread exists for '${REPO_URI}'."
  exit 0;
fi

source ./get_current_version.sh
docker build -f ${DOCKERFILE} --progress plain --build-arg BUILD_CONFIG="${BUILD_CONFIG}" -t ${REPO_URI} .
docker push