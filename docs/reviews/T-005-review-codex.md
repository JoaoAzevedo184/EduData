# T-005 — Revisão independente (Codex)

Texto original das três rodadas de revisão do Codex, em sessões separadas, somente leitura, com a skill `.agents/skills/code-review/SKILL.md` do projeto. Data: 06/12/2026.

## 1ª revisão

O T-005 ainda não atende integralmente aos critérios de aceite. O Maven passou com 9 testes e os 7 gates passaram, mas reproduzi uma falha que apaga o temporário de outra execução e um cabeçalho malformado que passa pelo contrato e promove Gold.

Carreguei exclusivamente a skill .agents/skills/code-review/SKILL.md do projeto. Revisei o diff não commitado da branch feat/t005-run-id-contrato, incluindo os arquivos novos, contra o T-005, a SPEC-001 e o GLOSSARY. As escritas da revisão ficaram em target/ e em diretórios temporários. Sem commit ou push.

### Achados

**Alta — Uma colisão pode apagar o temporário de outra execução.** O temporário é derivado do run_id. Se ele já existe, createDirectory falha e o finally apaga esse mesmo caminho. Pré-criei um temporário com um marcador e reproduzi FileAlreadyExistsException seguida da remoção do marcador. Há também uma janela entre Files.exists(destino) e ATOMIC_MOVE. Uma prova separada confirmou que, neste Linux, o ATOMIC_MOVE substitui um diretório de destino vazio. Use um temporário exclusivo por execução, limpe somente o que ela criou e proteja a checagem e o rename com uma reserva exclusiva por run_id. Pipeline.java:47 · Pipeline.java:65

**Alta — Cabeçalho CSV malformado pode promover Gold.** O validador separa o cabeçalho por delimitador e remove aspas das extremidades. Acrescentei uma aspa de abertura sem fechamento ao cabeçalho da fixture válida. O script retornou 0 e publicou Parquet. Valide a sintaxe do cabeçalho com um parser CSV que respeite o encoding e o separador configurados e rejeite aspas não fechadas. Cubra o caso com um teste que exija diagnóstico, saída diferente de zero e ausência de Gold. ContractValidator.java:39

**Média — A promoção antecede o encerramento do Spark e a limpeza pode falhar em silêncio.** spark.stop() roda depois do rename. Se lançar uma exceção de execução, o processo pode retornar 1 com Gold já visível. A limpeza também descarta IOException, podendo deixar .tmp-* sem diagnóstico. Encerre o Spark antes de promover e reporte falhas de limpeza preservando a causa original. O teste atual demonstra limpeza quando a falha é injetada antes do rename. Pipeline.java:74 · Pipeline.java:179

**Média — O teste da sentinela tem dois pontos cegos.** Em uma prova com o Log4j do Spark já inicializado, um marcador sintético chegou ao stderr do processo e escapou de System.setErr. Além disso, a fixture inválida reutiliza relógio, configuração e diretório da válida. A segunda execução encontra o Gold anterior e sai por colisão antes de validar o contrato. Rode cada fixture em um subprocesso com diretório próprio, capture stdout e stderr desde o lançamento, confira o código e o diagnóstico e use um controle positivo via Log4j para provar que o teste detecta o vazamento. PipelineContratoTest.java:32 · PipelineContratoTest.java:162

**Média — Os metadados atendem parcialmente ao aceite.** O JSON observado contém run_id, início, configuração de leitura, JDK, Spark, commit e árvore suja. O campo fim é gravado antes da promoção, etapas contém apenas contrato e gravacao_gold, e a versão Maven da aplicação e o master efetivo ficam de fora. Registre os valores disponíveis e explicite o instante medido em fim e onde fica a duração da promoção, preservando o rename como ponto de publicação. RunMetadata.java:17 · Pipeline.java:71

**Baixa — O mapeamento real e a verificação da Bronze são T-012.** O T-011 é a extração da amostra. Corrija as referências no ticket e em edudata.properties. T-005.md:17 · edudata.properties:1 · T-011.md:13 · T-012.md:13

### Verificações executadas

| Verificação | Resultado |
|---|---|
| `./mvnw -B -ntp verify` e `python3 scripts/run_gates.py --mode standard` | 9 testes Java passaram e 7 gates passaram. A primeira tentativa do Maven no sandbox falhou por bloqueio de sockets locais do Spark. A repetição autorizada passou. |
| Java direto com EDUDATA_XMX=512m, EDUDATA_MASTER=local[2] e EDUDATA_DATA_DIR externo, com espaços no caminho | Fixture válida retornou 0, com um Parquet, metadados e zero .tmp-*. O run_id correspondeu ao timestamp UTC e aos oito primeiros dígitos do SHA-256 da configuração. Coluna nota_mt ausente, arquivo vazio e cabeçalho UTF-8 inválido retornaram 2, com diagnóstico específico e sem Gold. O teste de colisão sequencial preservou o Gold anterior. |
| spark.local.dir e --add-opens | Em local[2] e também em local[*], sem SPARK_LOCAL_DIRS, observei blockmgr-* sob <EDUDATA_DATA_DIR>/tmp/spark. A leitura CSV e a escrita Parquet concluíram com JDK 21.0.13.1 e Spark 4.3.0 sem --add-opens. |
| Script e POM | bash -n passou. Conferi set -euo pipefail, argumentos e classpath entre aspas e padrões 10g, local[8] e data. Sem target/classpath.txt, a cópia temporária do script retornou 2 e indicou ./mvnw -B -ntp package. dependency:tree -Dverbose confirmou jackson-databind 2.21.2 também nos ramos do Spark 4.3.0. O classpath de runtime foi gerado em process-classes, conforme a variação de P-T3 registrada no ticket. O diff do POM se limita a essas duas mudanças. |
| Isolamento e diff | As saídas de dados dos testes usam @TempDir. Não observei arquivos de dados gerados no repositório nem valores das linhas sintéticas nos logs da rodada. git diff --check passou para os arquivos rastreados. O resultado histórico RED permanece evidência relatada pelo implementador. |

