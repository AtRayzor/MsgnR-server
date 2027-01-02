#!/usr/bin/env bash

set -euo pipefail

git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git fetch origin staging --tags --force

TAG="$(git for-each-ref refs/tags  --sort='authordate' --format='%(refname:short)' | grep -E '^v[[:digit:]]+\.[[:digit:]]+\.[[:digit:]]+(-beta.[[:digit:]])?$' | tail -n 1 || echo '')"

if [[ -z "${TAG}" ]]; then
  echo "The version could not be loaded" >&2
  return 1
fi

export VERSION="${TAG:1}"
