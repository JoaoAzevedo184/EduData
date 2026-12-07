# Contexto do projeto

> **Aprovado pelo responsável em 06/12/2026** (T-004, decisão P-09 da SPEC-001).
> Fontes: `docs/project/PRD.md` v1.1 (citado como "PRD §x"), `docs/specs/001-edudata-mvp.md` (SPEC-001, aprovada; citada como "spec") e as decisões do responsável registradas no `T-004.md`. Onde o PRD e a spec deixam o valor para depois, o texto diz "depende do F0" ou "a definir na spec/ticket".

## Missão

O **EduData** transforma microdados públicos do ENEM em indicadores e perfis estatísticos de desempenho, para apoiar gestores de organizações sociais de educação, educadores e formuladores de programas no **planejamento e na priorização de intervenções** (PRD §1).

- **Quem usa:** persona principal **Mariana Costa** (fictícia), gestora de uma ONG de cursinhos comunitários em Recife, com fluência intermediária em planilhas e sem programar (PRD §3). Público secundário: educadores, pesquisadores iniciantes, gestores públicos e estudantes (PRD §4).
- **Resultado a entregar:** um pipeline reprodutível de engenharia e mineração de dados em Java e Apache Spark, com relatório e visualizações, sobre **uma edição** do ENEM (2024 proposta) (PRD §1, §5.1; spec, "Contexto").
- **Natureza:** projeto de portfólio, desenvolvido por uma pessoa, sem prazo fixo. Origem acadêmica: seminário de Big Data, UNINASSAU Olinda (PRD §1, §4).
- **Pergunta norteadora:** quais perfis de desempenho aparecem entre os participantes do ENEM e como sua distribuição varia por unidade da federação ou região, dentro dos limites de representatividade do exame? A parte regional depende da geografia confirmada no F0 (PRD §2.3).
- **Princípio central:** apoio à decisão, não diagnóstico individual nem prova de causalidade. O ENEM descreve participantes do exame, não toda a juventude brasileira (PRD §1).

## Stack e arquitetura

Valores da spec (aprovados em 02/12/2026), salvo onde indicado.

- **Linguagem:** Java, **JDK 21 (LTS)**; o build falha com outro JDK (spec P-T1, F1-02).
- **Processamento e ML:** **Apache Spark 4.3.0** (Scala 2.13), SQL/DataFrame e ML (K-Means e Silhouette) (spec P-T1).
- **Build:** Maven, pelo **Maven Wrapper** (`./mvnw`) versionado no projeto (spec P-T1, decisão P-02).
- **Testes:** JUnit; a versão aprovada para o projeto é **6.1.3** (registrada no `T-003.md`). **Pendência:** o PRD §11 ainda diz "JUnit 5" e deve ser corrigido na próxima revisão do PRD (decisão do responsável de 06/12/2026); o PRD não foi editado no T-004.
- **Persistência:** Parquet em camadas Bronze, Silver e Gold, em `data/` (fora do Git) (PRD §11; spec, "Camadas e saídas").
- **Gráficos:** **XChart**, versão a fixar no T-023 (spec P-T2; transferência registrada no `T-003.md`). Gerados em Java, cada um com seu CSV Gold (PRD §5.1).
- **Execução:** local, em Linux, máquina de 16 GB de RAM e 8 núcleos; sem cloud e sem rede após o download dos dados e das dependências (PRD §18 pergunta 4, RNF-02, §5.1). Configuração proposta na spec, a confirmar no baseline de F1-06: `local[8]`, `-Xmx10g`, `spark.sql.shuffle.partitions = 64` (spec P-T3).
- **Opcionais (P1, fora do MVP):** PostgreSQL, Spring Boot (API) e dashboard (PRD §6.2, §11).
- **Comandos de build e teste:** ver `docs/VERIFICATION.md`.

Fluxo (PRD §11, §13 Fluxo A; spec, "Visão geral do fluxo"):

```text
Pacote público do INEP + dicionário (download manual)
  -> F0 Descoberta (registro do F0, humano)
  -> F1 Ingestão (contrato do arquivo, leitura, balanço físico, Bronze)
  -> F2 Qualidade (elegibilidade, balanço de elegibilidade, Silver)
  -> F3 Mineração (protocolo declarado, K-Means, Silhouette, H1/H2/H3)
  -> F4 Evidências (Gold, CSV, gráficos em Java, relatório, supressão, revisão conjunta)
```

