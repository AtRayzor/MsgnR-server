#!/usr/bin/env bash

set -euo pipefail

cd ../scripts
IMAGE_URI="ghcr.io/atrayzor/msgnr-api:0.0.0" \
MANIFEST_PATH="../script-tests/auth.yaml" \
VERSION="0.0.0" \
TEST_MODE="true" \
  ./update-gitops-manifest.sh 