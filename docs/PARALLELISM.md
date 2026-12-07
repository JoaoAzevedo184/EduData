# Execução sequencial e paralela

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

**Modo padrão:** um implementador por tarefa, TDD, revisão e integração antes da próxima tarefa.

Só permitir paralelismo quando:
- spec/tickets e dependências estão aprovados;
- infraestrutura de subagentes e coordenação está realmente disponível;
- cada agente tem branch/worktree independente e limites de escrita;
- contratos de integração estão definidos e tarefas não competem pelos mesmos arquivos/recursos;
- gates de integração podem rodar no resultado final.

Não confunda paralelismo de execução com paralelismo de escrita no mesmo repositório.
Executar muitos tickets em um PR enorme aumenta custo de revisão.

**Sem orquestrador funcional:** use a skill `workflow-implement-spec` como checklist de sequência, não como promessa de automação.
