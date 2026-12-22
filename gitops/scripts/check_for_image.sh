#!/usr/bin/env bash

set -euo pipefail

REPO_URI=$1

if [[ -z $REPO_URI ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

source ./get_current_version.sh

if [[ -z $VERSION ]]; then
  echo "exists='false'"
  exit 0
fi

IMAGE_URI="${REPO_URI}:${VERSION}"

if docker manifest inspect "$REPO_URI" > /dev/null 2>&1; then
    echo "exists='true'"
else
  echo "exists='false'"
fi

