#!/usr/bin/env bash

set -euo pipefail

if [[ -z $IMAGE_URI ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

cd gitops
yq -i ".spec.template.spec.containers[0].image = ${IMAGE_URI}" api.yaml

git config user.name "github-actions[bot]"
git config user.email "github-actions[bot]@https://github.com"
git add .
git commit -m "chore: bump image to ${VERSION}"
git push



