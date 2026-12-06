# PRD — EduData: Inteligência Educacional com Big Data

**Versão:** 1.1  
**Status:** Planejamento v1.1 / sujeito à validação técnica do dataset (F0)  
**Data:** 02/12/2026  
**Contexto:** projeto de portfólio, desenvolvimento solo, sem prazo. Origem: Seminário Avaliativo Final de Big Data — Sistemas de Informação, 6º período, UNINASSAU Olinda (já realizado).  
**Tecnologia principal:** Java (JDK LTS compatível com a versão do Spark escolhida; preferência: 21) + Apache Spark (versões fixadas conforme RNF-01)  
**Persona principal:** Mariana Costa (fictícia), gestora de organização social de educação

---

## Histórico de mudanças

| Versão | Data | Mudança |
|---|---|---|
| 1.0 | 26/11/2026 | Proposta inicial para o seminário. SHA-256 `04296ecb6d650bad6440be12f2e9e69383ce9543d1fbc9f83f0a9bfd175e94c3`. Cópia arquivada em `docs/project/archive/PRD-v1.0.md`. |
| 1.1 | 02/12/2026 | Aplica os itens 1–25 aprovados em `docs/reviews/PRD-v1.0-synthesis.md` (síntese das revisões A e B), com os ajustes da seção "Decisões humanas — aprovação da síntese (02/12/2026)" e a decisão D-1 (opção Média). Principais mudanças: reenquadramento como portfólio sem prazo; etapas sem datas; checklist do seminário movido para o Anexo A; regra única de elegibilidade com treineiros incluídos; critérios de saída do F0; alternativa nacional se a geografia não servir; dois balanços de contagem; protocolo de mineração declarado antes dos experimentos; reprodutibilidade com alinhamento de clusters; gráficos em Java com CSV Gold; tabela de elegibilidade (RF-13); regras de supressão e de uso de agentes de IA. Os IDs não foram renumerados. As versões de JDK e Spark ficam para a spec. |
| 1.1 (ajuste final) | 02/12/2026 | Stack no cabeçalho e no diagrama passa a "Java (JDK LTS compatível com a versão do Spark escolhida; preferência: 21)". Perguntas 7–10 da §18 marcadas como decididas: ficam para a spec, declaradas antes de rodar na base real; a 10 depende da saída do F0. Nenhum valor escolhido. |
| 1.1 (correções da auditoria) | 02/12/2026 | Corrige a afirmação da linha "1.1" de que os itens 1–25 estavam aplicados: a auditoria `docs/reviews/PRD-v1.1-audit-codex.md` (SHA-256 `e16f5e3da317efa75310bbd16bea6a71e8ace9ce3965341f97aff4c40e8ec25d`) encontrou aplicação parcial nos itens 8, 14 e 19. Versão anterior arquivada em `docs/project/archive/PRD-v1.1-f99adb69.md` (SHA-256 `f99adb69736d0fcea35dadc056877103ae297454dfbab093e7a8fa3cbaa13940`). Corrigidos: proporção de treineiros por cluster nos dois caminhos da §9.6 (AUD-01); testes de divulgação como critério de toda saída publicada (AUD-02, parte); pareamento de clusters pela menor distância total (AUD-05); coerência do caminho nacional na jornada, §6.1, §9.1.1 e §9.3 (AUD-04); anotação de `data/` como requisito (AUD-07). AUD-03 mantido como está, por decisão humana. Decisões humanas posteriores, registradas na síntese: revisão conjunta de README, Gold/CSV, gráficos e relatório antes de qualquer publicação (AUD-02, restante; §9.4); marcador neutro "suprimido", com legenda dos dois motivos (AUD-08; §9.4); execução local sem rede após o download dos dados e das dependências (AUD-06a; §5.1); declaração da persona como ilustrativa no Fluxo B mantida e aprovada (AUD-06b; texto inalterado); "em pontos percentuais" removido da pergunta 8, com a unidade definida na spec (AUD-06c; §18). |

---

## 1. Visão do produto

O **EduData** é uma solução de inteligência educacional que transforma microdados públicos do Exame Nacional do Ensino Médio (ENEM) em indicadores e perfis estatísticos de desempenho. Seu objetivo é apoiar gestores de organizações sociais, educadores e formuladores de programas educacionais na identificação de padrões relevantes para **planejamento e priorização de intervenções**.

O projeto nasceu como trabalho do seminário de Big Data e segue agora como **projeto de portfólio**, desenvolvido por uma pessoa e sem prazo fixo.

A primeira entrega é um pipeline reprodutível de engenharia e mineração de dados, implementado principalmente em **Java e Apache Spark**, acompanhado de relatório e visualizações. Uma API REST e um dashboard interativo são possíveis evoluções e **não são pré-requisitos para o MVP**.

**Proposta de valor:** converter um conjunto de dados público volumoso e pouco acessível ao público não técnico em **evidências interpretáveis**, acompanhadas de metodologia, origem, indicadores de qualidade e limitações.

