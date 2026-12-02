#!/usr/bin/env python3
"""Checks structural assumptions of the workflow template (not application security)."""
from __future__ import annotations
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REQUIRED = (
    "AGENTS.md", "CLAUDE.md", "RULES.md", "README.md",
    "docs/WORKFLOW.md", "docs/PROJECT_CONTEXT.md", "docs/VERIFICATION.md",
    "docs/ORKESTR_HANDOFF.md", "docs/GLOSSARY.md", "docs/ISSUE_TRACKER.md", "docs/PARALLELISM.md", "docs/AGENT_COST.md",
    "docs/specs/README.md", "docs/tickets/README.md", "docs/retros/README.md",
    "templates/discovery.md", "templates/ticket.md", "templates/retro.md", ".workflow/gates.json",
    "scripts/run_gates.py", "scripts/sync_skills.py", ".github/workflows/ci.yml", ".githooks/pre-commit",
)
ALLOWED_MODES = {"lightweight", "standard", "critical"}

def issues(root: Path = ROOT) -> list[str]:
    errors = []
    for rel in REQUIRED:
        p = root / rel
        if not p.is_file() or not p.read_text(encoding="utf-8").strip():
            errors.append(f"Arquivo obrigatório ausente ou vazio: {rel}")
    skills = list((root / ".agents/skills").rglob("SKILL.md"))
    if not skills:
        errors.append("Nenhuma skill canônica encontrada em .agents/skills")
    names = set()
    for skill in skills:
        contents = skill.read_text(encoding="utf-8")
        if not re.match(r"\A---\s*\n.*?\n---\s*\n", contents, flags=re.S):
            errors.append(f"Skill sem frontmatter YAML: {skill.relative_to(root)}")
        if not re.search(r"(?m)^name:\s*\S+", contents):
            errors.append(f"Skill sem 'name': {skill.relative_to(root)}")
        if not re.search(r"(?m)^description:\s*\S+", contents):
            errors.append(f"Skill sem 'description': {skill.relative_to(root)}")
        match = re.search(r"(?m)^name:\s*(\S+)", contents)
        if match:
            if match.group(1) in names:
                errors.append(f"Skill duplicada: {match.group(1)}")
            names.add(match.group(1))
    configfile = root / ".workflow/gates.json"
    if configfile.is_file():
        try:
            conf = json.loads(configfile.read_text(encoding="utf-8"))
            gates = conf["gates"]
            if not isinstance(gates, list) or not gates:
                errors.append("gates.json precisa de uma lista não vazia de gates")
            else:
                seen = set()
                for gate in gates:
                    if gate.get("id") in seen:
                        errors.append(f"Gate duplicado: {gate.get('id')}")
                    seen.add(gate.get("id"))
                    if not gate.get("id") or not isinstance(gate.get("command"), list):
                        errors.append(f"Gate inválido: {gate}")
                    if not isinstance(gate.get("timeout_seconds"), int) or gate["timeout_seconds"] <= 0:
                        errors.append(f"Timeout inválido: {gate.get('id')}")
                    if not set(gate.get("modes", [])) <= ALLOWED_MODES or not gate.get("modes"):
                        errors.append(f"Modos inválidos: {gate.get('id')}")
        except (ValueError, KeyError, TypeError) as e:
            errors.append(f"gates.json inválido: {e}")
    return errors

if __name__ == "__main__":
    problems = issues()
    if problems:
        for problem in problems:
            print("[ERRO]", problem)
        raise SystemExit(1)
    print("Estrutura do template validada")
