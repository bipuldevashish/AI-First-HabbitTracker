#!/usr/bin/env python3
"""Compares the size of the release build with the one from main. Reports only; never fails on growth.

Usage: size_report.py <output dir>, after `./gradlew assembleRelease bundleRelease`.
On a branch the comparison is with where it left main; on main it is with the previous commit.
"""
import glob
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile

GROUPS = [
    ("code", re.compile(r"\.dex$")),
    ("resources", re.compile(r"^(res/|resources\.arsc$)")),
    ("native", re.compile(r"^lib/")),
    ("assets", re.compile(r"^assets/")),
]


def git(*args):
    return subprocess.run(["git", *args], check=True, stdout=subprocess.PIPE).stdout.decode().strip()


def base_commit():
    head = git("rev-parse", "HEAD")
    base = git("merge-base", os.environ.get("CI_BASE") or "origin/main", "HEAD")
    return git("rev-parse", "HEAD^1") if base == head else base


def sizes(root):
    apk, = glob.glob(os.path.join(root, "app/build/outputs/apk/release/*.apk"))
    aab, = glob.glob(os.path.join(root, "app/build/outputs/bundle/release/*.aab"))
    result = {"APK": os.path.getsize(apk), "AAB": os.path.getsize(aab)}
    with zipfile.ZipFile(apk) as z:
        for entry in z.infolist():
            group = next((name for name, pattern in GROUPS if pattern.search(entry.filename)), "other")
            result["APK " + group] = result.get("APK " + group, 0) + entry.compress_size
    return result


def build_base(commit):
    """Builds the base commit in a temporary worktree. Returns None if that commit does not build."""
    tree = os.path.join(tempfile.mkdtemp(), "base")
    try:
        git("worktree", "add", "--detach", tree, commit)
        if os.path.exists("local.properties"):
            shutil.copy("local.properties", tree)
        build = subprocess.run(["./gradlew", "assembleRelease", "bundleRelease", "--console=plain", "-q"], cwd=tree)
        return sizes(tree) if build.returncode == 0 else None
    finally:
        subprocess.run(["git", "worktree", "remove", "--force", tree], check=False)
        shutil.rmtree(os.path.dirname(tree), ignore_errors=True)


def main():
    head, commit = sizes("."), base_commit()
    base = build_base(commit)
    notes = [f"Size compared with {commit[:10]}" if base else f"Size only: {commit[:10]} does not build, so no comparison"]
    for name in sorted(head.keys() | (base or {}).keys(), key=lambda n: (n.startswith("APK "), n)):
        size = head.get(name, 0)
        text = f"{name}: {size / 1024:.1f} KB"
        if base:
            old = base.get(name, 0)
            percent = f", {100 * (size - old) / old:+.1f}%" if old else ""
            text += f" ({(size - old) / 1024:+.1f} KB{percent})"
        notes.append(text)
    with open(os.path.join(sys.argv[1], "size.json"), "w", encoding="utf-8") as f:
        json.dump({"notes": notes}, f)


if __name__ == "__main__":
    main()
