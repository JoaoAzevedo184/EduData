---
name: workflow-implement-ticket
description: Implementar um ticket autorizado com teste primeiro, verificações e evidência, respeitando isolamento Git e escopo.
---

# Implementação de ticket

1. Leia `AGENTS.md`, `RULES.md`, spec e ticket aprovado.
2. Confira `git status`, branch, conflitos e dependências do ticket; não sobreponha mudanças alheias.
3. Em colaboração, use branch/worktree isolado se disponível e autorizado; nunca compartilhe o mesmo worktree de escrita.
4. Estabeleça a baseline de testes. Quando viável, faça RED (teste falhando pelo comportamento ausente), GREEN (menor implementação) e REFACTOR.
5. Execute verificações pertinentes e gates de `.workflow/gates.json`.
6. Revise o diff contra **requisitos** e **padrões do projeto**; registre testes executados, ausentes e motivos.
7. Relate a tarefa e solicite revisão independente. Pare se houver risco, conflito ou bloqueio.
8. Sem commit, push, PR ou merge não autorizados explicitamente.

Testes verdes não provam todos os requisitos; valide os critérios de aceite também.
