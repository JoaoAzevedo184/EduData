# Fronteira com Orkestr — integração futura

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

## O template já oferece

- Documentação de regras e estados, modelos de spec/tickets/retro, skills de execução guiada.
- Gates locais determinísticos e CI genérico do template.
- Evidências relatadas e convenções de approval no plano de governança.

## O Orkestr deverá assumir, quando existir contrato de integração

- Persistência de estados, DAG de tickets, agendamento e atribuição de subagentes.
- Worktrees isolados, integração automática controlada e tratamento de conflitos.
- Policy enforcement de fato, gates independentes, retries e aprovações auditáveis.
- Evidência vinculada ao commit e execução, medição de custo/contexto.
- Coordenação de revisões e rollback com decisões humanas.

## Restrição

Nenhum desses itens de runtime está implementado neste template. Não criar uma camada de orquestração concorrente sob `.workflow/` sem decisão explícita. O `RULES.md` e os gates não podem ser alterados pelo executor para aprovar sua própria tarefa.
