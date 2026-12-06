# SPEC — EduData MVP P0 (pipeline ENEM 2024: ingestão, qualidade, mineração e evidências)

- ID: SPEC-001
- Status: approved
- Responsável pela aprovação: responsável humano do projeto (desenvolvimento solo, PRD §18 pergunta 3)
- Data: 02/12/2026 (redação e aprovação; ver "Decisões humanas (02/12/2026)")
- Fonte da verdade: `docs/project/PRD.md` v1.1, SHA-256 `b51262f397437c4de83c353536a67120be20a4d05e5860e8b9c68500b87bd844` (conferido antes da redação desta spec)
- Decisões humanas: `docs/reviews/PRD-v1.0-synthesis.md` (decisões a–f, D-1, itens 1–25 com ajustes, decisões sobre a auditoria)
- Auditoria: `docs/reviews/PRD-v1.1-audit-codex.md`, SHA-256 `e16f5e3da317efa75310bbd16bea6a71e8ace9ce3965341f97aff4c40e8ec25d`
- Regras de processo: `AGENTS.md`, `RULES.md`, `SECURITY.md`, `docs/WORKFLOW.md`, `docs/VERIFICATION.md`
- Modo de trabalho proposto: **Standard** com elementos de **Critical** nas partes que tocam dados reais e divulgação (`docs/WORKFLOW.md`, "Modos")

Esta spec não contém código nem tickets. Ela não altera o PRD, as revisões, a auditoria, os gates nem o CI.

---

## Convenções desta spec

### Marcadores

| Marcador | Significado |
|---|---|
| **APROVADA** | Proposta desta spec aprovada como estava pelo responsável em 02/12/2026. |
| **AJUSTADA** | Proposta desta spec aprovada com o ajuste indicado pelo responsável em 02/12/2026. |
| **declarar antes da base real** | Valor metodológico que entra no protocolo (§10.1 do PRD) **antes** de qualquer execução sobre a base real. Nenhum desses valores foi escolhido olhando dados. |
| **DEPENDE DO F0** | Só pode ser definido com a saída do F0 (PRD §9.1.1). |
| **HIPÓTESE A VERIFICAR** | Afirmação não confirmada em fonte primária. Não deve ser tratada como fato. |
| `‹PROVISÓRIO:…›` | Nome provisório de campo do ENEM. **Não é nome do dicionário.** O nome real é registrado na saída do F0. |

### Formato de ID

**APROVADA** (origem: síntese item 25 e A-18; o PRD não é renumerado):

- IDs do PRD citados como estão: `RF-01` … `RF-13`, `RNF-01` … `RNF-08`, `H1`–`H3`, `HU-01`–`HU-05`.
- Requisitos desta spec: `F<etapa>-<NN>`, por exemplo `F2-03`. Requisitos transversais: `TX-<NN>`.
- Tickets futuros: `T-<NNN>` (três dígitos), cada um citando os requisitos `F*`/`TX-*` que atende.

### Caminhos da decisão f

A spec usa dois nomes para os caminhos da PRD §9.6 (decisão f da síntese):

- **Caminho G (geografia adequada):** o F0 confirmou um campo geográfico adequado e ligável às notas.
- **Caminho N (nacional):** a geografia é inadequada. A edição é mantida e a comparação regional é substituída pela visualização nacional de elegibilidade e motivos de exclusão.

O caminho é uma configuração explícita do pipeline (`caminho = G | N`), definida a partir do registro do F0. Ela não é inferida em tempo de execução.

---

## Contexto

O EduData transforma os microdados públicos do ENEM em indicadores e perfis estatísticos de desempenho, como apoio à decisão de gestores de organizações sociais (persona ilustrativa Mariana Costa). Não oferece diagnóstico individual nem afirma causalidade (PRD §1, §6.4).

O MVP P0 é um pipeline local e reprodutível em Java + Apache Spark sobre **uma edição** do ENEM (2024 proposta, PRD §18 pergunta 1). Ele produz um Data Lake local Bronze/Silver/Gold, uma clusterização K-Means avaliada com Silhouette, pelo menos quatro gráficos gerados em Java com o CSV Gold correspondente e um relatório estático com limitações (PRD §5.1, §6.1).

Estado atual (fatos verificados em 02/12/2026):

- Nenhum dataset baixado e nenhuma implementação existente (síntese, decisão b).
- O repositório é o template de workflow. Não existe `pom.xml` nem Maven Wrapper (`./mvnw`).
- A máquina local tem `openjdk 17.0.20.1` (Zulu 17) e **não** tem `mvn` no PATH.
- O `.gitignore` atual **não** ignora `data/`: `git check-ignore -q data/bronze/probe` retorna 1.
- `docs/PROJECT_CONTEXT.md` e `docs/GLOSSARY.md` ainda são os textos do template.

## Comportamento esperado

### Visão geral do fluxo (PRD §13, Fluxo A)

```text
F0 Descoberta (manual, humano)  ──►  registro F0 (arquivos, colunas, códigos, geografia, encoding, ID)
        │
        ▼
F1 Ingestão     ── contrato do arquivo, leitura, balanço físico, Bronze, amostra pequena (RNF-05)
        │
        ▼
F2 Qualidade    ── tipos, limites, elegibilidade, balanço de elegibilidade, duplicatas, Silver, RF-05, RF-13
        │
        ▼
F3 Mineração    ── protocolo §10.1 registrado ► padronização ► K-Means k∈faixa ► Silhouette ► H1/H3 (H2 só no caminho G)
        │
        ▼
F4 Evidências   ── Gold + CSV + ≥4 gráficos Java + relatório + supressão + revisão conjunta antes de publicar

Transversal (não bloqueia o início de F1–F3, PRD §9.4): módulo de supressão e testes de divulgação.
```

### Dependências entre etapas

| Etapa | Depende de | O que consome da saída do F0 |
|---|---|---|
| F0 | nada | — |
| F1 | F0 concluído (PRD §14), **exceto** a parte independente do F0 (decisão P-07): esqueleto Maven com wrapper, `.gitignore` (F1-01) e falha de contrato com fixtures sintéticas, que podem começar antes | lista de arquivos e colunas; colunas obrigatórias do contrato; encoding; separador |
| F2 | F1 | códigos de presença por prova; códigos de situação da redação ("nota válida"); código de treineiro; limites de notas do dicionário; existência de identificador por linha (duplicatas); campo geográfico e caminho G/N |
| F3 | F2 e protocolo §10.1 aprovado | nomes e semântica das cinco notas; caminho G/N (define se H2 é testada) |
| F4 | F3 | caminho G/N (define a 4ª visualização, RF-08 e o recorte de RF-13); significado do campo geográfico para os rótulos (residência, escola ou local de prova) |
| TX (supressão) | nenhuma para começar | caminho G/N para os testes parametrizados de divulgação |

Nenhuma etapa usa a base real antes de `F1-01` (data/ fora do Git) e `F1-06` (execução com amostra pequena) estarem atendidos. **F1-01 é o primeiro ticket. Nenhum download (nem do pacote do F0) acontece antes dele** (decisão humana de 02/12/2026).

---

## Etapa F0 — Inspeção do pacote e do dicionário do ENEM 2024

**Objetivo:** produzir o registro que as demais etapas usam como contrato. O dicionário da edição baixada é a fonte de verdade para nomes, tipos e disponibilidade das variáveis (PRD §9.1).

**Quem executa:** o responsável humano. O download é **manual** (PRD §6.1). O agente de IA pode ler o dicionário e a documentação pública, pois não são microdados. O agente **não** lê linhas do arquivo de microdados. Pode receber apenas cabeçalhos, contagens e frequências agregadas de códigos, produzidos pelo humano (PRD §9.4, "Agentes de IA").

