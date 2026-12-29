#!/usr/bin/env bash

set -euo pipefail

if [[ "${SHOULD_REDEPLOY}" == 'false' ]]; then
  exit 0
fi

for manifest in ${MANIFESTS_PATH}/*.yaml; do
  kubectl delete -f "${manifest}"
done 

for manifest in ${MANIFESTS_PATH}/*.yaml; do
  kubectl apply -f "${manifest}"
done 
