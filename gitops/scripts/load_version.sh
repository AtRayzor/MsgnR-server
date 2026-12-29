#!/usr/bin/env bash

set -euo pipefail

TAG="$(git for-each-ref refs/tags  --sort='authordate' --format='%(refname:short)' | grep -E '^v[[:digit:]]+\.[[:digit:]]+\.[[:digit:]]+(-beta.[[:digit:]])?$' | tail -n 1 || echo '')"
export VERSION="${TAG:1}"
