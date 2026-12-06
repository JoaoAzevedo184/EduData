# Registro de revisão multiagente — PRD EduData v1.0 — Revisão A

- **Artefato e versão/commit:** `docs/project/PRD.md`, versão 1.0 (26/11/2026), arquivo não rastreado pelo Git (repositório em `3349db2 Initial commit`).
  - SHA-256 antes da leitura: `04296ecb6d650bad6440be12f2e9e69383ce9543d1fbc9f83f0a9bfd175e94c3`
  - SHA-256 conferido novamente ao final da revisão: ver seção "Verificação de integridade".
- **Skill:** carregada manualmente do projeto (`.claude/skills/multiagent-prd/SKILL.md`). A skill pessoal de mesmo nome (`~/.claude/skills/multiagent-prd/SKILL.md`) foi ignorada porque tem outro propósito: criar um PRD a partir de uma ideia, e não revisar um PRD existente.
- **Natureza:** Revisão A. **Análise única** de um só agente (Claude), conforme o fallback da skill. Não houve avaliação independente B nesta sessão, nem debate. Esta revisão não afirma que outro modelo participou.
- **Objetivo e critérios:** avaliar o PRD como base para gerar spec e tickets de um MVP acadêmico (Seminário Final de Big Data, Java + Apache Spark). Critérios usados: matriz da skill (abaixo), clareza e testabilidade, viabilidade de Java + Spark no prazo, premissas sobre os microdados do ENEM, limites estatísticos e de representatividade, fronteira entre MVP e evolução, e lacunas que impedem gerar spec e tickets.
- **Agentes e ferramentas realmente executados:** Claude Code (um agente) com leitura de arquivos e comandos locais somente de leitura (`sha256sum`, `ls`, `git ls-files`, `date`). Também houve uma consulta interna a um modelo revisor (ferramenta *advisor*) sobre a forma da revisão. Isso não constitui avaliação independente. Não houve acesso à rede nem ao dataset real do INEP.
- **Documentos lidos:** `AGENTS.md`, `SECURITY.md`, `docs/MULTIAGENT_PROTOCOL.md`, `templates/multiagent-review.md`, `docs/PROJECT_CONTEXT.md` (ainda é o modelo do template, não preenchido, e por isso não trouxe contexto) e o PRD.
- **Escopo e exclusões:**
  - Sem edição do PRD ou de outro arquivo existente.
  - Sem verificação do dataset real; tudo que depende dele está marcado como **hipótese**.
  - Sem consulta à documentação externa do Spark; as afirmações sobre versões vêm de conhecimento prévio e estão marcadas para verificar.
  - Nenhuma outra revisão deste PRD foi aberta. A pasta `docs/reviews/` não existia antes desta revisão.
- **Local de saída:** `templates/multiagent-review.md` não define local. Por isso foi usado o caminho pedido pelo usuário: `docs/reviews/PRD-v1.0-review-A-claude.md`.
- **Extensão do template:** a tabela de achados recebeu as colunas `Impacto` e `Tipo`, exigidas pelo pedido. A coluna `Tipo` usa três valores: **fato do PRD** (o que o documento diz ou omite, verificável pela leitura), **hipótese** (exige conferir o dataset, a documentação ou o contexto externo) e **proposta** (sugestão deste revisor).

---

## Matriz de avaliação (skill, passo 2)

| Dimensão | Avaliação resumida | Achados |
|---|---|---|
| Problema | Claro e bem delimitado (§2). A pergunta norteadora (§2.3) é respondível em tese. | A-08 |
| Persona | Bem construída, mas fictícia. O aceite que depende dela não é verificável. | A-07 |
| Valor | Proposta de valor coerente (§1). O valor real para a persona não é testado; para um seminário isso é aceitável se for declarado. | A-07 |
| MVP | Fronteira P0/P1 explícita e saudável (§6, §16). Há um ponto ambíguo sobre o relatório para a ONG. | A-12 |
| Fora de escopo | Bom (§6.4). Inclui não causalidade e não inferência populacional. | — |
| Requisitos | Numerados e com critério de aceite. Vários critérios não são testáveis ou dependem de definições ausentes. | A-02, A-03, A-04, A-11 |
| Métricas | KPIs de processo (§5.2) corretos. A decisão de não fixar valores (l.115) é prudente, mas deixa as hipóteses sem critério de decisão. | A-06 |
| Critérios de aceite | Parcialmente observáveis. Faltam tolerância, populações e regras de elegibilidade. | A-03, A-04 |
| Viabilidade | Tecnicamente plausível em local. O prazo é o problema principal. A versão do Spark e a ferramenta de gráficos não foram definidas. | A-01, A-05, A-09 |
| Riscos | Tabela boa (§16). Falta o risco de o arquivo público não permitir ligar notas e geografia. | A-08 |
| Privacidade | Tratamento acima da média (§9.4, RNF-03). Falta regra sobre agentes de IA e microdados. | A-13 |
| Dependências | O dicionário da edição é dependência de quase tudo e está corretamente em F0. A equipe e o hardware são desconhecidos. | A-10 |

