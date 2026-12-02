#!/usr/bin/env python3
"""Inventario SOMENTE LEITURA das skills locais do projeto e do usuario.

- Nao executa scripts ou comandos encontrados em skills.
- Nao le corpo das skills alem do frontmatter necessario.
- Grava o resultado em .workflow/local-skills-inventory.md (ignorado pelo Git).
- Os caminhos de instalacao podem variar conforme versao/configuracao do agente.
"""
from __future__ import annotations

import argparse
import hashlib
import os
import re
from collections import defaultdict
from dataclasses import dataclass
from pathlib import Path

SKIPPED = {".git", ".trash", "node_modules", ".venv", "__pycache__"}
MAX_FRONTMATTER_BYTES = 32768


@dataclass(frozen=True)
class Skill:
    identifier: str
    name: str
    description: str
    source: str
    scope: str
    path: Path
    digest: str
    warning: str = ""


def text_field(value: str, size: int = 180) -> str:
    """Evita quebrar tabelas Markdown ou imprimir descricoes excessivas."""
    value = re.sub(r"\s+", " ", value).strip().replace("|", "\\|")
    value = value.replace("`", "\\`").replace("<", "&lt;").replace(">", "&gt;")
    return (value[:size - 1] + "…") if len(value) > size else value


def skill_metadata(path: Path) -> tuple[str, str, str]:
    """Le apenas frontmatter basico (sem executar ou avaliar YAML)."""
    try:
        with path.open("rb") as handle:
            prefix = handle.read(MAX_FRONTMATTER_BYTES).decode("utf-8-sig", errors="replace")
    except (OSError, UnicodeError) as exc:
        return path.parent.name, "", f"Nao foi possivel ler: {exc.__class__.__name__}"
    if not prefix.startswith("---\n") and not prefix.startswith("---\r\n"):
        return path.parent.name, "", "Frontmatter YAML ausente"
    m = re.match(r"\A---\s*\n(.*?)\n---(?:\s*\n|\Z)", prefix, flags=re.S)
    if not m:
        return path.parent.name, "", "Frontmatter incompleto"
    content = m.group(1)
    out: dict[str, str] = {}
    lines = content.splitlines()
    i = 0
    while i < len(lines):
        match = re.match(r"^(name|description):\s*(.*)$", lines[i])
        if match:
            key, value = match.groups()
            if value.strip() in {"|", ">", "|-", ">-"}:
                block = []
                j = i + 1
                while j < len(lines) and (lines[j].startswith(" ") or not lines[j].strip()):
                    block.append(lines[j].strip())
                    j += 1
                value = " ".join(block)
                i = j - 1
            value = value.strip().strip('"\'')
            out[key] = value
        i += 1
    name = out.get("name", path.parent.name)
    description = out.get("description", "")
    warning = "" if description else "Sem descricao de ativacao"
    return name, description, warning


def files_under(root: Path):
    if not root.is_dir():
        return
    try:
        paths = sorted(root.rglob("SKILL.md"))
    except (OSError, PermissionError):
        return
    for path in paths:
        if any(part in SKIPPED for part in path.relative_to(root).parts):
            continue
        if path.is_file():
            yield path


def normalized_path(path: Path, repo: Path) -> str:
    path = path.absolute()
    home = Path.home().absolute()
    try:
        return str(path.relative_to(repo))
    except ValueError:
        pass
    try:
        return "~/" + str(path.relative_to(home))
    except ValueError:
        return str(path)


def collect(repo: Path, extra_roots: list[Path]) -> list[Skill]:
    home = Path.home()
    roots: list[tuple[Path, str, str]] = [
        (repo / ".agents/skills", "Projeto · Codex/OpenCode (canonica)", "projeto"),
        (repo / ".claude/skills", "Projeto · Claude/OpenCode (espelho)", "projeto"),
        (repo / ".opencode/skills", "Projeto · OpenCode", "projeto"),
        (home / ".agents/skills", "Pessoal · Codex/OpenCode", "pessoal"),
        (home / ".claude/skills", "Pessoal · Claude/OpenCode", "pessoal"),
        (home / ".config/opencode/skills", "Pessoal · OpenCode", "pessoal"),
        (home / ".codex/skills", "Legado · Codex (verificar carregamento)", "legado"),
    ]
    codex_home = os.environ.get("CODEX_HOME")
    if codex_home:
        roots.append((Path(codex_home).expanduser() / "skills", "Alternativo · CODEX_HOME (verificar carregamento)", "alternativo"))
    for extra in extra_roots:
        roots.append((extra.expanduser(), "Extra · caminho informado", "extra"))
    skills: list[Skill] = []
    seen: set[tuple[str, str]] = set()
    for root, source, scope in roots:
        for path in files_under(root):
            key = (str(path.absolute()), source)
            if key in seen:
                continue
            seen.add(key)
            name, description, warning = skill_metadata(path)
            try:
                digest = hashlib.sha256(path.read_bytes()).hexdigest()[:12]
            except OSError:
                digest = "n/a"
            if path.is_symlink() or path.parent.is_symlink():
                warning = (warning + "; " if warning else "") + "Symlink: conferir destino"
            skills.append(Skill(
                identifier=path.parent.name,
                name=name,
                description=description,
                source=source,
                scope=scope,
                path=path,
                digest=digest,
                warning=warning,
            ))
    return sorted(skills, key=lambda s: (s.scope != "projeto", s.identifier, s.source))


