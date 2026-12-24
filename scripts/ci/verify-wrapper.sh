#!/usr/bin/env bash
# Checks the Gradle wrapper against the checksums Gradle publishes.
set -euo pipefail
cd "$(dirname "$0")/../.."

props=gradle/wrapper/gradle-wrapper.properties
jar=gradle/wrapper/gradle-wrapper.jar
base=https://services.gradle.org/distributions

sha256() {
  if command -v sha256sum >/dev/null; then sha256sum "$1"; else shasum -a 256 "$1"; fi | cut -d' ' -f1
}
fetch() { curl -fsSL --retry 3 --max-time 20 "$1"; }
fail() { echo "$1" >&2; exit 1; }

url=$(sed -n 's/^distributionUrl=//p' "$props" | tr -d '\\')
pattern='^https://services\.gradle\.org/distributions/gradle-([0-9]+)(\.[0-9]+)+-(bin|all)\.zip$'
[[ "$url" =~ $pattern ]] || fail "$props: distributionUrl must be an official Gradle release, got: $url"
major=${BASH_REMATCH[1]}

expected=$(fetch "$url.sha256") || fail "Could not download $url.sha256"
pinned=$(sed -n 's/^distributionSha256Sum=//p' "$props")
[[ "$pinned" == "$expected" ]] || fail "$props: distributionSha256Sum does not match the official $expected"

# The jar may be older than the distribution, so accept any release of the same major version.
actual=$(sha256 "$jar")
version=$(basename "$url" | sed -E 's/^gradle-(.*)-(bin|all)\.zip$/\1/')
if [[ "$(fetch "$base/gradle-$version-wrapper.jar.sha256")" == "$actual" ]]; then
  echo "Wrapper jar matches Gradle $version"
  exit 0
fi
versions=$(fetch https://services.gradle.org/versions/all \
  | grep -oE "\"version\" *: *\"$major(\.[0-9]+)+\"" | grep -oE "$major(\.[0-9]+)+") \
  || fail "Could not list Gradle releases"
match=$(printf '%s\n' $versions | xargs -P 8 -I{} sh -c \
  'printf "%s %s\n" "{}" "$(curl -fsSL --retry 3 --max-time 20 "$0/gradle-{}-wrapper.jar.sha256")"' "$base" \
  | awk -v sum="$actual" '$2 == sum && !found { print $1; found = 1 }')
if [[ -n "$match" ]]; then
  echo "Wrapper jar matches Gradle $match"
  exit 0
fi
fail "$jar: checksum $actual does not match any official Gradle $major release"
