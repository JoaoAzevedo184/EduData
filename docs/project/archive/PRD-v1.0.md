# PRD — EduData: Inteligência Educacional com Big Data

**Versão:** 1.0 (proposta inicial)  
**Status:** Planejamento / sujeito à validação técnica do dataset  
**Data:** 26/11/2026  
**Contexto:** Seminário Avaliativo Final de Big Data — Sistemas de Informação, 6º período, UNINASSAU Olinda  
**Tecnologia principal:** Java + Apache Spark  
**Persona principal:** Mariana Costa (fictícia), gestora de organização social de educação

---

## 1. Visão do produto

O **EduData** é uma solução de inteligência educacional que transforma microdados públicos do Exame Nacional do Ensino Médio (ENEM) em indicadores e perfis estatísticos de desempenho. Seu objetivo é apoiar gestores de organizações sociais, educadores e formuladores de programas educacionais na identificação de padrões relevantes para **planejamento e priorização de intervenções**.

A primeira entrega é um pipeline reprodutível de engenharia e mineração de dados, implementado principalmente em **Java e Apache Spark**, acompanhado de relatórios e visualizações. Uma API REST e um dashboard interativo são possíveis evoluções, e **não são pré-requisitos para o MVP acadêmico**.

**Proposta de valor:** converter um conjunto de dados público volumoso e pouco acessível ao público não técnico em **evidências interpretáveis**, acompanhadas de metodologia, origem, indicadores de qualidade e limitações.

**Princípio central:** o EduData oferece apoio à decisão, não diagnósticos individuais nem prova de causalidade. O ENEM descreve participantes do exame, não toda a juventude brasileira.

## 2. Contexto, oportunidade e problema

### 2.1 Problema social

Organizações comunitárias que oferecem preparação para o ENEM precisam decidir quais áreas reforçar, onde direcionar recursos e como explicar suas prioridades a parceiros e financiadores. Nem sempre dispõem de especialistas capazes de processar bases públicas extensas, validar informações e traduzir resultados para decisões práticas.

### 2.2 Problema do produto

Os microdados oficiais podem exigir tratamento intensivo, interpretação de dicionários, manejo de dados ausentes e aplicação criteriosa de técnicas estatísticas. Um dashboard que exibe apenas médias não satisfaz integralmente a proposta de mineração de dados exigida no seminário.

### 2.3 Pergunta norteadora

**Quais perfis de desempenho aparecem entre os participantes do ENEM e como sua distribuição varia por unidade da federação ou região, dentro dos limites de representatividade do exame?**

### 2.4 Hipóteses a investigar (não são resultados)

- H1: existem perfis de desempenho distintos entre as cinco áreas de nota analisadas.
- H2: a distribuição desses perfis varia por região ou unidade da federação.
- H3: certos perfis apresentam maior assimetria entre redação e provas objetivas.

Cada hipótese exige dados, critérios de elegibilidade, gráficos e interpretação antes de ser considerada sustentada.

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
3. **Explorar perfis:** examina agrupamentos de desempenho, comparações regionais e o tamanho de cada grupo.
4. **Planejar intervenção:** cruza os achados contextuais com avaliações internas da ONG para priorizar aulas e recursos.
5. **Avaliar resultados:** monitora os **próprios indicadores internos da ONG**; o ENEM isoladamente não demonstra o impacto causal das ações da instituição.

## 4. Público-alvo e stakeholders

- **Primário:** coordenadores de ONGs, cursinhos populares e programas sociais de educação (Mariana).
- **Secundário:** educadores, pesquisadores iniciantes, gestores públicos e estudantes interessados em dados educacionais.
- **Stakeholders acadêmicos:** equipe de desenvolvimento, professor avaliador e colegas presentes no seminário.

## 5. Objetivos e medidas de sucesso

### 5.1 Objetivos do MVP

1. Ingerir microdados oficiais de **uma edição** do ENEM (preferencialmente 2024) e documentar versão, fonte, volume e características.
2. Aplicar ETL reprodutível em Java/Spark, com regras explícitas e métricas de qualidade.
3. Realizar mineração de dados real por **K-Means**, registrando parâmetros e avaliação.
4. Produzir **ao menos quatro visualizações** com descrições e conclusões comprováveis.
5. Elaborar uma análise crítica de limitações, viés e representatividade.
6. Permitir demonstração local com um comando/documentação clara e sem depender de rede durante a apresentação.

