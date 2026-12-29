#!/usr/bin/env bash

set -euo pipefail

CURRENTLY_DEPLOYED="$(kubectl -n "${NAMESPACE}" get deployment "${DEPLOYMENT}" -o jsonpath='{.spec.template.spec.containers[*].image}')"

if [[ -n ${VERSION} ]] && [[ "${IMAGE_URI}" != "${CURRENTLY_DEPLOYED}" ]]; then
  export SHOULD_REDEPLOY='true'
else
  export SHOULD_REDEPLOY='false'
fi