---

## Avaliação independente A

Gravidade: **bloqueante** impede gerar spec e tickets úteis ou cumprir o objetivo; **alta** gera retrabalho ou resultado inválido se não for tratada na spec; **média** deve ser decidida na spec; **baixa** é ajuste.

| ID | Achado | Seção/linha/evidência | Gravidade | Tipo | Impacto | Recomendação |
|---|---|---|---|---|---|---|
| A-01 | O cronograma do PRD já se esgotou e o repositório não contém implementação. | §14, l.318–321: ingestão em 26–27/11, ETL em 28–29/11, mineração em 30/11–01/12, ensaio em 02/12. Hoje é **quarta, 02/12/2026**. `git ls-files` não mostra `pom.xml`, `src/` ou `.java`; `docs/specs/` e `docs/tickets/` têm só README. | **Bloqueante** (para o cronograma e o backlog, não para a qualidade do PRD) | Fato do repositório + **hipótese**: o código pode existir fora deste repositório | Se o seminário for em 03/12 (ou hoje), gerar spec e tickets para F0–F4 não cabe no prazo. Os tickets nasceriam obsoletos. | Decisão humana antes da spec. (a) Confirmar a data real e se há trabalho fora do repositório. (b) Se o prazo for de 1 a 2 dias, cortar para um "MVP de seminário" mínimo: ingestão, um filtro de elegibilidade, K-Means com 2–3 valores de `k` e 4 gráficos. Fazer **um único** ticket por fase e descartar P1. (c) Se o prazo foi adiado, refazer o cronograma com datas reais. |
| A-02 | A elegibilidade para a análise não está definida. | §10 passo 1 ("notas válidas nas cinco dimensões"), RF-03 ("regras"), §9.3 ("presença necessária"). O PRD não diz o que fazer com ausentes, eliminados, treineiros, redação anulada ou zerada e notas zero. | **Alta** (bloqueia ticket de F2) | Fato do PRD (omissão) + **hipótese** sobre os campos | O filtro decide a população analisada e, portanto, todos os resultados. Sem regra, o ticket de qualidade não tem critério de aceite. Tratar treineiros e redação anulada de formas diferentes muda os clusters. | Na spec, uma tabela de regras de elegibilidade com: campo do dicionário, valores aceitos, motivo e efeito esperado. **Hipótese a verificar no dicionário de 2024:** existência e semântica de campos de presença por prova, status da redação, indicador de treineiro e situação de conclusão do ensino médio. Decidir explicitamente se treineiros entram (recomendação: excluir da clusterização e relatar à parte). |
| A-03 | Vários critérios de aceite não são testáveis. | KPI Reprodutibilidade, l.109: "dentro da tolerância definida", mas nenhuma tolerância é definida. RF-05, l.163: "populações definidas", que não estão definidas. RF-09, l.167: "sem conclusões sem evidência". RF-07: "interpretação dos centroides". | **Alta** | Fato do PRD | Os tickets herdariam critérios subjetivos, e não daria para declarar "pronto". | Propostas: (1) Reprodutibilidade: com a mesma entrada (mesmo hash) e a mesma semente, as contagens são idênticas e os centroides diferem em no máximo `1e-6` por coordenada (valor a confirmar no baseline). (2) RF-05: listar as populações: todos os inscritos, presentes nos dois dias, elegíveis para o K-Means. (3) RF-09: cada conclusão do relatório cita a tabela Gold e o gráfico que a sustentam, verificável por checklist. (4) RF-07: cada cluster recebe tamanho, centroide em notas originais e uma frase descritiva sem rótulo de capacidade. |
| A-04 | Categorias de contagem inconsistentes entre o KPI e o RF. | l.108: "entradas = válidos + excluídos + **segregados**"; RF-03, l.161: "excluídos, **nulos** e válidos". | **Média** | Fato do PRD | A equação de integridade não fecha se as categorias não forem uma partição. "Nulos" pode se sobrepor a "excluídos". | Na spec, definir uma partição única e exaustiva (ex.: `lidos = válidos + excluídos_por_regra(i) + rejeitados_por_parse`) e testá-la com fixture. Remover ou definir "segregados". |
| A-05 | Stack sem versão e combinação Java 21 + Spark não verificada. | §11, l.232 ("Java 21 + Apache Spark"); l.252 ("Fixar versão compatível com o runtime antes da implementação"). | **Média** | Fato do PRD + **hipótese** (conhecimento prévio, verificar nas docs oficiais) | Pelo que lembro, Spark 3.5.x suporta oficialmente Java 8/11/17 e o suporte a Java 21 veio com Spark 4.x. Em JDK 17+, o Spark costuma exigir flags `--add-opens` na JVM. Escolher errado custa horas num prazo curto. | Antes do ticket F1, fixar o par Spark/JDK conferido na página de downloads e na documentação do Spark. Sugestão reversível: Spark 4.x com JDK 21, ou Spark 3.5.x com JDK 17. Documentar as flags da JVM no `pom.xml` ou no script de execução. |
| A-06 | As hipóteses H1–H3 não têm critério de decisão. A clusterização pode "confirmar" H1 trivialmente. | §2.4, l.38–40; §10; l.115 ("Não estabelecer valores artificiais para... melhor Silhouette"); §15 "hipótese testada". | **Alta** | Fato do PRD + **hipótese** estatística | As cinco notas tendem a ser fortemente correlacionadas. Nesse caso, o K-Means em dados padronizados tende a separar por **nível geral** (baixo/médio/alto), não por perfis qualitativamente distintos. H1 pareceria sustentada sem dizer nada além de "há notas altas e baixas". Sem critério prévio, qualquer resultado vira "achado". | Propostas: (1) Declarar **antes de rodar** o que sustenta ou refuta cada hipótese, sem fixar números de resultado. Ex.: H1 é sustentada só se algum cluster tiver um padrão relativo entre áreas que não seja explicado pelo nível geral. (2) Incluir um **baseline falsificável**: comparar a partição do K-Means com faixas por quantis da média das cinco notas (ex.: tabela cruzada ou ARI). Se coincidirem, relatar que os perfis refletem nível, não forma. (3) Para H3, definir a métrica de assimetria (ex.: redação menos média das objetivas, em escala padronizada). (4) Alternativa barata: clusterizar também as notas centradas na média do participante, para isolar o "formato" do perfil. |
| A-07 | O aceite do Fluxo B depende de uma persona fictícia. | §13, l.300: "Mariana consegue compreender o achado sem conhecer K-Means"; l.8: persona fictícia. | **Média** | Fato do PRD | Não há como verificar a compreensão de alguém que não existe. O critério vira opinião. | Proposta de teste substituto: um leitor não técnico (colega fora da disciplina) lê o relatório e responde corretamente a 3–5 perguntas pré-definidas (edição, população, o que o gráfico mostra, o que **não** se pode concluir). Registrar o resultado como evidência. Declarar no relatório que a persona é ilustrativa e que não houve validação com usuários reais. |
| A-08 | Premissas sobre o arquivo público que, se falsas, inviabilizam H2 e RF-08. | §9.1, l.192 (o PRD reconhece que é preciso confirmar); §16, l.343 cobre "mudança/ausência de campo", mas não o caso de **ligação** entre arquivos. | **Alta** | **Hipótese** (exige inspecionar o pacote de 2024) | Edições recentes dos microdados tiveram a estrutura pública alterada por questões de proteção de dados. Não verifiquei como ficou em 2024. Se notas e geografia estiverem em arquivos sem chave de ligação, a comparação por UF ou região fica limitada ao que estiver no mesmo arquivo das notas. Além disso, "UF" pode significar **residência, escola ou local de prova**, e cada um responde a uma pergunta diferente. | Em F0, como critério de saída da fase, registrar: (1) lista de arquivos do pacote e quais colunas cada um traz; (2) se notas e UF estão no mesmo arquivo; (3) **qual** UF está disponível e sua semântica no dicionário; (4) encoding e separador (**hipótese:** historicamente Latin-1 e `;`, confirmar); (5) se existe identificador por linha para deduplicação (§9.3 e §15 citam deduplicação). Reformular H2 conforme a UF realmente disponível. Adicionar o risco "notas e geografia não ligáveis" à §16 com plano B: análise só nacional ou só pela geografia presente. |
| A-09 | Não está definida a ferramenta para gerar gráficos. | §6.1, l.128 ("PNG/SVG/HTML estático"); l.16 ("principalmente em Java"); §11 não lista biblioteca de gráficos. | **Média** (bloqueia ticket de F4) | Fato do PRD | Java não tem um padrão de gráficos tão direto quanto Python. Sem decisão, o ticket de F4 fica aberto e pode consumir o dia final. | Decisão do humano (é uma questão de regra da disciplina, não só técnica): (a) gráficos em Java (ex.: XChart ou JFreeChart, versão a fixar); ou (b) Spark/Java exporta CSV da camada Gold e os gráficos são feitos fora (planilha, Python). Recomendação: (b) se a disciplina permitir, por ser mais rápido; (a) se "principalmente Java" for exigência de avaliação. |
| A-10 | Equipe, papéis e hardware desconhecidos. | §18, perguntas 3 e 4 (l.369–370). | **Média** | Fato do PRD | Os tickets não podem ser atribuídos nem dimensionados. Execução com base integral versus amostra depende da RAM disponível. | Antes de `workflow-to-tickets`: informar o número de integrantes e o equipamento (RAM, núcleos). Registrar o tempo da primeira leitura como baseline (RNF-05 já prevê isso). |
| A-11 | Viés de participação e de exclusão aparece como risco, mas não como requisito com aceite. | §16, l.345 ("comparar perfil dos excluídos **quando possível**"); §9.3, l.206 (lista de validações); nenhum RF obriga essa saída. | **Alta** | Fato do PRD | A comparação regional (H2) pode refletir só quem fez a prova e quem foi filtrado em cada UF (abstenção, treineiros), e não diferenças de desempenho. Sem saída obrigatória, a limitação fica só no texto. | Proposta: novo RF P0, "Gerar tabela Gold de elegibilidade por UF/região: inscritos, presentes, elegíveis, excluídos por regra e % de exclusão". Aceite: a tabela existe e o relatório a cita ao lado de qualquer comparação regional. Com contagens grandes, qualquer diferença tende a ser "significativa": relatar diferenças em proporção ou pontos e evitar p-valores como evidência de relevância. |
| A-12 | Ambiguidade sobre se o relatório para a persona é P0 ou P1. | §6.2, l.136 ("Relatórios de fácil leitura para coordenadores de ONGs", P1); RF-12 é P1; Fluxo B (§13, l.299) e DoD l.361 tratam o relatório para Mariana como parte do MVP. | **Média** | Fato do PRD | Os tickets podem duplicar ou omitir o relatório. | Na spec, definir: P0 é o relatório técnico resumido (RF-09) com uma seção em linguagem simples para a persona; P1 é o relatório separado e mais elaborado (RF-12). |
| A-13 | Os requisitos de não causalidade dependem de linguagem, sem verificação. | §1 l.20, §6.4 l.150, §16 l.347 ("Linguagem descritiva e revisão metodológica"); DoD l.360. | **Média** | Fato do PRD | Os limites estão bem declarados, mas "revisão metodológica" não tem dono nem critério. | Proposta de critério P0: o relatório e os slides passam por um checklist com: seção de limitações contendo os itens obrigatórios (participantes ≠ juventude, filtros e seu viés, não causalidade, clusters ≠ rótulos individuais, regra de supressão); ausência de verbos causais ("causa", "explica", "determina") ligados a contexto ou região; denominador em todo gráfico (RNF-07 já cobre parte). |
| A-14 | Faltam regras sobre agentes de IA e microdados. | §9.4 e RNF-04 tratam de logs e publicação. `SECURITY.md` l.31 pede evitar enviar dados pessoais a modelos. | **Baixa** | Proposta | Como o projeto usa agentes, linhas de microdados podem acabar em prompts ou saídas de ferramenta. São dados públicos e pseudonimizados, mas há risco de reidentificação, que o próprio PRD reconhece. | Acrescentar uma regra: agentes trabalham com fixtures sintéticas e agregados Gold; não colar linhas de Bronze ou Silver em prompts. |
| A-15 | A regra de supressão é preliminar, mas ainda não diz a que unidade se aplica. | §9.4, l.210 ("menos de 30 registros"); RF-08 ("supressão de grupos pequenos"). | **Baixa** | Fato do PRD | Não está claro se o limite vale por célula UF × cluster, por UF ou por gráfico. Um ticket de implementação precisa saber. **Hipótese:** com a base integral, células UF × cluster raramente ficarão abaixo de 30, mas isso deve ser medido. | Especificar: o limite se aplica a toda célula publicada (contagem ou média), inclusive no cruzamento UF × cluster; células suprimidas aparecem como "suprimido (<30)"; a contagem de células suprimidas vai para o relatório. |
| A-16 | Divergência de data: o guia parece ser de 2025. | §14, l.323: "quarta-feira, 3 de dezembro", e 03/12/2026 cai numa quinta. Verificado: **03/12/2025 foi uma quarta-feira**. | **Baixa** (o PRD já registra a pendência) | Fato verificado + **hipótese** | O guia pode ter sido reaproveitado de 2025. Nesse caso, a data correta do seminário de 2026 é desconhecida, e não apenas o dia da semana. | Junta-se à pergunta 1 abaixo. Ao confirmar com o professor, perguntar a **data**, não só o dia da semana. |
| A-17 | A estrutura sugerida do repositório diverge do repositório real. | §11, l.262–283: `edudata/docs/PRD.md`, `docs/METODOLOGIA.md` etc. O repositório real já tem `docs/` do template (specs, tickets, adr) e o PRD está em `docs/project/`. | **Baixa** | Fato do PRD e do repositório | Os tickets podem criar documentação em lugares conflitantes. | Na spec, mapear a árvore sugerida para a estrutura existente (ex.: `docs/project/METODOLOGIA.md`) e manter `data/` fora do Git via `.gitignore`. |
| A-18 | O formato dos IDs difere do padrão da skill. | RF-01…RF-12 e RNF-01…RNF-08; a convenção de PRD da skill pessoal e do template de PRD usa `RF-001`. | **Baixa** | Fato do PRD | É só cosmético, mas afeta rastreabilidade entre spec e tickets se misturado. | Escolher um formato e mantê-lo na spec e nos tickets. Não é necessário renumerar o PRD. |

