#!/usr/bin/env bash
# Download the app under test (WebdriverIO native demo app) for one platform into ./apps.
# Usage: scripts/download-app.sh android|ios [version]
set -euo pipefail
platform="${1:?usage: $0 android|ios [version]}"
version="${2:-2.2.0}"
base="https://github.com/webdriverio/native-demo-app/releases/download/v${version}"
mkdir -p apps
case "$platform" in
  android)
    file="android.wdio.native.app.v${version}.apk"
    [ -f "apps/$file" ] || curl -fsSL -o "apps/$file" "$base/$file"
    echo "apps/$file"
    ;;
  ios)
    zip="ios.simulator.wdio.native.app.v${version}.zip"
    [ -d apps/wdiodemoapp.app ] || { curl -fsSL -o "apps/$zip" "$base/$zip" && unzip -qo "apps/$zip" -d apps && rm -f "apps/$zip"; }
    echo "apps/wdiodemoapp.app"
    ;;
  *) echo "unknown platform $platform" >&2; exit 2 ;;
esac