**Princípio central:** o EduData oferece apoio à decisão, não diagnósticos individuais nem prova de causalidade. O ENEM descreve participantes do exame, não toda a juventude brasileira.

## 2. Contexto, oportunidade e problema

### 2.1 Problema social

Organizações comunitárias que oferecem preparação para o ENEM precisam decidir quais áreas reforçar, onde direcionar recursos e como explicar suas prioridades a parceiros e financiadores. Nem sempre dispõem de especialistas capazes de processar bases públicas extensas, validar informações e traduzir resultados para decisões práticas.

### 2.2 Problema do produto

Os microdados oficiais podem exigir tratamento intensivo, interpretação de dicionários, manejo de dados ausentes e aplicação criteriosa de técnicas estatísticas. Um dashboard que exibe apenas médias não satisfaz integralmente a proposta de mineração de dados do projeto.

### 2.3 Pergunta norteadora

**Quais perfis de desempenho aparecem entre os participantes do ENEM e como sua distribuição varia por unidade da federação ou região, dentro dos limites de representatividade do exame?**

A parte regional depende da geografia confirmada no F0 (§9.1.1). Se a geografia for inadequada, vale a alternativa nacional da §9.6.

### 2.4 Hipóteses a investigar (não são resultados)

- H1: existem perfis de desempenho distintos entre as cinco áreas de nota analisadas.
- H2: a distribuição desses perfis varia por região ou unidade da federação. *Condicional à geografia confirmada no F0 (§9.6).*
- H3: certos perfis apresentam maior assimetria entre redação e provas objetivas.

Cada hipótese exige dados, critérios de elegibilidade, gráficos e interpretação antes de ser considerada sustentada. Os critérios de sustentação são declarados **antes dos experimentos** (§10.1). Resultado inconclusivo é aceitável quando justificado.

## 3. Persona principal

### Mariana Costa — Coordenadora de organização social de inclusão educacional

| Atributo | Descrição |
|---|---|
| Nome | Mariana Costa *(fictício)* |
| Idade | 40 anos |
| Local | Recife, Pernambuco |
| Ocupação | Gestora de uma ONG que oferece cursinhos comunitários e apoio a jovens de baixa renda |
| Experiência | Gestão de projetos, articulação de voluntários, captação de recursos e prestação de contas |
| Fluência em dados | Intermediária em planilhas e relatórios; não programa nem realiza mineração de dados |
| Objetivo | Justificar prioridades educacionais com evidências e ampliar o alcance do trabalho social |
| Limitações | Equipe pequena, recursos financeiros restritos e pouca disponibilidade para análise técnica |

**Declaração da persona:** “Quero usar dados reais para compreender melhor o contexto educacional e decidir onde investir nossos esforços, sem depender de análises que eu não consigo explicar.”

### 3.1 Mapa de empatia

| Dimensão | Descrição |
|---|---|
| **Pensa e sente** | Preocupa-se com oportunidades desiguais; quer produzir impacto; teme tomar decisões baseadas em impressões |
| **Ouve** | Relatos de alunos e professores; exigências de financiadores; pedidos de mais apoio acadêmico |
| **Vê** | Diferenças de oportunidade; dados públicos disponíveis mas pouco compreensíveis; orçamento limitado |
| **Fala e faz** | Organiza cursinhos, articula parcerias, apresenta resultados e planeja intervenções |
| **Dores** | Dificuldade em interpretar microdados; falta de indicadores; custo de análise; risco de conclusões indevidas |
| **Ganhos** | Indicadores claros, argumentos transparentes, prioridades melhor fundamentadas e prestação de contas consistente |

### 3.2 Jobs to be done

- **Quando** preciso planejar o próximo ciclo do cursinho, **quero** analisar indicadores educacionais regionais, **para** definir temas que merecem investigação adicional.
- **Quando** apresentar uma proposta a um financiador, **quero** gráficos e metodologia claros, **para** justificar escolhas com evidências e ressalvas.
- **Quando** observar um padrão inesperado, **quero** saber de onde vieram os dados e como o grupo foi calculado, **para** não interpretar incorretamente os resultados.

### 3.3 Jornada da persona

1. **Reconhecer o problema:** Mariana reúne relatos de dificuldades educacionais, sem conseguir verificar seu alcance regional.
2. **Consultar evidências:** observa indicadores gerados pelo EduData a partir de microdados oficiais.
3. **Explorar perfis:** examina agrupamentos de desempenho, comparações regionais (quando a geografia permitir; caso contrário, a visão nacional da §9.6) e o tamanho de cada grupo.
4. **Planejar intervenção:** cruza os achados contextuais com avaliações internas da ONG para priorizar aulas e recursos.
5. **Avaliar resultados:** monitora os **próprios indicadores internos da ONG**; o ENEM isoladamente não demonstra o impacto causal das ações da instituição.

