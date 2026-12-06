#!/usr/bin/env python3
"""Gate data-results-nao-versionados (SPEC-001, F1-01).

Reprova se o Git rastrear qualquer caminho em data/ ou results/ além de data/README.md,
ou se data/README.md estiver ignorado. Qualquer falha do próprio Git também reprova.
Uso: check_data_not_versioned.py [raiz-do-repositório]
"""
from __future__ import annotations
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ALLOWED = "data/README.md"  # comparação literal, sem regex


def run_git(root: Path, *args: str, check: bool = True) -> subprocess.CompletedProcess:
    return subprocess.run(["git", *args], cwd=root, check=check, capture_output=True)


def main(root: Path = ROOT) -> int:
    try:
        tracked = run_git(root, "ls-files", "-z", "--", "data/", "results/").stdout
        # --no-index: avalia só as regras do .gitignore, mesmo se o arquivo já estiver rastreado.
        # Código 0 = ignorado (reprova), 1 = não ignorado (ok), qualquer outro = erro do Git.
        ignored = run_git(root, "check-ignore", "--no-index", "-q", "--", ALLOWED, check=False).returncode
    except (subprocess.CalledProcessError, OSError) as e:
        detail = e.stderr.decode(errors="replace").strip() if isinstance(e, subprocess.CalledProcessError) else str(e)
        print(f"[falha] git falhou: {detail}", file=sys.stderr)
        return 2
    rc = 0
    unexpected = sorted(p for p in tracked.decode("utf-8", errors="surrogateescape").split("\0")
                        if p and p != ALLOWED)
    if unexpected:
        print("[falha] caminhos rastreados que não deveriam estar no Git: " + ", ".join(map(repr, unexpected)),
              file=sys.stderr)
        rc = 1
    if ignored == 0:
        print(f"[falha] {ALLOWED} está ignorado; mantenha a regra '!{ALLOWED}' no .gitignore", file=sys.stderr)
        rc = 1
    elif ignored != 1:
        print(f"[falha] git check-ignore retornou {ignored}", file=sys.stderr)
        rc = 2
    return rc


if __name__ == "__main__":
    raise SystemExit(main(Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT))
