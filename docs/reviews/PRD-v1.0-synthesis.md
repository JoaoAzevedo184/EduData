# Síntese das revisões do PRD EduData v1.0

- **Artefato revisado:** `docs/project/PRD.md`, versão 1.0 (26/11/2026), não rastreado pelo Git.
  - SHA-256 do PRD: `04296ecb6d650bad6440be12f2e9e69383ce9543d1fbc9f83f0a9bfd175e94c3`, conferido antes e depois desta síntese.
- **Entradas da síntese:**
  - Revisão A (Claude): `docs/reviews/PRD-v1.0-review-A-claude.md`, SHA-256 `1188a29a4f66eb5a8fa6d1a290eadc93da8fd4f5f48e45dd496896e2e475f7a1`.
  - Revisão B (Codex): `docs/reviews/PRD-v1.0-review-B-codex.md`, SHA-256 `97ce08a5beac1de6a4aab0b9f20e3de4ff5e8dee5aeef38a615d031a910e9ce8`.
- **Quem fez esta síntese:** Claude Code, o mesmo agente que escreveu a Revisão A. Por isso, esta síntese **não é neutra**. Onde a posição de A e a de B divergem em conteúdo, a decisão final fica com o humano. Não houve rodada de debate entre os agentes.
- **Independência na fase anterior:** a Revisão A foi escrita sem acesso à B. A seção "Decisões humanas recebidas" da Revisão A foi acrescentada depois, a partir das respostas do humano, e não da Revisão B. A Revisão B declara não ter consultado outras revisões. Esta síntese não verificou essa declaração.
- **Escopo:** somente leitura do PRD e das revisões. Nenhum dos três arquivos foi editado. Sem commit e sem push. Não houve acesso ao dataset do INEP nem à documentação externa do Spark.
- **Estado:** `V1.1 VERIFICADO — PRONTO PARA SPEC`.

Legenda de status (conforme `docs/MULTIAGENT_PROTOCOL.md`):

- `accepted`: entra no PRD v1.1 ou na spec.
- `disputed`: há divergência material, e a decisão é do humano.
- `blocked`: depende de verificação ainda não feita, em geral a fase F0.
- `out-of-scope`: deixou de se aplicar, em geral porque o seminário passou.

---

## 1. Decisões humanas (registro único)

Todas foram dadas pelo responsável em 02/12/2026.

| # | Decisão | Efeito principal |
|---|---|---|
| a | Projeto de **portfólio**, sem prazo. Desenvolvimento **solo**. Máquina com **16 GB de RAM e 8 núcleos**. | O cronograma e os critérios ligados ao seminário deixam de ser obrigatórios. Os tickets ficam em sequência, sem divisão de tarefas. A execução local da base integral passa a ser o alvo, a confirmar no baseline. |
| b | **Nenhum dataset baixado** e **nenhuma implementação existente**. | F0 (descoberta do pacote e do dicionário) é o primeiro passo real. Não há trabalho anterior a aproveitar. |
| c | **Gráficos gerados em Java**, cada um com o **CSV Gold correspondente**. | F4 usa uma biblioteca de gráficos Java, a escolher na spec. Cada gráfico deve ser reproduzível a partir do seu CSV. |
| d | **Treineiros entram** na clusterização. | A população inclui quem fez o exame sem buscar vaga. A proporção de treineiros por cluster (e por UF, se houver) deve ser relatada. |
| e | **Elegibilidade por regra única:** presente nas quatro provas objetivas **e** com nota válida de redação. | Os ausentes ficam de fora. O significado de "nota válida de redação" (códigos de situação da redação, tratamento de anulada ou zerada) é definido em F0 pelo dicionário: **hipótese a verificar**. |
| f | Se, após o F0, a geografia for inadequada, **manter a edição** e substituir a comparação regional por uma **4ª visualização nacional** de elegibilidade e motivos de exclusão. | Fecha a alternativa de B01/A-08 sem trocar de edição. H2, HU-01, RF-08 e §2.3 ficam condicionais ao resultado do F0. |

## 2. Correção técnica aceita

**Reprodutibilidade (B04 corrige A-03).** A-03 propôs comparar centroides coordenada a coordenada com uma tolerância. Isso falha quando duas execuções equivalentes **trocam os rótulos** dos clusters. Regra aceita:

