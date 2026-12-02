---
name: code-review
description: Revisar alterações e evidências com foco em requisitos, segurança, regressões e gates, sem modificar código automaticamente.
---

# Independent code review

1. Leia `AGENTS.md`, `RULES.md`, spec/plano e o diff solicitado.
2. Trabalhe em modo somente leitura; não altere arquivos sem pedido explícito.
3. Priorize defeitos observáveis: bugs, regressões, segurança, contratos, testes e desvio de escopo.
4. Diferencie evidências executadas de resultados relatados pelo implementador.
5. Apresente cada achado com arquivo/linha quando possível, severidade, impacto e correção sugerida.
6. Indique quais critérios de aceite ainda não estão demonstrados.
7. Se não encontrar achados, diga que a revisão não é prova de ausência de erros.
8. Não aprove merge/deploy automaticamente.