## 4. Público-alvo e stakeholders

- **Primário:** coordenadores de ONGs, cursinhos populares e programas sociais de educação (Mariana).
- **Secundário:** educadores, pesquisadores iniciantes, gestores públicos e estudantes interessados em dados educacionais.
- **Stakeholders do projeto:** o desenvolvedor (solo) e os leitores do portfólio. Origem acadêmica (histórico): professor avaliador e colegas do seminário.

## 5. Objetivos e medidas de sucesso

### 5.1 Objetivos do MVP

1. Ingerir microdados oficiais de **uma edição** do ENEM (preferencialmente 2024) e documentar versão, fonte, volume e características.
2. Aplicar ETL reprodutível em Java/Spark, com regras explícitas e métricas de qualidade.
3. Realizar mineração de dados real por **K-Means**, registrando parâmetros e avaliação.
4. Produzir **ao menos quatro visualizações**, geradas em Java e acompanhadas do CSV Gold correspondente, com descrições e conclusões comprováveis.
5. Elaborar uma análise crítica de limitações, viés e representatividade.
6. Permitir **execução local reproduzível documentada no README**, sem depender de rede após o download dos dados e das dependências. Uma versão pré-processada de reserva é opcional.

### 5.2 Indicadores verificáveis (metas do projeto, não resultados medidos)

| KPI | Critério proposto |
|---|---|
| Rastreabilidade | 100% dos resultados finais identificam dataset, edição e versão do pipeline |
| Integridade ETL | Dois balanços, cada um com estados exclusivos: **físico de leitura** (lidos = aceitos + rejeitados por erro de linha) e **de elegibilidade** (aceitos = elegíveis + não elegíveis). Os motivos de não elegibilidade podem coexistir e são contados à parte, sem entrar na soma. O tratamento de duplicatas é definido após o F0 |
| Reprodutibilidade | Com a mesma entrada (hash), versões, configuração e semente: contagens de ingestão e de elegibilidade **exatamente iguais**; para centroides, proporções e Silhouette, **alinhar os clusters das duas execuções pelos centroides**, pareando-os de modo a minimizar a distância total entre centroides (método detalhado na spec), e só então aplicar tolerâncias declaradas antes do teste |
| Mineração | Pelo menos duas alternativas de `k` avaliadas; valor de Silhouette e interpretação apresentados |
| Storytelling | Pelo menos 4 gráficos legíveis, gerados em Java, cada um com seu CSV Gold e associado a uma pergunta e conclusão |
| Governança | Nulos, exclusões, coerência de notas e limitações explicitados |
| Execução local | Pipeline e artefatos finais reproduzíveis localmente pelo README; versão pré-processada de reserva opcional |

**Não estabelecer valores artificiais para:** número de registros, tamanho em GB, melhor Silhouette, número de clusters ou descobertas. Todos devem ser apurados durante a execução.

## 6. Escopo

### 6.1 MVP obrigatório (P0)

- Download **manual** e conferência do pacote oficial e dicionário do INEP, com os critérios de saída do F0 (§9.1.1).
- Leitura dos microdados no Spark via Java, com esquema e separador conforme documentação daquela edição.
- Teste do pipeline de ponta a ponta com amostra pequena antes da base real (RNF-05).
- Data Lake local em camadas Bronze (originais), Silver (tratados) e Gold (resultados agregados).
- Validações: campos obrigatórios, tipos, consistência, ausência de notas e elegibilidade (§9.5), com os dois balanços de contagem (§5.2).
- Distinção entre falha de contrato do arquivo e erro isolado de linha (RF-02).
- Estatísticas descritivas nacionais em qualquer caso; comparação por grande região/UF condicional à geografia confirmada no F0 (§9.6).
- K-Means sobre as notas das áreas definidas e justificadas; normalização antes do treinamento.
- Experimentos com diferentes `k`, semente fixa, Silhouette e relatório de parâmetros, conforme protocolo declarado antes (§10.1).
- Visualizações geradas em Java e exportadas (PNG/SVG/HTML estático), cada uma com seu CSV Gold, e relatório resumido com interpretações.
- Tabela Gold de elegibilidade e exclusões (RF-13).
- Testes de transformação, documentação de execução e limitações metodológicas.

### 6.2 Extensões desejáveis — após núcleo pronto (P1)

- API REST de consulta de agregados com Spring Boot.
- PostgreSQL para resultados Gold e metadados das execuções.
- Interface responsiva com filtros por UF, edição e perfil.
- Relatórios de fácil leitura para coordenadores de ONGs.
- Docker Compose para execução dos serviços opcionais.

### 6.3 Evolução futura (P2)

- Comparação entre edições, após harmonização de dicionários e regras.
- Processamento incremental de novas edições disponibilizadas pelo INEP.
- Integração com outros indicadores educacionais oficiais **somente** quando houver comparabilidade justificável.
- Painel de indicadores internos da ONG separado dos dados do ENEM, para avaliação de resultados próprios.