### 5.2 Indicadores verificáveis (metas do projeto, não resultados medidos)

| KPI | Critério proposto |
|---|---|
| Rastreabilidade | 100% dos resultados finais identificam dataset, edição e versão do pipeline |
| Integridade ETL | Contagem de entradas = válidos + excluídos + segregados, conforme regra documentada |
| Reprodutibilidade | Execução repetida com mesmas entradas e semente produz os mesmos indicadores dentro da tolerância definida |
| Mineração | Pelo menos duas alternativas de `k` avaliadas; valor de Silhouette e interpretação apresentados |
| Storytelling | Pelo menos 4 gráficos legíveis, cada um associado a uma pergunta e conclusão |
| Governança | Nulos, exclusões, coerência de notas e limitações explicitados |
| Demonstração | Pipeline e artefatos finais acessíveis localmente, com uma versão pré-processada para contingência |

**Não estabelecer valores artificiais para:** número de registros, tamanho em GB, melhor Silhouette, número de clusters ou descobertas. Todos devem ser apurados durante a execução.

## 6. Escopo

### 6.1 MVP obrigatório — fase acadêmica (P0)

- Download **manual** e conferência do pacote oficial e dicionário do INEP.
- Leitura dos microdados no Spark via Java, com esquema e separador conforme documentação daquela edição.
- Data Lake local em camadas Bronze (originais), Silver (tratados) e Gold (resultados agregados).
- Validações: campos obrigatórios, tipos, consistência, ausência de notas e elegibilidade para análises.
- Estatísticas descritivas e comparação por grande região/UF, quando os campos existirem no dicionário.
- K-Means sobre as notas das áreas definidas e justificadas; normalização antes do treinamento.
- Experimentos com diferentes `k`, semente fixa, Silhouette e relatório de parâmetros.
- Visualizações exportadas (PNG/SVG/HTML estático) e relatório resumido com interpretações.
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
| RF-02 | Ingerir os arquivos de entrada via Spark Java | P0 | Registros lidos e contados; erros de esquema são relatados sem interrupção silenciosa |
| RF-03 | Validar e limpar dados | P0 | Regras e contagens de excluídos, nulos e válidos são exportadas |
| RF-04 | Persistir Bronze/Silver/Gold | P0 | Diretórios de saída separados e legíveis; nomes e esquemas documentados |
| RF-05 | Gerar estatísticas exploratórias | P0 | Contagens, distribuições e médias para populações definidas |
| RF-06 | Treinar K-Means | P0 | Modelo treinado sobre features selecionadas/normalizadas com semente fixa |
| RF-07 | Avaliar clusterização | P0 | Comparação de `k`, Silhouette, tamanho dos grupos e interpretação dos centroides |
| RF-08 | Descrever diferenças regionais | P0 | Agregados apresentam denominadores, filtros e supressão de grupos pequenos |
| RF-09 | Exportar gráficos e relatório | P0 | Pelo menos quatro gráficos ligados a perguntas e achados, sem conclusões sem evidência |
| RF-10 | Consultar agregados por API | P1 | Endpoints documentados e testados, sem exposição de microdados por participante |
| RF-11 | Filtrar dashboard | P1 | Interface consulta somente agregados autorizados e preserva metadados dos filtros |
| RF-12 | Gerar relatório simplificado para ONG | P1 | Texto distingue evidência, hipótese e limitação |

## 8. Requisitos não funcionais