### Pontos fortes (fatos do PRD)

- Separação entre metas e resultados, com recusa explícita de números inventados (l.103, l.115).
- MVP P0 independente de API e dashboard, com risco de escopo explicitado (§6.2, §16 l.349, resumo executivo).
- Hipóteses rotuladas como "não são resultados" (§2.4). Fora de escopo cobre não causalidade e inferência populacional (§6.4).
- O dicionário da edição baixada é declarado fonte de verdade (§9.1, l.192), e o UF não é usado como feature (§10 passo 6).
- Privacidade tratada com supressão e com a ressalva de que o limite não é garantia legal (§9.4).

## Avaliação independente B

Não executada nesta sessão. Nenhum outro agente foi acionado.

## Debate das divergências

Não executado: não há avaliação B para comparar.

| Tema | Posição A | Posição B | Evidências | Status |
|---|---|---|---|---|
| — | — | — | — | não executado |

## Síntese (parcial, apenas Revisão A)

- **Aceito (na visão de A, sem contraditório):** o PRD é uma boa base de produto para um MVP acadêmico. A fronteira P0/P1 é adequada. Os limites estatísticos e de privacidade estão bem declarados, mas ainda não foram todos convertidos em requisitos verificáveis (A-06, A-11, A-13).
- **Contestável/não resolvido:** a efetividade do K-Means para revelar "perfis" além do nível geral (A-06) é hipótese, e só os dados reais decidem.
- **Bloqueado:** a geração de spec e tickets depende de A-01 (prazo e estado real do trabalho). Para os tickets de F2 e F4, depende também de A-02 (elegibilidade) e A-09 (gráficos).
- **Decisão humana necessária:** data real do seminário e corte de escopo (A-01); regra para treineiros e redação anulada (A-02); ferramenta de gráficos (A-09); equipe e hardware (A-10).
- **Testes/ações de verificação ainda não executados:**
  - inspeção do pacote e do dicionário do ENEM 2024: arquivos, colunas, encoding, separador, UF disponível e ligação entre notas e geografia (A-02, A-08);
  - conferência da compatibilidade Spark/JDK na documentação oficial (A-05);
  - baseline de tempo e memória da leitura integral (A-10);
  - avaliação independente B.