### 6.4 Fora do escopo

- Identificar, classificar ou recomendar ações sobre participantes individuais.
- Predizer o desempenho individual de um aluno a partir dos microdados públicos.
- Afirmar causalidade entre contexto socioeconômico, região e nota.
- Fazer inferências sobre todos os jovens brasileiros a partir de participantes do exame.
- Implementar streaming em tempo real ou infraestrutura distribuída complexa apenas para aparentar Big Data.
- Criar um sistema de gestão de alunos ou de inscrições no ENEM.

## 7. Requisitos funcionais

| ID | Requisito | Prioridade | Critério de aceite |
|---|---|---|---|
| RF-01 | Registrar origem e metadados do dataset | P0 | Evidência de URL oficial, edição, data de obtenção, tamanho, hash e dicionário usado |
| RF-02 | Ingerir os arquivos de entrada via Spark Java | P0 | Registros lidos e contados. **Falha de contrato do arquivo** (ex.: coluna obrigatória ausente) encerra a execução com diagnóstico e sem publicar Gold dessa execução. **Erro recuperável de linha** segue a política documentada e entra no balanço físico de leitura. Verificado por duas fixtures, uma para cada caso |
| RF-03 | Validar e limpar dados | P0 | Regras de elegibilidade (§9.5) aplicadas; os dois balanços de contagem (§5.2) e os motivos de não elegibilidade são exportados |
| RF-04 | Persistir Bronze/Silver/Gold | P0 | Diretórios de saída separados e legíveis; nomes e esquemas documentados |
| RF-05 | Gerar estatísticas exploratórias | P0 | Contagens, distribuições e médias para as populações: **inscritos**, **presentes** e **elegíveis** |
| RF-06 | Treinar K-Means | P0 | Modelo treinado sobre features selecionadas/normalizadas com semente fixa |
| RF-07 | Avaliar clusterização | P0 | Comparação de `k` e Silhouette. Para cada cluster: tamanho, centroide nas notas originais, proporção de treineiros e uma frase descritiva sem rótulo de capacidade |
| RF-08 | Descrever diferenças regionais | P0 | *Condicional à geografia do F0 (§9.6).* Agregados apresentam denominadores e filtros. Supressão e testes de divulgação conforme a §9.4. Inclui a proporção de treineiros por UF |
| RF-09 | Exportar gráficos e relatório | P0 | Pelo menos quatro gráficos gerados em Java, cada um com seu CSV Gold. Cada conclusão do relatório cita a tabela Gold e o gráfico que a sustentam (verificável por checklist). Cada gráfico segue RNF-07 |
| RF-10 | Consultar agregados por API | P1 | Endpoints documentados e testados, sem exposição de microdados por participante |
| RF-11 | Filtrar dashboard | P1 | Interface consulta somente agregados autorizados e preserva metadados dos filtros |
| RF-12 | Gerar relatório simplificado para ONG | P1 | Formato separado do relatório P0 (Fluxo B). Texto distingue evidência, hipótese e limitação |
| RF-13 | Gerar tabela Gold de elegibilidade e exclusões | P0 | Por UF/região (ou nacional, conforme §9.6): inscritos, presentes, elegíveis, excluídos por motivo e percentual de exclusão. O relatório cita a tabela ao lado de qualquer comparação regional. Atende aos critérios de divulgação da §9.4 |

## 8. Requisitos não funcionais

| ID | Requisito | Critério |
|---|---|---|
| RNF-01 | Reprodutibilidade | Versões de JDK, Spark e demais dependências fixadas, com compatibilidade conferida na documentação oficial e registrada; semente do modelo registrada; instruções de execução e hash de entrada |
| RNF-02 | Portabilidade | Execução local em Linux; não exigir cloud |
| RNF-03 | Segurança e privacidade | Dados Gold públicos apenas em forma agregada, com regra de tamanho mínimo aplicada a toda célula publicada e supressão complementar. Os testes de divulgação da §9.4 são obrigatórios para toda saída publicada, nos dois caminhos da §9.6 |
| RNF-04 | Observabilidade | Logs de início/fim, etapa, duração, contagens e falhas; não registrar microdados em logs |
| RNF-05 | Performance | Antes da base real, executar o pipeline de ponta a ponta com amostra pequena na máquina-alvo. Medir tempo, memória e disco por etapa, com a entrada identificada pelo hash; meta final definida após baseline |
| RNF-06 | Testabilidade | Testes com fixtures pequenas e cenários de nulos, tipos inválidos e limites de notas |
| RNF-07 | Usabilidade | Cada gráfico informa edição, população, filtro, denominador e ressalva pertinente, com título explicativo e unidade |
| RNF-08 | Licenciamento | Citar fonte dos microdados e verificar condições de redistribuição de dados e artefatos |

