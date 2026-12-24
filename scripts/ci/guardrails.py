#!/usr/bin/env python3
"""Checks a change against its base branch for things agents commonly get wrong.

Usage: guardrails.py <diff|coverage> <output dir>
Env:   CI_BASE            base ref (default origin/main)
       GUARDRAIL_OVERRIDE "true" turns weakened-check findings into notes. CI sets it only
                          when the repository owner has just applied the override label.
"""
import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from collections import Counter

COVERAGE_THRESHOLD = 70
COVERAGE_REPORT = "app/build/reports/kover/reportDebug.xml"
LINT_BASELINE = "app/lint-baseline.xml"
LOCKFILE = "app/gradle.lockfile"
RERUN = "./scripts/ci-local.sh guardrails"

TEST_FILE = re.compile(r"^app/src/(test|androidTest)\w*/.*\.(kt|java)$")
TEST = re.compile(r"@(?:Test|ParameterizedTest|RepeatedTest)\b.*?\bfun\s+(`[^`]+`|\w+)", re.S)
CHECK_CONFIG = re.compile(r"(^|/)(detekt\.yml|\.editorconfig|lint\.xml|\.gitleaks\.toml|\.gitleaksignore)$")
SCANNED = re.compile(r"\.(kt|kts|java|xml|toml|yml|properties)$")
WEAKENING = [
    (re.compile(r"@(?:\w+:)?(?:Suppress|SuppressLint|SuppressWarnings)\b"), "adds a suppression"),
    (re.compile(r"\bnoinspection\b|\btools:ignore\b|\bktlint-disable\b"), "adds a suppression"),
    (re.compile(r"@(?:\w+\.)*(?:Ignore|Disabled\w*)\b"), "disables a test"),
    (re.compile(r"\bassume(?:True|False|That|No\w+)\s*\("), "can skip a test"),
    (re.compile(r"\bignoreFailures\b|\babortOnError\b|\bcontinue-on-error\b"), "stops a check from failing the build"),
]
DYNAMIC = re.compile(
    r"\"[^\"]*(?:\d\.\+|:\+|latest\.(?:release|integration)|-SNAPSHOT|[\[(]\d[^\"]*,[^\"]*[\])])\"|=\s*\"\+\""
)


def git(*args):
    return subprocess.run(
        ["git", "-c", "core.quotepath=off", *args], check=True, stdout=subprocess.PIPE
    ).stdout.decode("utf-8", "replace")


def merge_base():
    ref = os.environ.get("CI_BASE") or "origin/main"
    result = subprocess.run(["git", "merge-base", ref, "HEAD"], stdout=subprocess.PIPE)
    if result.returncode:
        sys.exit(f"Cannot compare with {ref}. Run: git fetch origin")
    return result.stdout.decode().strip()


def at_base(base, path):
    result = subprocess.run(["git", "show", f"{base}:{path}"], stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)
    return result.stdout.decode("utf-8", "replace") if result.returncode == 0 else ""


def now(path):
    if not os.path.isfile(path):
        return ""
    with open(path, encoding="utf-8", errors="replace") as f:
        return f.read()


def changed_lines(base):
    """Returns ([(path, line number, text)] added, [text] removed), including uncommitted changes."""
    added, removed = [], []
    path, line, old_left, new_left = None, 0, 0, 0
    for text in git("diff", "--no-color", "--no-ext-diff", "-U0", "-M", base).split("\n"):
        if old_left and text.startswith("-"):
            removed.append(text[1:])
            old_left -= 1
        elif new_left and text.startswith("+"):
            added.append((path, line, text[1:]))
            line += 1
            new_left -= 1
        elif text.startswith("+++ "):
            path = text[6:].rstrip("\t")
        else:
            hunk = re.match(r"@@ -\d+(?:,(\d+))? \+(\d+)(?:,(\d+))? @@", text)
            if hunk:
                old_left, line, new_left = int(hunk[1] or 1), int(hunk[2]), int(hunk[3] or 1)
    return added, removed


def test_names(source):
    """Commented-out tests do not count as tests."""
    source = re.sub(r"/\*.*?\*/", "", source, flags=re.S)
    return TEST.findall(re.sub(r"//.*", "", source))


def removed_tests(base):
    before = {p: test_names(at_base(base, p)) for p in git("ls-tree", "-r", "--name-only", base).splitlines() if TEST_FILE.match(p)}
    after = {p: test_names(now(p)) for p in git("ls-files").splitlines() if TEST_FILE.match(p)}
    missing = Counter(n for names in before.values() for n in names) - Counter(n for names in after.values() for n in names)
    for path, names in before.items():
        for name in (Counter(names) - Counter(after.get(path, []))).elements():
            if missing[name] > 0:
                missing[name] -= 1
                yield "guardrail", path, None, f"Test {name} was deleted, renamed or commented out", RERUN


