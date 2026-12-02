#!/usr/bin/env python3
"""Run the documented, deterministic gates. Requires Python 3.11+ stdlib."""
from __future__ import annotations
import argparse
import json
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MODES = {"lightweight", "standard", "critical"}

def main() -> int:
    p = argparse.ArgumentParser(description="Executa os gates definidos no repositório")
    p.add_argument("--mode", choices=sorted(MODES), default="standard")
    args = p.parse_args()
    config = json.loads((ROOT / ".workflow/gates.json").read_text(encoding="utf-8"))
    failed = []
    executed = 0
    for gate in config["gates"]:
        if args.mode not in gate["modes"]:
            continue
        cmd = gate["command"]
        if not isinstance(cmd, list) or not cmd or not all(isinstance(c, str) and c for c in cmd):
            print(f"Configuração inválida do gate: {gate.get('id')}", file=sys.stderr)
            return 2
        executed += 1
        print(f"\n[gate] {gate['id']} => {' '.join(cmd)}", flush=True)
        start = time.monotonic()
        try:
            result = subprocess.run(cmd, cwd=ROOT, timeout=gate["timeout_seconds"], check=False)
            rc = result.returncode
        except subprocess.TimeoutExpired:
            print(f"[falha] Tempo limite: {gate['id']}")
            rc = 124
        except OSError as e:
            print(f"[falha] Não foi possível executar {gate['id']}: {e}")
            rc = 127
        elapsed = time.monotonic() - start
        print(f"[resultado] {gate['id']} código={rc} duração={elapsed:.2f}s", flush=True)
        if rc:
            failed.append(gate["id"])
    if not executed:
        print("[falha] Nenhum gate configurado para o modo solicitado")
        return 2
    print(f"\nResumo: {executed} executados, {len(failed)} falha(s)")
    if failed:
        print("Gates reprovados: " + ", ".join(failed))
        return 1
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
