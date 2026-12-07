# ADR 0007 — Supressão mais rígida que a spec, auditor de recuperação e bloqueio na publicação

- Status: aceita. **O bloqueio na publicação está aprovado e pendente (T-016, T-022).**
- Data: 06/12/2026

## Contexto e problema

TX-01 e TX-02 definem a regra dos 30 e a supressão complementar. Os passos da spec deixam casos em que um valor suprimido é recalculado, e "0 ou ≥ 2 supressões por soma" não impede recuperar uma célula combinando várias somas.

**Origem:** `T-007.md` (decisões e revisão do Codex); `T-016.md` e `T-022.md` (critérios do bloqueio); `docs/PROJECT_CONTEXT.md`, "Ajustes para a próxima revisão da spec/PRD".

## Alternativas consideradas

- **Seguir só o algoritmo da spec:** rejeitada, porque permitia recalcular valores.
- **Suprimir mais células automaticamente quando o auditor acusa:** rejeitada; a decisão é bloquear.
- **Declarar as somas intercalando linha e coluna:** não adotada; a ordem muda o resultado.
- **Calcular limites mínimo e máximo por célula:** em aberto, a decidir nos T-016 e T-022 com a tabela real.

## Decisão e justificativa

Regras mais rígidas que a spec (`Supressao`, implementadas):

1. Se as parcelas suprimidas somam 0, suprimir mais uma.
2. Proporção exige também `denominador − numerador ≥ 30`.
3. Subtotal suprimido recebe supressão complementar nas parcelas.

As somas são declaradas na ordem: linhas, colunas, depois subtotais e totais gerais.

Auditor (`AuditorRecuperacao`, implementado): detecta células recuperáveis pela combinação das somas declaradas, sem suprimir a mais.

Bloqueio (**aprovado, não implementado**): na execução real, se uma célula com menos de 30 registros for recuperável, a publicação falha sem Gold, com saída 2 e mensagem só com os ids.

## Impactos, riscos e revisão futura

- Mais células ficam suprimidas, e uma tabela pequena pode perder quase tudo.
- Uma tabela pode ser impedida de publicar.
- O auditor não detecta deduções por não negatividade ou por intervalos, somas não declaradas, relações com médias e proporções, arredondamento nem combinações entre tabelas.
- Só é protegido o que for declarado por quem chama.
- Hoje o módulo não está ligado ao pipeline.
