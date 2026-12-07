# ADR 0008 — Códigos de saída do pipeline (0/1/2/3)

- Status: aceita
- Data: 06/12/2026

## Contexto e problema

Quem lança o pipeline precisa saber, pelo código de saída, se o Gold foi publicado. Uma falha depois do rename não pode parecer uma falha sem publicação.

Evolução registrada:

1. **T-005, primeiras correções:** uma falha de limpeza depois de publicar saía com 2, o mesmo código de "sem Gold".
2. **T-005, segunda rodada:** criado o código 3, "Gold publicado, limpeza falhou".
3. **T-006:** o 3 passou a incluir falha de diagnóstico. O `T-005.md` descreve o sentido anterior e não foi editado.
4. **T-006:** falha ao criar `data/runs/<run_id>/` ficou com 2, por ser falha de E/S, como a de criar `data/gold/`.

**Origem:** `T-005.md` (segunda rodada de verificação); `T-006.md` (segunda rodada de decisões e "Limitação conhecida").

## Alternativas consideradas

- **Usar 2 para falha posterior à publicação:** rejeitada na revisão do T-005.
- **Usar 1 para falha ao criar a pasta de diagnóstico:** considerada e não adotada (T-006).

## Decisão e justificativa

| Código | Significado |
|---|---|
| 0 | Sucesso, Gold publicado |
| 1 | Erro inesperado |
| 2 | Falha sem Gold publicado: contrato; limite de 1% de linhas rejeitadas; E/S, inclusive de diretórios (`gold/`, `runs/`); reserva ou colisão de `run_id`; argumento inválido; pré-requisito do script |
| 3 | Gold publicado, mas houve falha posterior de limpeza ou de diagnóstico |

## Impactos, riscos e revisão futura

- Com 3, o Gold existe e pode ser usado. Na falha de limpeza, `.tmp-*` e `.reserva-*` são removidos à mão.
- **Limitação:** arquivo de configuração inexistente sai com 1, embora seja uma falha previsível. A configuração é lida antes do `run_id`, então também não há diagnóstico. Correção deixada para um ticket futuro.
- O bloqueio pelo auditor (ADR 0007), quando implementado, usará o código 2.