1. Fixar entrada (hash), versões, configuração e semente.
2. Exigir **igualdade exata** nas contagens de ingestão e de elegibilidade.
3. Para centroides, proporções e Silhouette: primeiro **alinhar os clusters das duas execuções pelos centroides** (pareamento pela menor distância); depois aplicar as tolerâncias, declaradas **antes** do teste.

## 3. Correspondência entre os achados A e B

### 3.1 Convergentes

| Tema | A | B | Gravidade A / B | Status | Resolução |
|---|---|---|---|---|---|
| Geografia: disponibilidade, significado (residência, escola ou local de prova), ligação entre notas e UF | A-08 | B01 | alta / bloqueante | `accepted` (validação `blocked` até F0) | A divergência de gravidade foi resolvida pela decisão f, porque já existe um plano B. Critério de saída do F0: arquivo, unidade de observação, significado e cobertura do campo geográfico. |
| População analítica e balanço de contagens | A-02, A-04 | B02 | alta, média / alta | `accepted` | Regra de elegibilidade dada pela decisão e. Adotar a proposta de B02: um **balanço físico de leitura** separado do **balanço de elegibilidade**, cada um com estados exclusivos e motivos que podem coexistir. Remover o termo indefinido "segregados". |
| Critérios das hipóteses e protocolo de mineração | A-06 | B03 | alta / alta | `accepted` | Juntar as duas propostas. De B03: fixar antes dos experimentos a escala, a faixa de `k` e a regra de escolha e desempate, e aceitar resultado inconclusivo. De A-06: baseline por quantis da média das notas para testar se os clusters refletem só o nível geral. A métrica de H3 converge: média padronizada da redação menos média padronizada das quatro objetivas. |
| Testabilidade e reprodutibilidade | A-03 | B04 | alta / média | `accepted` com correção (seção 2) | O restante de A-03 também é aceito: listar as populações de RF-05, ligar cada conclusão a uma tabela Gold e a um gráfico (RF-09) e descrever cada cluster sem rótulo de capacidade (RF-07). |
| Supressão de pequenos grupos e risco de divulgação | A-15 | B05 | **baixa / alta** | **`disputed`** (gravidade) | Ver seção 4. No conteúdo há convergência: o limite vale para toda célula publicada. B05 acrescenta o risco de **reconstrução por diferença** (total menos parcelas), que A não tratou. |
| Viabilidade, prazo, hardware e versões | A-01, A-05, A-10 | B07 | bloqueante, média, média / alta | `accepted` em parte; `out-of-scope` em parte | **Aceito:** fixar o par Spark/JDK; rodar uma fixture de ponta a ponta na máquina-alvo; medir o lote real por etapa, memória e disco. **Out-of-scope pela decisão a:** prazo, duração da fala, ensaio offline, contingência para a apresentação e consulta ao professor. |
| Viés de participação e ressalvas por gráfico | A-11, A-13 | B08 | alta, média / alta | `accepted` | Novo RF P0: tabela Gold de elegibilidade e exclusões por UF (ou nacional, pela decisão f). Cada gráfico informa edição, população, filtro, denominador e ressalva. Checklist contra linguagem causal e contra generalização para toda a juventude. |
| Relatório único e teste de compreensão | A-07, A-12 | B09 | média, média / média | `accepted` | Um único relatório estático atende ao Fluxo B, com uma seção em linguagem simples. Teste com um leitor não técnico: identifica população e filtro, explica um perfil em suas palavras e formula uma pergunta. RF-12 (relatório separado) continua P1. |

### 3.2 Somente na Revisão A

| ID | Achado | Gravidade | Status | Observação |
|---|---|---|---|---|
| A-09 | Ferramenta de gráficos indefinida | média | `accepted` (resolvido) | Decisão c. Falta só escolher a biblioteca na spec. |
| A-14 | Regras para agentes de IA e microdados | baixa | `accepted` | Agentes usam fixtures sintéticas e agregados Gold; não colar linhas de Bronze ou Silver em prompts. |
| A-16 | Divergência de data no guia | baixa | `out-of-scope` | O seminário passou (decisão a). |
| A-17 | Árvore de repositório diferente da real | baixa | `accepted` | Mapear para a estrutura existente (`docs/project/…`) na spec. |
| A-18 | Formato dos IDs (`RF-01` × `RF-001`) | baixa | `accepted` (opcional) | Escolher um formato e mantê-lo na spec e nos tickets. Não exige renumerar o PRD. |

