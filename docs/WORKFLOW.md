# Workflow orientado por especificação, TDD e gates

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

Os arquivos `.md` orientam agentes; **não são um agendador**. Ferramentas externas, hooks e CI executam verificações concretas. Orkestr segue como integração futura.

## Fluxo principal

`descoberta → spec → tickets (DAG) → implementação → testes/gates → revisão → PR → retro`

| Etapa | Skill | Saída verificável | Ação remota? |
|---|---|---|---|
| Descoberta | `workflow-discover` | decisões e lacunas, glossário/ADR quando necessário | não |
| Especificação | `workflow-to-spec` | `docs/specs/*.md` com critérios | GitHub Issue somente autorizada |
| Tickets | `workflow-to-tickets` | tarefas testáveis e dependências | GitHub Issues somente autorizadas |
| Implementação | `workflow-implement-ticket` | diff e RED-GREEN-REFACTOR | não por padrão |
| Spec inteira | `workflow-implement-spec` | integração e evidências; sequência por padrão | não por padrão |
| Revisão | `code-review` | achados separados por requisitos/padrões | não |
| Pull request | `workflow-pr` | resumo, prova e risco de merge | criar PR somente autorizado |
| Retrospectiva | `workflow-retro` | melhorias e remoções propostas | não |

## Modos

- **Lightweight:** pequena correção/documentação: problema claro, diff e checks relevantes; não exigir documentação artificial.
- **Standard:** feature: descoberta se necessário, spec aprovada, tickets, testes, revisão e PR.
- **Critical:** auth, dados sensíveis, infra, produção e migrações: Standard mais risco, revisão independente, gates adequados e aprovações explícitas.

## Aprovações

Antes de implementar mudança não trivial: aceitar spec e plano/tickets. Antes de commit, push, criar issue/PR, merge, deploy, ações destrutivas, alterações em regras/gates e operações com dados reais: solicitar autorização específica. Permissões técnicas devem reforçar limites; o prompt sozinho não impõe proteção.

## Verificação

Escreva testes que observem critérios de aceite. Para novos comportamentos testáveis, prefira RED → GREEN → REFACTOR; testes prévios e regressões devem continuar passando. Rode o comando apropriado registrado em `docs/VERIFICATION.md` e gates em `.workflow/gates.json`. Guarde evidências em `templates/evidence.md`. Verde não significa seguro nem pronto para produção.

## Distribuição de tarefas

Defina dependências explícitas para evitar trabalho paralelo inconsistente. Leia `docs/PARALLELISM.md`. Não use autonomia sobre specs grandes sem dividir em entregas revisáveis. Agentes revisores não devem aprovar suas próprias alterações sensíveis.

## Quando bloquear

Pare por requisito faltante, risco fora de escopo, permissão ausente, conflito de worktree ou gate falho sem causa clara. Registre evidência e peça decisão humana. Não invente sucesso nem faça retries infinitos.
