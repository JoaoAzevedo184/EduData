---
name: workflow-pr
description: Preparar descrição revisável de pull request com visão da mudança, evidências reais, risco, reversibilidade e pendências.
---

# Preparação de PR

1. Leia spec, tickets, diff completo e resultados de gates disponíveis.
2. Descreva o comportamento alterado em poucas linhas, sem confundir intenção com verificação.
3. Inclua evidência antes/depois quando aplicável, comandos, resultados e limitações.
4. Classifique alcance (blast radius): módulos, consumidores, dados e infra impactados.
5. Classifique reversibilidade: fácil de desfazer, rollback com cuidado ou irreversível; explique a estratégia.
6. Informe migrações, flags, sequenciamento de deploy e ações humanas necessárias.
7. Use `.github/PULL_REQUEST_TEMPLATE.md`; peça uma revisão independente do diff.
8. Só crie/atualize PR após autorização. Não faça merge automaticamente.