**Local do registro (APROVADA):** seção "Registro do F0" em `docs/project/DADOS-E-LIMITACOES.md` (arquivo previsto na PRD §11). Os metadados de RF-01 também vão para um arquivo legível por máquina, `data/bronze/enem/2024/metadados.json`, fora do Git, com uma cópia sem dados pessoais no registro do F0.

### Requisitos do F0

| ID | Requisito | Origem | Critério de aceite observável | Verificação |
|---|---|---|---|---|
| F0-01 | Registrar a origem do pacote: URL oficial, edição, data de obtenção, tamanho em bytes, SHA-256 de cada arquivo e versão do dicionário | RF-01, PRD §9.1 | Todos os campos estão preenchidos no registro do F0. O SHA-256 registrado é igual ao recalculado com `sha256sum` | Revisão do registro + comando `sha256sum` reexecutado pelo humano |
| F0-02 | Listar os arquivos do pacote e as colunas de cada um | PRD §9.1.1 | Tabela com arquivo, colunas, tipo declarado no dicionário e descrição | Revisão do registro contra o dicionário |
| F0-03 | Identificar o campo geográfico: arquivo, unidade de observação, significado (residência, escola ou local de prova) e cobertura; ou registrar que não há campo adequado | PRD §9.1.1, §9.6 | O registro tem uma das duas saídas, com justificativa. A cobertura é informada como proporção de linhas com valor válido (agregado) | Revisão do registro |
| F0-04 | Registrar se notas e geografia podem ser ligadas (mesmo arquivo ou chave documentada) | PRD §9.1.1 | Resposta sim/não, com o arquivo ou a chave | Revisão do registro |
| F0-05 | Decidir o caminho G ou N | PRD §9.6, decisão f | O registro declara `caminho = G` ou `caminho = N`, com base em F0-03 e F0-04. O caminho G exige campo adequado **e** ligável | Revisão do registro; o valor é copiado para a configuração do pipeline |
| F0-06 | Registrar encoding e separador | PRD §9.1.1 | Encoding e separador declarados, com a fonte (dicionário ou leitura do cabeçalho) | Revisão; confirmado pelo teste de leitura de F1 |
| F0-07 | Registrar se existe identificador por linha que permita deduplicação | PRD §9.1.1, §18 pergunta 10 | Resposta sim/não, com o nome real do campo | Revisão do registro |
| F0-08 | Registrar os campos de presença por prova, de situação da redação e de indicador de treineiro, com seus códigos | PRD §9.1.1 | Para cada campo: nome real, códigos e significado segundo o dicionário | Revisão do registro contra o dicionário |
| F0-09 | Definir "nota válida de redação": quais códigos de situação contam como válidos e como tratar redação anulada ou zerada | PRD §9.5, decisão e | Lista explícita de códigos válidos e inválidos, com citação do dicionário | Revisão do registro |
| F0-10 | Registrar os nomes reais e a semântica das cinco notas (CN, CH, LC, MT e redação) e os limites válidos de cada nota segundo a documentação | PRD §10 passo 2, §9.3 | Tabela com nome real, área, unidade e faixa válida | Revisão do registro |
| F0-11 | Registrar as condições de uso e redistribuição dos microdados | RNF-08 | Texto ou link das condições, com data de consulta | Revisão do registro |
| F0-12 | Preencher a tabela de mapeamento dos nomes provisórios para os nomes reais | PRD §9.1, §16 ("abstrair mapeamento de colunas") | Cada `‹PROVISÓRIO:…›` da seção "Contratos" tem nome real ou "inexistente" | Revisão; o mapeamento vira a configuração de colunas usada em F1 |

**Pré-condição do F0:** F1-01 atendido antes do download (decisão humana de 02/12/2026).

**Critério de saída do F0:** todos os itens F0-01 a F0-12 registrados (PRD §9.1.1). Se o pacote ou o dicionário de 2024 não estiver disponível, o F0 para e pede decisão humana (PRD §18 pergunta 1).

---

## Etapa F1 — Ingestão

**Depende de:** F0 concluído. Usa de F0: F0-02, F0-06, F0-10 e F0-12 (colunas obrigatórias, encoding e separador).

| ID | Requisito | Origem | Critério de aceite observável | Verificação |
|---|---|---|---|---|
| F1-01 | `data/` e `results/` ficam fora do Git antes de qualquer dado real entrar no repositório local; só instruções ficam versionadas em `data/`. Bronze e Silver nunca vão para o Git. **Primeiro ticket; nenhum download antes dele** | PRD §11 (anotação de `data/`, AUD-07); decisões P-03 e "F1-01 primeiro" | `git check-ignore -q data/bronze/probe` e `git check-ignore -q results/probe` retornam 0. `git ls-files data/ results/` lista, no máximo, `data/README.md` | Gate `data-fora-do-git` (seção "Gates propostos"). Em 02/12/2026 o primeiro comando retornava 1, então a mudança no `.gitignore` precisa de autorização no ticket |
| F1-02 | Projeto Maven com versões fixadas de JDK, Spark e demais dependências, com a compatibilidade conferida na documentação oficial e registrada | RNF-01, PRD §11 | O `pom.xml` fixa as versões. O README registra o par JDK/Spark com a fonte e a data da conferência. O build falha se a versão do JDK não for a aprovada | `./mvnw -B -ntp verify` + regra de versão do JDK no build (ver "Gates propostos") |
| F1-03 | Validar o contrato do arquivo antes de processar as linhas | RF-02, PRD §13 Fluxo A | Se faltar coluna obrigatória (F0-12) ou se o cabeçalho não for lido com o separador e o encoding de F0-06, a execução termina com código de saída diferente de zero, mensagem que nomeia a coluna ou a causa, e **nenhuma saída Gold dessa execução** | Teste de integração com a fixture sintética `contrato-coluna-ausente`: verifica o código de saída, a mensagem e a ausência do diretório Gold do `run_id` |
| F1-04 | Tratar erro recuperável de linha conforme a política documentada e contar no balanço físico | RF-02, PRD §5.2 | A linha com erro recuperável é rejeitada com código de motivo, a execução continua e o balanço físico fecha. O log registra número da linha e motivo, nunca o conteúdo | Teste de integração com a fixture sintética `linha-malformada`: verifica `rejeitados = 1`, a igualdade do balanço e o log sem conteúdo |
| F1-05 | Balanço físico de leitura com estados exclusivos: `lidos = aceitos + rejeitados_erro_linha` | PRD §5.2 (KPI Integridade), RF-03 | A igualdade vale exatamente em toda execução e é exportada em `balanco_fisico.csv` | Teste unitário da contagem + teste de integração com as fixtures de F1-03 e F1-04 |
| F1-06 | Executar o pipeline de ponta a ponta com amostra pequena na máquina-alvo antes da base real | RNF-05, PRD §6.1, §14 F1 | Existe um registro com, por etapa: duração, memória de pico, disco ocupado e SHA-256 da entrada. A execução sobre a base real só começa depois desse registro | Evidência `docs/project/baseline-amostra.md` (local APROVADO), produzida pelo humano. Amostra (decisão P-05): aleatória, semente fixa, cerca de 50 mil linhas, gravada em `data/`, extraída pelo responsável. O agente pode escrever o script de extração, mas não o executa nem exibe linhas; recebe só as métricas (PRD §9.4) |
| F1-07 | Gravar Bronze: arquivo recebido sem alteração, com metadados e checksum | PRD §9.3, RF-04 | O SHA-256 do arquivo em `data/bronze/` é igual ao de F0-01 | Teste de integração (fixture) + verificação automática no início de cada execução |
| F1-08 | Logs de início/fim, etapa, duração, contagens e falhas, sem microdados | RNF-04 | Cada etapa registra início, fim, duração e contagens. Nenhum valor de linha aparece nos logs | Teste de integração: a fixture contém um valor sentinela único; o teste falha se o sentinela aparecer nos logs |

