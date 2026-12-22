#!/usr/bin/env bash

set -euo pipefail

if [[ -z $IMAGE_URI ]]; then
  echo "The required image URI argument was not provided."
  exit 1
fi

if [[ -z $OCI_URI ]]; then
  echo "The required  OCI URI argument was not provided."
  exit 1
fi

if [[ -z $OCI_SHA ]]; then
  echo "The required OCI SHA argument was not provided."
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

OCI_URI="oci://${OCI_URI,,}"
OCI_TAGGED_URI="${OCI_URI}:${OCI_SHA}"

flux push artifact "${OCI_TAGGED_URI}" \
  --path="${MANIFESTS_DIR}" \
  --source="${IMAGE_URI,,}" \
  --revision="${REVISION}"

flux tag artifact "${OCI_TAGGED_URI}" --tag latest
