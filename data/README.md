# `data/` — dados locais do EduData

Esta pasta guarda os dados do pipeline na máquina local. **Tudo aqui, exceto este arquivo, fica fora do Git** (`.gitignore`: `data/*` e `!data/README.md`; `results/` também é ignorado). O gate `data-fora-do-git` verifica isso.

## Camadas

| Pasta | Conteúdo | Vai para o Git? |
|---|---|---|
| `data/bronze/` | Arquivos originais do INEP, sem alteração, com metadados e SHA-256 | **Nunca** |
| `data/silver/` | Dados tipados, validados e filtrados (Parquet) | **Nunca** |
| `data/gold/<run_id>/` | Agregados e métricas de cada execução | Não diretamente; ver abaixo |
| `data/runs/<run_id>/` | Diagnóstico de cada execução, com ou sem sucesso: `balanco_fisico.csv` e `metadados.json`, sem conteúdo de linha | **Nunca** |
| `data/sample/` | Amostra extraída pelo responsável para o teste de ponta a ponta | **Nunca** |
| `data/tmp/` | Arquivos temporários do Spark (`spark.local.dir`) | **Nunca** |

## Regras

- **Bronze e Silver nunca vão para o Git.** Contêm microdados.
- Só **agregados Gold revisados** podem ser publicados, copiados de `results/` para uma pasta separada de publicados (nome definido no ticket T-028), depois da revisão conjunta (SPEC-001, F4-07). Publicação é push para o GitHub público ou qualquer artefato compartilhado.
- Agentes de IA não leem linhas de Bronze ou Silver e não as colam em prompts. Trabalham só com fixtures sintéticas e agregados Gold (SPEC-001, TX-04).
- Este arquivo (`data/README.md`) é o único versionado nesta pasta.

Origem: `docs/specs/001-edudata-mvp.md` (F1-01, TX-04) e `docs/project/PRD.md` §9.4 e §11.