### 3.3 Somente na Revisão B

| ID | Achado | Gravidade | Status | Observação |
|---|---|---|---|---|
| B06 | Falha de contrato do arquivo × erro isolado de linha | média | `accepted` | Coluna obrigatória ausente encerra a execução com diagnóstico e sem publicar Gold. Erro recuperável de linha segue a política documentada e entra no balanço físico (B02). Duas fixtures de teste. |

### 3.4 Itens ainda `blocked` (dependem do F0 ou de verificação externa)

- Significado de "nota válida de redação" no dicionário de 2024 (decisão e).
- Existência e significado do campo indicador de treineiro (decisão d).
- Campo geográfico, sua ligação com as notas e se o plano B da decisão f será acionado (A-08/B01).
- Encoding, separador e existência de identificador por linha para deduplicação (A-08).
- Par Spark/JDK conferido na documentação oficial (A-05/B07). **Hipótese** de A: Spark 4.x suporta JDK 21; Spark 3.5.x vai até JDK 17.
- Se a base integral cabe em 16 GB e 8 núcleos. **Hipótese:** cabe com `local[8]`, Parquet e memória do driver ajustada. Confirmar no baseline.

## 4. Item `disputed` para decisão humana

### D-1 — Gravidade da supressão de pequenos grupos (A-15 baixa × B05 alta)

| | Revisão A (A-15) | Revisão B (B05) |
|---|---|---|
| Gravidade | baixa | alta |
| Argumento | O PRD já tem a regra de 30 e a ressalva legal. Falta só dizer a que unidade ela se aplica. | Ocultar uma célula não basta: um total e as demais parcelas revelam o valor por diferença. Slides e material offline também podem expor dados. |
| Teste proposto | Limite em toda célula publicada; marcar "suprimido (<30)"; contar as supressões. | Testar grupos de 29 e 30, um subtotal com uma única célula suprimida e revisar em conjunto Gold, gráficos, slides e contingência. |

**Avaliação desta síntese** (feita pelo autor de A, portanto não neutra):

- No conteúdo, B05 está certo: a reconstrução por diferença é um risco real que A-15 não cobriu. A supressão complementar e o teste do subtotal devem entrar no v1.1, qualquer que seja a gravidade.
- Para a gravidade, pesa o contexto. O INEP já publica os microdados linha a linha, e as células UF × cluster tendem a ter contagens grandes (**hipótese**). Por isso o risco **adicional** criado pelos agregados é baixo. Por outro lado, o projeto será público como portfólio, e o teste é barato.

**Opções:**

1. **Média (recomendada):** aceitar todo o conteúdo de B05, com supressão complementar e testes 29/30 e de subtotal como critério de aceite de RF-08, mas sem bloquear o início de F1–F3.
2. **Alta (posição B):** o mesmo conteúdo, e a revisão de divulgação passa a ser critério obrigatório antes de qualquer publicação no GitHub.
3. **Baixa (posição A):** só definir a unidade da regra, sem supressão complementar.

Em todas as opções, a parte da revisão de "slides e contingência" vira "README e artefatos publicados no repositório", porque o seminário saiu do escopo.

## 5. Mudanças propostas para o PRD v1.1 (não aplicadas)

Cada item indica a origem. A numeração é só para facilitar a aprovação.

**Enquadramento e escopo**

1. **Cabeçalho e §1:** reenquadrar como projeto de portfólio, solo e sem prazo, mantendo a origem acadêmica como contexto. Status: "Planejamento v1.1". *(decisão a)*
2. **§5.1 objetivo 6 e KPI Demonstração:** trocar "demonstração no seminário" por "execução local reproduzível documentada no README". Contingência pré-processada passa a ser opcional. *(decisão a, B07)*
3. **§14:** trocar o cronograma com datas por etapas ordenadas sem data (F0→F4) e remover a "pendência de agenda". *(A-01, A-16)*
4. **§15:** mover o checklist do professor para um anexo de "referência de origem", deixando de ser critério de pronto. **Fluxo C** vira "apresentação de portfólio", opcional. *(decisão a)*
5. **§17 DoD:** retirar "slides e demonstração offline ensaiados" e incluir "README com execução de ponta a ponta e teste de compreensão registrado". *(decisão a, A-07/B09)*
6. **§18:** fechar as perguntas 1, 3, 4 e 5 com as decisões; a pergunta 2 fica condicional à decisão f; a 6 (dashboard) segue P1. *(decisões a–f)*
7. **§16 riscos:** acrescentar "notas e geografia não ligáveis ou inadequadas", com a mitigação da decisão f; ajustar ou retirar "falha de rede/demo". *(A-08, B01, decisão f)*

