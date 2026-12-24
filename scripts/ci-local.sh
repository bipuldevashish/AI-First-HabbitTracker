#!/usr/bin/env bash
# Runs the CI checks. CI calls this same script.
# "all" is every required PR check. "instrumented" (needs a device or emulator, and uninstalls
# the app from it) and "release" are slower and run in CI on main and nightly.
# Usage: ./scripts/ci-local.sh [all|gradle|guardrails|secrets|instrumented|release]
set -uo pipefail
cd "$(dirname "$0")/.." || exit 1

suite=${1:-all}
case "$suite" in
  all | gradle | guardrails | secrets | instrumented | release) ;;
  *) echo "Usage: $0 [all|gradle|guardrails|secrets|instrumented|release]" >&2; exit 2 ;;
esac

out=build/ci
# Remove old results so the summary only ever describes this run.
rm -rf "$out" app/build/reports/detekt app/build/reports/lint-results-debug.* app/build/test-results/testDebugUnitTest \
  app/build/reports/kover app/build/outputs/androidTest-results app/build/outputs/apk/release app/build/outputs/bundle/release
mkdir -p "$out"

run() {
  local name=$1
  shift
  echo "==> $name"
  "$@" 2>&1 | tee "$out/$name.log"
  printf '%s\t%s\n' "$name" "${PIPESTATUS[0]}" >>"$out/status.tsv"
}

if [[ "$suite" == all || "$suite" == gradle ]]; then
  run wrapper ./scripts/ci/verify-wrapper.sh
  if grep -q "^wrapper	0$" "$out/status.tsv"; then
    run gradle ./gradlew spotlessCheck detekt lintDebug testDebugUnitTest koverXmlReportDebug assembleDebug \
      --continue --console=plain
    if grep -q "^gradle	0$" "$out/status.tsv"; then
      run coverage python3 -I scripts/ci/guardrails.py coverage "$out"
    else
      echo "Skipping coverage until the Gradle checks pass."
    fi
  else
    echo "Skipping Gradle: the wrapper is not trusted."
  fi
fi
if [[ "$suite" == all || "$suite" == guardrails ]]; then
  run diff python3 -I scripts/ci/guardrails.py diff "$out"
fi
if [[ "$suite" == all || "$suite" == secrets ]]; then
  run secrets ./scripts/ci/scan-secrets.sh "$out"
fi
if [[ "$suite" == instrumented ]]; then
  run instrumented ./gradlew connectedDebugAndroidTest --console=plain
fi
if [[ "$suite" == release ]]; then
  run release ./gradlew assembleRelease bundleRelease --console=plain
  if grep -q "^release	0$" "$out/status.tsv"; then
    run size python3 -I scripts/ci/size_report.py "$out"
  fi
fi

# Prints the summary, adds it to the GitHub job summary, and exits non-zero if any check failed.
python3 -I scripts/ci/summary.py "$out"