## Escopo inicial

**Dentro do escopo — MVP P0** (PRD §6.1):

- Download manual e conferência do pacote oficial e do dicionário do INEP, com os critérios de saída do F0 (PRD §9.1.1).
- Leitura no Spark; teste de ponta a ponta com amostra pequena antes da base real (RNF-05).
- Data Lake local Bronze, Silver e Gold.
- Validações e elegibilidade, com dois balanços de contagem (PRD §5.2, §9.5); distinção entre falha de contrato do arquivo e erro isolado de linha (RF-02).
- Estatísticas descritivas nacionais sempre; comparação por grande região ou UF só se a geografia servir (PRD §9.6).
- K-Means sobre as cinco notas, padronizadas, com protocolo declarado antes dos experimentos, semente fixa e Silhouette (PRD §10, §10.1).
- Pelo menos quatro gráficos gerados em Java, cada um com seu CSV Gold; relatório estático; tabela Gold de elegibilidade e exclusões (RF-13).
- Testes, documentação de execução e limitações metodológicas.

**Fora do escopo** (PRD §6.4):

- Identificar, classificar ou recomendar ações sobre participantes individuais.
- Predizer o desempenho individual a partir dos microdados.
- Afirmar causalidade entre contexto socioeconômico, região e nota.
- Inferir sobre todos os jovens brasileiros a partir de participantes do exame.
- Streaming em tempo real ou infraestrutura distribuída complexa só para aparentar Big Data.
- Sistema de gestão de alunos ou de inscrições no ENEM.

**Depois do núcleo:** P1 (API REST, PostgreSQL, interface, relatório para ONG, Docker Compose) e P2 (comparação entre edições, incremental, outros indicadores, painel interno da ONG) (PRD §6.2, §6.3).

**Dois caminhos para a geografia** (PRD §9.6; spec, "Caminhos da decisão f"): o F0 decide `caminho = G` (campo geográfico adequado e ligável às notas) ou `caminho = N` (nacional: H2 não é testada, RF-08 não se aplica, RF-13 passa a ser nacional). Ainda não decidido: depende do F0.

## Principais riscos

Do PRD §16, com a mitigação ali registrada:

| Risco | Impacto | Mitigação |
|---|---|---|
| Mudança ou ausência de campo no pacote público | Alto | Validar o dicionário primeiro; abstrair o mapeamento de colunas |
| Notas e geografia não ligáveis, ou geografia inadequada | Alto | Critérios de saída do F0; manter a edição e usar o caminho N |
| Dados grandes em hardware limitado | Médio/alto | Teste com amostra pequena antes da base real; Parquet e partições; amostra só para testes |
| Filtro de notas completas enviesar resultados | Alto | Informar a elegibilidade e comparar o perfil dos excluídos (RF-13) |
| Clusters sem separação significativa | Médio | Relatar Silhouette e limites; não forçar história positiva |
| Correlações confundidas com causalidade | Alto | Linguagem descritiva, ressalva por gráfico, checklist contra linguagem causal |
| Reidentificação em agregados pequenos | Alto | Limite de publicação, supressão e supressão complementar (PRD §9.4) |
| Tempo consumido pela API e pela interface | Alto | Entrega P0 independente de front-end |
| Falha de rede em apresentação opcional | Baixo | Artefatos gerados e mantidos localmente |

## Regras que moldam o trabalho

- **Dados:** `data/` e `results/` ficam fora do Git; Bronze e Silver nunca vão para o Git (spec F1-01, P-03).
- **Agentes de IA:** só fixtures sintéticas e agregados Gold; nenhuma linha de Bronze ou Silver em prompts ou saídas de ferramenta (PRD §9.4; spec TX-04).
- **Privacidade:** células publicadas com menos de 30 registros ficam `suprimido`; o limite é regra preliminar de produto, não garantia de anonimização nem regra legal (PRD §9.4).
- **Publicação:** só depois da revisão conjunta (spec F4-07, P-03).

## Decisões importantes

- Decisões do projeto: SPEC-001, seção "Ambiguidades / decisões" (P-01 a P-09 e demais).
- Valores metodológicos (`k`, escalas, limiares, tolerâncias): SPEC-001, "Valores do protocolo" (V-01 a V-15); entram em `docs/project/METODOLOGIA.md` antes da base real.
- Decisões técnicas reversíveis: SPEC-001, P-T1 a P-T5.
- ADRs do projeto: `docs/adr/0002` a `0008` (modelo em `templates/adr.md`).

