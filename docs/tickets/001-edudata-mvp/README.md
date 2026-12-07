# Tickets da SPEC-001 — EduData MVP P0

- **Spec:** `docs/specs/001-edudata-mvp.md` (status `approved`), SHA-256 `0981cc4fa23d0e5e1fc6f2959e4c9c255c92c2c42ceeed8742e0101bd69c4b02`
- **Tracker:** tickets locais (`docs/ISSUE_TRACKER.md`, padrão). Nenhuma GitHub Issue foi criada.
- **Execução:** desenvolvimento solo e sequencial. Criar estes arquivos não inicia subagentes nem execução paralela (`docs/PARALLELISM.md`).
- **Status de todos os tickets:** `approved` (aprovados pelo responsável em 02/12/2026; valor do vocabulário `draft | approved | blocked | done` do template); o T-029 foi aprovado em 07/12/2026. Os tickets bloqueados pelo F0 continuam dependendo do registro de T-010 para começar.
- **Regra T-017 a T-020:** executar somente com fixtures sintéticas até o T-021 (protocolo congelado) estar concluído.

## Ordem sugerida de execução

A numeração já é a ordem sugerida. Todo ticket depende apenas de tickets de número menor. Exceção na ordem: o T-029, criado depois, não tem dependências e é executado antes do T-009.

| # | Ticket | Executor | Modo | Exige autorização | Depende de |
|---|---|---|---|---|---|
| 1 | T-001 `data/` e `results/` fora do Git + gate `data-fora-do-git` | AGENTE | lightweight | gates | — |
| 2 | T-002 JDK 21 instalado | **HUMANO** | lightweight | — | — |
| 3 | T-003 Esqueleto Maven, wrapper, Spark 4.3.0, smoke test | AGENTE | standard | gates; download de dependências | T-001, T-002 |
| 4 | T-004 `PROJECT_CONTEXT.md` e `GLOSSARY.md` | AGENTE | lightweight | aprovação do rascunho | — |
| 5 | T-005 `run_id`, contrato do arquivo, Gold promovido | AGENTE | standard | — | T-003 |
| 6 | T-006 Erro de linha, balanço físico, limite de 1%, logs | AGENTE | standard | gate | T-005 |
| 7 | T-007 Supressão e supressão complementar | AGENTE | standard | — | T-003 |
| 8 | T-008 CI com JDK 21 + `./mvnw verify` | AGENTE | standard | **sim (CI)** | T-003, T-006 |
| 9 | T-009 Download do pacote e do dicionário ENEM 2024 | **HUMANO** | critical | dados reais | T-001 |
| 10 | T-010 Registro do F0 (caminho G/N) | **HUMANO** (agente redige a partir do dicionário e de agregados) | critical | dados reais | T-009 |
| 11 | T-011 Amostra de ~50 mil linhas | **HUMANO** (agente escreve o script) | critical | dados reais | T-010 |
| 12 | T-012 Mapeamento real, contrato real, verificação da Bronze | AGENTE | standard | — | T-006, T-010 |
| 13 | T-013 Elegibilidade e balanço de elegibilidade | AGENTE | standard | — | T-012 |
| 14 | T-014 Validação e Silver | AGENTE | standard | — | T-013 |
| 15 | T-015 Duplicatas (conforme o F0) | AGENTE | standard | aprovação da regra | T-010, T-013 |
| 16 | T-016 Caminho G/N, RF-05 e RF-13 | AGENTE | standard | — | T-007, T-013 |
| 17 | T-017 Padronização, K-Means, Silhouette, escolha de k | AGENTE | standard | — | T-014 |
| 18 | T-018 Perfis e treineiros (G/N) | AGENTE | standard | — | T-007, T-016, T-017 |
| 19 | T-019 H1, H2 (só G) e H3 | AGENTE | standard | — | T-007, T-016, T-017 |
| 20 | T-020 Reprodutibilidade (pareamento e tolerâncias) | AGENTE | standard | — | T-017 |
| 21 | T-021 Protocolo declarado e guarda por SHA-256 | AGENTE | critical | aprovação do protocolo | T-010, T-015, T-017 |
| 22 | T-022 CSV Gold suprimidos, manifesto, verificação TX-03 | AGENTE | standard | — | T-016, T-018, T-019 |
| 23 | T-023 Quatro gráficos XChart com CSV | AGENTE | standard | gate | T-022 |
| 24 | T-024 Relatório estático e busca de termos | AGENTE | standard | — | T-023 |
| 25 | T-025 Baseline com a amostra pequena | **HUMANO** | critical | dados reais | T-011, T-024 |
| 26 | T-026 Execução dupla na base real | **HUMANO** | critical | **sim (dados reais)** | T-020, T-021, T-025 |
| 27 | T-027 README de ponta a ponta e limitações | AGENTE (execução offline pelo responsável) | standard | — | T-026 |
| 28 | T-028 Revisão conjunta, teste de compreensão, checklists | **HUMANO** | critical | nenhuma publicação antes; publicação exige autorização separada | T-027 |
| 29 | T-029 Documentação: arquitetura, ADRs, SECURITY/AGENTS | AGENTE | lightweight | aprovação do conteúdo | — |

## DAG de dependências