| ID | Requisito | Critério |
|---|---|---|
| RNF-01 | Reprodutibilidade | Dependências fixadas, semente do modelo registrada, instruções de execução e hash de entrada |
| RNF-02 | Portabilidade | Execução local em Linux; não exigir cloud para o seminário |
| RNF-03 | Segurança e privacidade | Dados Gold públicos apenas em forma agregada e com regra de tamanho mínimo de grupo |
| RNF-04 | Observabilidade | Logs de início/fim, etapa, duração, contagens e falhas; não registrar microdados em logs |
| RNF-05 | Performance | Registrar tempo real de cada etapa, recursos e tamanho do dataset; meta final definida após baseline |
| RNF-06 | Testabilidade | Testes com fixtures pequenas e cenários de nulos, tipos inválidos e limites de notas |
| RNF-07 | Usabilidade | Gráficos legíveis com títulos explicativos, unidade, denominador e ressalvas |
| RNF-08 | Licenciamento | Citar fonte dos microdados e verificar condições de redistribuição de dados e artefatos |

## 9. Dados, qualidade e os 3 V's

### 9.1 Fonte

**Fonte primária:** página oficial do INEP para microdados do ENEM:  
https://www.gov.br/inep/pt-br/acesso-a-informacao/dados-abertos/microdados/enem

Usar uma edição no MVP (2024 proposta). O **dicionário da edição efetivamente baixada é a fonte de verdade para nomes, tipos e disponibilidade das variáveis**. Antes da implementação, confirmar quais variáveis geográficas, notas, presença e questionário estão disponíveis no arquivo público atual.

### 9.2 Três V's

- **Volume:** medido por bytes em disco, total de linhas, registros elegíveis e particionamento; não presumir quantidade.
- **Variedade:** campos numéricos e categóricos, além de arquivos de dados, dicionários e metadados; distinguir variedade de atributos de variedade de formatos.
- **Velocidade:** atualização **periódica por edição** e ingestão em lote; não alegar captura contínua/streaming.

### 9.3 Camadas e qualidade

- **Bronze:** arquivo recebido sem alteração e metadados/checksum.
- **Silver:** dados tipados, validados, filtrados e com transformações rastreáveis.
- **Gold:** tabelas agregadas, métricas do modelo e perfis de clusters para gráficos/API.

Validar: leitura correta de encoding/delimitador, contagem de registros, valores ausentes, notas fora dos limites definidos pela documentação, presença necessária para a análise, duplicações conforme granularidade, categorias desconhecidas, distribuição de exclusões por região e risco de viés introduzido pelos filtros.

### 9.4 Privacidade

Microdados oficiais abertos não dispensam análise de risco de reidentificação. O produto não publicará linhas individuais, identificadores nem células agregadas de baixo tamanho. **Regra preliminar de produto:** suprimir ou agregar resultados de grupos com menos de 30 registros, sujeita a validação de risco e dos campos realmente expostos. Esse limite não é garantia de anonimização ou regra legal universal. Não cruzar microdados com bases identificáveis.

## 10. Metodologia de mineração

**Pergunta analítica:** há grupos de participantes com padrões distintos entre notas de Linguagens, Ciências Humanas, Ciências da Natureza, Matemática e Redação?

1. Selecionar registros com notas válidas nas cinco dimensões, documentando o viés desse filtro; manter análise descritiva separada para não elegíveis.
2. Selecionar as cinco notas como features **somente após confirmar seus nomes e semântica no dicionário**.
3. Padronizar features usando `StandardScaler` ou estratégia justificada.
4. Treinar `org.apache.spark.ml.clustering.KMeans` com semente e parâmetros fixos, experimentando, por exemplo, `k = 2..6` conforme viabilidade.
5. Avaliar `ClusteringEvaluator`/Silhouette, tamanhos de grupos, centroides e estabilidade qualitativa em experimentos.
6. Descrever clusters por notas originais e comparar sua distribuição por UF/região **após** o treinamento; não utilizar UF ou condição socioeconômica como feature no MVP.
7. Interpretar os achados com cautela; grupos algorítmicos não são categorias oficiais nem rótulos de capacidade individual.

**Entregas analíticas mínimas:** distribuição dos participantes elegíveis; desempenho por área; perfis médios dos clusters; proporção de clusters por região/UF com tamanho de amostra.

## 11. Arquitetura técnica

```text
Pacote público do INEP + dicionário
             |
             v
     Java 21 + Apache Spark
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
  Agregados + gráficos + relatório   [MVP P0]
             |
             +--> PostgreSQL -> Spring Boot API -> Dashboard  [P1]
```

