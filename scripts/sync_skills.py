#!/usr/bin/env python3
"""Copy canonical .agents skills to Claude Code path; --check verifies parity."""
from __future__ import annotations
import argparse
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / ".agents/skills"
TARGET = ROOT / ".claude/skills"

def sync(check: bool) -> int:
    failures = []
    for original in sorted(SOURCE.rglob("SKILL.md")):
        dest = TARGET / original.relative_to(SOURCE)
        if check:
            if not dest.is_file() or dest.read_bytes() != original.read_bytes():
                failures.append(str(dest.relative_to(ROOT)))
        else:
            dest.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(original, dest)
            print(f"sync: {dest.relative_to(ROOT)}")
    if check and failures:
        print("Skills fora de sincronia: " + ", ".join(failures))
        return 1
    if check:
        print("Skills sincronizadas")
    return 0

if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--check", action="store_true")
    raise SystemExit(sync(p.parse_args().check))
