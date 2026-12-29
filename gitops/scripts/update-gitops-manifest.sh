#!/usr/bin/env bash

set -euo pipefail

TEST_MODE=''

if [[ -z ${IMAGE_URI:-} ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

if [[ -z ${MANIFEST_PATH:-} ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

if [[ -z ${VERSION:-} ]]; then
  echo "The required version argument was not provided and it could not be loaded."
  exit 1
fi

echo "${VERSION}"
echo "${MANIFEST_PATH}"
yq -i ".spec.template.spec.containers[0].image = \"${IMAGE_URI,,}\"" "${MANIFEST_PATH}"

if [[ -n $TEST_MODE ]]; then
  exit 0
fi

if [[ -n $TEST_MODE ]]; then
  exit 0
fi

git config user.name "github-actions[bot]"
git config user.email "github-actions[bot]@https://github.com"
git add .
git commit -m "chore: bump image to ${VERSION}" \
  || (echo "No changes were made to the repository.";exit 0)
git push



