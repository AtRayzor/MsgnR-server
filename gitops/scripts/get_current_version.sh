#!/usr/bin/env bash

set -euo pipefail

git fetch origin --tags --force > /dev/null 2>&1
TAG="$(git tag --sort=-v:refname -l "v*" | head -n 1)"
export VERSION="${TAG:1}"

