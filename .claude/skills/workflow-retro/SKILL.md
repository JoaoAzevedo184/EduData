---
name: workflow-retro
description: Revisar resultados de uma entrega para propor melhorias objetivas no processo, skills, regras, documentação e feedback loops.
---

# Retrospectiva baseada em evidências

1. Reúna spec, tickets, logs disponíveis, tempo/retrabalho relatado e comentários de revisão, evitando segredos.
2. Compare previsto e ocorrido: gaps, suposições, falhas de testes, conflitos e desperdício de contexto.
3. Identifique no máximo três melhorias com alto impacto e custo justificado; classifique como **adicionar**, **corrigir** ou **remover** regra/processo.
4. Registre em `docs/retros/<data>-<slug>.md` pelo `templates/retro.md`.
5. Proponha mudanças de `AGENTS.md`, `RULES.md`, gates ou CI apenas mediante aprovação humana.
6. Evite acumular regras redundantes ou obsoletas; novas regras devem ter exemplo e mecanismo de validação quando possível.

Uma retrospectiva gera propostas; ela não modifica automaticamente a governança.
