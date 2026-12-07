# ADR 0004 — Gold temporário e promoção atômica com reserva por `run_id`

- Status: aceita
- Data: 02/12/2026 (promoção); 06/12/2026 (reserva e diagnóstico)

## Contexto e problema

Uma falha não pode deixar Gold parcial nem sobrescrever Gold anterior. A spec define `run_id` e Gold temporário promovido só no sucesso. A primeira implementação derivava o temporário só do `run_id` e não protegia o intervalo entre a checagem do destino e o rename.

**Origem:** SPEC-001, "Camadas e saídas"; `T-005.md` (revisão do Codex, achados 1 e 3); `T-006.md` (diagnóstico em `data/runs/`).

## Alternativas consideradas

- **Temporário derivado só do `run_id`, sem reserva:** rejeitado na revisão do T-005, porque uma execução podia apagar o temporário de outra.

## Decisão e justificativa

- O Gold é gravado num temporário exclusivo (`.tmp-<run_id>-*`) e renomeado com `ATOMIC_MOVE` para `data/gold/<run_id>/`.
- Uma reserva `data/gold/.reserva-<run_id>`, criada atomicamente, cobre a checagem do destino e o rename.
- Destino existente ou reserva existente: a execução falha sem alterar nada.
- Cada execução apaga só o que ela criou. O Spark é encerrado antes da promoção.
- O diagnóstico de toda execução vai para `data/runs/<run_id>/`, com sufixo em caso de colisão.

## Impactos, riscos e revisão futura

- A ausência de `data/gold/<run_id>/` indica que nada foi publicado.
- Uma reserva órfã (processo morto) bloqueia aquele `run_id` até remoção manual.
- A atomicidade depende de temporário e destino no mesmo sistema de arquivos.