## Perguntas abertas para o humano

1. **Qual é a data real do seminário?** O guia parece ser de 2025 (03/12/2025 foi quarta). Se for amanhã ou hoje, quer que a spec seja um corte mínimo de 1–2 dias em vez de F0–F4 completo?
2. **Existe implementação ou exploração dos dados fora deste repositório** (outro repositório, notebook, dataset já baixado)? Se existir, onde?
3. **Quantas pessoas há na equipe e que máquina será usada** (RAM e núcleos)?
4. **A disciplina exige gráficos gerados em Java**, ou é aceitável exportar CSV pelo Spark e plotar fora?
5. **Os treineiros devem entrar na análise**, ou ficam de fora da clusterização e são relatados à parte?

## Decisões humanas recebidas (02/12/2026)

Respostas do responsável às perguntas abertas, registradas sem alterar o PRD:

1. **Prazo:** o seminário já passou. O projeto segue apenas como portfólio e por interesse, sem data fixa.
2. **Dados:** nenhum dataset foi baixado e não há implementação fora do repositório.
3. **Equipe:** uma pessoa (desenvolvimento solo).
4. **Gráficos:** gerados em Java, **e** os agregados Gold também são exportados em CSV.
5. **Treineiros:** entram na clusterização.

### Efeito sobre os achados

