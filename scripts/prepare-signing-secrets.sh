#!/usr/bin/env bash
set -euo pipefail

# Helper script for METEO DZ BY CARLOS release signing.
# Creates (or encodes an existing) Android release keystore OUTSIDE this repo
# and prepares the Base64 value for GitHub Actions secrets.
#
# Never commit the generated .jks file or the temporary .base64.txt file.

SIGNING_DIR="${HOME}/meteodz-signing"
KEYSTORE_PATH="${SIGNING_DIR}/release.jks"
BASE64_FILE="${SIGNING_DIR}/ANDROID_KEYSTORE_BASE64.txt"
DEFAULT_ALIAS="upload"

if ! command -v keytool >/dev/null 2>&1; then
  echo "Error: 'keytool' was not found. Install JDK 21 (Temurin or Android Studio JBR) and retry."
  exit 1
fi

if ! command -v base64 >/dev/null 2>&1; then
  echo "Error: 'base64' command was not found."
  exit 1
fi

mkdir -p "$SIGNING_DIR"
chmod 700 "$SIGNING_DIR"

echo "=== METEO DZ BY CARLOS — Release Signing Helper ==="
echo "Output folder (outside repository): $SIGNING_DIR"
echo ""

if [ -f "$KEYSTORE_PATH" ]; then
  echo "Existing keystore found at: $KEYSTORE_PATH"
  echo "Keeping it unchanged so you preserve your app's update signature."
  read -r -p "Key alias inside keystore [${DEFAULT_ALIAS}]: " KEY_ALIAS
  KEY_ALIAS="${KEY_ALIAS:-$DEFAULT_ALIAS}"
else
  read -r -p "Do you already have a release .jks file to encode? [y/N]: " HAS_EXISTING
  if [[ "$HAS_EXISTING" =~ ^[Yy]$ ]]; then
    read -r -p "Full path to your existing .jks file: " EXISTING_PATH
    if [ ! -f "$EXISTING_PATH" ]; then
      echo "Error: File not found: $EXISTING_PATH"
      exit 1
    fi
    KEYSTORE_PATH="$EXISTING_PATH"
    read -r -p "Key alias inside keystore [${DEFAULT_ALIAS}]: " KEY_ALIAS
    KEY_ALIAS="${KEY_ALIAS:-$DEFAULT_ALIAS}"
  else
    KEY_ALIAS="$DEFAULT_ALIAS"
    read -r -p "Your name or brand [CARLOS4QUALITY]: " CERT_CN
    CERT_CN="${CERT_CN:-CARLOS4QUALITY}"
    read -r -p "2-letter country code [DZ]: " CERT_C
    CERT_C="${CERT_C:-DZ}"

    read -r -s -p "Choose a strong keystore password (min 6 chars): " STORE_PASS
    echo ""
    if [ "${#STORE_PASS}" -lt 6 ]; then
      echo "Error: Password must be at least 6 characters."
      exit 1
    fi
    read -r -s -p "Confirm password: " STORE_PASS_CONFIRM
    echo ""
    if [ "$STORE_PASS" != "$STORE_PASS_CONFIRM" ]; then
      echo "Error: Passwords do not match."
      exit 1
    fi

    echo "Generating RSA-2048 release keystore (PKCS12, valid 10,000 days)..."
    keytool -genkeypair -v \
      -keystore "$KEYSTORE_PATH" \
      -storetype PKCS12 \
      -alias "$KEY_ALIAS" \
      -keyalg RSA \
      -keysize 2048 \
      -validity 10000 \
      -storepass "$STORE_PASS" \
      -keypass "$STORE_PASS" \
      -dname "CN=${CERT_CN},O=${CERT_CN},C=${CERT_C}"

    chmod 600 "$KEYSTORE_PATH"
    unset STORE_PASS STORE_PASS_CONFIRM
    echo "Created release keystore at: $KEYSTORE_PATH"
  fi
fi

# Encode as single-line Base64 without printing secrets to the terminal log
if base64 -w 0 "$KEYSTORE_PATH" > "$BASE64_FILE" 2>/dev/null; then
  :
else
  base64 -i "$KEYSTORE_PATH" | tr -d '\n\r ' > "$BASE64_FILE"
fi
chmod 600 "$BASE64_FILE"

COPIED_NOTE=""
if command -v pbcopy >/dev/null 2>&1; then
  pbcopy < "$BASE64_FILE" && COPIED_NOTE=" (also copied to your clipboard)"
elif command -v wl-copy >/dev/null 2>&1; then
  wl-copy < "$BASE64_FILE" && COPIED_NOTE=" (also copied to your clipboard)"
elif command -v xclip >/dev/null 2>&1; then
  xclip -selection clipboard < "$BASE64_FILE" && COPIED_NOTE=" (also copied to your clipboard)"
fi

echo ""
echo "Done! Add these 4 secrets in GitHub:"
echo "  Repository -> Settings -> Secrets and variables -> Actions -> New repository secret"
echo ""
echo "  1. ANDROID_KEYSTORE_BASE64   -> Contents of: ${BASE64_FILE}${COPIED_NOTE}"
echo "  2. ANDROID_KEYSTORE_PASSWORD -> The password you entered"
echo "  3. ANDROID_KEY_ALIAS         -> ${KEY_ALIAS}"
echo "  4. ANDROID_KEY_PASSWORD      -> Same password (for newly created PKCS12 keystores)"
echo ""
echo "Important:"
echo "  - Back up ${KEYSTORE_PATH} and its password safely offline."
echo "  - Delete ${BASE64_FILE} after pasting it into GitHub Secrets."
echo "  - Never commit .jks or .base64.txt files to GitHub."
