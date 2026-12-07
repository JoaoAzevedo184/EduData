# ADR 0003 — Leitura física em Java antes do Spark

- Status: aceita
- Data: 06/12/2026

## Contexto e problema

F1-04 e F1-05 exigem rejeitar linhas com erro recuperável, registrar número da linha e motivo, e fechar o balanço `lidos = aceitos + rejeitados`. O leitor CSV do Spark completa ou corta campos em silêncio, troca byte inválido por U+FFFD e não informa o número da linha.

**Origem:** `T-006.md` (autorização de "leitura em Java antes do Spark" e riscos conhecidos).

## Alternativas consideradas

- **Leitor CSV do Spark** (modos `PERMISSIVE` ou `DROPMALFORMED`): rejeitado pelo risco de perda silenciosa de linhas.

## Decisão e justificativa

Uma passada sequencial em Java (`LeituraFisica`) classifica cada linha física antes de qualquer uso do Spark. O cabeçalho e as linhas usam o mesmo decoder estrito e o mesmo parser `univocity`.

## Impactos, riscos e revisão futura

- O balanço é exato e o log não traz conteúdo de linha.
- Campo entre aspas com quebra de linha é rejeitado (como no Spark sem `multiLine`).
- Hoje o Spark não lê o arquivo de entrada. Quando passar a ler, o arquivo será lido duas vezes; medir no T-025.
- **Pendente:** o T-013 decide como entregar ao Spark só as linhas aceitas.