**Dados e elegibilidade**

8. **§9 / §10 (nova subseção "Elegibilidade"):** regra única da decisão e; treineiros incluídos (decisão d); "nota válida de redação" definida pelo dicionário em F0. Saída obrigatória com a proporção de treineiros por cluster e por UF. *(A-02, decisões d e e)*
9. **§5.2 KPI Integridade e RF-03:** dois balanços com estados exclusivos (físico de leitura e de elegibilidade), motivos que podem coexistir e remoção de "segregados". *(A-04, B02)*
10. **RF-02 e Fluxo A:** distinguir falha de contrato do arquivo (encerra sem publicar Gold) de erro de linha (segue a política e entra no balanço). *(B06)*
11. **F0 / §9.1:** critérios de saída explícitos: lista de arquivos e colunas; campo geográfico (arquivo, unidade, significado, cobertura); ligação entre notas e geografia; encoding e separador; identificador para deduplicação; campos de presença, redação e treineiro. *(A-08, B01)*
12. **§2.3, H2, HU-01, RF-08:** redação condicional: comparação regional se a geografia for adequada; senão, a 4ª visualização nacional de elegibilidade e motivos de exclusão. *(decisão f)*

**Mineração e testabilidade**

13. **§2.4 / §10:** declarar antes dos experimentos a escala, a faixa de `k`, a regra de escolha e desempate e o critério de sustentação de cada hipótese. Incluir o baseline por quantis da média (H1) e a métrica de assimetria de H3. Aceitar resultado inconclusivo. *(A-06, B03)*
14. **§5.2 KPI Reprodutibilidade:** igualdade exata nas contagens; alinhar clusters pelos centroides antes de aplicar tolerâncias declaradas previamente. *(B04, corrige A-03)*
15. **RF-05, RF-07, RF-09:** listar as populações (inscritos, presentes, elegíveis); descrição padronizada de cada cluster; cada conclusão ligada a uma tabela Gold e a um gráfico. *(A-03)*

**Saídas, divulgação e interpretação**

16. **§6.1, RF-09 e §11:** gráficos gerados em Java (biblioteca a escolher na spec), cada um com o seu CSV Gold. *(decisão c, A-09)*
17. **Novo RF P0:** tabela Gold de elegibilidade e exclusões por UF/região (ou nacional, pela decisão f), citada ao lado de qualquer comparação regional. *(A-11, B08)*
18. **RNF-07 e DoD:** cada gráfico informa edição, população, filtro, denominador e ressalva; checklist contra linguagem causal e contra generalização para toda a juventude. *(A-13, B08)*
19. **RF-08 / §9.4 / RNF-03:** limite aplicado a toda célula publicada; marcação "suprimido (<30)"; contagem de supressões. **Pendente de D-1:** supressão complementar, testes 29/30 e de subtotal, e se a revisão de divulgação bloqueia a publicação. *(A-15, B05)*
20. **Fluxo B / RF-12:** relatório estático único com seção em linguagem simples e teste com leitor não técnico; RF-12 segue P1 como formato separado. *(A-07, A-12, B09)*

**Técnico e repositório**

21. **§11 Componentes:** fixar o par Spark/JDK após conferir a documentação (proposta a verificar: Spark 4.x + JDK 21); registrar as flags `--add-opens` necessárias e a configuração local (`local[8]`, memória do driver), a confirmar no baseline. *(A-05, B07, decisão a)*
22. **§8 (novo RNF ou extensão do RNF-05):** fixture de ponta a ponta na máquina-alvo antes do lote real; medir tempo, memória e disco por etapa, com a entrada identificada pelo hash. *(B07)*
23. **§11 Organização do repositório:** mapear para a estrutura existente do template (`docs/project/`, `docs/specs/`, `docs/tickets/`); `data/` no `.gitignore`. *(A-17)*
24. **§9.4 (nova regra):** agentes de IA trabalham só com fixtures sintéticas e agregados Gold. *(A-14)*
25. **Opcional:** padronizar o formato dos IDs na spec e nos tickets. *(A-18)*

