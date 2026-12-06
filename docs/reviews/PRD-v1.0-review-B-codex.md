# EduData — Revisão B do PRD

- Skill carregada do projeto em `.agents/skills/multiagent-prd/SKILL.md`.
- Objeto fixado em `docs/project/PRD.md`, v1.0 de 26/11/2026, sem rastreamento pelo Git. SHA-256 antes da leitura: `04296ecb6d650bad6440be12f2e9e69383ce9543d1fbc9f83f0a9bfd175e94c3`.
- Revisão documental independente por Codex em 02/12/2026. Objetivo: decidir o que pode virar especificação e ticket para o seminário do 6º período.
- Ferramentas locais: `realpath` para a origem da skill, `sha256sum` para a integridade, `cat` para as instruções, `nl -ba` para referências ao PRD, `git status --short` para o estado do objeto e Python para gravar exclusivamente este relatório. O contexto de projeto contém campos a preencher. A análise considera o texto do PRD, sem inspeção do pacote do INEP, execução de Spark ou consulta a outras revisões.

## Avaliação independente A

Fora do escopo desta entrega.

## Avaliação independente B

**Parecer.** F0 já tem objetivo e entregável suficientes para virar ticket. O PRD também sustenta uma especificação preliminar do fluxo local. O aceite integral de F1–F4 depende da identificação da população analítica e de uma decisão sobre a geografia. O cronograma reserva 02/12 ao ensaio. O texto, sozinho, não permite saber quanto já foi implementado nem prometer que o processamento cabe no prazo.

### Matriz de cobertura

| Critério | Julgamento da Revisão B |
|---|---|
| Problema, persona e valor | A decisão de Mariana é concreta: escolher uma área para investigar com os dados internos da ONG (§3.2–3.3). O fluxo B permite testar se o relatório apoia essa decisão (B09). |
| MVP e fora de escopo | Uma edição, ETL em Java/Spark, K-Means, quatro gráficos e relatório offline formam um P0 demonstrável. API, banco de serviço e dashboard pertencem a F5/P1. Comparação entre edições pertence a P2 (§6 e §14). |
| Requisitos, métricas e aceite | RF-01 e o mínimo de duas alternativas de k já admitem verificação objetiva. Populações, denominadores, tolerâncias e publicação precisam de contratos para que duas implementações sejam comparáveis (B01–B06). |
| Viabilidade, riscos e dependências | A execução local em lote é coerente com o exercício acadêmico. A decisão de prazo depende de medir leitura, treinamento, avaliação e exportação no equipamento da apresentação (B07). |
| Privacidade e uso estatístico | O texto reconhece risco de reidentificação, viés e ausência de inferência causal. A revisão dos artefatos publicados precisa cobrir esses riscos (B05, B08). |

### Achados

As referências indicam linhas da versão fixada. A coluna de fato descreve o documento. A de impacto identifica o que pode dar errado. A última coluna traz propostas para decisão ou especificação.

