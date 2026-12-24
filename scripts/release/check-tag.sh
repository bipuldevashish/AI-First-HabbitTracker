#!/usr/bin/env bash
# Checks that a release tag is on main and agrees with the version in app/build.gradle.kts.
# Usage: check-tag.sh <tag>   (HEAD must be the tagged commit)
set -euo pipefail
cd "$(dirname "$0")/../.."
tag=$1
gradle=app/build.gradle.kts

fail() { echo "Release check failed: $1" >&2; exit 1; }
name_in() { sed -nE 's/^ *versionName = "([^"]+)".*/\1/p'; }
code_in() { sed -nE 's/^ *versionCode = ([0-9]+).*/\1/p'; }

[[ "$tag" =~ ^v[0-9]+(\.[0-9]+)+(-[0-9A-Za-z.]+)?$ ]] || fail "tag must look like v1.2 or v1.2.0-beta1"
git merge-base --is-ancestor HEAD origin/main || fail "the tagged commit is not on main"

name=$(name_in <"$gradle")
code=$(code_in <"$gradle")
[[ "v$name" == "$tag" ]] || fail "tag is $tag but versionName is $name in $gradle"

previous=$(git describe --tags --abbrev=0 --match 'v[0-9]*' HEAD^ 2>/dev/null || true)
if [[ -n "$previous" ]]; then
  old=$(git show "$previous:$gradle" | code_in)
  ((code > old)) || fail "versionCode is $code but must be higher than $old, used by $previous"
fi
echo "Releasing $tag (versionCode $code), previous release: ${previous:-none}"
