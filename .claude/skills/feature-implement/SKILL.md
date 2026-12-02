---
name: feature-implement
description: Implementar tarefas já aprovadas, executar verificações reproduzíveis e relatar resultados sem ampliar o escopo.
---

# Feature implementation

1. Leia `AGENTS.md`, `RULES.md` e a spec/plano aprovados.
2. Identifique uma tarefa claramente delimitada e confira o estado do git/worktree.
3. Faça o patch mínimo; preserve alterações não relacionadas.
4. Escreva/atualize testes que provem os critérios de aceite afetados.
5. Rode verificações relevantes em `docs/VERIFICATION.md`; execute gates configurados que sejam pertinentes.
6. Se um gate falhar, corrija a causa, não o gate. Se persistir ou extrapolar escopo, interrompa e reporte bloqueio.
7. Informe arquivos, comandos/resultados, riscos e pendências usando `templates/evidence.md` como referência.
8. Solicite revisão. Não faça commit, push, merge ou deploy sem autorização humana explícita.