def report(skills: list[Skill], repo: Path) -> str:
    parts = [
        "# Inventario local de skills (gerado automaticamente)",
        "",
        "> **Arquivo privado/local.** Nao comite este inventario sem revisar seus metadados.",
        "> O script somente le `SKILL.md` e nao verifica se o agente realmente carregou a skill.",
        "> Skills embutidas no aplicativo, plugins remotos e MCP nao sao detectados automaticamente.",
        "",
        f"- Instalacoes detectadas (arquivos `SKILL.md`): **{len(skills)}**",
        f"- Nomes de skill distintos: **{len({s.identifier for s in skills})}**",
        f"- Nomes no projeto: **{len({s.identifier for s in skills if s.scope == 'projeto'})}**",
        f"- Nomes pessoais/legados/extra: **{len({s.identifier for s in skills if s.scope != 'projeto'})}**",
        "",
    ]
    for scope_name, scopes in [("Skills do repositório", {"projeto"}), ("Skills pessoais, legadas e extras", {"pessoal", "legado", "alternativo", "extra"})]:
        selected = [s for s in skills if s.scope in scopes]
        parts.extend([f"## {scope_name}", "", "| ID | Nome/frontmatter | Descrição | Origem | Caminho |", "|---|---|---|---|---|"])
        if selected:
            for s in selected:
                parts.append(f"| `{text_field(s.identifier)}` | {text_field(s.name)} | {text_field(s.description) or '—'} | {text_field(s.source)} | `{text_field(normalized_path(s.path, repo), 120)}` |")
        else:
            parts.append("| — | Nenhuma skill encontrada | — | — | — |")
        parts.append("")
    grouped: dict[str, list[Skill]] = defaultdict(list)
    for s in skills:
        grouped[s.identifier].append(s)
    parts.extend(["## Duplicidades e diferenças", ""])
    duplicates = 0
    for name, group in sorted(grouped.items()):
        if len(group) < 2:
            continue
        duplicates += 1
        project_only = all(s.scope == "projeto" for s in group)
        same_hash = len({s.digest for s in group}) == 1
        status = "Espelho do projeto com conteúdo idêntico" if project_only and same_hash else "Conferir seleção, prioridade e conteúdo"
        parts.append(f"- `{text_field(name)}`: {status} ({len(group)} localizações).")
    if not duplicates:
        parts.append("- Nenhuma duplicidade encontrada.")
    parts.extend(["", "## Avisos", ""])
    warned = [(s, s.warning) for s in skills if s.warning]
    for s, warning in warned:
        parts.append(f"- `{text_field(s.identifier)}` ({text_field(s.source)}): {text_field(warning)}")
    if not warned:
        parts.append("- Nenhum aviso de metadados nesta varredura.")
    parts.extend([
        "", "## Como confirmar no agente", "",
        "- **Claude Code:** abra o projeto, verifique `/skills` e tente `/workflow-discover`.",
        "- **Codex:** abra o projeto, inspecione a lista de skills e tente `$workflow-discover`.",
        "- **OpenCode:** confirme as skills pelo comando/ferramenta de skill da sua versao.",
        "- Em caso de conflito de nome, confira o caminho efetivamente selecionado.",
        "- Se a skill existir no disco mas nao aparecer, confira a configuracao de permissao, frontmatter e versao; reinicie a sessao.",
        "", "## Fontes", "",
        "- https://code.claude.com/docs/en/skills",
        "- https://learn.chatgpt.com/docs/build-skills",
        "- https://opencode.ai/docs/skills/",
        "",
    ])
    return "\n".join(parts)


def main() -> int:
    parser = argparse.ArgumentParser(description="Inventario local de skills do repositorio e do usuario, somente leitura")
    default_repo = Path(__file__).resolve().parent.parent
    parser.add_argument("--repo", type=Path, default=default_repo, help="Diretorio raiz do repositorio")
    parser.add_argument("--output", type=Path, default=None, help="Arquivo Markdown de saida; por padrao .workflow/local-skills-inventory.md")
    parser.add_argument("--extra-root", action="append", type=Path, default=[], help="Diretorio adicional de skills a inventariar (pode repetir)")
    args = parser.parse_args()
    repo = args.repo.expanduser().resolve()
    if not (repo / ".agents").is_dir() and not (repo / ".claude").is_dir():
        parser.error("diretorio informado nao parece conter as pastas de skills do template")
    output = args.output.expanduser() if args.output else repo / ".workflow/local-skills-inventory.md"
    skills = collect(repo, args.extra_root)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(report(skills, repo), encoding="utf-8")
    print(f"Inventario salvo em: {output}")
    print(f"Arquivos SKILL.md encontrados: {len(skills)}; IDs distintos: {len({s.identifier for s in skills})}")
    print("Nao envie o inventario ao GitHub antes de revisar o conteudo.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
