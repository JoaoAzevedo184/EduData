---
name: workflow-to-tickets
description: Transformar uma spec aprovada em tickets verificáveis e registrar dependências e oportunidades seguras de paralelismo.
---

# Spec → tickets

1. Confirme que a spec foi aprovada, delimitada e tem critérios de aceite.
2. Divida em pequenas fatias verticais observáveis, não exclusivamente por camada (backend/frontend/database).
3. Para cada ticket: objetivo, escopo, arquivos ou módulos prováveis, critérios de aceite, primeiro teste a escrever, comando de verificação, riscos e dependências explícitas.
4. Desenhe o DAG de dependências, apontando tickets independentes e pontos de integração compartilhados.
5. Priorize primeiro uma fatia que percorra o sistema de ponta a ponta, se fizer sentido.
6. Gere rascunhos em `docs/tickets/<spec-id>/` usando `templates/ticket.md`.
7. Se o usuário preferir GitHub Issues, consulte `docs/ISSUE_TRACKER.md`. Só abra ou edite issues após autorização explícita.
8. Revise tickets que sejam microtarefas artificiais ou PRs grandes demais.

Não supor que a simples criação de tickets cria subagentes ou execução paralela.
