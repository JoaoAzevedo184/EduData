# Revisão independente do T-007

Foram registrados dois achados médios e um baixo. A supressão e o auditor passaram pelas verificações com entradas consistentes no escopo linear acordado. O construtor público aceita uma entrada que publica uma contagem de 29, e o utilitário de TX-03 aceita ocultar uma contagem de 30 sem causa.

## Escopo

- Skill carregada exclusivamente de [`.agents/skills/code-review/SKILL.md`](../../.agents/skills/code-review/SKILL.md) no EduData. A skill homônima global ficou fora da revisão.
- Branch `feat/t007-supressao`, HEAD `df7d21b9bb7b09c32e60a8f618def1110872de49d76c00b14c66a9db96534514`. Revisei as alterações não commitadas dos seis arquivos Markdown (`CHANGELOG.md`, `GLOSSARY.md`, `PROJECT_CONTEXT.md`, T-007, T-016 e T-022) e dos cinco arquivos Java novos em `src/{main,test}/java/br/edu/edudata/reporting/`.
- Foram usadas as referências de aceite do [T-007](../tickets/001-edudata-mvp/T-007.md), [SPEC-001, TX-01 a TX-03 e passos 1 a 4](../specs/001-edudata-mvp.md#algoritmo-de-supressão-complementar), [GLOSSARY.md](../GLOSSARY.md), [PROJECT_CONTEXT.md](../PROJECT_CONTEXT.md), [T-016](../tickets/001-edudata-mvp/T-016.md) e [T-022](../tickets/001-edudata-mvp/T-022.md). O SHA-256 da spec confere com o do T-007. Usei as decisões posteriores registradas para interpretar as regras mais rígidas. As sondas usam apenas dados sintéticos.

## Achados

### 1. Médio — O construtor público permite publicar 29 como contagem

**Local** · [Supressao.java, linhas 40–48, 60–62 e 121–122](../../src/main/java/br/edu/edudata/reporting/Supressao.java#L40) e [AssercoesDivulgacao.java, linhas 30–40](../../src/test/java/br/edu/edudata/reporting/AssercoesDivulgacao.java#L30).

**Evidência**

`new Celula("a", Tipo.CONTAGEM, 30, 0, 29L, List.of())` é aceito. Com nenhuma soma declarada, `aplicar` publica `Publicada[id=a, valor=29]` e `AssercoesDivulgacao.conferir` passa. A supressão e a validação das somas consultam `n`, enquanto a saída recebe `valor`. A fábrica `contagem` fornece os dois coerentemente.

**Impacto**

uma integração que monta células pelo construtor público pode misturar o valor e a contagem usada na validação. Isso quebra TX-01, que aplica a regra ao próprio valor de uma contagem.

**Sugestão**

usar uma única fonte para o valor de `CONTAGEM` ou rejeitar no construtor as representações em que `valor` diverge de `n`. Cobrir a entrada incoerente em teste.

### 2. Médio — O utilitário de TX-03 aceita ocultar a célula de 30 sem causa

**Local** · [AssercoesDivulgacao.java, linhas 24–59](../../src/test/java/br/edu/edudata/reporting/AssercoesDivulgacao.java#L24) e [SupressaoTest.java, linhas 51–55](../../src/test/java/br/edu/edudata/reporting/SupressaoTest.java#L51).

**Evidência**

`conferir` aceita uma lista de contagens 29 e 30 com ambas as células marcadas `suprimido`, sem somas nem bases. O utilitário exige ocultação para a de 29, mas só verifica o valor original quando a célula continua visível. O teste unitário do módulo exige explicitamente que 30 seja publicado e passa.

**Impacto**

ao reutilizar apenas o utilitário sobre uma saída G ou N, um erro de integração que oculte indevidamente a célula de 30 pode passar pelo teste 29/30 de TX-03. A ocultação complementar legítima continua permitida.

**Sugestão**

permitir declarar as células que devem sair visíveis nas fixtures ou expor uma asserção 29/30 específica para os chamadores. Exercitar uma célula de 30 isenta de supressão complementar nos testes de cada saída.

### 3. Baixo — IDs duplicados nas contagens originais podem neutralizar o bloqueio

**Local** · [AuditorRecuperacao.java, linhas 39–49](../../src/main/java/br/edu/edudata/reporting/AuditorRecuperacao.java#L39) e [Supressao.java, linhas 168–174](../../src/main/java/br/edu/edudata/reporting/Supressao.java#L168).

**Evidência**

com `a` oculto, `b=40` e `t=69` publicados, e `t=a+b`, o auditor devolve `[a]` para o original `a=29`. Ao acrescentar um segundo original com o mesmo ID e `n=30`, devolve `[]`. A construção de `contagens` sobrescreve silenciosamente a primeira entrada.

**Impacto**

o caminho que entrega ao auditor a mesma lista já validada por `Supressao.aplicar` rejeita duplicatas. O ponto de entrada público do auditor pode ser chamado separadamente, como na conferência de uma tabela remontada, e nesse caso pode sinalizar uma lista vazia para uma entrada ambígua.

**Sugestão**

rejeitar IDs repetidos nas entradas públicas do auditor com erro que mencione apenas o ID. Acrescentar um teste com 29 seguido de 30 para o mesmo ID.

## Critérios e verificações adversariais

| Critério | Resultado observado |
| --- | --- |
| TX-01, contagem, média e proporção | Contagem e média em 29/30 deram o resultado esperado usando as fábricas. A sonda conferiu 7.381 pares válidos com denominador de 0 a 120 e numerador de 0 ao denominador, incluindo numerador 29/30, denominador 29/30 e 59/60, e complemento 0/29/30. Com numerador e complemento de pelo menos 30, o denominador necessariamente é de pelo menos 60. O achado 1 cobre o construtor público. |
| TX-02, linha, coluna, subtotal e cascata | Os testes de linha, coluna cruzada e subtotal verificam a segunda supressão e a menor parcela. Para `0, 0, 40, 50, 60`, os dois zeros e o 40 ficaram ocultos, inclusive em uma coluna com totais de linha cruzados. Na sonda `sub=40+50`, `geral=sub+10+500+600`, foram ocultos `sub`, `40` e `10`. Os testes cobrem a supressão do total com uma só parcela visível e a reaplicação na soma superior. |
| Determinismo e ordem | A sonda repetiu a mesma máscara com a mesma entrada. Na matriz 4×4 da seção “Ordem de entrada” do T-007, linhas → colunas → subtotais/totais gerais produziu 4 supressões. Intercalar linhas e colunas produziu 13. Na matriz `[[19,99,29,1],[75,37,79,65],[23,106,99,88],[44,91,12,112]]`, a ordem aprovada ocultou 15 células, incluindo a terceira margem de coluna. Antecipar as somas do total geral para antes das colunas deixou essa margem visível e reduziu o total de supressões para 14. O teste de empate fixa a primeira na ordem de exibição, mesmo com as parcelas declaradas na ordem inversa. A API recebe as somas já ordenadas. A montagem na convenção aprovada é critério expresso do T-016, linha 30, e T-022, linha 29. |
| Motivo por célula | `Publicada` tem apenas `id` e `valor`, e `texto()` devolve `suprimido` quando o valor é nulo. O método `motivos()` tem acesso de pacote. O teste do módulo verifica os dois tipos de motivo internamente, o marcador, a legenda e o total. A sonda verificou a forma pública e a ausência dos motivos nas representações das células retornadas. |
| Média e proporção com base suprimida | As sondas confirmaram que a média e a proporção sem limitação primária somem quando a base declarada do numerador é ocultada, e que a proporção também some quando o denominador é ocultado. A efetividade depende de o chamador declarar as bases. |
| Limiar do auditor | Para contagens recuperáveis de 29 e 30, limiar 29 → `[]`, padrão e explícito 30 → `[a]`, limiar 31 → `[a, c]`. A API retorna `List<String>` com IDs. O utilitário chama a sobrecarga padrão e T-016/T-022 prescrevem o mesmo método e o corte estrito `< 30`. |
| Base de TX-03 | O repositório tem fixtures sintéticas parametrizadas G e N e utilitário reutilizável. A cobertura do 30 publicável no utilitário é o achado 2. A leitura e a verificação de todos os CSVs, a ligação às saídas e o bloqueio real antes da promoção ainda pertencem à integração, incluindo código de saída 2 e mensagem só com IDs. |

## Auditor de recuperação

Em [AuditorRecuperacao.java, linhas 52–131](../../src/main/java/br/edu/edudata/reporting/AuditorRecuperacao.java#L52), cada célula suprimida, inclusive total, vira uma coluna. Cada soma vira uma linha com coeficiente `+1` para parcela oculta e `−1` para total oculto. A implementação omite a coluna das constantes descrita conceitualmente no ticket. Em um sistema consistente, a unicidade de uma célula depende só do núcleo da matriz de coeficientes, então a omissão produz o resultado descrito no T-007. O código usa Gauss-Jordan sem frações com `BigInteger`, reduz pelo MDC e identifica linhas com uma única coluna não nula. A filtragem posterior usa as contagens originais.

O contraexemplo 4×4 do T-007 foi reproduzido: `L2C = 22` está suprimida, mas é recuperável por combinação das margens. O método devolveu o ID e o teste do projeto confirma que o utilitário rejeita a saída. Comparei os resultados com um oráculo independente em Python (`Fraction`, eliminação para a frente e teste de posto por exclusão de coluna). Uma célula é determinada exatamente quando retirar sua coluna reduz o posto. Foram 3.000 tabelas sintéticas consistentes (semente 7007, 2.000 grades 2×2 a 6×6 com margens e 1.000 tabelas de somas sobrepostas), 567 com ao menos uma pequena recuperável e zero divergências nos IDs antes e depois do filtro. A análise algébrica e a sonda não encontraram falso negativo para determinação linear exata com entradas consistentes.

**Limite reproduzido com saída real do módulo.** A primeira soma é `120=x+y+z+w+40+50` e a segunda é `160=z+w+60+70`. Na entrada, `x=y=0`, `z=10` e `w=20`. O módulo mantém os dois totais e oculta `x,y,z,w`. As duas somas declaradas dão `x+y+z+w=30` e `z+w=30`, portanto `x+y=0`. Pela não negatividade das contagens, ambos são zero. O auditor devolveu `[]` e o utilitário passou. Esse caso concretiza a limitação expressa no T-007 e no glossário. Cada soma isolada tem resíduo positivo e, sem a restrição de não negatividade, o sistema permite variar `x` e `y` em sentidos opostos. Dedução por limites, pelo complemento de uma proporção sem a soma declarada e entre artefatos continua fora do auditor acordado.

## Execuções independentes

Ambiente de teste com OpenJDK 21.0.13.1. As sondas, classes compiladas e logs de revisão ficaram em `/tmp/edudata-t007-review.74QlCS/`.

| Comando executado | Resultado |
| --- | --- |
| `./mvnw -B -ntp verify`, no sandbox | Código 1. O primeiro erro do Spark foi `SocketException: Operation not permitted (Socket creation failed)`. Dos 81 testes, 5 falharam e 24 registraram erro. |
| `./mvnw -B -ntp verify`, com acesso a sockets locais | Código 0. 81 testes, 0 falhas, 0 erros e 0 ignorados, incluindo 19 de `SupressaoTest` e 11 de `AuditorRecuperacaoTest`. |
| `bash /tmp/edudata-t007-review.74QlCS/sonda.sh` | Código 0. Compilou o módulo e o utilitário de teste com `javac` e executou as fronteiras, as máscaras, a exposição do motivo, os três achados e o caso `x+y=0`. |
| `javac -cp /tmp/edudata-t007-review.74QlCS -d /tmp/edudata-t007-review.74QlCS /tmp/edudata-t007-review.74QlCS/Matrizes.java` e `java -cp /tmp/edudata-t007-review.74QlCS br.edu.edudata.reporting.Matrizes \| python3 /tmp/edudata-t007-review.74QlCS/rank.py` | Códigos 0. 3.000 tabelas, 567 com pequenas recuperáveis e nenhuma divergência frente ao oráculo de posto. |
| `javac -cp /tmp/edudata-t007-review.74QlCS -d /tmp/edudata-t007-review.74QlCS /tmp/edudata-t007-review.74QlCS/OrdemSubtotais.java` e `java -cp /tmp/edudata-t007-review.74QlCS br.edu.edudata.reporting.OrdemSubtotais` | Códigos 0. Dois zeros em coluna cruzada e diferença ao antecipar as somas do total geral. |
| `git diff --check` e busca por espaços finais com `rg` nos cinco Java novos | Diff com código 0. Busca sem ocorrências (código 1 de `rg`). |

### Gates standard

`PYTHONDONTWRITEBYTECODE=1 python3 scripts/run_gates.py --mode standard` rodou após o Maven avulso, com acesso aos sockets locais. O runner executou os comandos de `.workflow/gates.json` na ordem declarada, aguardando a saída de cada processo antes de iniciar o seguinte. Código final 0, oito gates aprovados.

| Gate | Código | Duração |
| --- | --- | --- |
| `template-structure` | 0 | 0,12 s |
| `skills-synchronized` | 0 | 0,17 s |
| `template-tests` | 0 | 0,87 s |
| `data-fora-do-git` | 0 | 0,01 s |
| `results-fora-do-git` | 0 | 0,01 s |
| `data-results-nao-versionados` | 0 | 0,12 s |
| `sem-impressao-de-linhas` | 0 | 0,12 s |
| `java-build-test` | 0 | 116,61 s |

O gate `template-tests` passou com 21 testes Python. O gate `java-build-test` passou com 81 testes Java, 0 falhas, 0 erros e 0 ignorados. Os resultados RED e a sonda de 80 mil tabelas descritos pelo implementador no T-007 são evidências históricas. As execuções desta revisão constam acima.

A única alteração da revisão fora de `target/` e do diretório temporário é este relatório. A árvore continua sem commit ou push da revisão. O próximo passo é tratar os achados no módulo e no utilitário antes de usar o contrato nas integrações de divulgação.

## Verificação final

Revisão dos três achados em `feat/t007-supressao`, no estado não commitado sobre `df7d21b9bb7b09c32e60a8f618def1110872de49d76c00b14c66a9db96534514`. A skill usada foi [`.agents/skills/code-review/SKILL.md`](../../.agents/skills/code-review/SKILL.md) do EduData. A sonda independente usou somente os três cenários e seus controles, com dados sintéticos.

| Achado original | Classificação | Evidência da reprodução |
| --- | --- | --- |
| 1. Célula incoerente no construtor (médio) | **Resolvido** | `new Celula("a", Tipo.CONTAGEM, 30, 0, 29L, List.of())` lança `IllegalArgumentException` com `célula incoerente: a`. O controle com `n=30` e `valor=30L` publica `30`. [Supressao.java, linha 44](../../src/main/java/br/edu/edudata/reporting/Supressao.java#L44) |
| 2. Contagem ≥ 30 ocultada sem motivo (médio) | **Resolvido** | Ocultar 29 e 30 sem somas faz `conferir` acusar `supressão sem motivo` para o ID `30`. Com 29 oculto e 30 visível, passa. Na soma `29+30+40+50+60=209`, ocultar 29 e 30 é aceito pela complementar, enquanto ocultar também 40 é reprovado. [AssercoesDivulgacao.java, linha 64](../../src/test/java/br/edu/edudata/reporting/AssercoesDivulgacao.java#L64) |
| 3. IDs duplicados no auditor (baixo) | **Resolvido** | Com `t=a+b`, `t=69` e `b=40` visíveis, e `a=29` oculto, o controle retorna `[a]`. Acrescentar `a=30` aos originais lança `IllegalArgumentException` com `célula repetida: a`. A sonda também confirmou a rejeição nas células publicadas e nas parcelas de uma soma. [AuditorRecuperacao.java, linha 40](../../src/main/java/br/edu/edudata/reporting/AuditorRecuperacao.java#L40) |

A verificação dirigida não identificou novos achados médios ou altos. A asserção de ocultação indevida usa a decisão de `Supressao.aplicar` como referência. Se o próprio módulo ocultar a mais, essa asserção isolada não detecta o excesso. Os testes que fixam a máscara esperada continuam sendo a verificação desse comportamento.

### Execuções

- `bash /tmp/edudata-t007-final.TSrqEp/sonda.sh` compilou as fontes atuais com `javac` em diretório temporário e executou os três casos e controles. Código 0.
- `./mvnw -B -ntp verify`, com acesso aos sockets locais do Spark. Código 0. 89 testes, 0 falhas, 0 erros e 0 ignorados.
- `PYTHONDONTWRITEBYTECODE=1 python3 scripts/run_gates.py --mode standard`, executado após o Maven avulso. O runner aguardou cada gate antes de iniciar o seguinte. Código 0, 8 de 8 aprovados. `java-build-test` executou 89 testes, com 0 falhas, 0 erros e 0 ignorados.

| Gate, na ordem da execução | Código |
| --- | --- |
| `template-structure` | 0 |
| `skills-synchronized` | 0 |
| `template-tests` | 0 |
| `data-fora-do-git` | 0 |
| `results-fora-do-git` | 0 |
| `data-results-nao-versionados` | 0 |
| `sem-impressao-de-linhas` | 0 |
| `java-build-test` | 0 |

Logs e sonda em `/tmp/edudata-t007-final.TSrqEp/`. O relatório foi o único arquivo editado fora de `target/` e dos temporários. Sem commit ou push.
