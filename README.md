# EduData

Projeto de portfólio que transforma os microdados públicos do ENEM 2024 em perfis estatísticos de desempenho, com metodologia, indicadores de qualidade e limitações explícitas.

**Pergunta norteadora** (PRD v1.1, §2.3): *Quais perfis de desempenho aparecem entre os participantes do ENEM e como sua distribuição varia por unidade da federação ou região, dentro dos limites de representatividade do exame?*

## Status

Fase de planejamento concluída; implementação no início.

- Concluído: PRD v1.1, revisões e auditoria, SPEC-001 (aprovada) e 28 tickets (T-001 a T-028).
- Concluído: T-001 (`data/` e `results/` fora do Git, com gates e testes).
- **Ainda não existe** pipeline, projeto Maven, dado baixado nem resultado.
- Próximos: T-002 (instalar o JDK 21, ação humana) e T-003 (esqueleto Maven, wrapper, Spark e smoke test).

## O que o projeto é e o que não é

- É apoio à decisão para gestores de organizações sociais de educação e formuladores de programas: identifica padrões para planejar e priorizar intervenções.
- Não é prova de causalidade. Relações entre nota, contexto e região são descritas, não explicadas.
- Não descreve a juventude brasileira. Participantes do ENEM não são uma amostra representativa dela.
- Não faz diagnóstico individual.
- API REST e dashboard são possíveis evoluções, fora do MVP.

## Stack planejada

Nada abaixo está instalado ou configurado no repositório hoje (SPEC-001, F1-02 e T-002/T-003).

- Java, JDK 21 (LTS)
- Apache Spark 4.3.0 (SQL/DataFrame e ML, K-Means)
- XChart, para os gráficos
- Maven Wrapper (`./mvnw`)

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

```bash
python3 scripts/run_gates.py --mode standard
```

Valida a estrutura do repositório, a sincronização das skills, os testes em Python e a regra de manter `data/` e `results/` fora do Git. Não há build, pipeline nem testes de análise ainda.

## Gerado a partir de JoaoAzevedo184/agentic-workflow-template

Este repositório nasceu do template [JoaoAzevedo184/agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template). O fluxo é: spec → tickets → implementação → revisão independente → PR. Agentes não fazem commit, push nem publicação sem autorização humana específica.

## Licença

Código e documentação deste repositório: [MIT](LICENSE). A licença cobre só isso. Os microdados do INEP não são redistribuídos aqui. As condições de publicação de agregados derivados dos dados (RNF-08 do PRD) estão pendentes e serão resolvidas no T-028.

## Mudanças

Veja o [CHANGELOG](CHANGELOG.md).
