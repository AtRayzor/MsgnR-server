#!/usr/bin/env bash

set -euo pipefail

if [[ -z $OCI_URI ]]; then
  echo "The required image OCI URI argument was not provided."
  exit 1
fi


if [[ -z $REVISION ]]; then
  echo "The required revision argument was not provided."
  exit 1
fi

cd gitops
curl -s https://fluxcd.io/install.sh | sudo bash

flux push artifact "${OCI_URI}" \
  --path=./deploy \
  --source="${{ github.repositoryUrl }}" \
  --revision="${REVISION}"

flux tag artifact "${OCI_URI}" --tag latest
