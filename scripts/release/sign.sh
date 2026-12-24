#!/usr/bin/env bash
# Signs the release APK and AAB and collects the files to publish. Runs no Gradle or app code.
# Usage: sign.sh <dir with the unsigned build> <output dir> <version>
# Env:   RELEASE_KEYSTORE_BASE64, RELEASE_KEYSTORE_PASSWORD (PKCS12 keystore, key alias "release")
set -euo pipefail
in=$1 out=$2 version=$3

for name in RELEASE_KEYSTORE_BASE64 RELEASE_KEYSTORE_PASSWORD; do
  [[ -n "${!name:-}" ]] || { echo "$name is not set. Add it to the 'release' environment on GitHub." >&2; exit 1; }
done
sdk=${ANDROID_HOME:?ANDROID_HOME is not set}
tools=$(find "$sdk/build-tools" -mindepth 1 -maxdepth 1 -type d | grep -E '/[0-9.]+$' | sort -V | tail -1)

umask 077
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
printf '%s' "$RELEASE_KEYSTORE_BASE64" | base64 --decode >"$tmp/release.p12"
unset RELEASE_KEYSTORE_BASE64

mkdir -p "$out"
apk="$out/habit-tracker-$version.apk"
aab="$out/habit-tracker-$version.aab"
"$tools/zipalign" -c -P 16 4 "$in/apk/release/app-release-unsigned.apk"
"$tools/apksigner" sign --ks "$tmp/release.p12" --ks-type PKCS12 --ks-key-alias release \
  --ks-pass env:RELEASE_KEYSTORE_PASSWORD --v4-signing-enabled false \
  --out "$apk" "$in/apk/release/app-release-unsigned.apk"
jarsigner -keystore "$tmp/release.p12" -storetype PKCS12 -storepass:env RELEASE_KEYSTORE_PASSWORD \
  -sigalg SHA256withRSA -digestalg SHA-256 -signedjar "$aab" "$in/bundle/release/app-release.aab" release >/dev/null

"$tools/apksigner" verify --print-certs "$apk"
# Read the whole output before matching, so jarsigner is not cut off by a closed pipe.
verified=$(jarsigner -verify "$aab")
[[ "$verified" == *"jar verified."* ]] || { echo "AAB signature is not valid" >&2; exit 1; }

gzip -c "$in/mapping/release/mapping.txt" >"$out/mapping-$version.txt.gz"
cd "$out"
if command -v sha256sum >/dev/null; then sum=(sha256sum); else sum=(shasum -a 256); fi
"${sum[@]}" "habit-tracker-$version.apk" "habit-tracker-$version.aab" "mapping-$version.txt.gz" >SHA256SUMS
cat SHA256SUMS
