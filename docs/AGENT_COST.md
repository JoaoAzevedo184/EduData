# Uso eficiente de modelos e contexto

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

- Descoberta e arquitetura complexa: use modelo com raciocínio mais profundo quando houver decisões difíceis.
- Implementação pequena com spec clara: modelos mais rápidos podem ser suficientes.
- Gates, lint, formatting e testes: prefira scripts determinísticos, sem LLM.
- Revisão sensível: sessão independente, focada no diff e na spec.
- Não carregue todos os arquivos do repositório para cada ticket; forneça contexto mínimo relevante.
- Não execute dois revisores de IA para alterações triviais.
- Faça retro apenas em entregas com aprendizado real.
- Não escolha modelos pela marca: ajuste pela tarefa, custo, risco e disponibilidade real.
