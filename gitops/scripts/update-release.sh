#!/usr/bin/env bash

set -euo pipefail

TAG="v${VERSION}"
RELEASE_TAG="$(gh release view --json tagName -q .tagName 2>/dev/null || echo '')"

if [[ -z "${VERSION}" ]] || [[ -z "${RELEASE_TAG}" ]]; then
  echo "The release was not updated."
  exit 0
fi

RELEASE_BRANCH="release/${VERSION}"

echo "Creating release with tag '${TAG}'."

if [[ ! $(gh release view "${TAG}" --target "${RELEASE_BRANCH}" 1>/dev/null 2>&1) ]]; then
  gh release create "${TAG}" \
    --title "Release ${TAG}" \
    --target "${RELEASE_BRANCH}" \
    --generate-notes
fi

if [[ ! $(gh release view "${TAG}" --target "${TARGET_BRANCH}" 1>/dev/null 2>&1) ]]; then
  gh release create "${TAG}" \
    --title "Release ${TAG}" \
    --target "${TARGET_BRANCH}" \
    --generate-notes
fi 

echo "The release was updated to '${TAG}'."