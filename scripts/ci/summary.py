#!/usr/bin/env python3
"""Summarises a ci-local.sh run: each problem, where it is, and how to reproduce it.

Usage: summary.py <dir with status.tsv and logs>. Exits 1 if any check failed.
Printed to the log as well as the job summary, because agents can read logs with `gh`
but cannot read job summaries.
"""
import glob
import json
import os
import re
import shlex
import sys
import xml.etree.ElementTree as ET

ROOT = os.getcwd()
MAX_ROWS = 50


def read(path):
    if not os.path.exists(path):
        return ""
    with open(path, encoding="utf-8", errors="replace") as f:
        return f.read()


def relative(path):
    return os.path.relpath(path, ROOT) if os.path.isabs(path) else path


def clean(text, limit=300):
    """Report text comes from the PR: keep it on one line and stop it acting as markup."""
    text = " ".join(str(text).split())[:limit]
    return re.sub(r"([\\`|<>\[\]*_@])", r"\\\1", text)


def code(text):
    return "`" + " ".join(str(text).split()).replace("`", "'").replace("|", "\\|") + "`"


def compile_errors(log):
    for path, line, msg in re.findall(r"^e: file://(\S+?):(\d+):\d+ (.*)$", log, re.M):
        yield "compile", relative(path), line, msg, "./gradlew assembleDebug testDebugUnitTest"


def spotless(log):
    fix = "./gradlew spotlessApply"
    for path, line, msg in re.findall(r"^\s+(\S+\.kts?):L(\d+) (ktlint\(.*)$", log, re.M):
        yield "format", "app/" + path, line, msg, "./gradlew spotlessCheck"
    for block in re.findall(r"had format violations:\n((?:[ \t]+.*\n)+)", log):
        path = None
        for text in block.splitlines():
            if re.match(r"^\s+\S+\.kts?$", text):
                path = "app/" + text.strip()
            hunk = re.match(r"^\s+@@ -(\d+)", text)
            if path and hunk:
                yield "format", path, hunk.group(1), "Not formatted; fix with " + fix, "./gradlew spotlessCheck"
                path = None


def detekt():
    for report in glob.glob("app/build/reports/detekt/*.xml"):
        for file in ET.parse(report).getroot().iter("file"):
            for e in file.iter("error"):
                rule = e.get("source", "").replace("detekt.", "")
                yield "detekt", relative(file.get("name")), e.get("line"), f"{rule}: {e.get('message')}", "./gradlew detekt"


def lint():
    report = "app/build/reports/lint-results-debug.xml"
    if not os.path.exists(report):
        return
    for issue in ET.parse(report).getroot().iter("issue"):
        # LintBaseline only reports how many known issues were filtered out.
        if issue.get("id") == "LintBaseline" or issue.get("severity") in ("Information", "Ignore"):
            continue
        loc = issue.find("location")
        path = relative(loc.get("file")) if loc is not None else ""
        line = loc.get("line") if loc is not None else None
        yield "lint", path, line, f"{issue.get('id')}: {issue.get('message')}", "./gradlew lintDebug"


def tests():
    for report in glob.glob("app/build/test-results/testDebugUnitTest/*.xml"):
        for case in ET.parse(report).getroot().iter("testcase"):
            bad = case.find("failure")
            if bad is None:
                bad = case.find("error")
            if bad is None:
                continue
            cls, name = case.get("classname", ""), case.get("name", "")
            simple = cls.split(".")[-1].split("$")[0]
            found = re.search(r"at %s\S*\((\w+\.kt):(\d+)\)" % re.escape(cls), bad.text or "")
            filename = found.group(1) if found else simple + ".kt"
            paths = glob.glob("app/src/test/**/" + filename, recursive=True)
            message = (bad.get("message") or (bad.text or "").split("\n")[0])
            command = "./gradlew testDebugUnitTest --tests " + shlex.quote(f"{cls}.{name}")
            yield "test", paths[0] if paths else cls, found.group(2) if found else None, f"{name}: {message}", command


def secrets(out):
    for report in sorted(glob.glob(os.path.join(out, "gitleaks-*.json"))):
        for leak in json.loads(read(report) or "[]") or []:
            commit = leak.get("Commit", "")[:10]
            where = f"in commit {commit}" if commit else "in uncommitted changes"
            msg = f"{leak.get('RuleID')} {where}. Revoke it, then remove it from the commit itself; a later deletion still fails"
            yield "secret", leak.get("File"), leak.get("StartLine"), msg, "./scripts/ci-local.sh secrets"


def main():
    out = sys.argv[1]
    statuses = dict(l.split("\t") for l in read(os.path.join(out, "status.tsv")).splitlines())
    failed = [name for name, exit_code in statuses.items() if exit_code != "0"]
    if not statuses:
        failed = ["ci-local.sh (no checks ran)"]

    findings, notes = [], []
    if "gradle" in failed:
        log = read(os.path.join(out, "gradle.log"))
        tasks = re.findall(r"^> Task (\S+) FAILED$", log, re.M)
        findings += compile_errors(log)
        findings += spotless(log)
        # Baselined or passing reports are not failures, so only read reports of failed tasks.
        findings += detekt() if ":app:detekt" in tasks else []
        findings += lint() if any(t.startswith(":app:lint") for t in tasks) else []
        findings += tests() if ":app:testDebugUnitTest" in tasks else []
        notes.append("Failed Gradle tasks: " + (", ".join(code(t) for t in tasks) or "none (the build itself failed)"))
        if "dependency lock state" in log:
            notes.append("Dependencies changed without the lockfile. Fix: " + code("./gradlew :app:dependencies --write-locks"))
        if not findings:
            for why in re.findall(r"\* What went wrong:\n(.*?)\n\n", log, re.S):
                notes.append(clean(why, 800))
            notes.append("Reproduce: " + code("./scripts/ci-local.sh gradle"))
    if "secrets" in failed:
        leaks = list(secrets(out))
        findings += leaks
        if not leaks:
            notes.append("Secret scan could not run: " + clean(read(os.path.join(out, "secrets.log"))[-500:], 500))
    for check in ("coverage", "diff"):
        result = json.loads(read(os.path.join(out, check + ".json")) or "{}")
        findings += [tuple(f) for f in result.get("findings", [])]
        notes += [clean(n, 2000) for n in result.get("notes", [])]
        if check in failed and not result:
            notes.append(f"{check} could not run: " + clean(read(os.path.join(out, check + ".log"))[-500:], 500))
    if "wrapper" in failed:
        notes.append("Wrapper check: " + clean(read(os.path.join(out, "wrapper.log"))))
        notes.append("Reproduce: " + code("./scripts/ci/verify-wrapper.sh"))

    lines = ["", "## CI checks: " + ("FAILED" if failed else "passed"), ""]
    lines += [f"- {name}: {'failed' if name in failed else 'passed'}" for name in statuses]
    lines += [f"- {n}" for n in notes]
    if findings:
        lines += ["", "| Check | Location | Problem | Reproduce |", "|---|---|---|---|"]
        for kind, path, line, msg, command in findings[:MAX_ROWS]:
            location = f"{path}:{line}" if line else path
            lines.append(f"| {kind} | {code(location)} | {clean(msg)} | {code(command)} |")
        if len(findings) > MAX_ROWS:
            lines.append(f"\n{len(findings) - MAX_ROWS} more not shown; see the reports artifact.")
    if failed:
        lines += ["", "Fix the cause; never weaken a check to make it pass."]
    text = "\n".join(lines) + "\n"
    print(text)
    if os.environ.get("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as f:
            f.write(text)
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
