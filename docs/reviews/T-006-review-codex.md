# T-006 — Revisão independente (Codex)

Texto original das duas rodadas de revisão do Codex, em sessões separadas, somente leitura, com a skill `.agents/skills/code-review/SKILL.md` do projeto. Data: 06/12/2026.

## Revisão

O T-006 passou nos 42 testes Java e nos 8 gates, mas a revisão encontrou três problemas funcionais. Reproduzi uma rejeição indevida no limite de 1 MiB com CRLF, a publicação de Gold com um cabeçalho malformado que foi truncado e a perda de informações no diagnóstico de falhas posteriores à publicação.

Carreguei exclusivamente a skill `.agents/skills/code-review/SKILL.md` do projeto. Revisei o diff não commitado de `feat/t006-erros-de-linha`, incluindo os arquivos novos, contra o T-006, a SPEC-001, o glossário e o T-005 integrado.

### Achados

1. **Média — O CRLF muda a classificação de um registro de exatamente 1 MiB.** O mesmo registro sintético saiu com `0` e foi aceito com LF. Com CRLF, virou `CAMPOS_INCORRETOS` e derrubou a execução com saída `2`. O leitor conta o `CR` antes de verificar o limite e só o remove na classificação, etapa que a linha marcada como longa já não alcança. Aplique o limite aos bytes do registro, exclua o terminador e teste a fronteira com LF e CRLF. LeituraFisica.java:86 · LeituraFisica.java:121
2. **Média — O contrato pode aceitar um cabeçalho malformado depois de truncá-lo.** Usei um cabeçalho com todas as colunas obrigatórias no prefixo e uma aspa sem fechamento além de 1 MiB. O script retornou `0` e publicou Gold com balanço zerado. O leitor entrega ao parser apenas o prefixo e acrescenta um LF, sem informar que descartou parte do cabeçalho. Esse truncamento já existia no T-005. Ao atingir o limite, confirme que o próximo byte encerra o cabeçalho e, se houver conteúdo restante, rejeite com diagnóstico explícito. ContractValidator.java:85 · ContractValidator.java:125
3. **Média — A saída `3` preserva o Gold, mas pode ocultar parte do diagnóstico.** Bloqueei apenas `balanco_fisico.csv` e confirmei que o Gold ficou completo e o código foi `3`. Mesmo com o diretório gravável, `metadados.json` ficou ausente porque as duas escritas estão no mesmo bloco. Com falha só na limpeza, o JSON gravou `resultado: sucesso` sem registrar a falha. Ao induzir as duas falhas, o console informou apenas a de limpeza. Tente gravar cada artefato separadamente e registre o estado da publicação e todas as falhas posteriores no diagnóstico disponível e no `stderr`. Pipeline.java:146 · Pipeline.java:249
4. **Baixa — A referência a `CODIGO_DESCONHECIDO` aponta para o ticket errado.** O T-006 remete ao T-011, que trata da extração da amostra. A aplicação dos domínios reais e o motivo `CODIGO_DESCONHECIDO` estão no T-012. T-006.md:15 · T-012.md:15

### Verificações executadas

* Rodei `./mvnw -B -ntp verify`, `python3 scripts/run_gates.py --mode standard` e `scripts/run-pipeline.sh` com `EDUDATA_XMX=512m`, `local[2]` e diretórios externos ao repositório, em sequência. 42 testes Java, 21 testes Python e 8 gates passaram. `git diff --check` passou.
* O balanço fechou para arquivo só com cabeçalho, linha em branco final, CRLF e última linha sem LF. `1/100` passou. `2/100` e `1/99` saíram com `2`, sem Gold, com balanço em `runs/` e `leitura_executada=true`. Falha de contrato antes da leitura e colisão registraram zeros com `false`. A repetição criou `.2` e preservou o diagnóstico e o Gold anteriores.
* Confirmei a precedência `ENCODING_INVALIDO` → `CAMPOS_INCORRETOS` → `TIPO_INVALIDO` e a exceção da linha acima de 1 MiB com byte inválido. Com 150 rejeições, saíram exatamente 100 registros, um aviso e os totais corretos por motivo.
* A sentinela não apareceu nos logs nem nos artefatos examinados. O controle positivo via Log4j passou em subprocesso. O gate rejeitou `.show(` com código `1` e uma busca em diretório ilegível com `2`, usando diretórios temporários.
* Os testes do T-005 confirmaram a reserva, a preservação de destino existente e a promoção atômica. A falha posterior de limpeza ou diagnóstico manteve Gold e retornou `3`. A configuração inexistente retornou `1` e não gerou diagnóstico, conforme a limitação já registrada no ticket.

As escritas da revisão ficaram em `target/` e em diretórios temporários. Sem commit ou push.

## Verificação final

Os quatro achados do T-006 estão resolvidos. Rodei ./mvnw -B -ntp verify e, depois que terminou, python3 scripts/run_gates.py --mode standard. Passaram 51 testes Java, 21 testes Python e os 8 gates, sem falhas.

| Achado | Classificação | Evidência |
|---|---|---|
| Fronteira de 1 MiB com LF e CRLF | Resolvido | Com ambos os terminadores, um registro de exatamente 1 MiB foi aceito e publicou Gold com saída 0. Com 1 MiB + 1 byte, foi rejeitado como CAMPOS_INCORRETOS. Como era o único registro, a execução saiu com 2, sem Gold. |
| Cabeçalho com conteúdo após 1 MiB | Resolvido | Um cabeçalho com aspa aberta depois do limite saiu com 2, informou cabeçalho acima do limite e não criou Gold. O diagnóstico registrou leitura_executada=false. |
| Falha posterior à publicação | Resolvido | Bloqueei só o CSV, só a limpeza da reserva e os dois juntos. Nos três casos, o Gold permaneceu completo e a saída foi 3. O metadados.json registrou gold_publicado=true, resultado=publicado_com_falha_posterior e todas as falhas induzidas. O stderr listou as mesmas falhas. |
| Referência a T-012 | Resolvido | O T-006 atribui CODIGO_DESCONHECIDO ao T-012, cujo escopo confirma essa atribuição. T-006.md · T-012.md |

Nenhum achado novo de gravidade média ou alta apareceu no escopo verificado. Permanece a limitação documentada de que, se a escrita do próprio metadados.json falhar, essa falha fica registrada apenas no stderr. T-006.md

Usei a skill code-review do projeto. Como docs/reviews/T-006-review-codex.md estava ausente no checkout, usei os quatro casos do pedido e a seção de correções do ticket. As escritas ficaram em target/ e em diretórios temporários. Sem commit ou push.
