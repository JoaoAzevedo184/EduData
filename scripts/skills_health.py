#!/usr/bin/env python3
"""Diagnóstico sanitizado de skills, somente leitura; usa o inventário do template.

Importa collect() de scripts/inventory_skills.py. Não executa scripts das skills,
não modifica instalações e escreve apenas em .workflow/skills-health-local.md.
"""
from __future__ import annotations

from collections import Counter, defaultdict
from pathlib import Path
from inventory_skills import collect


def classify(skill) -> str:
    parts = skill.path.parts
    if any(p == '.gstack-desativado' or p.endswith('-desativada') or p.endswith('-desativado') for p in parts):
        return 'desativada'
    if '.staging' in parts or any(p.startswith('.replaced-') for p in parts):
        return 'staging'
    if skill.scope == 'projeto':
        return 'projeto'
    if '.system' in parts and '.codex' in parts:
        return 'sistema/legado (verificar)'
    if skill.scope in {'pessoal', 'alternativo', 'extra'}:
        return 'pessoal candidata'
    return 'legado (verificar)'


def main() -> None:
    repo = Path(__file__).resolve().parent.parent
    rows = collect(repo, [])
    groups = defaultdict(list)
    for s in rows:
        groups[classify(s)].append(s)
    active = groups['projeto'] + groups['pessoal candidata']
    collisions = []
    by_id = defaultdict(list)
    for s in active:
        by_id[s.identifier].append(s)
    for ident, items in sorted(by_id.items()):
        scopes = {i.scope for i in items}
        digests = {i.digest for i in items}
        if len(items) > 1 and (len(digests) > 1 or (len(scopes) > 1 and len(digests) > 1)):
            collisions.append((ident, len(items), len(digests), ', '.join(sorted(scopes))))
    lines = [
        '# Diagnóstico privado de skills', '',
        '> Arquivo local; não envie ao GitHub. Diretórios desativados não devem ser interpretados como skills carregadas.', '',
        f'- Arquivos SKILL.md encontrados: **{len(rows)}**',
        f'- IDs distintos incluindo cópias/inativos: **{len(set(x.identifier for x in rows))}**',
        f'- Candidatos ativos (projeto + pessoal fora de cache): **{len(active)} arquivos, {len(by_id)} IDs distintos**',
        '', '## Classificação por caminho', '',
        '| Categoria | Arquivos | IDs distintos |', '|---|---:|---:|',
    ]
    for k in ('projeto', 'pessoal candidata', 'desativada', 'staging', 'sistema/legado (verificar)', 'legado (verificar)'):
        v = groups[k]
        lines.append(f'| {k} | {len(v)} | {len(set(x.identifier for x in v))} |')
    lines.extend(['', '## Colisões/sobreposições de conteúdo', '',
                  'Diferenças de hash são indício para revisão, não prova de problema de carregamento.', ''])
    if collisions:
        lines.extend(f'- `{ident}`: {n} cópias, {h} conteúdos, escopos: {scope}' for ident,n,h,scope in collisions[:60])
        if len(collisions)>60: lines.append(f'- ...mais {len(collisions)-60} nomes com conteúdo divergente')
    else:
        lines.append('- Nenhuma encontrada nos arquivos candidatos.')
    lines.extend(['', '## Orientação', '',
                  '- Verifique resolução real no Claude, Codex e OpenCode; o scanner não observa execução.',
                  '- **Não apague automaticamente** pastas desativadas, staging ou sincronizadas; audite e faça backup se decidir limpar.',
                  '- Não use `git add -A` se seus inventários locais não estiverem ignorados.', ''])
    output = repo / '.workflow' / 'skills-health-local.md'
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text('\n'.join(lines), encoding='utf-8')
    print(f'Diagnostico gerado: {output.relative_to(repo)}')
    print(f'Candidatos ativos: {len(active)} arquivos / {len(by_id)} IDs; desativados: {len(groups["desativada"])} arquivos')

if __name__ == '__main__':
    main()
