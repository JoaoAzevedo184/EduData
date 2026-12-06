# Auditoria independente do EduData · PRD v1.0 → v1.1

02/12/2026 · Codex, auditoria de agente único · Skill carregada de `.agents/skills/multiagent-audit/SKILL.md` do projeto.

| Objeto | SHA-256 conferido antes da leitura |
|---|---|
| `docs/project/archive/PRD-v1.0.md` | `04296ecb6d650bad6440be12f2e9e69383ce9543d1fbc9f83f0a9bfd175e94c3` |
| `docs/project/PRD.md` | `f99adb69736d0fcea35dadc056877103ae297454dfbab093e7a8fa3cbaa13940` |
| `docs/reviews/PRD-v1.0-synthesis.md` | `359f5675550e2d7870c4d0a49505caed2cb66d388fd838b257c0b69168696df1` |

## Parecer

A v1.1 incorpora a mudança para portfólio e preserva o arquivo original. Todos os 25 itens têm correspondência no texto ou um adiamento autorizado. A afirmação de aplicação integral no histórico é prematura. As duas divergências com maior efeito prático estão no caminho nacional: é possível omitir a proporção de treineiros por cluster e dispensar os testes de supressão por considerar RF-08 inaplicável. Resolver ambas antes de fechar o aceite de F4. F0 pode começar.

A referência de autorização é a síntese, inclusive as decisões a–f (L28–33) e a aprovação final (L150–163), que prevalece sobre as propostas iniciais. “Sem respaldo explícito” significa ausência de registro nessa fonte. Uma autorização posterior, se existir, exige evidência própria. As linhas a seguir são da v1.1, salvo indicação de outra fonte.

## Achados

