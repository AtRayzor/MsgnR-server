#!/usr/bin/env bash

set -euo pipefail

git fetch --tags --force
TAG="$(git tag --sort=-v:refname -l "v*" | head -n 1)"
export VERSION="${TAG:1}"

