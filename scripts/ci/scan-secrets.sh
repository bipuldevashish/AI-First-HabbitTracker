#!/usr/bin/env bash
# Scans the commits reachable from HEAD, plus staged and unstaged changes, with a pinned gitleaks.
# Usage: scan-secrets.sh <report-dir>
set -euo pipefail
cd "$(dirname "$0")/../.."
out=$1

version=8.30.1
case "$(uname -s)-$(uname -m)" in
  Linux-x86_64) platform=linux_x64 sum=551f6fc83ea457d62a0d98237cbad105af8d557003051f41f3e7ca7b3f2470eb ;;
  Linux-aarch64) platform=linux_arm64 sum=e4a487ee7ccd7d3a7f7ec08657610aa3606637dab924210b3aee62570fb4b080 ;;
  Darwin-arm64) platform=darwin_arm64 sum=b40ab0ae55c505963e365f271a8d3846efbc170aa17f2607f13df610a9aeb6a5 ;;
  Darwin-x86_64) platform=darwin_x64 sum=dfe101a4db2255fc85120ac7f3d25e4342c3c20cf749f2c20a18081af1952709 ;;
  *) echo "Unsupported platform: $(uname -sm)" >&2; exit 1 ;;
esac

if [[ "$(git rev-parse --is-shallow-repository)" == true ]]; then
  echo "This is a shallow clone, so history cannot be scanned. Run: git fetch --unshallow" >&2
  exit 1
fi

cache="${XDG_CACHE_HOME:-$HOME/.cache}/android-ci/gitleaks-$version-$platform"
if [[ ! -x "$cache/gitleaks" ]]; then
  tmp=$(mktemp -d)
  trap 'rm -rf "$tmp"' EXIT
  curl -fsSL --retry 3 --max-time 60 -o "$tmp/gitleaks.tar.gz" \
    "https://github.com/gitleaks/gitleaks/releases/download/v$version/gitleaks_${version}_$platform.tar.gz"
  if command -v sha256sum >/dev/null; then check=(sha256sum); else check=(shasum -a 256); fi
  echo "$sum  $tmp/gitleaks.tar.gz" | "${check[@]}" -c - >/dev/null
  tar -xzf "$tmp/gitleaks.tar.gz" -C "$tmp" gitleaks
  mkdir -p "$cache"
  mv "$tmp/gitleaks" "$cache/gitleaks"
fi

# --ignore-gitleaks-allow: an inline comment must not be able to hide a secret.
common=(--redact --no-banner --ignore-gitleaks-allow --report-format json)
status=0
"$cache/gitleaks" git "${common[@]}" --log-opts=HEAD --report-path "$out/gitleaks-history.json" . || status=1
"$cache/gitleaks" git "${common[@]}" --staged --report-path "$out/gitleaks-staged.json" . || status=1
"$cache/gitleaks" git "${common[@]}" --pre-commit --report-path "$out/gitleaks-unstaged.json" . || status=1
exit $status
