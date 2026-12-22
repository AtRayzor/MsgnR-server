#!/usr/bin/env bash

set -euo pipefail

if [[ -z $IMAGE_URI ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

if [[ -z $OCI_URI ]]; then
  echo "The required image OCI URI argument was not provided."
  exit 1
fi


if [[ -z $REVISION ]]; then
  echo "The required revision argument was not provided."
  exit 1
fi

if [[ -z $MANIFESTS_DIR ]]; then
  echo "The required manifests directory argument was not provided."
  exit 1
fi

OCI_URI="${OCI_URI,,}"

flux push artifact "oci://${OCI_URI}" \
  --path="${MANIFESTS_DIR}" \
  --source="${IMAGE_URI,,}" \
  --revision="${REVISION}"

flux tag artifact "${OCI_URI}" --tag latest