### Componentes

- **Java:** linguagem principal para ingestão, transformação, análise e mineração.
- **Apache Spark (SQL/DataFrame + ML):** processamento de dados e ML escaláveis. Fixar versão compatível com o runtime antes da implementação.
- **Maven:** compilação, gestão de dependências e testes.
- **Parquet:** persistência eficiente de camadas tratadas.
- **JUnit 5:** testes unitários e de integração.
- **PostgreSQL / Spring Boot:** opcionais, voltados apenas à leitura de agregados Gold.
- **Frontend:** opcional; gráficos estáticos ou relatório HTML são suficientes no MVP.

### Organização sugerida do repositório

```text
edudata/
├── README.md
├── pom.xml
├── docs/
│   ├── PRD.md
│   ├── METODOLOGIA.md
│   ├── DADOS-E-LIMITACOES.md
│   └── SEMINARIO.md
├── data/                 # fora do Git; apenas instruções/fixtures versionadas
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
├── results/              # métricas, imagens e relatórios gerados
└── scripts/              # comandos de execução e validação
```

## 12. Histórias de usuário

- **HU-01 / Gestora:** como Mariana, quero ver diferenças de desempenho entre regiões para contextualizar decisões sobre conteúdo do cursinho.
- **HU-02 / Gestora:** como Mariana, quero entender os perfis encontrados, seus tamanhos e limites para não confundir grupos estatísticos com diagnósticos individuais.
- **HU-03 / Gestora:** como Mariana, quero exportar gráficos confiáveis para compartilhar hipóteses e justificar discussões com parceiros.
- **HU-04 / Analista:** como analista, quero conferir a qualidade e a rastreabilidade dos dados para reproduzir qualquer resultado.
- **HU-05 / Avaliador:** como professor, quero entender origem, 3 V's, ETL, algoritmo, resultados e limitações em uma apresentação clara e demonstrável.

## 13. Fluxos de uso e critérios de aceite de ponta a ponta

**Fluxo A — pipeline acadêmico:** baixar edição -> registrar metadados -> ingerir -> validar -> criar Silver -> minerar -> avaliar -> exportar Gold e gráficos.  
**Aceite:** cada etapa tem logs, contagens e artefatos; falha explícita em caso de arquivo incorreto; resultados reproduzíveis.

**Fluxo B — evidência para a persona:** abrir relatório -> identificar edição e filtros -> examinar gráfico -> ler conclusão e limitações -> definir hipótese de intervenção que deverá ser validada pela ONG.  
**Aceite:** Mariana consegue compreender o achado sem conhecer K-Means; o relatório não promete resultados que não podem ser inferidos da base.

**Fluxo C — demonstração no seminário:** apresentar problema da Mariana -> 3 V's medidos -> pipeline -> método de clusterização -> quatro gráficos -> achado de destaque -> limitações e próximos passos.  
**Aceite:** demonstração cabe no tempo, funciona offline e todas as evidências são reais.

## 14. Backlog e fases

| Fase | Entregas | Dependência | Prioridade |
|---|---|---|---|
| F0 — Descoberta | Seleção do arquivo oficial, dicionário, campos disponíveis, problema/hipóteses | Nenhuma | P0 |
| F1 — Ingestão | Maven/Spark Java, leitura, contagens, checksum, Bronze | F0 | P0 |
| F2 — Qualidade | Regras, relatórios de nulos/exclusões, Parquet Silver | F1 | P0 |
| F3 — Mineração | Features, normalização, K-Means, avaliação | F2 | P0 |
| F4 — Evidências | Gold, quatro gráficos, conclusões, limitações e roteiro | F3 | P0 |
| F5 — Produto | Spring Boot, PostgreSQL, dashboard e exportações | F4 | P1 |

### Cronograma acadêmico sugerido

- **26–27/11/2026:** dados oficiais, dicionário, projeto e ingestão.
- **28–29/11/2026:** ETL, validação, Silver e testes.
- **30/11–01/12/2026:** mineração, gráficos e análise crítica.
- **02/12/2026:** ensaio, artefatos offline, revisão de slides.

