# ADR 0005 — `dependency:build-classpath` no lugar de dependências copiadas

- Status: aceita
- Data: 06/12/2026

## Contexto e problema

A SPEC-001 (P-T3) diz que `scripts/run-pipeline.sh` chama `java` com o classpath das dependências copiadas.

**Origem:** `T-005.md` (decisão humana de 06/12/2026).

## Alternativas consideradas

- **Copiar as dependências** (`copy-dependencies`, como no texto da spec): substituída por decisão do responsável.

## Decisão e justificativa

O Maven gera `target/classpath.txt` (`dependency:build-classpath`, fase `process-classes`, escopo `runtime`) e o script o lê. Nada é copiado.

## Impactos, riscos e revisão futura

- O classpath aponta para o repositório local do Maven, então o script roda na máquina que fez o build.
- Antes de executar é preciso rodar `./mvnw -B -ntp package`.
- **Pendente:** atualizar o texto da P-T3 na próxima revisão da spec.
