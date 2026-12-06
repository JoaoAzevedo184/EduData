#!/usr/bin/env python3
"""Gate sem-impressao-de-linhas (SPEC-001, TX-04).

Reprova se algum arquivo de src/main/java contiver um dos padrões de PATTERNS (comparação literal) e
também se a busca falhar: diretório ausente, sem arquivos, ilegível ou lista de padrões vazia.
Informa só arquivo e número da linha. A proteção principal é o teste da sentinela; este gate só pega
os padrões listados.
Uso: check_no_row_printing.py [raiz-do-repositório]
"""
from __future__ import annotations
import os
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCES = "src/main/java"
PATTERNS = (".show(",)


def _raise(error: OSError) -> None:
    raise error  # os.walk ignora erros por padrão, o que aprovaria uma busca incompleta


def main(root: Path = ROOT, patterns=PATTERNS) -> int:
    if not patterns or not all(patterns):
        print("[falha] lista de padrões vazia", file=sys.stderr)
        return 2
    found, searched = [], 0
    try:
        for directory, _, files in os.walk(root / SOURCES, onerror=_raise):
            for name in files:
                path = Path(directory) / name
                searched += 1
                for number, line in enumerate(path.read_bytes().split(b"\n"), start=1):
                    found += [f"{path.relative_to(root)}:{number} ({p})" for p in patterns if p.encode() in line]
    except OSError as e:
        print(f"[falha] a busca falhou: {e}", file=sys.stderr)
        return 2
    if not searched:
        print(f"[falha] nenhum arquivo em {SOURCES}", file=sys.stderr)
        return 2
    if found:
        print("[falha] impressão de linhas em: " + ", ".join(sorted(found)), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main(Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT))
