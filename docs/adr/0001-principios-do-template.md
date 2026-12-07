# ADR 0001 — Template independente do Orkestr

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

- Status: aceito para o template inicial
- Decisão: instruções de agentes em Markdown, skills portáveis, gates determinísticos com scripts e CI, aprovação humana para ações sensíveis.
- Por quê: começar a trabalhar já, manter baixa complexidade e permitir migração futura.
- Consequências: parte do processo será manual; scripts atuais validam principalmente a estrutura e não são um motor de políticas.