```text
T-001 ──► T-003, T-009
T-002 ──► T-003
T-003 ──► T-005, T-007, T-008
T-005 ──► T-006
T-006 ──► T-008, T-012
T-007 ──► T-016, T-018, T-019
T-009 ──► T-010
T-010 ──► T-011, T-012, T-015, T-021
T-011 ──► T-025
T-012 ──► T-013
T-013 ──► T-014, T-015, T-016
T-014 ──► T-017
T-015 ──► T-021
T-016 ──► T-018, T-019, T-022
T-017 ──► T-018, T-019, T-020, T-021
T-018 ──► T-022
T-019 ──► T-022
T-020 ──► T-026
T-021 ──► T-026
T-022 ──► T-023 ──► T-024 ──► T-025 ──► T-026 ──► T-027 ──► T-028 ──► (publicação, fora destes tickets)
T-004: independente
T-029: independente
```

- **Independentes:** T-004 (a qualquer momento); T-002 (em paralelo a T-001, por ser ação humana); T-007 e T-008 só dependem do esqueleto.
- **Antes do F0** (decisão P-07): T-001 a T-008. Nenhum download antes de T-001.
- **Bloqueados pelo F0** (nomes de campos, códigos, duplicatas, geografia, decisão f): T-011 a T-016 e T-021. Esses tickets não trazem detalhes inventados; o conteúdo vem do registro de T-010.
- **Pontos de integração compartilhados:** a configuração de mapeamento de colunas (T-005 → T-012); o módulo de supressão (T-007 → T-016, T-018, T-019, T-022); os metadados de execução e o `manifest.json` (T-005 → T-017, T-021, T-022); o teste do sentinela de logs (T-006), que passa a cobrir as etapas novas à medida que o pipeline da fixture cresce.
- **Primeira fatia de ponta a ponta:** T-005 (configuração → contrato → Gold promovido) com fixtures sintéticas.

## Tickets HUMANO

T-002 (JDK 21), T-009 (download), T-010 (registro do F0), T-011 (amostra), T-025 (baseline), T-026 (base real), T-028 (revisão conjunta e teste de compreensão). Em T-010, T-011 e T-025 o agente prepara roteiro, script ou texto a partir de documentação pública e agregados; quem executa é o responsável.

## Tickets que exigem autorização

- **Alteração de gates** (`.workflow/gates.json`, `docs/VERIFICATION.md`): T-001, T-003, T-006, T-023.
- **CI:** T-008 (ticket separado; preserva `actions/checkout@v6.0.3`).
- **Dados reais:** T-009, T-010, T-011, T-025, T-026 (T-026 com autorização específica).
- **Aprovação de conteúdo:** T-004 (rascunho), T-029 (documentação), T-015 (regra de duplicatas), T-021 (protocolo).
- **Publicação:** só depois de T-028, com autorização separada.

## Cobertura requisito da spec → ticket(s)

| Requisito | Ticket(s) |
|---|---|
| F0-01 | T-009 |
| F0-02 a F0-11 | T-010 |
| F0-12 | T-010 (registro), T-012 (aplicação) |
| F1-01 | T-001 |
| F1-02 | T-003 |
| F1-03 | T-005 (fixtures provisórias), T-012 (nomes reais) |
| F1-04 | T-006 (`CAMPOS_INCORRETOS`, `TIPO_INVALIDO`, limite de 1%), T-012 (`CODIGO_DESCONHECIDO`) |
| F1-05 | T-006 |
| F1-06 | T-011 (amostra), T-025 (execução e métricas) |
| F1-07 | T-009 (SHA-256 de origem), T-012 (verificação a cada execução) |
| F1-08 | T-005 (logs por etapa), T-006 (teste do sentinela) |
| F2-01 a F2-04 | T-013 |
| F2-05 | T-015 |
| F2-06, F2-07 | T-014 |
| F2-08, F2-09 | T-016 |
| F2-10 | T-027 (texto), T-028 (checklist) |
| F3-01 | T-021 (protocolo e guarda), T-026 (evidência na base real) |
| F3-02 a F3-05 | T-017 |
| F3-06, F3-07 | T-018 |
| F3-08 a F3-10 | T-019 |
| F3-11 | T-020 (a, b), T-026 (c) |
| F4-01 a F4-03 | T-023 |
| F4-04 | T-022 |
| F4-05 | T-024 |
| F4-06 | T-022 |
| F4-07, F4-08 | T-028 |
| F4-09 | T-024 (busca automática), T-028 (checklist) |
| F4-10 | T-027 |
| TX-01, TX-02 | T-007 |
| TX-03 | T-007 (utilitário G/N), T-016 (RF-13), T-022 (todos os CSVs) |
| TX-04 | T-001, T-006 (gate e sentinela), T-026 (declaração); regra válida para todos os tickets |
| TX-05 | T-003 (configuração), T-025, T-026 |
| Decisão P-04 (CI) | T-008 |
| Decisão P-05 (amostra) | T-011 |
| Decisão P-09 (contexto e glossário) | T-004 |

Nenhum requisito P0 da spec ficou sem ticket. A publicação em si (cópia dos agregados revisados para a pasta de publicados e push) não é requisito da spec; fica fora destes tickets e exige autorização separada depois de T-028.
