---
name: multiagent-prd
description: Revisar PRDs com duas avaliações independentes, crítica fundamentada e síntese de divergências; usar quando o usuário pedir validação multiagente de produto.
---

# Revisão de PRD por agentes independentes

1. Leia `SECURITY.md`, `docs/MULTIAGENT_PROTOCOL.md` e o PRD indicado, preservando versão/commit.
2. Defina uma matriz: problema, persona, valor, MVP, fora de escopo, requisitos,
   métricas, critérios de aceite, viabilidade, riscos, privacidade e dependências.
3. Quando houver agentes distintos disponíveis e autorizados, solicite análises
   **separadas**, sem compartilhar os resultados da primeira rodada.
4. Consolidar achados com seção/linha, evidência, impacto e sugestão; apontar
   contradições, ambiguidades e requisitos não testáveis.
5. Usar `multiagent-debate` apenas para discordâncias de alto impacto.
6. Gerar relatório no formato `templates/multiagent-review.md` e pedir decisão
   humana para mudanças importantes no escopo.
7. Não alterar o PRD original, criar issue/PR ou executar outros agentes externos
   sem ferramenta apropriada e aprovação.

**Fallback:** se só existir um agente, faça uma única revisão adversarial e
identifique-a como análise única; não simule independência.