O próximo passo é corrigir a propriedade do temporário, a promoção e a validação do cabeçalho, depois repetir os gates com a sentinela capturando o console do processo inteiro.

## Verificação (2ª rodada)

O ./mvnw -B -ntp verify passou com 19 testes, e os gates standard passaram com 7 de 7, em sequência. Os testes confirmaram que o temporário alheio com marcador é preservado, que destinos existentes, inclusive vazios, ficam intactos e que o controle positivo detecta a sentinela via Log4j em subprocesso. A aspa sem fechamento seguida de uma linha de dados retornou 2, com diagnóstico e sem Gold.

Usei a skill .agents/skills/code-review/SKILL.md do projeto. Como docs/reviews/T-005-review-codex.md estava ausente no checkout, usei a revisão da conversa e a tabela do ticket. A revisão foi somente leitura, com escritas restritas a target/ e diretórios temporários.

### Achados restantes

**Alta — Aspa sem fechamento no fim do arquivo ainda promove Gold.** Usei um cabeçalho sintético com todas as colunas obrigatórias e uma aspa de abertura no último campo, sem quebra de linha final. O script retornou 0 e publicou Gold. A checagem currentLine() > 1 não detecta esse caso. Valide o fechamento das aspas também no EOF e acrescente a reprodução ao teste de contrato. ContractValidator.java:72

**Média — O validador atribui ao cabeçalho um erro de encoding na linha de dados.** Com cabeçalho UTF-8 válido e um byte inválido apenas na primeira linha de dados, o script retornou 2 com cabeçalho ilegível com o encoding declarado UTF-8. A leitura antecipada do decoder ultrapassa o cabeçalho. Limite a leitura do contrato ao cabeçalho para preservar a distinção entre falha de contrato e erro de linha. ContractValidator.java:64

**Média — Uma falha na limpeza da reserva ainda produz erro depois de publicar Gold.** Injetei um arquivo na reserva antes do rename. O Gold foi publicado com metadados.json, a reserva ficou e o pipeline lançou a exceção que o CLI converte em saída 2. Faça o código de saída refletir o resultado da publicação e informe separadamente a falha de limpeza. Pipeline.java:101 · Pipeline.java:115

**Baixa — A mensagem de reserva órfã informa apenas o nome.** Com --data-dir externo, reproduzi a saída 2 com .reserva-<run_id>, sem o diretório pai. Exiba o caminho efetivo <data-dir>/gold/.reserva-<run_id> para permitir localizar a reserva após confirmar que nenhuma execução a usa. Pipeline.java:67

**Baixa — A declaração direta de log4j-api é redundante.** dependency:tree confirmou univocity-parsers 2.9.1 e log4j-api 2.25.4 nos ramos do Spark 4.3.0. Em cópias temporárias do POM, remover a declaração direta manteve log4j-api no runtime via Spark, enquanto mudar para test a retirou do runtime. Remova a declaração direta e mantenha SentinelaControle em src/test, onde já está. pom.xml:43 · SentinelaControle.java:5

## Verificação final

Os cinco achados da segunda rodada estão resolvidos. Rodei ./mvnw -B -ntp verify e, depois que terminou, python3 scripts/run_gates.py --mode standard. Passaram 23 testes e 7 gates, sem falhas.

| Achado | Classificação | Evidência reproduzida |
|---|---|---|
| Aspa sem fechamento no EOF | Resolvido | O script retornou 2, diagnosticou aspas não fechadas e não criou gold/. |
| Byte inválido apenas na linha de dados | Resolvido | Com cabeçalho UTF-8 válido e 0xFF na linha seguinte, o script retornou 0 e publicou Gold, sem erro de cabeçalho. O tratamento da linha fica no T-006. |
| Falha de limpeza da reserva após publicar | Resolvido | Tornei a reserva não vazia antes da promoção. O Gold foi publicado, a remoção falhou com DirectoryNotEmptyException e o código foi 3. O stderr registrou GOLD PUBLICADO e FALHA DE LIMPEZA em linhas separadas. |
| Caminho na mensagem de reserva órfã | Resolvido | A execução retornou 2, mostrou o caminho completo da reserva sob o data-dir temporário, preservou o marcador e não publicou Gold. |
| log4j-api transitivo no runtime | Resolvido | O POM não declara log4j-api diretamente. dependency:tree confirmou log4j-api:2.25.4 via spark-sql_2.13:4.3.0, e o JAR consta em target/classpath.txt. |

Nenhum achado novo de gravidade média ou alta apareceu no escopo verificado. Limitação menor: o changelog ainda descreve log4j-api como dependência declarada e omite o código 3. CHANGELOG.md

O arquivo docs/reviews/T-005-review-codex.md estava ausente no checkout. Usei os cinco casos do pedido e a seção da segunda rodada do T-005. As escritas ficaram em target/ e em diretórios temporários. Sem commit ou push.

> Nota posterior: a limitação do CHANGELOG apontada na verificação final foi corrigida antes do commit.
