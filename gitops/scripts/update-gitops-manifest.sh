#!/usr/bin/env bash

set -euo pipefail

TEST_MODE=''

if [[ -z $IMAGE_URI ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

if [[ -z $MANIFEST_PATH ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

echo "${MANIFEST_PATH}"
yq -i ".spec.template.spec.containers[0].image = \"${IMAGE_URI}\"" "${MANIFEST_PATH}"

if [[ -n $TEST_MODE ]]; then
  exit 0
fi

if [[ -n $TEST_MODE ]]; then
  exit 0
fi

if  [[ ! "$(git diff --cached --quiet)" ]] > /dev/null 2>&1; then
  echo "The repository is already up to date."
  exit 0
fi

git config user.name "github-actions[bot]"
git config user.email "github-actions[bot]@https://github.com"
git add .
git commit -m "chore: bump image to ${VERSION}"
git push