**Política de erro recuperável de linha (APROVADA; origem: RF-02, "política documentada"):**

- **Erro recuperável:** número de campos diferente do cabeçalho; valor não convertível ao tipo declarado em campo de nota ou de presença; código fora do domínio do dicionário em campo de presença ou de situação da redação.
- **Ação:** rejeitar a linha, contar no balanço físico com um código de motivo (`CAMPOS_INCORRETOS`, `TIPO_INVALIDO`, `CODIGO_DESCONHECIDO`) e registrar no log só o número da linha e o motivo.
- **Não recuperável (contrato):** coluna obrigatória ausente, cabeçalho ilegível com o encoding ou o separador declarados, arquivo vazio, SHA-256 da Bronze diferente do registrado.
- **Limite de rejeição (decisão P-06):** se mais de 1% das linhas lidas forem rejeitadas por erro recuperável, a execução vira **falha de contrato** (código de saída diferente de zero, sem Gold). O limite é declarado no protocolo antes da base real e revisto após o F0. Verificação: teste com fixture sintética acima e abaixo do limite (por exemplo, 2 rejeitadas em 100 falha; 1 em 100 passa).
- Nota fora dos limites do dicionário **não** é erro de linha. A linha é aceita, e o caso vira motivo de não elegibilidade em F2 (PRD §9.3).

---

## Etapa F2 — Qualidade e Silver

**Depende de:** F1. Usa de F0: F0-07, F0-08, F0-09 e F0-10, além de F0-03 a F0-05 para o recorte de RF-13.

| ID | Requisito | Origem | Critério de aceite observável | Verificação |
|---|---|---|---|---|
| F2-01 | Regra única de elegibilidade: elegível = presente nas quatro provas objetivas **e** com nota válida de redação (códigos de F0-09) | PRD §9.5, decisão e | Os elegíveis são exatamente os registros que satisfazem a regra. Nenhum outro filtro entra na elegibilidade | Teste unitário com tabela de casos: as 4 presenças × as situações da redação × treineiro sim/não |
| F2-02 | Treineiros entram na clusterização | PRD §9.5, decisão d | Um treineiro que satisfaz F2-01 aparece na entrada do K-Means. A regra de elegibilidade não lê o campo de treineiro | Teste unitário: a fixture com um treineiro elegível resulta em `elegivel = true`; inspeção do teste mostra que o campo de treineiro não é usado na regra |
| F2-03 | Balanço de elegibilidade com estados exclusivos: `aceitos = elegiveis + nao_elegiveis` | PRD §5.2, RF-03 | A igualdade vale exatamente e é exportada em `balanco_elegibilidade.csv` | Teste de integração com fixture |
| F2-04 | Motivos de não elegibilidade podem coexistir e são contados à parte, sem entrar na soma | PRD §5.2, RF-03 | Uma linha com dois motivos incrementa os dois contadores de motivo e conta **uma vez** em `nao_elegiveis`. A soma dos motivos pode ser maior que `nao_elegiveis` | Teste unitário com uma linha ausente em MT **e** com redação inválida |
| F2-05 | Tratamento de duplicatas | PRD §5.2, §9.3, §18 pergunta 10 | **DEPENDE DO F0** (F0-07). A regra e o lugar das duplicatas nos balanços são declarados no protocolo antes da base real. Se houver identificador: teste com ID repetido. Se não houver: a limitação é registrada em `DADOS-E-LIMITACOES.md` | Definido depois do F0; teste correspondente criado no ticket |
| F2-06 | Validar tipos, faixas de notas (F0-10), ausências e categorias desconhecidas | PRD §6.1, §9.3, RNF-06 | Nulos, tipos inválidos e notas fora da faixa geram contagens por motivo | Testes unitários com fixtures de nulos, tipos inválidos e limites de nota (mínimo, máximo, mínimo−ε e máximo+ε) |
| F2-07 | Persistir Silver em Parquet, tipado e com transformações rastreáveis | PRD §9.3, RF-04 | Existe Silver em `data/silver/…`, com esquema documentado no README | Teste de integração: lê a Silver gerada e compara com o esquema esperado |
| F2-08 | Estatísticas exploratórias para inscritos, presentes e elegíveis | RF-05 | Contagens, distribuições e médias para as três populações; nacional sempre; por região/UF só no caminho G | Teste de integração com fixture de populações conhecidas. "Presentes" = presença registrada nos **dois dias** de prova (decisão P-01); os códigos exatos vêm do F0 (F0-08) |
| F2-09 | Tabela Gold de elegibilidade e exclusões | RF-13, PRD §9.6 | Caminho G: por UF/região. Caminho N: nacional. Colunas: inscritos, presentes, elegíveis, excluídos por motivo e percentual de exclusão. A supressão de TX-01 é aplicada | Teste de integração parametrizado pelos caminhos G e N |
| F2-10 | Distribuição das exclusões por região (ou nacional) e risco de viés dos filtros documentados | PRD §9.3, §16 | `DADOS-E-LIMITACOES.md` descreve o viés do filtro de elegibilidade com base em F2-09 | Revisão (checklist F4-09) |

---

## Etapa F3 — Mineração

**Depende de:** F2 **e** do protocolo da PRD §10.1 aprovado e registrado. Usa de F0: F0-10 (cinco notas) e F0-05 (se H2 é testada).