## 9. Dados, qualidade e os 3 V's

### 9.1 Fonte

**Fonte primária:** página oficial do INEP para microdados do ENEM:  
https://www.gov.br/inep/pt-br/acesso-a-informacao/dados-abertos/microdados/enem

Usar uma edição no MVP (2024 proposta). O **dicionário da edição efetivamente baixada é a fonte de verdade para nomes, tipos e disponibilidade das variáveis**. Antes da implementação, confirmar quais variáveis geográficas, notas, presença e questionário estão disponíveis no arquivo público atual.

#### 9.1.1 Critérios de saída do F0

O F0 só termina quando estiverem registrados:

- lista de arquivos do pacote e colunas de cada um;
- campo geográfico disponível: arquivo, unidade de observação, significado (residência, escola ou local de prova) e cobertura, ou o registro documentado de que não há campo adequado;
- se notas e geografia podem ser ligadas (mesmo arquivo ou chave documentada);
- encoding e separador;
- existência de identificador por linha para deduplicação;
- campos de presença por prova, de situação da redação e de indicador de treineiro, com seus códigos.

### 9.2 Três V's

- **Volume:** medido por bytes em disco, total de linhas, registros elegíveis e particionamento; não presumir quantidade.
- **Variedade:** campos numéricos e categóricos, além de arquivos de dados, dicionários e metadados; distinguir variedade de atributos de variedade de formatos.
- **Velocidade:** atualização **periódica por edição** e ingestão em lote; não alegar captura contínua/streaming.

### 9.3 Camadas e qualidade

- **Bronze:** arquivo recebido sem alteração e metadados/checksum.
- **Silver:** dados tipados, validados, filtrados e com transformações rastreáveis.
- **Gold:** tabelas agregadas, métricas do modelo e perfis de clusters para gráficos/API.

Validar: leitura correta de encoding/delimitador, contagem de registros, valores ausentes, notas fora dos limites definidos pela documentação, presença necessária para a análise, duplicações conforme granularidade, categorias desconhecidas, distribuição de exclusões por região (ou nacional, conforme a §9.6) e risco de viés introduzido pelos filtros.

### 9.4 Privacidade

Microdados oficiais abertos não dispensam análise de risco de reidentificação. O produto não publicará linhas individuais, identificadores nem células agregadas de baixo tamanho. **Regra preliminar de produto:** suprimir ou agregar resultados de grupos com menos de 30 registros, sujeita a validação de risco e dos campos realmente expostos. Esse limite não é garantia de anonimização ou regra legal universal. Não cruzar microdados com bases identificáveis.

Aplicação da regra:

- vale para **toda célula publicada** (contagem, média ou proporção), inclusive cruzamentos como UF × cluster;
- células suprimidas aparecem com o marcador neutro "suprimido", e uma legenda explica os dois motivos possíveis: grupo com menos de 30 registros e proteção contra reconstrução por diferença. O relatório informa quantas células foram suprimidas;
- aplicar **supressão complementar** quando um total e as demais parcelas permitirem reconstruir por diferença o valor de uma célula suprimida;
- **critério de aceite de toda saída publicada** (RF-08, RF-13, a visualização nacional da §9.6, tabelas Gold e CSVs), nos dois caminhos da §9.6: testes com grupos de 29 e 30 registros e com um subtotal que contenha uma única célula suprimida (reconstrução por diferença). Não bloqueia o início de F1–F3;
- **revisão conjunta antes de qualquer publicação**, como critério de aceite: README, Gold/CSV, gráficos e relatório são confrontados entre si, para que nenhuma célula suprimida num artefato possa ser deduzida a partir de totais ou parcelas de outro.

**Agentes de IA:** agentes que apoiam o desenvolvimento trabalham só com fixtures sintéticas e agregados Gold. Linhas de Bronze ou Silver não são coladas em prompts nem em saídas de ferramenta.

### 9.5 Elegibilidade

- **Regra única:** é elegível para a clusterização o participante **presente nas quatro provas objetivas** e **com nota válida de redação**.
- O significado de "nota válida de redação" (códigos de situação da redação, tratamento de redação anulada ou zerada) é definido no F0 pelo dicionário da edição.
- **Treineiros entram** na clusterização.
- Saída obrigatória, nos dois caminhos da §9.6: **proporção de treineiros por cluster**, sempre, como em RF-07. Além disso, a proporção **por UF** se a geografia servir; caso contrário, **no total nacional** (decisão f).
- Os não elegíveis permanecem na análise descritiva e na tabela de elegibilidade (RF-13).

### 9.6 Geografia e alternativa nacional

