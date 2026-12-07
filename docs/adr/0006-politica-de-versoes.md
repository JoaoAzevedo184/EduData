# ADR 0006 — Política de versões do software

- Status: aceita
- Data: 06/12/2026

## Contexto e problema

O projeto precisa numerar entregas antes de o MVP existir, e o PRD já tem numeração própria.

**Origem:** `CHANGELOG.md`, "Política de versões (aprovada em 06/12/2026)"; sufixo `-SNAPSHOT`: commit `442758f` (primeiro `pom.xml`) e `T-029.md`.

## Alternativas consideradas

Não registrada.

## Decisão e justificativa

- Versionamento Semântico, começando em 0.1.0. A versão do software não é a versão do PRD.
- Até o fim do MVP P0, `0.y.z`. O *minor* sobe ao concluir um marco, definido pelo resultado; o *patch*, em correções.
- A 1.0.0 sai quando o T-028 estiver concluído. Publicar resultados exige autorização separada.

A lista de marcos fica só no `CHANGELOG.md`.

O `pom.xml` já usava `-SNAPSHOT` antes do primeiro release do código (`0.1.0-SNAPSHOT`, criado no T-003); o T-029 define `0.3.0-SNAPSHOT`. A política aprovada não menciona esse sufixo.

## Impactos, riscos e revisão futura

- Em `0.y.z`, a API e as saídas podem mudar sem aviso.
- A versão do `pom.xml` aparece em `metadados.json` (`versoes.aplicacao`).
