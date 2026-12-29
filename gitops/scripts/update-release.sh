#!/usr/bin/env bash

set -euo pipefail

TAG="v${VERSION}"
RELEASE_TAG="$(gh release view --repo ${REPO} --json tagName -q .tagName 2>/dev/null)"

if [[ -z "${VERSION}" ]] || [[ "${TAG}" == "${RELEASE_TAG}" ]]; then
  exit 0
fi

gh release create "${TAG}" \
  --title "Release ${TAG}" \
  --generate-notes