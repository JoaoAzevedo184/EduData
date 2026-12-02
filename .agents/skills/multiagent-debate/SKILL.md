---
name: multiagent-debate
description: Facilitar debate técnico estruturado entre análises divergentes de PRD, arquitetura ou implementação, com critérios, evidências e decisão humana.
---

# Debate adversarial orientado por evidências

1. Identifique a decisão concreta e ao menos duas alternativas plausíveis.
2. Defina critérios antes do debate: segurança, complexidade, desempenho,
   manutenção, custo, prazo, reversibilidade e requisitos do PRD.
3. Colete posições independentes (quando possível, de agentes distintos),
   com prós, contras, premissas e evidências verificáveis.
4. Realize uma rodada de contrapontos: cada lado responde às principais críticas
   do outro e declara em que condições mudaria de posição.
5. Produza uma síntese: fatos em comum, trade-offs, incertezas, riscos e
   proposta recomendada com justificativa.
6. **Não** tratar votação/consenso de modelos como prova; decisões de produto,
   risco e arquitetura relevante requerem aprovação humana.
7. Use `templates/multiagent-review.md` para registrar divergências e decisão.

Sem acesso a agentes externos, explique que o resultado é debate simulado de
perspectivas dentro de um único modelo, não revisão independente multiagente.
