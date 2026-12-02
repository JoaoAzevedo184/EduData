---
name: workflow-to-spec
description: Consolidar decisões de descoberta em uma especificação pequena, testável e revisável sem implementar código.
---

# Descoberta → especificação

1. Leia decisões aprovadas, `docs/PROJECT_CONTEXT.md`, `docs/GLOSSARY.md` e o contrato atual da funcionalidade.
2. Redija em `docs/specs/<id>-<slug>.md` usando `templates/feature-spec.md`.
3. Especifique motivação, atores, comportamento, critérios de aceitação observáveis, cenários negativos, compatibilidade, risco e fora de escopo.
4. Faça correspondência entre cada requisito e pelo menos uma maneira plausível de verificar.
5. Destaque ambiguidades que impedem testes; não transforme hipóteses em decisões.
6. Mostre um resumo conciso das decisões para aprovação humana antes de decompor em tickets.
7. Se tracker for GitHub, prepare a issue de especificação; **só publique no GitHub após autorização de escrita**.

Especificação local é fonte versionável; issue rastreia progresso, não precisa duplicar toda a documentação.
