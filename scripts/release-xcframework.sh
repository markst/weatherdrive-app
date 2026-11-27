#!/usr/bin/env bash
#
# Builds the WeatherdriveKit XCFramework, zips it, and updates the root Package.swift
# with the release URL and checksum. With --publish it also commits, tags, pushes and
# creates the GitHub Release with the zip attached.
#
# Usage: scripts/release-xcframework.sh <version> [--publish]
#   <version>   semantic version without the leading "v", e.g. 0.1.0
#   --publish   commit Package.swift, tag v<version>, push the branch and tag, and
#               create the GitHub Release (needs `gh` authenticated, or GH_TOKEN)
#
# Requires macOS (Kotlin/Native iOS targets), Xcode, a JDK, and the Android SDK.
# Without --publish the working tree keeps the updated Package.swift and nothing is
# committed or pushed; revert it with `git checkout Package.swift`.
set -euo pipefail

VERSION="${1:-}"
PUBLISH=false
[[ "${2:-}" == "--publish" ]] && PUBLISH=true

if [[ ! "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z.-]+)?$ ]]; then
  echo "usage: $0 <version, e.g. 0.1.0> [--publish]" >&2
  exit 64
fi

cd "$(dirname "$0")/.."

REPO="${RELEASE_REPO:-markst/weatherdrive-app}"
TAG="v$VERSION"
XCFRAMEWORK_DIR="sharedUi/build/XCFrameworks/release"
ZIP_DIR="build/release"
ZIP="$ZIP_DIR/WeatherdriveKit.xcframework.zip"
URL="https://github.com/$REPO/releases/download/$TAG/WeatherdriveKit.xcframework.zip"

if $PUBLISH; then
  BRANCH="$(git rev-parse --abbrev-ref HEAD)"
  if [[ "$BRANCH" == "HEAD" ]]; then
    echo "error: detached HEAD; check out a branch to publish from" >&2
    exit 1
  fi
  if ! git diff --quiet || ! git diff --cached --quiet; then
    echo "error: working tree has uncommitted changes; commit or stash them first" >&2
    exit 1
  fi
  if git rev-parse -q --verify "refs/tags/$TAG" >/dev/null || git ls-remote --exit-code --tags origin "$TAG" >/dev/null 2>&1; then
    echo "error: tag $TAG already exists" >&2
    exit 1
  fi
fi

echo "==> Building XCFramework"
./gradlew :sharedUi:assembleWeatherdriveKitReleaseXCFramework

echo "==> Zipping"
rm -rf "$ZIP_DIR"
mkdir -p "$ZIP_DIR"
ROOT="$PWD"
(cd "$XCFRAMEWORK_DIR" && ditto -c -k --sequesterRsrc --keepParent WeatherdriveKit.xcframework "$ROOT/$ZIP")

CHECKSUM="$(swift package compute-checksum "$ZIP")"
echo "==> Checksum $CHECKSUM"

echo "==> Updating Package.swift"
TMP="$(mktemp)"
awk -v url="$URL" -v sum="$CHECKSUM" '
  /\/\/ release:url/      { print "            url: \"" url "\", // release:url"; next }
  /\/\/ release:checksum/ { print "            checksum: \"" sum "\" // release:checksum"; next }
  { print }
' Package.swift > "$TMP"
mv "$TMP" Package.swift
swift package dump-package >/dev/null

if ! $PUBLISH; then
  echo "==> Done. Zip: $ZIP"
  echo "    Package.swift updated for $TAG but not committed. Re-run with --publish to release."
  exit 0
fi

echo "==> Committing and tagging $TAG"
git add Package.swift
git commit -m "Release WeatherdriveKit $TAG"
git tag "$TAG"

echo "==> Pushing"
git push origin "HEAD:refs/heads/$BRANCH"
git push origin "$TAG"

echo "==> Creating GitHub Release"
gh release create "$TAG" "$ZIP" --repo "$REPO" --title "WeatherdriveKit $TAG" --generate-notes

echo "==> Released $TAG"
echo "    .package(url: \"https://github.com/$REPO\", from: \"$VERSION\")"