| ID e gravidade | Seção, linhas e fato observado | Impacto possível (hipótese) | Sugestão (proposta) |
|---|---|---|---|
| AUD-01 · alta | §§7, 9.5–9.6, L182, 255, 261. RF-07 exige proporção de treineiros em cada cluster. No caminho alternativo a §9.5 diz “só nacional”, e a §9.6 torna nacional “a proporção de treineiros”. A síntese L154 aprovou expressamente “só nacional (e por cluster)”. | O relatório nacional pode perder justamente a comparação entre perfis, embora satisfaça uma leitura literal da §9.5. | Especificar os dois cenários. Com geografia, entregar por cluster e por UF. Sem geografia, entregar por cluster e no total nacional. |
| AUD-02 · média (D-1) | §§7, 8, 9.4 e 9.6, L183, 196, 243–246, 261. A regra de divulgação vale para toda célula, mas o aceite dos testes 29/30 e subtotal está atribuído a RF-08, que “não se aplica” no caminho nacional. A síntese L100–104 e 152 aceitou B05 integralmente, inclusive revisão conjunta das saídas públicas. O texto cobre células isoladas e reconstrução, mas não pede explicitamente o confronto do README, Gold/CSV, gráficos e relatório entre si. | A tabela nacional pode passar pelo aceite sem os testes. Uma célula omitida num CSV pode ser deduzida usando totais de outro artefato. | Vincular os mesmos testes também ao RNF-03 para ambos os caminhos e registrar a revisão conjunta dos artefatos destinados à publicação. Manter a gravidade média e F1–F3 liberadas, conforme D-1. |
| AUD-03 · média | Cabeçalho, histórico e §11, L7, 17–18, 297–298. O texto substitui o antigo “Java 21” fixo por “JDK LTS […] preferência: 21”. Síntese L155 e 163 reservou a proposta tecnológica à spec e limitou o PRD aos requisitos de compatibilidade, fixação, registro e execução. RNF-01, L194, já os expressa. | A preferência e o novo qualificativo obrigatório LTS podem orientar a seleção antes da verificação. O histórico do ajuste comprova que a edição ocorreu, mas não documenta autorização humana. | Manter o requisito de RNF-01 no cabeçalho e diagrama. Se houver decisão posterior sobre LTS/21, vinculá-la ao histórico. |
| AUD-04 · média | §§3, 6.1 e 9.3, L88, 96, 141, 235. A jornada ainda promete comparação regional. A validação exige distribuição das exclusões “por região”; L141 torna “estatísticas descritivas e comparação […] condicionais”. RF-05 e RF-13 (L180, 188) e §9.6 exigem saídas mesmo sem UF. | F0 pode descobrir geografia inadequada e deixar qualidade/descritivas com instruções incompatíveis. O objetivo regional da persona é legítimo, mas a jornada promete uma saída indisponível. | Manter descritivas e balanço nacionais em ambos os casos. Condicionar os recortes geográficos, explicitar a alternativa na jornada e admitir “campo ausente” como resultado documentado em §9.1.1 L217. |
| AUD-05 · média | §§5.2 e 18, L123, 436. O KPI incorpora contagens exatas, alinhamento antes das tolerâncias e declaração prévia. A regra aceita na síntese L37–41 especifica também “pareamento pela menor distância”. Esse critério ficou implícito. | Dois avaliadores podem alinhar os mesmos centroides de maneiras diferentes e obter resultados distintos no teste. | Preservar o critério de menor distância no contrato e detalhar na spec o pareamento um a um, a distância usada e o desempate. |
| AUD-06 · média | §§5.1, 13 e 18, L115, 371, 432–437. O diff amplia o antigo offline da apresentação (v1.0 L101) para execução sem rede após baixar os dados. Acrescenta como aceite que o relatório declare a persona ilustrativa. Também registra como “decidido” o encaminhamento das perguntas 7–10 à spec, inclusive a medida em pontos percentuais para H2. A síntese L113, 130–132 e 140 sustenta README local, protocolo prévio e teste com leitor. Não explicita esses acréscimos como decisões humanas. | Um build que precise obter dependências pode falhar num novo aceite offline. Uma escolha metodológica plausível e uma exigência editorial podem virar obrigações sem validação. | Confirmar ou retirar o alcance offline e o novo aceite editorial. Distinguir temas já aprovados (k, tolerâncias e dependência do F0) de propostas de unidade, momento e local da decisão. |
| AUD-07 · baixa | §11, L326–341. A árvore sugerida diz que data/ está “no .gitignore”. O teste local com um caminho hipotético de Bronze não encontrou regra aplicável (comando abaixo, saída vazia, código 1). A síntese L146 e 158 autorizou a mudança documental. | Quem ler a anotação como descrição do estado atual pode adicionar dados locais ao Git por engano. | Indicar que se trata de requisito para a implementação e prever a verificação antes de usar dados reais. Esta auditoria não requer editar o ignore. |
| AUD-08 · baixa | §9.4, L243–245. Toda célula suprimida recebe “suprimido (<30)”, inclusive pela leitura conjunta com a regra de supressão complementar. Uma célula complementar pode ter 30 registros ou mais. | O rótulo pode fazer uma afirmação falsa sobre o tamanho do grupo. | Reservar um marcador neutro que cubra supressão complementar sem revelar a célula protegida. Manter o teste de fronteira e a contagem de supressões. |
| AUD-09 · baixa | Histórico L16–18. Versões, datas e hash de arquivo estão corretos. A linha 17 declara “Aplica os itens 1–25 […] com os ajustes”. O texto ainda tem as divergências acima. A linha 18 identifica um ajuste final da mesma versão, sem fonte humana adicional na síntese. | Um leitor do histórico pode tratar decisões pendentes como encerradas. | Registrar as ressalvas ou corrigir os requisitos antes de afirmar aderência integral. A segunda entrada 1.1, identificada como ajuste, não demonstra por si só erro de numeração. |

## Rastreabilidade das decisões e dos 25 itens