| ID | Requisito | Origem | Critério de aceite observável | Verificação |
|---|---|---|---|---|
| F3-01 | Registrar o protocolo antes dos experimentos: escala das features, distância, faixa de `k`, regra de escolha e desempate, critério de sustentação de H1/H2/H3 e tolerâncias de reprodutibilidade | PRD §10.1, §18 perguntas 7–9 | O protocolo existe em `docs/project/METODOLOGIA.md`, seção "Protocolo declarado", com data e SHA-256. Os metadados de toda execução sobre a base real trazem esse SHA-256. A mineração sobre a base real se recusa a rodar se o SHA-256 configurado não bater com o arquivo | Teste de integração: SHA-256 divergente encerra a execução. Evidência: os metadados da execução real citam o SHA-256 do protocolo aprovado |
| F3-02 | Features = cinco notas, com nomes confirmados no dicionário; sem UF nem variável socioeconômica como feature | PRD §10 passos 2 e 6 | A lista de features do modelo é exatamente a das cinco notas de F0-10 | Teste unitário da montagem do vetor de features |
| F3-03 | Padronizar antes do treinamento | PRD §6.1, §10 passo 3 | O scaler aprovado é ajustado sobre os elegíveis e aplicado antes do K-Means | Teste unitário: a média é ≈0 e o desvio-padrão ≈1 numa fixture |
| F3-04 | K-Means do Spark ML com semente e parâmetros fixos, testando ao menos dois valores de `k` | RF-06, PRD §5.2 (KPI Mineração), §10 passo 4 | Os metadados registram `k`, semente, `maxIter`, `tol`, `initMode`, `initSteps`, a distância, `numIter` e `convergiu` (V-04). Pelo menos dois valores de `k` avaliados | Teste de integração com fixture sintética de clusters conhecidos |
| F3-05 | Avaliar com Silhouette e escolher `k` pela regra declarada | RF-07, PRD §10 passo 5 | Tabela `avaliacao_k.csv` com `k`, Silhouette e tamanhos; `k` escolhido conforme a regra e o desempate do protocolo | Teste unitário da regra de escolha e desempate com valores sintéticos |
| F3-06 | Descrever cada cluster: tamanho, centroide nas notas originais, proporção de treineiros e uma frase descritiva sem rótulo de capacidade | RF-07, PRD §9.5 | A tabela `perfis_clusters.csv` tem todas as colunas. A proporção de treineiros por cluster sai **nos dois caminhos** | Teste de integração parametrizado G/N; frases conferidas pelo checklist F4-09 |
| F3-07 | Proporção de treineiros por UF (caminho G) ou no total nacional (caminho N) | PRD §9.5, RF-08, decisão f | Caminho G: tabela por UF. Caminho N: valor nacional. Supressão de TX-01 aplicada | Teste parametrizado G/N |
| F3-08 | H1: comparar a partição do K-Means com o baseline por quantis da média das cinco notas | PRD §10.1 (H1) | `h1_baseline.csv` traz a métrica de concordância e a conclusão do protocolo: "formato", "nível geral" ou "inconclusivo" | Teste unitário da métrica com partições idênticas (valor máximo) e independentes (valor ≈0) |
| F3-09 | H2: comparar proporções de clusters por região/UF com denominadores, **só no caminho G** | PRD §10.1 (H2), §9.6 | Caminho G: `h2_regional.csv` com proporções, denominadores e a conclusão pelo limiar declarado. Caminho N: o relatório declara "H2 não testada (geografia inadequada)" e o arquivo não é gerado | Teste parametrizado G/N |
| F3-10 | H3: assimetria por perfil = média padronizada da redação − média padronizada das quatro objetivas, com os centroides em unidades originais | PRD §10.1 (H3) | `h3_assimetria.csv` com a métrica por cluster e a conclusão pelo critério declarado | Teste unitário da métrica com centroides sintéticos de assimetria conhecida |
| F3-11 | Reprodutibilidade com pareamento de clusters | PRD §5.2 (KPI Reprodutibilidade), RNF-01, seção 2 da síntese | Duas execuções com a mesma entrada (SHA-256), versões, configuração e semente: contagens de ingestão e elegibilidade **exatamente iguais**; mesmo `k` escolhido; depois do pareamento, centroides, proporções e Silhouette dentro das tolerâncias declaradas | (a) Teste unitário do pareamento: centroides sintéticos com rótulos permutados são pareados corretamente e dão diferença zero. (b) Teste de integração: duas execuções na fixture passam. (c) Evidência: duas execuções na base real, com relatório de comparação |

---

## Etapa F4 — Evidências, divulgação e relatório

**Depende de:** F3. Usa de F0: F0-05 (caminho) e F0-03 (significado do campo geográfico para os rótulos).

| ID | Requisito | Origem | Critério de aceite observável | Verificação |
|---|---|---|---|---|
| F4-01 | Pelo menos quatro gráficos gerados em Java, cada um com o seu CSV Gold | RF-09, PRD §5.1 objetivo 4, decisão c | Para cada `<nome>.png`/`.svg` existe `<nome>.csv` em `results/<run_id>/`. O gerador lê **apenas** o CSV correspondente | Teste: o gerador recebe só o caminho do CSV; as séries do gráfico montado são iguais aos valores do CSV. Gate de pareamento arquivo a arquivo (ver "Gates propostos") |
| F4-02 | Conjunto mínimo de gráficos | PRD §10.1 (entregas analíticas mínimas), §9.6 | 1) distribuição dos participantes por população (inscritos, presentes, elegíveis); 2) desempenho por área; 3) perfis médios dos clusters; 4) caminho G: proporção de clusters por região/UF com tamanho de amostra; caminho N: elegibilidade e motivos de exclusão no total nacional | Teste parametrizado G/N: o 4º gráfico gerado corresponde ao caminho configurado |
| F4-03 | Cada gráfico informa edição, população, filtro, denominador e ressalva, com título explicativo e unidade | RNF-07 | O objeto de metadados de cada gráfico tem todos os campos preenchidos, e eles aparecem renderizados | Teste unitário de metadados não vazios + checklist visual F4-09 |
| F4-04 | Supressão aplicada a toda saída publicada antes da geração dos gráficos | PRD §9.4, RNF-03 | Os CSVs e os gráficos vêm de tabelas já suprimidas. Nenhuma célula com n < 30 aparece com valor | Testes de TX-02 aplicados aos CSVs de F4 |
| F4-05 | Relatório estático único, com uma seção em linguagem simples; cada conclusão cita a tabela Gold e o gráfico que a sustentam | RF-09, PRD §13 Fluxo B | Toda conclusão tem referência a um CSV e a um gráfico existentes. O relatório declara que a persona é ilustrativa | Checklist F4-09 + verificação automática de que cada referência aponta para um arquivo existente |
| F4-06 | Rastreabilidade de 100% dos resultados finais | PRD §5.2 (KPI Rastreabilidade), RF-01 | `results/<run_id>/manifest.json` lista todos os artefatos com SHA-256, edição, SHA-256 da entrada, versão do pipeline (commit e indicação de árvore suja), configuração, semente e SHA-256 do protocolo | Teste: todo arquivo em `results/<run_id>/` está no manifesto, e o SHA-256 de cada um confere |
| F4-07 | Revisão conjunta antes de qualquer publicação | PRD §9.4 (AUD-02), RNF-03 | README, Gold/CSV, gráficos e relatório foram confrontados entre si, e nenhuma célula suprimida num artefato pode ser deduzida de totais ou parcelas de outro. Registro assinado pelo responsável antes de publicar | Evidência no formato de `templates/evidence.md`, em `docs/project/revisao-divulgacao-<run_id>.md` (local APROVADO), com a lista de artefatos e as somas conferidas. Apoio automático: TX-03. **Publicação** (decisão P-03) = push para o GitHub público ou qualquer artefato compartilhado. Só agregados Gold revisados são copiados de `results/` (ignorado) para uma pasta separada de publicados, com nome definido no ticket |
| F4-08 | Teste de compreensão com um leitor não técnico | PRD §13 Fluxo B, §17 | Registro com: população e filtro identificados, um perfil explicado nas palavras do leitor, uma pergunta para a ONG, e as dificuldades encontradas | Evidência registrada pelo humano |
| F4-09 | Checklists de interpretação e redação | PRD §17, §16, RF-07, RNF-07 | Checklist preenchido: sem linguagem causal; sem generalização para toda a juventude; sem rótulo de capacidade nos clusters (lista inicial de termos proibidos, decisão P-08, que pode crescer: "causa", "explica", "determina", "melhores/piores alunos", "fracos", "inteligência"; a busca automática por esses termos no relatório e nas frases dos clusters apoia o checklist, e cada ocorrência é revisada pelo humano); ressalva em cada gráfico; limitações explícitas (representatividade, ausência, viés e privacidade); Mariana presente no problema, na jornada e no storytelling | Evidência (checklist preenchido e revisado) |
| F4-10 | README com execução de ponta a ponta, local e sem rede após o download dos dados e das dependências; fonte dos microdados citada | PRD §5.1 objetivo 6, RNF-02, RNF-08, §17 | Seguindo o README numa máquina com dados e dependências já baixados, com a rede desligada, o pipeline gera os artefatos | Evidência: execução registrada com a rede desabilitada |

---

## Requisitos transversais