- Se o F0 confirmar um campo geográfico adequado e ligável às notas, a comparação regional (H2, HU-01, RF-08) é feita e rotulada com o significado do campo (residência, escola ou local de prova), com denominador explícito.
- Se a geografia for inadequada, **mantém-se a edição** e a comparação regional é substituída por uma **4ª visualização nacional de elegibilidade e motivos de exclusão**. Nesse caso, H2 não é testada, RF-08 não se aplica e RF-13 passa a ser nacional. A proporção de treineiros fica por cluster e no total nacional (§9.5). Os critérios de divulgação da §9.4 continuam valendo para todas as saídas publicadas.

## 10. Metodologia de mineração

**Pergunta analítica:** há grupos de participantes com padrões distintos entre notas de Linguagens, Ciências Humanas, Ciências da Natureza, Matemática e Redação?

1. Selecionar os registros elegíveis pela regra da §9.5, documentando o viés desse filtro; manter análise descritiva separada para não elegíveis.
2. Selecionar as cinco notas como features **somente após confirmar seus nomes e semântica no dicionário**.
3. Padronizar features usando `StandardScaler` ou estratégia justificada.
4. Treinar `org.apache.spark.ml.clustering.KMeans` com semente e parâmetros fixos, experimentando, por exemplo, `k = 2..6` conforme viabilidade.
5. Avaliar `ClusteringEvaluator`/Silhouette, tamanhos de grupos, centroides e estabilidade qualitativa em experimentos.
6. Descrever clusters por notas originais e comparar sua distribuição por UF/região **após** o treinamento, se a geografia for adequada (§9.6); não utilizar UF ou condição socioeconômica como feature no MVP.
7. Interpretar os achados com cautela; grupos algorítmicos não são categorias oficiais nem rótulos de capacidade individual.

### 10.1 Protocolo declarado antes dos experimentos

Antes de rodar os experimentos, registrar:

- escala das features e distância de avaliação;
- faixa final de `k` e regra de escolha e desempate;
- critério de sustentação de cada hipótese:
  - **H1:** comparar a partição do K-Means com um **baseline por quantis da média das cinco notas**. Se as partições coincidirem, relatar que os perfis refletem nível geral, não formato;
  - **H2:** comparação de proporções por região/UF com denominadores (condicional à §9.6);
  - **H3:** métrica de assimetria por perfil = média padronizada da redação menos a média padronizada das quatro provas objetivas, relatando também os centroides nas unidades originais;
- tolerâncias de reprodutibilidade (§5.2).

Resultado fraco ou inconclusivo é aceito quando justificado.

**Entregas analíticas mínimas:** distribuição dos participantes elegíveis; desempenho por área; perfis médios dos clusters; proporção de clusters por região/UF com tamanho de amostra (ou, pela §9.6, a visualização nacional de elegibilidade e motivos de exclusão).

## 11. Arquitetura técnica

```text
Pacote público do INEP + dicionário
             |
             v
  Java (JDK LTS compatível com a versão do Spark escolhida; preferência: 21)
  + Apache Spark (versões fixadas, RNF-01)
  [ingestão, validação e ETL]
             |
             v
  Data Lake local / Parquet
   Bronze -> Silver -> Gold
             |
             +--> Spark ML (K-Means + Silhouette)
             |              |
             +<-------------+
             |
             v
  Agregados + CSV Gold + gráficos (Java) + relatório   [MVP P0]
             |
             +--> PostgreSQL -> Spring Boot API -> Dashboard  [P1]
```

### Componentes

- **Java:** linguagem principal para ingestão, transformação, análise, mineração e geração de gráficos.
- **Apache Spark (SQL/DataFrame + ML):** processamento de dados e ML escaláveis. Versão fixada com compatibilidade conferida na documentação oficial (RNF-01).
- **Maven:** compilação, gestão de dependências e testes.
- **Parquet:** persistência eficiente de camadas tratadas.
- **Biblioteca de gráficos Java:** a escolher na spec.
- **JUnit 5:** testes unitários e de integração.
- **PostgreSQL / Spring Boot:** opcionais, voltados apenas à leitura de agregados Gold.
- **Frontend:** opcional; gráficos estáticos ou relatório HTML são suficientes no MVP.

### Organização sugerida do repositório

A estrutura usa o repositório existente e seu template (`docs/project/`, `docs/specs/`, `docs/tickets/`).

```text
./
├── README.md
├── pom.xml
├── docs/
│   ├── project/
│   │   ├── PRD.md
│   │   ├── METODOLOGIA.md
│   │   └── DADOS-E-LIMITACOES.md
│   ├── specs/
│   └── tickets/
├── data/                 # deve constar do .gitignore (verificar antes de usar dados reais); apenas instruções/fixtures versionadas
│   ├── bronze/
│   ├── silver/
│   └── gold/
├── src/main/java/br/edu/edudata/
│   ├── ingestion/
│   ├── quality/
│   ├── transform/
│   ├── analytics/
│   ├── mining/
│   └── reporting/
├── src/test/
├── results/              # métricas, CSV, imagens e relatórios gerados
└── scripts/              # comandos de execução e validação
```

## 12. Histórias de usuário

