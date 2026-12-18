"""Builds undo.sh from the change log (newest change undone first).
Usage: python make_undo.py [backup/changes.log] [undo.sh]"""
import re, sys

LOG = sys.argv[1] if len(sys.argv) > 1 else "backup/changes.log"
OUT = sys.argv[2] if len(sys.argv) > 2 else "undo.sh"
SHELL = re.compile(r"^(pm|cmd|settings|wm|dumpsys|dpm) ")  # safe to run over adb
DATA_LOSS = re.compile(r"^content delete")                   # never automatic: deletes data

entries = []
for line in open(LOG, encoding="utf-8"):
    if line.startswith("#") or line.count(" | ") < 3:
        continue
    when, step, change, undo = [p.strip() for p in line.rstrip("\n").split(" | ", 3)]
    entries.append((when, step, change, undo))

def q(s):  # single-quote for bash
    return "'" + s.replace("'", "'\\''") + "'"

lines = [
    "#!/usr/bin/env bash",
    "# Undo script for the phone, generated from changes.log.",
    "# Dry run (shows the steps):   bash undo.sh",
    "# Really undo everything:      bash undo.sh --run",
    "# Steps marked MANUAL are done by hand on the phone; they are printed, never run.",
    'ADB="${ADB:-adb}"',
    "export MSYS_NO_PATHCONV=1",
    'RUN=0; [ "$1" = "--run" ] && RUN=1',
    'if [ $RUN = 1 ]; then "$ADB" get-state >/dev/null 2>&1 || { echo "Phone not connected"; exit 1; }',
    '  read -r -p "Undo ALL changes on the phone? Type yes: " a; [ "$a" = yes ] || exit 1; fi',
    'run() { echo "RUN    $1"; [ $RUN = 1 ] && "$ADB" shell "$1" < /dev/null; }',
    'manual() { echo "MANUAL $1"; }',
    "",
]
auto = manual = 0
for when, step, change, undo in reversed(entries):
    lines.append(f"# {when} [{step}] {change}")
    if SHELL.match(undo) and not DATA_LOSS.match(undo):
        lines.append(f"run {q(undo)}"); auto += 1
    else:
        note = undo if not DATA_LOSS.match(undo) else f"(deletes a restored contact; only if wanted) adb shell {undo}"
        lines.append(f"manual {q(note)}"); manual += 1
lines.append(f'echo "Done: {auto} automatic steps, {manual} manual steps listed above."')
open(OUT, "w", encoding="utf-8", newline="\n").write("\n".join(lines) + "\n")
print(f"{len(entries)} log entries -> {auto} automatic, {manual} manual")
