#!/usr/bin/env bash

set -euo pipefail

if [[ -z $IMAGE_URI ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

if [[ -z $USER_NAME ]]; then
  echo "The required user name argument was not provided."
  exit 1
fi


if [[ -z $EMAIL ]]; then
  echo "The required email argument was not provided."
  exit 1
fi

yq -i ".spec.template.spec.containers[0].image = ${IMAGE_URI}" api.yaml

git config "${USER_NAME}" "github-actions[bot]"
git config "${EMAIL}" "github-actions[bot]@https://github.com"
git add .
git commit -m "chore: bump image to ${VERSION}"
git push



