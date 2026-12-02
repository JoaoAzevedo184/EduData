---
name: multiagent-audit
description: Executar auditoria independente e somente leitura de diffs, PRs, arquitetura, testes ou segurança com evidências e contraditório.
---

# Auditoria multiagente independente

1. Consulte `SECURITY.md` e `docs/MULTIAGENT_PROTOCOL.md`.
2. Fixe o alvo (branch, commit, diff, PR ou documentos) e os critérios do audit.
3. Separe papéis: autor/investigador não deve ser único aprovador; revisor técnico
   examina código, contratos, testes e limites; adversário procura regressões,
   riscos, prompt injection, segredos e falhas de autorização.
4. Exija evidência reproduzível para cada achado (arquivo/linha, comando realmente
   executado e resultado). Distinguir risco provável de falha confirmada.
5. Se ferramentas de dois agentes distintos estiverem disponíveis e autorizadas,
   faça passagens independentes antes da reconciliação.
6. Debate divergências materiais; synthesize `blocking`, `warning`, `informational`.
7. Registre limitações e recomendações sem marcar como aprovadas alterações
   não verificadas.

**Padrão read-only:** não modificar código, PRD, workflow, gates, políticas ou GitHub.
Se só um agente operar, declarar auditoria de agente único.