| ID | Gravidade | Seção e evidência factual | Impacto | Proposta de aceite ou decisão |
|---|---|---|---|---|
| B01 | bloqueante | §§6.1, 7, 9.1 e 10, L125, 166, 192, 221–224. O recorte regional depende da disponibilidade no dicionário, mas RF-08 e a quarta entrega analítica o exigem. | Sem geografia utilizável, a equipe pode cumprir o ETL e ainda assim falhar no P0. Mesmo havendo UF, local de prova, escola e residência respondem a perguntas diferentes. | Em F0, registrar arquivo, unidade de observação, significado e cobertura do campo. Se adequado, rotular o recorte com seu significado e explicitar o denominador da proporção. Se inadequado, obter decisão entre outra edição e substituir o recorte por um quarto gráfico nacional, ajustando H2, HU-01 e o aceite. Bloqueia fechar esses tickets, não iniciar F0. |
| B02 | alta | §§5.2, 7, 9.3 e 10, L108, 160–163, 203–206, 216–217. O KPI soma válidos, excluídos e segregados. A mineração exige cinco notas válidas e a análise descritiva também contempla não elegíveis. | Uma ausência pode contar como erro de ingestão e exclusão do modelo. Descartar cedo demais impede caracterizar quem ficou fora. | Após conferir dicionário e granularidade, separar o balanço físico de leitura do balanço de elegibilidade. Para cada balanço, definir estados exclusivos, tratamento de duplicatas e motivos adicionais que podem coexistir. Testar com fixture contendo nota ausente, zero válido conforme regra da edição, registro malformado e múltiplos motivos. Conferir as contagens e os denominadores de cada saída. |
| B03 | alta | §§2.4, 5.2 e 10, L38–42, 110, 115, 218–222. Há três hipóteses e comparação de k por Silhouette, tamanho e centroides. A estabilidade é qualitativa e H3 não define como medir a assimetria. | Gerar clusters sempre produz uma partição nos casos treináveis. Isso, sozinho, não sustenta H1. Escolher depois a escala de comparação entre redação e objetivas pode mudar a leitura de H3. | Antes dos experimentos, fixar escala, distância de avaliação, conjunto de k viáveis e regra de escolha ou empate. Para H3, propor por perfil a diferença entre a média padronizada da redação e a média das quatro objetivas padronizadas. Relatar também centroides nas unidades originais. Aceitar resultados inconclusivos com justificativa, inclusive separação fraca. |
| B04 | média | §§5.2, 8 e 13, L107–109, 176, 296–297. O KPI remete a uma tolerância sem especificar grandezas e limites. | Duas execuções equivalentes podem trocar rótulos de clusters. Uma tolerância única pode ocultar divergência de contagem ou reprovar médias por arredondamento. | Fixar entrada, versões, configuração e semente. Exigir igualdade para contagens de ingestão e elegibilidade. Para Silhouette, centroides e proporções, declarar precisão e tolerâncias antes do teste, alinhar perfis pelos centroides e comparar duas execuções da mesma entrada. |
| B05 | alta | §§7–9 e 16–17, L166–169, 178–183, 210, 348–350, 363. Há limiar preliminar de 30 e restrições de publicação e logs. Falta um aceite para reconstrução por diferença entre artefatos. | Mesmo ocultando uma célula, um total e as demais parcelas podem revelar seu valor. Slides ou arquivos offline podem expor detalhes ausentes do relatório principal. | Aprovar limiar e regra de supressão ou agregação para todas as saídas compartilhadas. Testar grupos de 29 e 30 sob a regra preliminar e um subtotal com uma única célula suprimida. Revisar juntos Gold publicado, gráficos, slides e material de contingência, conferir logs e registrar as condições de redistribuição. A evidência documenta o controle aplicado e o risco residual, sem certificar anonimização ou conformidade com a LGPD. |
| B06 | média | §§7, 9.1 e 13, L159–162, 192, 296–297. RF-02 pede relato de erros de esquema e o fluxo A exige falha explícita para arquivo incorreto. | Uma execução pode terminar com gráficos plausíveis mesmo tendo perdido uma coluna obrigatória. A equipe não sabe quais defeitos invalidam o lote. | Distinguir falha de contrato do arquivo de erro isolado de linha. Usar duas fixtures: ausência de coluna obrigatória encerra com diagnóstico e sem publicar Gold dessa execução; erro recuperável de linha segue a política documentada e entra no balanço de B02. |
| B07 | alta | §§5, 8, 11, 13–14 e 16, L101, 113, 180, 232, 252–255, 302–303, 318–323, 344, 350. Há Java 21, versão de Spark a fixar, baseline futuro e contingência offline. Data, hardware e tempo disponível não estão fechados. | A arquitetura serve ao exercício, mas o custo combinado de ETL, múltiplos treinos e avaliação ainda pode ultrapassar a janela da equipe. Uma demonstração pré-processada não mede o custo de gerar os resultados. | Registrar o que F0–F4 já entregaram, prazo, máquina e duração da fala. Na máquina-alvo, executar uma fixture ponta a ponta com versões fixadas. Medir depois o lote real por etapa, memória e disco, identificando a entrada por hash. Ensaiar offline com Gold previamente gerado e explicar qual parte roda ao vivo. Se o lote integral não couber, decidir com o professor o recorte aceitável e identificá-lo nos artefatos. |
| B08 | alta | §§1, 3.3, 6.4, 9.3 e 17, L20, 83–84, 150–151, 206, 216, 345, 359–361. O PRD exige limites explícitos e prevê comparar excluídos quando possível. A DoD permite concentrar todas as ressalvas em uma seção geral. | Um gráfico exportado isoladamente pode sugerir que uma UF tem ensino pior ou que o cursinho causou um resultado. Participar do ENEM e ter cinco notas válidas são duas seleções distintas. | Para cada gráfico, conferir edição, população, filtro, denominador e ressalva pertinente. Para o recorte regional, quantificar elegíveis e perdas por local quando possível e declarar a cobertura desconhecida. Na revisão da narrativa, rejeitar generalizações à juventude e atribuições causais. Aceitar uma pergunta para investigação pela ONG como conclusão prática. |
| B09 | média | §§3.2, 6, 7 e 13, L74–76, 128, 133–137, 167–170, 298–300. O relatório interpretativo e a compreensão por Mariana são P0. O relatório simplificado é P1. | É possível adiar a linguagem acessível junto com a extensão P1, ou criar um segundo relatório e uma interface para atender a mesma história. | Um único relatório estático deve atender ao fluxo B. Pedir a um leitor do público-alvo ou representante que identifique população e filtro, explique um perfil em suas palavras e formule uma pergunta para a ONG. Registrar respostas e dificuldades. Reservar API, dashboard e um segundo formato editorial para decisão posterior ao P0. |

