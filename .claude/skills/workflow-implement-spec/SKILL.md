---
name: workflow-implement-spec
description: Coordenar uma spec pequena com tickets aprovados; usar execução sequencial por padrão e paralelismo somente com isolamento e coordenação disponíveis.
---

# Execução controlada de especificação

**Este arquivo descreve uma política, não implementa um runtime de subagentes.**

1. Exija spec e tickets aprovados, DAG sem ciclos e contrato de integração claro.
2. Avalie risco, quantidade de arquivos, testes e custo de revisão. Para escopo extenso, não use autonomia total: dividir em entregas revisáveis.
3. Se não houver suporte real a subagentes/worktrees/coordenação, execute **um ticket por vez** por meio de `workflow-implement-ticket`.
4. Se houver suporte real e autorização, escolha apenas tickets sem dependência pendente e sem escrita concorrente nos mesmos recursos. Cada implementador recebe contexto mínimo e worktree próprio.
5. Ao integrar, teste contratos entre tickets, execute gates, faça revisão global da spec e verifique critérios de aceite.
6. Mantenha limites de tentativas; erros não resolvidos → `blocked`, com registro de evidências.
7. Prepare resumo da alteração para `workflow-pr`; peça aprovação antes de publicar.

Não afirme que executou subagentes se a ferramenta não os executou. Sem merge, deploy nem alterações sensíveis automáticas.
