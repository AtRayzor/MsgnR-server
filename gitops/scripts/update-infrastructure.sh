#!/usr/bin/env bash

set -euo pipefail

if [[ "${SHOULD_REDEPLOY}" == 'false' ]]; then
  exit 0
fi

kubectl delete -Rf "${MANIFESTS_PATH}" 2 >&1 || 'true' 
kubectl apply -Rf "${MANIFESTS_PATH}" 2 >&1 || 'true' 