| ID | Requisito | Origem | Critério de aceite observável | Verificação |
|---|---|---|---|---|
| TX-01 | Regra de tamanho mínimo: toda célula publicada (contagem, média ou proporção, inclusive cruzamentos como UF × cluster) baseada em menos de 30 registros é substituída pelo marcador neutro `suprimido`. **APROVADA** a definição de "baseada em": para contagem, o próprio valor; para média, o número de registros do grupo; para proporção, tanto o numerador (por exemplo, treineiros do cluster) quanto o denominador (registros do cluster) precisam ser ≥ 30 | PRD §9.4, RNF-03, D-1 | O valor da célula não aparece em nenhuma saída. Uma legenda explica os dois motivos possíveis: grupo com menos de 30 registros e proteção contra reconstrução por diferença. O relatório informa quantas células foram suprimidas | Teste unitário: grupo de 29 → `suprimido`; grupo de 30 → valor publicado |
| TX-02 | Supressão complementar contra reconstrução por diferença | PRD §9.4, D-1 | Em toda linha ou coluna que publica um total, o número de células suprimidas é 0 ou ≥ 2. Quando a primária deixa só uma, a regra suprime mais uma (algoritmo proposto abaixo) | Teste unitário: subtotal com uma única célula suprimida → uma segunda célula é suprimida, e o valor original não pode ser recalculado a partir do total e das parcelas publicadas |
| TX-03 | Testes de divulgação obrigatórios para toda saída publicada, nos dois caminhos | PRD §9.4, RNF-03, AUD-02 | Os testes 29/30 e de subtotal rodam sobre RF-08 (caminho G), RF-13, a visualização nacional (caminho N), as tabelas Gold e os CSVs | Testes parametrizados por caminho (G e N) × saída. Uma verificação automática percorre todos os CSVs de `results/<run_id>/` e confere TX-01 e TX-02. **Não bloqueia o início de F1–F3** |
| TX-04 | Agentes de IA trabalham só com fixtures sintéticas e agregados Gold | PRD §9.4 ("Agentes de IA"), síntese item 24 | Os testes usam só fixtures sintéticas em `src/test/resources/`. Nenhuma linha de Bronze ou Silver vai para prompt nem para saída de ferramenta. O código não imprime linhas de DataFrame | Gate `sem-impressao-de-linhas` (busca por `.show(` em `src/main/java`; coletar agregados é permitido). Teste do sentinela de F1-08. Declaração do responsável na evidência de cada execução sobre a base real |
| TX-05 | Execução local, sem cloud | RNF-02, PRD §18 pergunta 4 | O pipeline roda em Linux, na máquina de 16 GB e 8 núcleos, com a configuração aprovada | Evidência de F1-06 e da execução final |

### Algoritmo de supressão complementar

**APROVADA** (origem: PRD §9.4):

1. Aplicar a supressão primária (TX-01) a todas as células.
2. Para cada linha e cada coluna que tenha total publicado e exatamente uma célula suprimida, suprimir também a célula não suprimida de **menor contagem** nessa linha ou coluna (empate: a primeira na ordem de exibição).
3. Repetir o passo 2 até nenhuma linha ou coluna ficar com exatamente uma supressão.
4. Se um total depender de uma única parcela publicada, suprimir também o total.

A revisão conjunta (F4-07) cobre as combinações **entre** artefatos que esse algoritmo, aplicado tabela a tabela, não vê, como um total nacional no README somado às parcelas de outra tabela.

---

## Contratos, dados e integrações

### Nomes provisórios de campos do ENEM

Nenhum nome abaixo é real. Todos são preenchidos em F0-12 a partir do dicionário de 2024.

| Nome provisório | Papel | Etapa que usa |
|---|---|---|
| `‹PROVISÓRIO:ID_LINHA›` | identificador por linha, se existir (F0-07) | F2-05 |
| `‹PROVISÓRIO:PRESENCA_CN›`, `‹PROVISÓRIO:PRESENCA_CH›`, `‹PROVISÓRIO:PRESENCA_LC›`, `‹PROVISÓRIO:PRESENCA_MT›` | presença por prova objetiva | F2-01 |
| `‹PROVISÓRIO:SITUACAO_REDACAO›` | situação da redação | F2-01 (F0-09) |
| `‹PROVISÓRIO:NOTA_CN›`, `‹PROVISÓRIO:NOTA_CH›`, `‹PROVISÓRIO:NOTA_LC›`, `‹PROVISÓRIO:NOTA_MT›`, `‹PROVISÓRIO:NOTA_REDACAO›` | cinco notas (features) | F2-06, F3-02 |
| `‹PROVISÓRIO:TREINEIRO›` | indicador de treineiro | F3-06, F3-07 |
| `‹PROVISÓRIO:GEO›` | campo geográfico (só no caminho G) | F2-09, F3-07, F3-09, F4-02 |

O código referencia esses papéis por uma configuração de mapeamento, não por nomes fixos no código (PRD §16: "abstrair mapeamento de colunas").

### Camadas e saídas

**APROVADA** (nomes, caminhos, `run_id` e promoção do Gold temporário; origem: RF-04, PRD §9.3, §11). `data/` e `results/` ficam no `.gitignore` (F1-01):

| Camada | Local | Conteúdo |
|---|---|---|
| Bronze | `data/bronze/enem/2024/` | arquivos originais sem alteração + `metadados.json` (F0-01) |
| Silver | `data/silver/enem/2024/` | Parquet tipado, com colunas de motivos de não elegibilidade e a marca `elegivel` |
| Gold | `data/gold/<run_id>/` | Parquet agregado: balanços, RF-05, RF-13, avaliação de `k`, perfis, H1/H2/H3 |
| Resultados | `results/<run_id>/` | CSV Gold suprimidos, gráficos, relatório, `manifest.json` |

`run_id` = data e hora UTC da execução + 8 primeiros caracteres do SHA-256 da configuração. O Gold só é promovido a `data/gold/<run_id>/` ao final de uma execução bem-sucedida, gravando primeiro num diretório temporário e depois renomeando. Isso torna F1-03 ("sem publicar Gold") observável pela ausência do diretório.

### Metadados mínimos por execução

`run_id`, edição, SHA-256 de cada arquivo de entrada, versões de JDK/Spark/aplicação, commit Git e indicação de árvore suja, configuração completa, semente, caminho G/N, SHA-256 do protocolo, início, fim, duração por etapa e os dois balanços (RF-01, PRD §5.2, RNF-01, RNF-04).

---

## Escolhas técnicas reversíveis (todas APROVADAS em 02/12/2026)

### P-T1. Par Spark/JDK — APROVADA

- **Decisão:** Apache Spark **4.3.0** (Scala 2.13) com **JDK 21 LTS**, build pelo **Maven Wrapper** (`./mvnw`) versionado no projeto (decisão P-02). O responsável instala o JDK 21.
- **Fato verificado na documentação oficial** (consulta em 02/12/2026):
  - https://spark.apache.org/docs/latest/ diz "This documentation is for Spark version 4.3.0" e "Spark runs on Java 17/21/25, Scala 2.13, Python 3.11+, and R 4.0+ (Deprecated)".
  - https://spark.apache.org/downloads.html lista "Spark 4.3.0 released (Oct 30, 2026)" e informa que o Spark 4 é pré-compilado com Scala 2.13.
- **Justificativa:** o PRD prefere JDK 21 (cabeçalho, §11). Ele é LTS e consta da lista oficial do Spark 4.3.0.
- **HIPÓTESE A VERIFICAR:**
  - Existência dos artefatos `org.apache.spark:spark-sql_2.13:4.3.0` e `spark-mllib_2.13:4.3.0` no Maven Central. Conferir em F1-02.
  - Necessidade de flags `--add-opens` ao rodar o Spark embarcado (via `java` direto, Surefire/JUnit ou exec), e não via `spark-submit`. A página oficial consultada **não** menciona essas flags. Confirmar no smoke test de F1 e registrar as flags realmente necessárias.
  - Suporte de Java no Spark 3.5.x: **não verificado** (a página da versão 3.5 não foi lida). Esta spec não afirma nada sobre o 3.5.x.
- **Impacto local:** a máquina tem JDK 17 e não tem Maven. O JDK 21 é instalado pelo responsável; o Maven vem pelo wrapper.

