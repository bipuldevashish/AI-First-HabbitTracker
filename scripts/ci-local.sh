#!/usr/bin/env bash
# Runs the required PR checks. CI calls this same script.
# Usage: ./scripts/ci-local.sh [all|gradle|secrets]
set -uo pipefail
cd "$(dirname "$0")/.." || exit 1

suite=${1:-all}
case "$suite" in
  all | gradle | secrets) ;;
  *) echo "Usage: $0 [all|gradle|secrets]" >&2; exit 2 ;;
esac

out=build/ci
# Remove old results so the summary only ever describes this run.
rm -rf "$out" app/build/reports/detekt app/build/reports/lint-results-debug.* app/build/test-results/testDebugUnitTest
mkdir -p "$out"

run() {
  local name=$1
  shift
  echo "==> $name"
  "$@" 2>&1 | tee "$out/$name.log"
  printf '%s\t%s\n' "$name" "${PIPESTATUS[0]}" >>"$out/status.tsv"
}

if [[ "$suite" != secrets ]]; then
  run wrapper ./scripts/ci/verify-wrapper.sh
  if grep -q "^wrapper	0$" "$out/status.tsv"; then
    run gradle ./gradlew spotlessCheck detekt lintDebug testDebugUnitTest assembleDebug --continue --console=plain
  else
    echo "Skipping Gradle: the wrapper is not trusted."
  fi
fi
if [[ "$suite" != gradle ]]; then
  run secrets ./scripts/ci/scan-secrets.sh "$out"
fi

# Prints the summary, adds it to the GitHub job summary, and exits non-zero if any check failed.
python3 -I scripts/ci/summary.py "$out"