- **HU-01 / Gestora:** como Mariana, quero ver diferenças de desempenho entre regiões para contextualizar decisões sobre conteúdo do cursinho. *Condicional à §9.6; se a geografia não servir, a história é atendida pela visualização nacional de elegibilidade e motivos de exclusão.*
- **HU-02 / Gestora:** como Mariana, quero entender os perfis encontrados, seus tamanhos e limites para não confundir grupos estatísticos com diagnósticos individuais.
- **HU-03 / Gestora:** como Mariana, quero exportar gráficos confiáveis para compartilhar hipóteses e justificar discussões com parceiros.
- **HU-04 / Analista:** como analista, quero conferir a qualidade e a rastreabilidade dos dados para reproduzir qualquer resultado.
- **HU-05 / Leitor do portfólio:** como avaliador do projeto, quero entender origem, 3 V's, ETL, algoritmo, resultados e limitações de forma clara e reproduzível.

## 13. Fluxos de uso e critérios de aceite de ponta a ponta

**Fluxo A — pipeline:** baixar edição -> registrar metadados -> ingerir -> validar -> criar Silver -> minerar -> avaliar -> exportar Gold, CSV e gráficos.  
**Aceite:** cada etapa tem logs, contagens e artefatos; falha de contrato do arquivo encerra a execução sem publicar Gold, e erro de linha segue a política documentada (RF-02); resultados reproduzíveis.

**Fluxo B — evidência para a persona:** abrir relatório -> identificar edição e filtros -> examinar gráfico -> ler conclusão e limitações -> definir hipótese de intervenção que deverá ser validada pela ONG.  
**Aceite:** um **único relatório estático**, com uma seção em linguagem simples, atende ao fluxo. Teste de compreensão com um leitor não técnico: ele identifica população e filtro, explica um perfil em suas palavras e formula uma pergunta para a ONG; respostas e dificuldades são registradas. O relatório declara que a persona é ilustrativa e não promete resultados que não podem ser inferidos da base. O relatório separado (RF-12) continua P1.

**Fluxo C — apresentação de portfólio (opcional):** apresentar problema da Mariana -> 3 V's medidos -> pipeline -> método de clusterização -> quatro gráficos -> achado de destaque -> limitações e próximos passos.  
**Aceite:** todas as evidências são reais e reproduzíveis pelo README.

## 14. Backlog e fases

Etapas em ordem, sem datas.

| Fase | Entregas | Dependência | Prioridade |
|---|---|---|---|
| F0 — Descoberta | Seleção do arquivo oficial, dicionário, critérios de saída da §9.1.1, problema/hipóteses | Nenhuma | P0 |
| F1 — Ingestão | Maven/Spark Java, teste com amostra pequena, leitura, contagens, checksum, Bronze | F0 | P0 |
| F2 — Qualidade | Regras de elegibilidade, balanços de contagem, relatórios de nulos/exclusões, Parquet Silver | F1 | P0 |
| F3 — Mineração | Protocolo da §10.1, features, normalização, K-Means, avaliação | F2 | P0 |
| F4 — Evidências | Gold, CSV, quatro gráficos em Java, tabela de elegibilidade, conclusões e limitações | F3 | P0 |
| F5 — Produto | Spring Boot, PostgreSQL, dashboard e exportações | F4 | P1 |

## 15. Checklist do seminário

Movido para o **Anexo A** como referência de origem. Não é critério de pronto.

## 16. Riscos e mitigação

| Risco | Impacto | Mitigação |
|---|---|---|
| Mudança/ausência de campo no pacote público | Alto | Validar dicionário primeiro; abstrair mapeamento de colunas |
| Notas e geografia não ligáveis ou geografia inadequada | Alto | Critérios de saída do F0 (§9.1.1); manter a edição e usar a alternativa nacional (§9.6) |
| Dados grandes em hardware limitado | Médio/alto | Teste com amostra pequena antes da base real (RNF-05); execução local com partições, Parquet e amostra apenas para testes; resultado final preferencialmente com base integral |
| Filtro de notas completas enviesar resultados | Alto | Informar elegibilidade e comparar perfil dos excluídos (RF-13) |
| Clusters sem separação significativa | Médio | Relatar Silhouette e limites; não forçar história positiva |
| Correlações confundidas com causalidade | Alto | Linguagem descritiva, ressalvas por gráfico (RNF-07) e checklist contra linguagem causal (§17) |
| Reidentificação em agregados pequenos | Alto | Limites de publicação, supressão e supressão complementar (§9.4) |
| Tempo consumido pela API/interface | Alto | Entrega P0 independente de front-end |
| Falha de rede em apresentação opcional | Baixo | Gráficos, CSV, relatório e Gold gerados e mantidos localmente |

## 17. Definição de pronto — MVP (DoD)