**Pendência de agenda:** o guia de avaliação menciona “quarta-feira, 3 de dezembro”, mas **03/12/2026 cai em uma quinta-feira**. Confirmar com o professor a data do seminário antes de assumir o compromisso.

## 15. Checklist de conformidade com avaliação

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

## 16. Riscos e mitigação

| Risco | Impacto | Mitigação |
|---|---|---|
| Mudança/ausência de campo no pacote público | Alto | Validar dicionário primeiro; abstrair mapeamento de colunas |
| Dados grandes em hardware limitado | Médio/alto | Execução local com partições, Parquet e amostra apenas para testes; resultado final preferencialmente com base integral |
| Filtro de notas completas enviesar resultados | Alto | Informar elegibilidade e comparar perfil dos excluídos quando possível |
| Clusters sem separação significativa | Médio | Relatar Silhouette e limites; não forçar história positiva |
| Correlações confundidas com causalidade | Alto | Linguagem descritiva e revisão metodológica |
| Reidentificação em agregados pequenos | Alto | Limites de publicação, supressão e revisão de risco |
| Tempo consumido pela API/interface | Alto | Entrega P0 independente de front-end |
| Falha de rede/demo | Médio | Slides, gráficos, relatórios e dataset de demonstração locais |

## 17. Definição de pronto — MVP (DoD)

- [ ] Dataset, dicionário e metadados da edição selecionada identificados e conferidos.
- [ ] Código Java/Spark compila e executa com comandos documentados.
- [ ] Pipeline Bronze–Silver–Gold gera contagens verificáveis e logs.
- [ ] Testes básicos de qualidade de dados e de transformações passam.
- [ ] Modelo K-Means executado com parâmetros rastreáveis e avaliação objetiva.
- [ ] Pelo menos quatro visualizações e suas interpretações baseadas em dados estão prontas.
- [ ] Limitações (representatividade, ausência, viés e privacidade) estão explícitas.
- [ ] Persona Mariana aparece no problema, na jornada e no storytelling.
- [ ] Slides e demonstração offline foram ensaiados.
- [ ] Nenhum resultado inventado ou dado individual exposto.

## 18. Perguntas em aberto e decisões

1. **Qual edição do ENEM?** Proposta: 2024, após conferir pacote e dicionário.
2. **Quais variáveis geográficas estão efetivamente disponíveis?** Definir a granularidade somente após inspeção do dicionário.
3. **Quantos integrantes e responsabilidades?** Distribuir ETL, mineração, qualidade/documentação, visualizações e apresentação conforme equipe real.
4. **Onde executar?** Local no notebook ou homelab, conforme benchmark inicial; cloud não é requisito.
5. **Data oficial de entrega?** Confirmar divergência dia da semana/data no checklist.
6. **Existirá dashboard no seminário?** Decisão recomendada: só após concluir resultados do MVP.

## 19. Referências e fontes

- **Guia da disciplina:** *Checklist de Revisão Final — Guia para o Seminário Avaliativo Final e Prático de Big Data* (documento fornecido para o projeto).
- **INEP — Microdados ENEM:** https://www.gov.br/inep/pt-br/acesso-a-informacao/dados-abertos/microdados/enem
- **Apache Spark — MLlib:** https://spark.apache.org/docs/latest/ml-guide.html
- **Apache Spark — Clustering e exemplo Java:** https://spark.apache.org/docs/latest/ml-clustering.html
- **ANPD — Anonimização e risco:** https://www.gov.br/anpd/pt-br/centrais-de-conteudo/documentos-tecnicos-orientativos/estudo_tecnico_sobre_anonimizacao_de_dados_na_lgpd___analise_juridica.pdf/@@display-file/file

---

**Resumo executivo:** O EduData é um projeto acadêmico de Big Data centrado em Java e Apache Spark, com uma usuária socialmente relevante — Mariana, gestora de uma ONG educacional. O sucesso da primeira entrega é a produção de mineração e insights verificáveis sobre os microdados do ENEM, não a quantidade de telas construídas. A expansão para API e dashboard só começa depois que os resultados, a governança e a interpretação estiverem consolidados.