| Item da síntese | Resultado documental e evidência na v1.1 |
|---|---|
| 1 | Aplicado. Portfólio, solo, sem prazo e origem acadêmica em L3–6, 24–28, 104. |
| 2 | Aplicado com extensão de alcance. README local e contingência opcional em L115, 127. Ver AUD-06. |
| 3 | Aplicado. Etapas sequenciais, sem datas, em L376–387. |
| 4 | Aplicado. Fluxo C opcional e checklist histórico em L373–374, 389–391, 447–459. |
| 5 | Aplicado. DoD exige README ponta a ponta e compreensão registrada em L419–420. |
| 6 | Aplicado às perguntas originais em L425–430. As quatro novas têm ressalva de proveniência em AUD-06. |
| 7 | Aplicado. Alternativa sem troca de edição e apresentação opcional em L398, 405. |
| 8 | Parcial. Regra única, tratamento da redação em F0 e inclusão de treineiros em L252–256. Ajuste da saída por cluster no caminho nacional comprometido por AUD-01. |
| 9 | Aplicado. Equações com estados exclusivos e motivos contados à parte em L122, 178. |
| 10 | Aplicado. Erro de contrato interrompe sem Gold, erro recuperável entra no balanço, duas fixtures em L177, 367–368. |
| 11 | Aplicado como levantamento. Lista de arquivos/colunas, unidade, semântica, cobertura, vínculo, encoding, separador, identificador e códigos em L214–221. Viabilidade segue pendente de F0. |
| 12 | Aplicado nas quatro referências nominais em L46–53, 183, 260–261, 359. Propagação incompleta a outros trechos (AUD-04). |
| 13 | Aplicado como requisito de pré-declaração. L56, 275–287 incluem escala, faixa de k, desempate, quantis, assimetria e aceite inconclusivo. Os valores finais são trabalho posterior. |
| 14 | Parcial frente à correção integral da síntese §2. L123 exige alinhamento e tolerâncias prévias. Ver AUD-05. |
| 15 | Aplicado. Inscritos/presentes/elegíveis, descrição por cluster sem rótulo de capacidade e conclusão vinculada a tabela e gráfico em L180–184. |
| 16 | Aplicado. Java e CSV Gold correspondente em L113, 144, 184, 310, 317–321. Biblioteca reservada à spec. |
| 17 | Aplicado. RF-13 P0 inclui nível nacional alternativo e referência ao lado da comparação em L188. |
| 18 | Aplicado. Metadados e ressalvas de cada gráfico e checklist de interpretação em L200, 415–416. |
| 19 e D-1 | Parcial no aceite. Regra global, contagem, marcação, supressão complementar e casos de teste constam em L183, 196, 239–246. Início de F1–F3 preservado. Ver AUD-02 e AUD-08. |
| 20 | Aplicado. Relatório único P0, três tarefas do leitor, registro de dificuldades e formato separado P1 em L187, 370–371. Aceite editorial adicional em AUD-06. |
| 21 | Parcial frente ao ajuste final. Compatibilidade oficial registrada em L194, 318. A preferência concreta permaneceu no PRD (AUD-03). |
| 22 | Aplicado. Amostra pequena ponta a ponta na máquina-alvo, tempos, memória, disco e hash em L137, 198. Não fixa local[8], flags ou memória do driver. |
| 23 | Aplicado à organização sugerida em L328–341. A descrição da proteção Git excede o estado observado (AUD-07). |
| 24 | Aplicado ao PRD em L248. Fixtures sintéticas e Gold para agentes. Levar a regra ao AGENTS.md continua pendência externa autorizável separadamente (síntese L156, 162). |
| 25 | Adiamento conforme aprovado. L176–188 preservam RF-01 a RF-12 e acrescentam RF-13. Padronização futura na spec. |

**Decisões humanas a–f.** A decisão a está em L6, 378–387 e 427–429, incluindo máquina de 16 GB e 8 núcleos. A decisão b descreve o estado inicial informado na síntese L29. O PRD inicia em F0 e não reivindica execução anterior (L4, 382). As decisões c–f correspondem respectivamente aos itens 16, 8, 8 e 12 da matriz. O ajuste específico a d é objeto de AUD-01. Nenhuma fase depende de apresentação acadêmica. As menções ao seminário são de origem, histórico ou anexo. Os 15 slides e a divisão de falas em L459 estão expressamente fora da DoD. Não há cronograma datado ativo nem Java 21 fixo. Há uma preferência concreta pela versão 21.

**Cobertura dos achados aceitos.** A-01/A-05/A-10/B07 correspondem aos itens 1–7 e 21–22, respeitadas as exclusões de calendário. A-02/A-04/B02 aos itens 8–9. A-08/B01 aos itens 7 e 11–12. A-06/B03 e A-03/B04 aos itens 13–15. A-09 ao 16. A-11/A-13/B08 aos 17–18. A-15/B05 ao 19 e D-1. A-07/A-12/B09 ao 20. A-17, A-14 e A-18 aos itens 23, 24 e 25. B06 ao item 10. A-16 saiu do escopo. Nenhuma família aceita desapareceu por completo. As lacunas de conteúdo estão discriminadas acima.

## Verificação e limites

- `realpath .agents/skills/multiagent-audit/SKILL.md` confirmou a origem no projeto. `sha256sum` nos três caminhos do cabeçalho confirmou os dois hashes completos e o prefixo solicitado antes da leitura. Os três valores completos também foram conferidos na gravação.
- `diff -U0 docs/project/archive/PRD-v1.0.md docs/project/PRD.md` identificou as mudanças. `nl -ba` localizou as evidências na v1.1 e na síntese. `rg -n` apoiou a busca por resíduos acadêmicos e escolhas de runtime.
- `git check-ignore -v --no-index data/bronze/exemplo.csv` retornou 1. Foi uma consulta a um nome hipotético, sem criar o arquivo.
- O alcance é documental. Disponibilidade de campos do ENEM, compatibilidade da futura stack, desempenho e comportamento do pipeline permanecem por verificar. As propostas de correção dependem de decisão do responsável.