## Decisões humanas — aprovação da síntese (02/12/2026)

- **D-1:** opção **Média**. Todo o conteúdo de B05 é aceito: supressão complementar e testes com grupos de 29 e 30 registros e com subtotal, como critério de aceite de RF-08. Isso não bloqueia o início de F1–F3.
- **Itens 1–25:** aprovados, com os ajustes abaixo.
  - **Item 8:** a proporção de treineiros por UF fica condicional à decisão f. Se a geografia não servir, a proporção é só nacional (e por cluster).
  - **Itens 21–22:** o PRD traz só o requisito: versões fixadas, conferidas na documentação oficial e registradas; execução local; teste com amostra pequena antes da base real. Spark 4.x com JDK 21, `local[8]` e flags `--add-opens` ficam como **proposta para a spec**, fora do PRD.
  - **Item 24:** a regra fica no PRD. **Pendência:** levar a regra depois para o `AGENTS.md` do projeto. O `AGENTS.md` não é editado agora.
  - **Item 25:** o PRD não é renumerado. O formato único de ID fica para a spec.
- **Ordem autorizada:** registrar estas decisões; arquivar a v1.0 em `docs/project/archive/PRD-v1.0.md`, com hash conferido; aplicar o v1.1 em `docs/project/PRD.md`. Sem commit e sem push. `workflow-to-spec` não deve ser iniciado.

### Ajuste final aprovado (02/12/2026)

- **Stack:** a redação "Java (JDK LTS compatível com a versão do Spark escolhida; preferência: 21)", no cabeçalho e no diagrama do PRD, foi aprovada pelo responsável no ajuste final de 02/12/2026. Isso responde à AUD-03 da auditoria `docs/reviews/PRD-v1.1-audit-codex.md`; o PRD fica como está nesse ponto.
- **Perguntas 7–10 da §18 (02/12/2026):** o responsável aprovou mandar as perguntas 7–10 para a spec, declaradas antes de rodar na base real. A pergunta 10 depende da saída do F0. Isso responde à AUD-06d.

### Decisões sobre a auditoria (02/12/2026)

Respostas do responsável aos achados da auditoria `docs/reviews/PRD-v1.1-audit-codex.md` que mudavam requisito ou aceite:

1. **AUD-02 (restante):** aceito. Revisão conjunta de README, Gold/CSV, gráficos e relatório antes de qualquer publicação, como critério de aceite (PRD §9.4).
2. **AUD-08:** aceito. Marcador neutro "suprimido", com legenda explicando os dois motivos: grupo pequeno e proteção contra reconstrução por diferença (PRD §9.4).
3. **AUD-06a:** aceito. Execução local sem rede "após o download dos dados e das dependências" (PRD §5.1).
4. **AUD-06b:** a declaração da persona como ilustrativa no aceite do Fluxo B **entrou no PRD v1.1 sem aprovação prévia** (não constava do item 20) e foi **aprovada agora** pelo responsável. O texto do PRD fica como está.
5. **AUD-06c:** aceito. "Em pontos percentuais" removido da pergunta 8 da §18; a unidade fica para a spec.
6. **AUD-06d:** confirmado. Ver o registro das perguntas 7–10 acima.

### Cópia arquivada de origem não confirmada

- `docs/project/archive/PRD-v1.1-f99adb69.md` foi criada às 14:40 de 02/12/2026 por **origem ainda não confirmada** (não foi criada por Claude nesta sessão; a tentativa de cópia encontrou o arquivo já existente e não o sobrescreveu). O SHA-256 confere com a versão auditada: `f99adb69736d0fcea35dadc056877103ae297454dfbab093e7a8fa3cbaa13940`.

### Pendências registradas

- Levar a regra de agentes e microdados (item 24) para o `AGENTS.md` do projeto, com autorização específica.
- Propostas técnicas para a spec: Spark 4.x + JDK 21 (a conferir), `local[8]`, memória do driver, flags `--add-opens`, biblioteca de gráficos Java e formato único de ID.

## 6. Próximo passo

1. Auditoria somente leitura do PRD v1.1 pelo Codex (`multiagent-audit`): concluída (`docs/reviews/PRD-v1.1-audit-codex.md`).
2. Verificação das correções da auditoria no PRD v1.1: concluída.
3. Próximo: `workflow-to-spec` (spec do MVP P0 em `docs/specs/`).
