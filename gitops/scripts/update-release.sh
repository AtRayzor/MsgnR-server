#!/usr/bin/env bash

set -euo pipefail

TAG="v${VERSION}"
RELEASE_TAG="$(gh release view --json tagName -q .tagName 2>/dev/null || echo '')"

if [[ -z "${VERSION}" ]] || [[ "${TAG}" == "${RELEASE_TAG}" ]]; then
  echo "The release was not updated."
  exit 0
fi

echo "Creating release with tag '${TAG}'."
gh release create "${TAG}" \
  --title "Release ${TAG}" \
  --target "release/${VERSION}" \
  --generate-notes
gh release create "${TAG}" \
  --title "Release ${TAG}" \
  --target "${TARGET_BRANCH}" \
  --generate-notes
echo "The release was updated to '${TAG}'."