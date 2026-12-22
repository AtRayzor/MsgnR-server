#!/usr/bin/env bash

set -euo pipefail

<<<<<<< HEAD
git fetch --tags --force
=======
git fetch origin --tags --force > /dev/null 2>&1
>>>>>>> ab4707b (ci: split deployment workflows)
TAG="$(git tag --sort=-v:refname -l "v*" | head -n 1)"
export VERSION="${TAG:1}"

