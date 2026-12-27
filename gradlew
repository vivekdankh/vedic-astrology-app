#!/bin/sh
set -e
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
DIST_NAME=gradle-8.9
DIST_URL=https://services.gradle.org/distributions/gradle-8.9-bin.zip
CACHE_DIR=${GRADLE_USER_HOME:-"$HOME/.gradle"}
DIST_HOME="$CACHE_DIR/wrapper/dists/$DIST_NAME"

if [ -z "$(find "$DIST_HOME" -type f -name gradle 2>/dev/null | head -1)" ]; then
  TMP_ZIP="$CACHE_DIR/gradle-8.9-bin.zip"
  mkdir -p "$CACHE_DIR"
  if command -v curl >/dev/null 2>&1; then
    curl -fL "$DIST_URL" -o "$TMP_ZIP"
  else
    wget -O "$TMP_ZIP" "$DIST_URL"
  fi
  mkdir -p "$DIST_HOME"
  unzip -q -o "$TMP_ZIP" -d "$DIST_HOME"
fi

GRADLE_BIN=$(find "$DIST_HOME" -type f -path '*/bin/gradle' | head -1)
if [ -z "$GRADLE_BIN" ]; then
  echo "Unable to locate Gradle distribution." >&2
  exit 1
fi
chmod +x "$GRADLE_BIN"
exec "$GRADLE_BIN" "$@"
