#!/usr/bin/env bash
set -euo pipefail

BUILD_TYPE=${1:-release}
PROPS_FILE="keystore.${BUILD_TYPE}.properties"

if [[ ! -f "$PROPS_FILE" ]]; then
  echo "Properties file not found: $PROPS_FILE"
  exit 1
fi

echo "The props file is $PROPS_FILE."

# Helper to read property values safely
get_prop() {
  grep -E "^${1}=" "$PROPS_FILE" | cut -d'=' -f2- | tr -d '\r'
}

STORE_FILE=$(get_prop "storeFile")
STORE_PASS=$(get_prop "storePassword")
KEY_ALIAS=$(get_prop "keyAlias")
DNAME=$(get_prop "distinguishedName")
KEY_ALG=$(get_prop "keyAlgorithm")
KEY_SIZE=$(get_prop "keySize")
VALIDITY=$(get_prop "validity")

echo "The store file is $STORE_FILE."
echo "The dname is $DNAME."

# Apply defaults if optional properties are omitted
KEY_ALG="${KEY_ALG:-RSA}"
KEY_SIZE="${KEY_SIZE:-2048}"
VALIDITY="${VALIDITY:-10000}"
DNAME="${DNAME:-CN=Unknown, OU=Unknown, O=Unknown, L=Unknown, S=Unknown, C=US}"

keytool -genkeypair -v \
  -keystore "$STORE_FILE" \
  -storetype JKS \
  -storepass "$STORE_PASS" \
  -keypass "$STORE_PASS" \
  -alias "$KEY_ALIAS" \
  -keyalg "$KEY_ALG" \
  -keysize "$KEY_SIZE" \
  -validity "$VALIDITY" \
  -dname "$DNAME"
