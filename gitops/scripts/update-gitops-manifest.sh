#!/usr/bin/env bash

set -euo pipefail

if [[ -z $IMAGE_URI ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

if [[ -z $MANIFEST_PATH ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

yq -i ".spec.template.spec.containers[0].image = \"${IMAGE_URI}\"" "${MANIFEST_PATH}"

git config user.name "github-actions[bot]"
git config user.email "github-actions[bot]@https://github.com"
git add .
git commit -m "chore: bump image to ${VERSION}"
git push



