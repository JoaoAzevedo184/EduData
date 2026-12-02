---
name: workflow-discover
description: Entrevistar sobre uma ideia ou alteração, descobrir requisitos, limites, linguagem do domínio e decisões em aberto antes da especificação.
---

# Descoberta orientada por perguntas

1. Leia `docs/PROJECT_CONTEXT.md` e os trechos de código realmente pertinentes.
2. Identifique o problema, usuários, resultado observável e alternativas plausíveis.
3. Faça perguntas priorizadas, de preferência em grupos pequenos; não despeje um formulário longo.
4. Desafie ambiguidades, casos extremos, erros, autorização, privacidade, requisitos não funcionais e dependências.
5. Reflita as decisões tomadas e separe **confirmado**, **hipótese** e **pendente**.
6. Atualize `docs/GLOSSARY.md` apenas com termos estáveis e claros; proponha ADR para decisão arquitetural significativa.
7. Produza um resumo de descoberta usando `templates/discovery.md`.
8. **Pare antes de implementar**. Não declare pronto para especificar se decisões bloqueantes continuarem abertas.

Não adicione requisitos por inferência. Se a pessoa aprovar o escopo, encaminhe para `workflow-to-spec`.
