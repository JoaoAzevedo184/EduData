# EduData

Projeto de portfólio que transforma os microdados públicos do ENEM 2024 em perfis estatísticos de desempenho, com metodologia, indicadores de qualidade e limitações explícitas.

**Pergunta norteadora** (PRD v1.1, §2.3): *Quais perfis de desempenho aparecem entre os participantes do ENEM e como sua distribuição varia por unidade da federação ou região, dentro dos limites de representatividade do exame?*

## Status

Release 0.2.0: base técnica pronta.

- Concluído: PRD v1.1, revisões e auditoria, SPEC-001 (aprovada) e os tickets T-001 a T-008 (proteção de dados, ambiente e build, contexto e glossário, pipeline de leitura, supressão e CI).
- **Ainda não há** dados reais nem resultados. O código foi exercitado só com fixtures sintéticas.
- Próximo passo: o F0 (T-009 a T-011).

## O que o projeto é e o que não é

- É apoio à decisão para gestores de organizações sociais de educação e formuladores de programas: identifica padrões para planejar e priorizar intervenções.
- Não é prova de causalidade. Relações entre nota, contexto e região são descritas, não explicadas.
- Não descreve a juventude brasileira. Participantes do ENEM não são uma amostra representativa dela.
- Não faz diagnóstico individual.
- API REST e dashboard são possíveis evoluções, fora do MVP.

## Stack planejada

Já configurados no repositório (T-002 e T-003): JDK 21, Maven Wrapper e Apache Spark 4.3.0. XChart ainda é planejado.

- Java, JDK 21 (LTS), configurado
- Apache Spark 4.3.0 (SQL/DataFrame e ML, K-Means), configurado
- XChart, para os gráficos, planejado
- Maven Wrapper (`./mvnw`), configurado

## Dados

- Fonte: microdados do ENEM 2024, Instituto Nacional de Estudos e Pesquisas Educacionais Anísio Teixeira (INEP). Página oficial: <https://www.gov.br/inep/pt-br/acesso-a-informacao/dados-abertos/microdados/enem>.
- O download é manual (T-009). Nenhum dado foi baixado.
- `data/` e `results/` ficam fora do Git. O único arquivo versionado em `data/` é `data/README.md`. Os gates verificam isso.
- Nenhum microdado é versionado, nem colado em prompts de agentes de IA. Agentes usam só fixtures sintéticas e agregados revisados.
- Só agregados revisados podem ser publicados, depois da revisão conjunta (T-028).

## Estrutura do repositório

| Caminho | Conteúdo |
|---|---|
| `docs/project/` | PRD vigente e versões arquivadas (`archive/`) |
| `docs/reviews/` | Revisões A e B do PRD v1.0, síntese e auditoria do v1.1 |
| `docs/specs/` | Especificações (SPEC-001) |
| `docs/ARCHITECTURE.md` | Arquitetura: o que está implementado e o que é planejado |
| `docs/adr/` | Registros de decisão (ADRs) |
| `docs/tickets/` | Tickets locais (`001-edudata-mvp/`) |
| `data/` | Dados locais, fora do Git; só o `README.md` é versionado |
| `scripts/`, `tests/` | Gates, verificações e testes em Python |
| `.workflow/gates.json` | Definição dos gates |
| `.agents/skills/`, `.claude/skills/` | Skills do fluxo de trabalho (canônicas e sincronizadas) |
| `AGENTS.md`, `RULES.md` | Regras para agentes e política do projeto |

Documentos principais:

- [PRD v1.1](docs/project/PRD.md)
- [SPEC-001 — EduData MVP P0](docs/specs/001-edudata-mvp.md)
- [Índice de tickets, ordem e dependências](docs/tickets/001-edudata-mvp/README.md)
- [Fluxo de trabalho](docs/WORKFLOW.md)
- [Verificação](docs/VERIFICATION.md)

## Como verificar hoje

Pré-requisito: **JDK 21** em `JAVA_HOME` (o build falha com outro JDK). O Maven vem do wrapper; não precisa instalá-lo.

```bash
./mvnw -B -ntp verify
python3 scripts/run_gates.py --mode standard
```

**Compatibilidade Spark 4.3.0 / JDK 21.** Fonte oficial: https://spark.apache.org/docs/latest/ (e `/docs/4.3.0/`), conferida em 06/12/2026: "This documentation is for Spark version 4.3.0" e "Spark runs on Java 17/21/25, Scala 2.13, Python 3.11+, and R 4.0+ (Deprecated)". O build exige exatamente JDK 21 (`maven-enforcer-plugin`, `[21,22)`).

**Flags `--add-opens`.** Nenhuma flag é necessária com JDK 21 e Spark 4.3.0: verificado no Surefire (T-003) e com `java` direto em `scripts/run-pipeline.sh` (T-005), em 06/12/2026. A verificação do T-005 cobriu leitura de CSV e escrita de Parquet em `local[2]`, num teste isolado, em diretório temporário e com o código da época. **Hoje o pipeline ainda não lê o arquivo de entrada pelo Spark:** a leitura é em Java e o Spark só grava o Parquet do balanço. Etapas futuras (MLlib) podem exigir flags, que o script aceita em `EDUDATA_JAVA_OPTS`.

`./mvnw verify` compila e roda os testes em Java, com fixtures sintéticas. O pipeline atual valida o contrato do arquivo de entrada, faz o balanço físico das linhas e grava o diagnóstico de cada execução com `run_id` em `data/runs/<run_id>/`. O módulo de supressão é testado, mas ainda não está ligado ao pipeline. O `run_gates.py` valida a estrutura do repositório, a sincronização das skills, os testes em Python, a regra de manter `data/` e `results/` fora do Git, a ausência de impressão de linhas no código e o build Maven.

## Gerado a partir de JoaoAzevedo184/agentic-workflow-template

Este repositório nasceu do template [JoaoAzevedo184/agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template). O fluxo é: spec → tickets → implementação → revisão independente → PR. Agentes não fazem commit, push nem publicação sem autorização humana específica.

## Licença

Código e documentação deste repositório: [MIT](LICENSE). A licença cobre só isso. Os microdados do INEP não são redistribuídos aqui. As condições de publicação de agregados derivados dos dados (RNF-08 do PRD) estão pendentes e serão resolvidas no T-028.

## Mudanças

Veja o [CHANGELOG](CHANGELOG.md).