| ID | Novo status | Observação |
|---|---|---|
| A-01 | Rebaixado de bloqueante para **média** | Sem prazo, o problema deixa de ser o tempo e passa a ser o cronograma desatualizado (§14) e o enquadramento como seminário (§15, Fluxo C, DoD l.362). Proposta para um PRD v1.1: trocar as datas por marcos sem data e tratar o checklist do seminário como referência, não como critério de pronto. |
| A-02 | Parcialmente resolvido | Treineiros incluídos. Continuam pendentes: ausentes, eliminados, redação anulada ou zerada e notas zero. **Proposta:** como treineiros incluídos mudam a população, registrar a proporção de treineiros por cluster e por UF numa tabela Gold e citá-la ao interpretar os clusters. **Hipótese:** o campo indicador de treineiro existe no dicionário de 2024; confirmar em F0. |
| A-09 | **Resolvido** | Gráficos em Java e exportação CSV. Pendente apenas escolher a biblioteca (ex.: XChart ou JFreeChart, versão a fixar), decisão técnica reversível que cabe à spec. Critério sugerido: cada gráfico tem um CSV Gold correspondente com os mesmos números. |
| A-10 | Parcialmente resolvido | Equipe de uma pessoa: tickets sem atribuição, sequenciais, sem paralelismo. Continua pendente o hardware (memória e núcleos). |
| A-16 | Encerrado | A data do seminário deixou de importar. |
| A-07 | Inalterado, contexto novo | Para portfólio, o teste com leitor não técnico continua útil como evidência na apresentação do projeto. |

Os demais achados não mudam.

### Bloqueios restantes para gerar spec e tickets

- Regras de elegibilidade além dos treineiros (A-02).
- Inspeção do pacote e do dicionário de 2024 (A-08). Pode virar o primeiro ticket (F0), sem bloquear a spec, desde que a spec trate os nomes de campos como provisórios.
- Par Spark/JDK fixado (A-05) e hardware (A-10).

## Verificação de integridade

- `sha256sum docs/project/PRD.md` antes da leitura: `04296ecb6d650bad6440be12f2e9e69383ce9543d1fbc9f83f0a9bfd175e94c3`
- `sha256sum docs/project/PRD.md` após escrever esta revisão: `04296ecb6d650bad6440be12f2e9e69383ce9543d1fbc9f83f0a9bfd175e94c3`. Os dois valores coincidem.
- Estado final: **RASCUNHO / AGUARDANDO_DECISÕES**. Não houve aprovação humana.
