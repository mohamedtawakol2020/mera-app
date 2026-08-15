#!/bin/sh
set -e
GRADLE_VERSION=8.7
DIST="$HOME/.gradle/wrapper/dists/gradle-$GRADLE_VERSION-bin"
ZIP="$HOME/.gradle/wrapper/dists/gradle-$GRADLE_VERSION-bin.zip"
URL="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
mkdir -p "$HOME/.gradle/wrapper/dists"
if [ ! -d "$DIST/gradle-$GRADLE_VERSION/bin" ]; then
  curl -L "$URL" -o "$ZIP"
  mkdir -p "$DIST"
  unzip -q "$ZIP" -d "$DIST"
fi
exec "$DIST/gradle-$GRADLE_VERSION/bin/gradle" "$@"