### Hipóteses a verificar com a edição real

- **Disponibilidade e estrutura.** 2024 é a preferência do PRD. A obtenção do pacote e do dicionário correspondente, arquivos internos, granularidade e eventual vínculo documentado entre arquivos permanecem por verificar. O manifesto de F0 deve identificar origem, edição, data, hash e versão do dicionário.
- **Semântica e cobertura.** A presença conjunta das cinco notas, códigos de presença, situações de redação e um campo geográfico adequado é hipótese. Confrontar tipos e códigos do dicionário com o arquivo. Medir ausências e cobertura conjunta. Distinguir ausência, código especial e zero de acordo com a edição. Nenhuma taxa de perda está estabelecida.
- **Volume e capacidade.** Bytes compactados e descompactados, contagens lidas e elegíveis, espaço intermediário e duração na máquina-alvo dependem de medição. O PRD não informa esses resultados.
- **Divulgação.** A granularidade que permite publicar comparações úteis após supressão depende da distribuição observada. A suficiência do limiar preliminar e as condições de redistribuição precisam ser verificadas antes de compartilhar artefatos.

## Debate das divergências

Fora do escopo. Esta entrega registra exclusivamente a posição B, sem comparação entre revisores.

## Síntese

- **Aceito como base pela Revisão B.** Pergunta descritiva, persona, edição única, processamento local em lote, mineração com avaliação e quatro visualizações. F5 pode ficar fora da spec do seminário.
- **Bloqueado.** B01 impede fechar o aceite geográfico e o quarto gráfico até a saída de F0 ou uma decisão de escopo.
- **Em aberto.** B02–B09 são propostas desta revisão. Para dividir o trabalho, começar pelo manifesto e contrato de dados (B01, B02, B06) e pela verificação do ambiente (B07). Com a população definida, fechar o protocolo de mineração e repetição (B03, B04). Aplicar os critérios de divulgação e interpretação antes da exportação final (B05, B08, B09).
- **Decisão humana.** Confirmar calendário e recursos, alternativa geográfica e formato da contingência. Um resultado analítico fraco ou inconclusivo é compatível com o êxito acadêmico quando a execução e os limites estão documentados.
- **Verificação pendente.** Inspeção do pacote e dicionário, testes com fixtures, benchmark, repetição do pipeline, auditoria das saídas e ensaio offline são ações propostas para o projeto. A revisão documental não produz evidência de execução dessas etapas.

### Perguntas abertas

1. Qual é a data confirmada, quantos minutos há para a apresentação e quais entregas F0–F4 já estão prontas?
2. Quem pode validar o pacote e em qual máquina a equipe pode medir o lote e ensaiar offline?
3. Se a edição preferida não sustentar a comparação regional, você prefere trocar de edição ou aprovar uma pergunta nacional para o quarto gráfico?
4. Se o lote integral ultrapassar a janela, o professor aceita apresentar resultados integrais pré-processados com uma execução curta ao vivo?