- [ ] Dataset, dicionário e metadados da edição selecionada identificados e conferidos, com os critérios de saída do F0.
- [ ] Código Java/Spark compila e executa com comandos documentados.
- [ ] Pipeline Bronze–Silver–Gold gera contagens verificáveis e logs.
- [ ] Testes básicos de qualidade de dados e de transformações passam.
- [ ] Modelo K-Means executado com parâmetros rastreáveis e avaliação objetiva, conforme protocolo da §10.1.
- [ ] Pelo menos quatro visualizações geradas em Java, com CSV Gold e interpretações baseadas em dados, estão prontas.
- [ ] Cada gráfico informa edição, população, filtro, denominador e ressalva (RNF-07).
- [ ] Relatório e materiais passam por checklist contra linguagem causal e contra generalização para toda a juventude.
- [ ] Limitações (representatividade, ausência, viés e privacidade) estão explícitas.
- [ ] Persona Mariana aparece no problema, na jornada e no storytelling.
- [ ] README com execução de ponta a ponta.
- [ ] Teste de compreensão do Fluxo B registrado.
- [ ] Nenhum resultado inventado ou dado individual exposto.

## 18. Perguntas em aberto e decisões

1. **Qual edição do ENEM?** Decidido: 2024 como proposta, mantida mesmo se a geografia não servir (§9.6). Confirmar a disponibilidade do pacote e do dicionário no F0.
2. **Quais variáveis geográficas estão efetivamente disponíveis?** Condicional: definida pelos critérios de saída do F0 (§9.1.1); se inadequada, vale a alternativa nacional (§9.6).
3. **Quantos integrantes e responsabilidades?** Decidido: desenvolvimento solo.
4. **Onde executar?** Decidido: localmente, em máquina com 16 GB de RAM e 8 núcleos; cloud não é requisito.
5. **Data oficial de entrega?** Não se aplica: projeto de portfólio, sem prazo.
6. **Existirá dashboard?** Segue P1: só após concluir os resultados do MVP.

Perguntas acrescentadas na v1.1 (os valores não são escolhidos neste PRD):

7. **Faixa final de `k` e regra de escolha e desempate (§10.1):** decidido: fica para a spec, declarado antes de rodar na base real.
8. **Critério de relevância para H2** (diferença de proporção, com unidade definida na spec; só se a geografia for adequada): decidido: fica para a spec, declarado antes de rodar na base real.
9. **Tolerâncias de reprodutibilidade** para centroides, proporções e Silhouette (§5.2): decidido: fica para a spec, declarado antes de rodar na base real.
10. **Tratamento de duplicatas:** decidido: fica para a spec, declarado antes de rodar na base real; depende da saída do F0 (existência de identificador por linha).

## 19. Referências e fontes

- **Guia da disciplina:** *Checklist de Revisão Final — Guia para o Seminário Avaliativo Final e Prático de Big Data* (documento fornecido para o projeto).
- **INEP — Microdados ENEM:** https://www.gov.br/inep/pt-br/acesso-a-informacao/dados-abertos/microdados/enem
- **Apache Spark — MLlib:** https://spark.apache.org/docs/latest/ml-guide.html
- **Apache Spark — Clustering e exemplo Java:** https://spark.apache.org/docs/latest/ml-clustering.html
- **ANPD — Anonimização e risco:** https://www.gov.br/anpd/pt-br/centrais-de-conteudo/documentos-tecnicos-orientativos/estudo_tecnico_sobre_anonimizacao_de_dados_na_lgpd___analise_juridica.pdf/@@display-file/file

## Anexo A — Checklist do seminário (referência de origem, não é critério de pronto)

| Critério do guia do professor | Evidência planejada no EduData |
|---|---|
| Definição do problema | Mariana, ONG, pergunta norteadora e impacto pretendido |
| Volume, Variedade, Velocidade | Quadro 3 V's com métricas reais e reconhecimento do batch |
| ETL/ELT | Fluxograma Bronze–Silver–Gold, regras e contagens |
| Exatidão e governança | Dicionário, nulos, consistência, deduplicação e limitações |
| Técnica de mineração | K-Means, normalização, critérios de seleção e Silhouette |
| Resultados e insights | Quatro gráficos, descrições interpretativas e hipótese testada |
| Vantagens/desvantagens | Escalabilidade, custo, complexidade, viés e representatividade |
| Curiosidade perspicaz | Um achado inesperado **somente se demonstrado pelos dados** |
| Apresentação | Até 15 slides, tempo ensaiado, storytelling e divisão de falas |

---

**Resumo executivo:** O EduData é um projeto de portfólio de Big Data, de origem acadêmica, centrado em Java e Apache Spark, com uma usuária socialmente relevante — Mariana, gestora de uma ONG educacional. O sucesso da primeira entrega é a produção de mineração e insights verificáveis sobre os microdados do ENEM, não a quantidade de telas construídas. A expansão para API e dashboard só começa depois que os resultados, a governança e a interpretação estiverem consolidados.