## Pendências registradas

- **PRD §11:** corrigir "JUnit 5" para JUnit 6.1.3 na próxima revisão do PRD (ver "Stack e arquitetura").
- **Pasta de publicados:** nome a definir nos T-022 e T-028 (spec P-03; decisão do responsável de 06/12/2026).
- **Elegibilidade e "eliminado":** se o dicionário trouxer indicador de eliminação, o responsável entende que o participante eliminado não é elegível. A spec (F2-01) não diz isso; tratar no F0 e na revisão da spec.
- **`BindException` intermitente do Spark nos testes:** `SentinelaSubprocessoTest.byteInvalidoLogaSoNumeroEMotivo` falhou uma vez em 06/12/2026, com árvore limpa, ao subir o `sparkDriver`; a repetição passou. Causa provável: disputa de porta (não investigada). Candidato: `spark.driver.bindAddress=127.0.0.1` nos testes. Não corrigido (decisão do responsável, `T-007.md`).
- **Código de saída para configuração inexistente:** hoje sai com 1 (erro inesperado), embora seja previsível; corrigir em um ticket futuro (limitação registrada no `T-006.md`; decisão do responsável de 06/12/2026).
- **Ajustes para a próxima revisão da spec/PRD** (decisões do responsável de 06/12/2026):
  - JUnit 5 → 6.1.3 (PRD §11).
  - `local[8]` → `local[2]` no smoke test (SPEC-001 P-T3 mantém `local[8]` para o pipeline; o smoke test usa `local[2]` por causa da RAM, registrado no `T-003.md`).
  - P-T3: "classpath das dependências copiadas" → `dependency:build-classpath` (`target/classpath.txt`), aprovado no `T-005.md`.
  - Política de erro de linha: acrescentar o código de motivo `ENCODING_INVALIDO` (byte inválido no encoding declarado), aprovado no `T-006.md`.
  - "Camadas e saídas": acrescentar `data/runs/<run_id>/` (diagnóstico de toda execução, fora do Gold), aprovado no `T-006.md`.
  - Código de saída 3: passa a significar "Gold publicado, mas houve falha posterior (limpeza ou diagnóstico)", aprovado no `T-006.md`.
  - TX-02, regra **mais rígida que a spec**: se a soma das células suprimidas de uma linha ou coluna for 0, suprimir mais uma (menor contagem, empate pela ordem de exibição), aprovado no `T-007.md`.
  - TX-01, regra **mais rígida que a spec**: proporção exige também `denominador − numerador ≥ 30`, aprovado no `T-007.md`.
  - TX-02, regra **mais rígida que a spec**: quando um subtotal é suprimido, suas parcelas recebem supressão complementar como em qualquer soma (senão o subtotal é recalculado somando-as), aprovado no `T-007.md`.
  - TX-02 / F4-07, **além da spec**: a regra "0 ou ≥ 2 por soma" não impede recuperar uma célula combinando várias somas. Um auditor (`AuditorRecuperacao`) detecta o caso; os testes reprovam quando uma célula **com menos de 30 registros** é recuperável, sem suprimir a mais. O bloqueio na publicação pela execução real é **decisão aprovada e pendente** (`T-016.md`, `T-022.md`), não comportamento atual. Aprovado no `T-007.md`. Em tabelas sintéticas aleatórias (20 000 por tamanho, cerca de 25% das células abaixo de 30), havia grupo com menos de 30 recuperável em: 2×2, 0%; 3×3, 0%; 4×4, 0,6%; 5×5, 6,8%, com as somas declaradas na ordem adotada (linhas, depois colunas, depois totais gerais). **Esses percentuais não valem para os dados reais.**
  - Ordem das somas: convenção **linhas antes de colunas, depois subtotais**, porque a ordem muda o resultado (a mesma tabela teve 4 ou 13 supressões), aprovado no `T-007.md`.

## Itens que dependem do F0

Segundo a spec ("Itens bloqueados pelo F0"): significado de "nota válida de redação"; códigos de presença e de treineiro; campo geográfico e caminho G ou N; encoding e separador; identificador por linha e regra de duplicatas; nomes reais das cinco notas e seus limites.