def weakened_checks(base, added, removed):
    moved = Counter(text.strip() for text in removed)
    for path, line, text in added:
        if not SCANNED.search(path) or path == LINT_BASELINE:
            continue
        for pattern, what in WEAKENING:
            if pattern.search(text):
                if moved[text.strip()] > 0:
                    moved[text.strip()] -= 1
                else:
                    yield "guardrail", path, line, f"This line {what}: {text.strip()}", RERUN
                break
    for path in git("diff", "--name-only", "--no-renames", base).splitlines():
        if CHECK_CONFIG.search(path) or re.search(r"(^|/)detekt-baseline.*\.xml$", path):
            yield "guardrail", path, None, "Configuration of a check was changed", RERUN

    def issues(text):
        if not text:
            return Counter()
        found = Counter()
        for issue in ET.fromstring(text).iter("issue"):
            location = issue.find("location")
            found[(issue.get("id"), issue.get("message"), location.get("file") if location is not None else "")] += 1
        return found

    for (rule, message, file), _ in (issues(now(LINT_BASELINE)) - issues(at_base(base, LINT_BASELINE))).items():
        yield "guardrail", LINT_BASELINE, None, f"Lint baseline now hides {rule} in {file}: {message}", RERUN


def locked(text):
    return {tuple(l.split("=")[0].split(":")) for l in text.splitlines() if l.count(":") == 2 and not l.startswith("#")}


def dynamic_versions():
    for path in git("ls-files", "*.gradle.kts", "*.versions.toml").splitlines():
        for number, text in enumerate(now(path).splitlines(), 1):
            if DYNAMIC.search(re.sub(r"(^|\s)(//|#).*", "", text)):
                yield "dependency", path, number, "Dynamic version; use an exact one", RERUN


def dependencies(base, notes):
    before, after = locked(at_base(base, LOCKFILE)), locked(now(LOCKFILE))
    new = sorted(after - before)
    if not new:
        return
    known = {d[:2] for d in before}
    for title, items in (
        ("New dependencies", [d for d in new if d[:2] not in known]),
        ("Changed dependency versions", [d for d in new if d[:2] in known]),
    ):
        if items:
            shown = ", ".join(":".join(d) for d in items[:25])
            notes.append(f"{title} ({len(items)}): {shown}" + (", ..." if len(items) > 25 else ""))
    queries = [{"package": {"ecosystem": "Maven", "name": f"{g}:{a}"}, "version": v} for g, a, v in new]
    # curl rather than urllib: it uses the system certificates on every machine.
    reply = subprocess.run(
        ["curl", "-fsS", "--retry", "3", "--max-time", "30", "-H", "Content-Type: application/json", "--data-binary", "@-",
         "https://api.osv.dev/v1/querybatch"],
        input=json.dumps({"queries": queries}).encode(), stdout=subprocess.PIPE, check=True,
    ).stdout
    results = json.loads(reply)["results"]
    if len(results) != len(new):
        sys.exit("OSV returned an incomplete answer; run the check again")
    for dep, result in zip(new, results):
        ids = [v["id"] for v in result.get("vulns", [])]
        if ids:
            yield "dependency", LOCKFILE, None, f"{':'.join(dep)} has known vulnerabilities: {', '.join(ids)}", RERUN


def coverage(base, notes):
    if not os.path.exists(COVERAGE_REPORT):
        sys.exit(f"{COVERAGE_REPORT} is missing. Run: ./gradlew koverXmlReportDebug")
    executable = {}
    for package in ET.parse(COVERAGE_REPORT).getroot().iter("package"):
        for source in package.iter("sourcefile"):
            lines = {int(l.get("nr")): int(l.get("ci")) > 0 for l in source.iter("line")}
            executable[f"{package.get('name')}/{source.get('name')}"] = lines
    covered, missed = 0, {}
    for path, line, _ in changed_lines(base)[0]:
        key = re.sub(r"^app/src/\w+/(java|kotlin)/", "", path)
        if TEST_FILE.match(path) or line not in executable.get(key, {}):
            continue
        if executable[key][line]:
            covered += 1
        else:
            missed.setdefault(path, []).append(line)
    total = covered + sum(map(len, missed.values()))
    if not total:
        notes.append("Coverage: no changed lines need unit tests")
        return
    percent = 100 * covered / total
    notes.append(f"Coverage of changed lines: {percent:.0f}% ({covered} of {total}, needs {COVERAGE_THRESHOLD}%)")
    if percent < COVERAGE_THRESHOLD:
        for path, lines in missed.items():
            shown = ", ".join(map(str, lines[:20])) + (", ..." if len(lines) > 20 else "")
            yield "coverage", path, lines[0], f"Add tests that run these changed lines: {shown}", "./scripts/ci-local.sh gradle"


def main():
    mode, out = sys.argv[1:]
    base, notes = merge_base(), []
    if mode == "coverage":
        findings = list(coverage(base, notes))
    else:
        weakened = [*removed_tests(base), *weakened_checks(base, *changed_lines(base))]
        if weakened and os.environ.get("GUARDRAIL_OVERRIDE") == "true":
            notes += [f"Allowed by guardrail-override: {path}: {msg}" for _, path, _, msg, _ in weakened]
            weakened = []
        elif weakened:
            notes.append(
                "Undo the guardrail findings below. If one is really needed, explain why in the PR and ask the "
                "repository owner to apply the guardrail-override label; it covers only the current push"
            )
        findings = [*weakened, *dynamic_versions(), *dependencies(base, notes)]
    with open(os.path.join(out, f"{mode}.json"), "w", encoding="utf-8") as f:
        json.dump({"findings": findings, "notes": notes}, f)
    print(f"{len(findings)} problem(s) found")
    return 1 if findings else 0


if __name__ == "__main__":
    sys.exit(main())