### P-T2. Biblioteca de gráficos — APROVADA

- **Decisão:** **XChart** (`org.knowm.xchart:xchart`), com versão fixada em F1-02.
- **Fato verificado** (https://github.com/knowm/XChart, consulta em 02/12/2026): licença Apache-2.0; exporta PNG, JPG, BMP, GIF e TIFF; SVG e EPS exigem a dependência opcional `de.erichseifert.vectorgraphics2d:VectorGraphics2D`; o README declara "Java 11 and up".
- **Justificativa:** API pequena para barras, histogramas e séries; PNG nativo e SVG com uma dependência; suficiente para quatro gráficos estáticos (PRD §6.1).
- **Alternativa:** JFreeChart. É mais madura e mais flexível, mas tem API mais extensa e exige outra biblioteca para SVG.
- **HIPÓTESE A VERIFICAR:** funcionamento em modo headless (`-Djava.awt.headless=true`) sem servidor gráfico; licença do VectorGraphics2D; licenças de JFreeChart e JFreeSVG, se a alternativa for escolhida; versão estável atual. Conferir antes de fixar, por causa de RNF-08 e da publicação do portfólio.

### P-T3. Execução local e memória (16 GB, 8 núcleos) — APROVADA

Origem: PRD §18 pergunta 4, RNF-02, RNF-05, síntese item 21. Valores a confirmar no baseline de F1-06.

- `master = local[8]`.
- Heap da JVM definido **no lançamento** (`-Xmx10g`), por script em `scripts/` ou pelo `argLine` do Surefire. A documentação oficial diz, sobre `spark.driver.memory`: "In client mode, this config must not be set through the SparkConf directly in your application, because the driver JVM has already started at that point" (configuration.html, consulta em 02/12/2026). Que o mesmo vale para o Spark embarcado em `local[8]` é **HIPÓTESE A VERIFICAR** no smoke test de F1. Sobram cerca de 6 GB para o sistema operacional e para o cache de páginas do Parquet.
- `spark.sql.shuffle.partitions = 64`. O padrão documentado é 200 (sql-performance-tuning.html, consulta em 02/12/2026); 64 = 8 núcleos × 8. A Adaptive Query Execution, ativa por padrão segundo a mesma página, pode reagrupar partições.
- `spark.local.dir = data/tmp/spark` (dentro de `data/`, fora do Git).
- Parquet com a compressão padrão do Spark.
- Lançamento: `./mvnw package` + `scripts/run-pipeline.sh`, que chama `java` com o classpath das dependências copiadas, o heap e as flags confirmadas em P-T1.

### P-T4. Formato único de ID — APROVADA

Ver "Convenções desta spec".

### P-T5. Locais de registro — APROVADA

- Registro do F0: `docs/project/DADOS-E-LIMITACOES.md`.
- Protocolo: `docs/project/METODOLOGIA.md`.
- Evidências: `docs/project/baseline-amostra.md` e `docs/project/revisao-divulgacao-<run_id>.md`.
- Testes com fixtures sintéticas em `src/test/resources/fixtures/`.

---

## Valores do protocolo — declarar antes da base real

Nenhum valor abaixo foi escolhido olhando dados. Todos foram decididos em 02/12/2026 (coluna "Status") e entram em `docs/project/METODOLOGIA.md`, seção "Protocolo declarado" (F3-01), antes de qualquer execução sobre a base real.

| # | Item | Valor | Origem | Status |
|---|---|---|---|---|
| V-01 | Escala das features | `StandardScaler` com `withMean = true` e `withStd = true` definidos **explicitamente**, ajustado sobre os elegíveis. O padrão do Spark é diferente: o guia oficial diz "`withStd`: True by default" e "`withMean`: False by default" (https://spark.apache.org/docs/latest/ml-features.html, Spark 4.3.0, consulta em 02/12/2026). O Javadoc da classe (`StandardScaler`, Spark 4.3.0) traz só as assinaturas de `withMean()` e `withStd()`, sem descrever os padrões | PRD §10 passo 3, §10.1 | AJUSTADA |
| V-02 | Distância | Euclidiana no espaço padronizado para o K-Means, com `distanceMeasure = euclidean` definido explicitamente. Silhouette pelo `ClusteringEvaluator` com `distanceMeasure = squaredEuclidean`, também explícito; é o padrão documentado ("supports "squaredEuclidean" (default), "cosine"", Javadoc do `ClusteringEvaluator`, Spark 4.3.0, consulta em 02/12/2026). **Esse Silhouette difere do Silhouette clássico (distância euclidiana)**: os valores não são diretamente comparáveis com os da literatura que usa a forma clássica, e o relatório declara isso. A medida é **fixa em todas as execuções** (escolha de `k`, H1 e reprodutibilidade) | PRD §10.1 | APROVADA |
| V-03 | Faixa de `k` | `k = 2, 3, 4, 5, 6` | PRD §10 passo 4, §18 pergunta 7 | APROVADA |
| V-04 | Parâmetros do K-Means | `seed = 42`, `maxIter = 100`, `tol = 1e-4`, `initMode = "k-means\|\|"`, `initSteps = 2`, todos definidos **explicitamente** no código. Padrões do Spark 4.3.0 (consulta em 02/12/2026): `initMode` "Default: k-means\|\|" e `initSteps` "Default: 2" (texto literal do ScalaDoc de `KMeans`); `maxIter = 20`, `tol = 0.0001`, `seed = None` e `distanceMeasure = 'euclidean'` segundo a assinatura de `pyspark.ml.clustering.KMeans` 4.3.0 (não conferidos em texto literal do Javadoc/ScalaDoc, que não descrevem esses padrões). Cada execução registra nos metadados `numIter` (exposto por `KMeansSummary`, herdado de `ClusteringSummary`: "param: numIter Number of iterations") e `convergiu = numIter < maxIter`, para cada `k` avaliado | RF-06, RNF-01 | AJUSTADA |
| V-05 | Regra de escolha de `k` | Maior Silhouette entre os `k` da faixa | PRD §10.1, §18 pergunta 7 | APROVADA |
| V-06 | Desempate | Se a diferença de Silhouette for ≤ 0,01, escolher o menor `k` | PRD §10.1, §18 pergunta 7 | APROVADA |
| V-07 | H1: baseline | Quantis de mesma frequência da média aritmética das cinco notas em unidades originais, com número de faixas = `k` escolhido | PRD §10.1 (H1) | AJUSTADA (mesmo `k`, confirmado) |
| V-08 | H1: concordância | Adjusted Rand Index (ARI) entre a partição do K-Means e a do baseline, calculado pela tabela de contingência sobre todos os elegíveis | PRD §10.1 (H1) | APROVADA (ARI usado nas faixas do ajuste de H1) |
| V-09 | H1: critério | Avaliar nesta ordem, parando na primeira condição verdadeira: (1) Silhouette do `k` escolhido < 0,25: "inconclusiva"; (2) ARI ≥ 0,80: "os perfis refletem nível geral, não formato"; (3) 0,50 ≤ ARI < 0,80: "sustentação parcial"; (4) ARI < 0,50: H1 "sustentada" ("perfis de formato"). Baseline por quantis com o mesmo `k` (V-07) | PRD §10.1 (H1), §2.4 | AJUSTADA |
| V-10 | H2: unidade | Diferença absoluta, em pontos percentuais, entre a proporção de um cluster numa região e a proporção nacional desse cluster | PRD §18 pergunta 8 (unidade definida na spec, AUD-06c) | APROVADA |
| V-11 | H2: nível e limiar | Grande região como nível de teste (UF só descritiva). H2 sustentada se ao menos uma combinação região × cluster não suprimida tiver diferença ≥ 5 p.p. Sem teste de significância, porque com n grande quase toda diferença é significativa | PRD §10.1 (H2), §18 pergunta 8 | APROVADA |
| V-12 | H3: critério | A = média de z(redação) − média de z(CN, CH, LC, MT), por cluster. H3 sustentada se algum cluster tiver \|A\| ≥ 0,5 desvio-padrão. Caso contrário: não sustentada | PRD §10.1 (H3) | APROVADA |
| V-13 | Pareamento de clusters | Busca exaustiva sobre as `k!` permutações (no máximo 720 para `k ≤ 6`), escolhendo a que minimiza a soma das distâncias euclidianas entre centroides no espaço padronizado. Fornece o mínimo exato da distância total. Alternativa equivalente: algoritmo húngaro | PRD §5.2, síntese seção 2 | APROVADA |
| V-14 | Tolerâncias de reprodutibilidade | Contagens: igualdade exata. Centroides: \|Δ\| ≤ 0,01 por coordenada no espaço padronizado, medida **após o pareamento** (V-13). Proporções por cluster: \|Δ\| ≤ 0,001 (0,1 p.p.). Silhouette: \|Δ\| ≤ 0,001. `k` escolhido: igual | PRD §5.2, §18 pergunta 9 | AJUSTADA (centroides após o pareamento) |
| V-15 | Duplicatas | **DEPENDE DO F0** (F0-07). Declarar a regra antes da base real | PRD §18 pergunta 10 | APROVADA (depende do F0) |

---

## Matriz de verificação dos pontos críticos

| Ponto | Requisitos | Evidência ou teste |
|---|---|---|
| Dois balanços (físico × elegibilidade) e regra única com treineiros | F1-05, F2-01 a F2-04 | Testes unitários e de integração com fixtures; CSVs dos balanços em cada execução |
| Falha de contrato × erro recuperável de linha | F1-03, F1-04 | Fixtures `contrato-coluna-ausente` e `linha-malformada`; código de saída, ausência de Gold, balanço físico |
| Dois caminhos da decisão f | F0-05, F2-09, F3-07, F3-09, F4-02, TX-03 | Testes parametrizados por `caminho = G` e `caminho = N` |
| Supressão, marcador "suprimido" e revisão conjunta | TX-01 a TX-03, F4-04, F4-07 | Testes 29/30 e de subtotal nos dois caminhos; verificação automática dos CSVs; evidência da revisão conjunta |
| Reprodutibilidade com pareamento | F3-11, V-13, V-14 | Teste de permutação de rótulos; dupla execução na fixture e na base real |
| Protocolo antes dos experimentos, baseline de H1 e métrica de H3 | F3-01, F3-08, F3-10, V-01 a V-14 | SHA-256 do protocolo nos metadados; recusa de execução com SHA-256 divergente; testes das métricas |
| Gráficos em Java com CSV Gold | F4-01 a F4-03 | Teste de séries = CSV; gate de pareamento de arquivos |
| Amostra pequena antes da base real | F1-06, TX-05 | Evidência com tempo, memória e disco por etapa e o SHA-256 da entrada |
| Regra de agentes de IA e `data/` fora do Git | TX-04, F1-01, F1-08 | Gates `data-fora-do-git` e `sem-impressao-de-linhas`; teste do sentinela; declaração do responsável |

---

## Gates propostos

**Não executados.** Dependem do Maven Wrapper e do `pom.xml` criados em F1 (`docs/VERIFICATION.md`: "`./mvnw test` (somente se o wrapper existir)"). Servem para atualizar depois `.workflow/gates.json` e `docs/VERIFICATION.md`, com aprovação humana. Esta spec **não** altera esses arquivos.

| ID proposto | Modos | Observação |
|---|---|---|
| `java-build-test` | standard, critical | Compila e roda testes unitários e de integração só com fixtures sintéticas. Inclui a regra de versão do JDK (por exemplo, `maven-enforcer-plugin` com `requireJavaVersion`) |
| `java-unit` | lightweight | Ciclo rápido |
| `data-fora-do-git` | lightweight, standard, critical | Cobre `data/` e `results/` (F1-01). Em 02/12/2026, `git check-ignore -q data/bronze/probe` retornava 1 |
| `sem-impressao-de-linhas` | standard, critical | Apoia TX-04. Proíbe só a impressão de linhas (`.show(`). Coletar agregados pequenos para o driver é permitido (por exemplo, a tabela de contingência k × k do ARI, V-08) |
| `graficos-com-csv` | standard, critical | Cada imagem em `results/<run_id>/` tem o CSV de mesmo nome base. Só depois da primeira execução de F4 |
| Gates atuais do template | conforme `gates.json` | Mantidos sem alteração |

Comandos, no formato de lista de argumentos usado por `.workflow/gates.json` (sem shell). Os gates que precisam de pipe, negação ou substituição de comando usam `sh -c` ou, de preferência, um script verificador em `scripts/`:

```text
java-build-test          ["./mvnw", "-B", "-ntp", "verify"]
java-unit                ["./mvnw", "-B", "-ntp", "test"]
data-fora-do-git (1/3)   ["git", "check-ignore", "-q", "data/bronze/probe"]
data-fora-do-git (2/3)   ["git", "check-ignore", "-q", "results/probe"]
data-fora-do-git (3/3)   ["sh", "-c", "test -z \"$(git ls-files data/ results/ | grep -v '^data/README.md$')\""]
sem-impressao-de-linhas  ["sh", "-c", "! grep -rn '\\.show(' src/main/java"]
graficos-com-csv         script a criar em scripts/ (por exemplo, scripts/check_charts_csv.py <dir>)
template-structure       ["python3", "scripts/validate_template.py"]
skills-synchronized      ["python3", "scripts/sync_skills.py", "--check"]
template-tests           ["python3", "-m", "unittest", "discover", "-s", "tests", "-v"]
```

Esta spec não altera o CI (`.github/workflows/ci.yml`). Decisão P-04: o CI ganha JDK 21 e `./mvnw -B -ntp verify`, rodando só com fixtures sintéticas, num **ticket separado que exige autorização do responsável**. Esse ticket preserva `actions/checkout@v6.0.3` se o repositório usar SHA-256.

---

## Casos de erro e segurança

- **Falha de contrato:** a execução termina com código diferente de zero e sem Gold (F1-03).
- **Erro de linha:** a linha é rejeitada, contada e registrada sem conteúdo (F1-04).
- **SHA-256 divergente** da Bronze ou do protocolo: a execução é encerrada (F1-07, F3-01).
- **Divulgação:** o marcador `suprimido`, a supressão complementar e a revisão conjunta antes de publicar (TX-01 a TX-03, F4-07). O limite de 30 é regra preliminar de produto, não garantia de anonimização nem regra legal (PRD §9.4).
- **Sem cruzamento** com bases identificáveis. Sem linhas individuais nem identificadores nas saídas (PRD §9.4, §6.4).
- **Logs** sem microdados (F1-08).
- **Agentes de IA** só com fixtures sintéticas e agregados (TX-04). Operações com dados reais exigem autorização humana específica (`docs/WORKFLOW.md`, "Aprovações").
- **`data/` e `results/` fora do Git** antes de qualquer download (F1-01). Bronze e Silver nunca vão para o Git; só agregados Gold revisados são publicados (F4-07).
- **Pendência registrada na síntese:** levar a regra de agentes e microdados para o `AGENTS.md`, com autorização específica. Esta spec não edita o `AGENTS.md`.

## Fora do escopo

- **P1 / F5:** API REST com Spring Boot (RF-10), PostgreSQL, dashboard e filtros (RF-11), relatório separado para ONG (RF-12) e Docker Compose (PRD §6.2, §14 F5).
- **P2:** comparação entre edições, processamento incremental, integração com outros indicadores e painel interno da ONG (PRD §6.3).
- Tudo o que está na PRD §6.4: classificação ou predição individual, causalidade, inferência para toda a juventude, streaming ou infraestrutura distribuída para aparentar Big Data, sistema de gestão de alunos.
- Checklist do seminário (Anexo A do PRD): referência de origem, não critério de pronto.
- Tickets e código: virão em `workflow-to-tickets`, que usa esta spec aprovada.

## Ambiguidades / decisões

### Decisões humanas (02/12/2026)

Dadas pelo responsável após a revisão da versão `draft` (SHA-256 `301d6393ef9f93cde747b47ffd283e1d32250de073dfcfb12d23fe6b1ce874bf`).

**Propostas aprovadas como estavam (APROVADA):** Spark 4.3.0 + JDK 21 (P-T1); XChart (P-T2); `local[8]`, `-Xmx10g`, `spark.sql.shuffle.partitions = 64`, `spark.local.dir` dentro de `data/` e `scripts/run-pipeline.sh` (P-T3); formato de IDs (P-T4); locais de registro (P-T5); política de erro de linha (F1); supressão complementar (TX-02); regra dos 30 no numerador e no denominador (TX-01); camadas, `run_id` e Gold temporário promovido; `k` de 2 a 6 com desempate (V-03, V-05, V-06); H2 em p.p. absolutos por grande região, ≥ 5 p.p. (V-10, V-11); H3 com \|A\| ≥ 0,5 DP (V-12); pareamento por permutação (V-13); duplicatas dependentes do F0 (V-15).

**Propostas ajustadas (AJUSTADA):**

1. **V-01:** `StandardScaler` com `withMean = true` e `withStd = true`, definidos explicitamente. Conferido: o padrão do Spark é `withMean = false` e `withStd = true`, segundo o guia oficial de features do Spark 4.3.0 (o Javadoc da classe não descreve os padrões).
2. **V-09 (H1):** quatro saídas, nesta ordem: Silhouette < 0,25 → inconclusiva; ARI ≥ 0,80 → os perfis refletem nível geral; 0,50 ≤ ARI < 0,80 → sustentação parcial; ARI < 0,50 → sustentada. Baseline por quantis com o mesmo `k` (V-07).
3. **V-14:** tolerância de centroides ≤ 0,01 no espaço padronizado, medida após o pareamento.

**Decisões complementares sobre o protocolo (02/12/2026, segunda rodada):**

4. **V-02 — APROVADA:** euclidiana no K-Means; Silhouette com `squaredEuclidean`. Esse Silhouette difere do clássico (euclidiano), e a medida é fixa em todas as execuções.
5. **V-04 — AJUSTADA:** `seed = 42`, `maxIter = 100`, `tol = 1e-4`, `initMode = "k-means||"`, `initSteps = 2`, todos explícitos. Padrões conferidos e registrados na linha V-04. Cada execução registra se convergiu (`numIter < maxIter`).

**Perguntas abertas, agora decididas:**

| # | Decisão | Onde entra |
|---|---|---|
| P-01 | "Presentes" = presença registrada nos dois dias; códigos exatos após o F0 | F2-08 |
| P-02 | JDK 21. O projeto usa Maven Wrapper (`./mvnw`); o responsável instala o JDK 21 | P-T1, F1-02 |
| P-03 | `results/` fica no `.gitignore`. Os publicados vão para uma pasta separada, só com agregados Gold, depois da revisão conjunta. Publicação = push para o GitHub público ou qualquer artefato compartilhado. Bronze e Silver nunca vão para o Git | F1-01, F4-07, gates |
| P-04 | CI com JDK 21 e `./mvnw verify` só com fixtures sintéticas, num ticket separado que exige autorização do responsável. Preservar `actions/checkout@v6.0.3` se o repositório for SHA-256 | "Gates propostos" |
| P-05 | O responsável extrai a amostra: aleatória, semente fixa, cerca de 50 mil linhas, em `data/`. O agente pode escrever o script, mas não o executa nem exibe linhas | F1-06 |
| P-06 | Mais de 1% de linhas rejeitadas = falha de contrato. Declarado antes da base real e revisto após o F0 | Política de erro de linha (F1) |
| P-07 | O que não depende do F0 pode começar antes: esqueleto Maven, `.gitignore` e falha de contrato com fixtures sintéticas | Dependências entre etapas |
| P-08 | Lista inicial de termos proibidos, que pode crescer: "causa", "explica", "determina", "melhores/piores alunos", "fracos", "inteligência" | F4-09 |
| P-09 | Sim: ticket pequeno com rascunho de `docs/PROJECT_CONTEXT.md` e `docs/GLOSSARY.md` a partir do PRD, aprovado pelo responsável | Tickets |
| — | F1-01 (`data/` no `.gitignore`) é o primeiro ticket; nenhum download antes dele | F1-01, F0 |

### Perguntas abertas restantes

- Nome da pasta de publicados (P-03): definir no ticket correspondente.

### Itens bloqueados pelo F0

Significado de "nota válida de redação"; códigos de presença e de treineiro; campo geográfico e caminho G/N; encoding e separador; identificador por linha e regra de duplicatas; nomes reais das cinco notas e seus limites.

### Registro histórico

A seção "Ordem autorizada" da síntese diz que "`workflow-to-spec` não deve ser iniciado". Essa ordem valia na aprovação da síntese e foi substituída pela instrução do responsável de 02/12/2026, que pediu esta spec.

**Nota sobre `MIGRATION_FROM_V1.md` (02/12/2026):** durante a redação desta spec, `git status` mostrou o arquivo como apagado. O responsável informou que ele mesmo apagou e restaurou o arquivo e que não há outro agente escrevendo neste worktree. O arquivo foi restaurado; não houve escrita concorrente.

---

## Rastreabilidade PRD → spec

| PRD | Requisitos da spec |
|---|---|
| RF-01 | F0-01, F4-06 |
| RF-02 | F1-03, F1-04, F1-05 |
| RF-03 | F1-05, F2-01 a F2-04 |
| RF-04 | F1-07, F2-07, "Camadas e saídas" |
| RF-05 | F2-08 (decisão P-01) |
| RF-06 | F3-02 a F3-04 |
| RF-07 | F3-05, F3-06 |
| RF-08 | F3-07, F3-09 (caminho G), TX-03 |
| RF-09 | F4-01 a F4-05 |
| RF-13 | F2-09, TX-03 |
| RNF-01 | F1-02, F3-11, P-T1 |
| RNF-02 | TX-05, F4-10, P-T3 |
| RNF-03 | TX-01 a TX-03, F4-04, F4-07 |
| RNF-04 | F1-08 |
| RNF-05 | F1-06, P-T3 (decisão P-05) |
| RNF-06 | F2-06, fixtures em todos os testes |
| RNF-07 | F4-03, F4-09 |
| RNF-08 | F0-11, F4-10, P-T2 |
| §5.2 KPIs | F1-05, F2-03, F2-04, F3-04, F3-11, F4-01, F4-06, F4-10 |
| §9.1.1 | F0-02 a F0-08 |
| §9.4 | TX-01 a TX-04, F4-07 |
| §9.5 | F2-01, F2-02, F3-06, F3-07 |
| §9.6 | F0-05, F2-09, F3-07, F3-09, F4-02 |
| §10 / §10.1 | F3-01 a F3-10, V-01 a V-15 |
| §11 (`data/`) | F1-01 |
| §13 Fluxos A e B | F1-03, F4-05, F4-08 |
| §17 DoD | F4-05, F4-08, F4-09, F4-10 |
| RF-10, RF-11, RF-12 | Fora do escopo (P1) |
