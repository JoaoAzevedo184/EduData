# Comandos e evidências de verificação

> A base deste documento descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template); as seções marcadas "EduData" e os códigos de saída são do projeto.

## No template vazio

```bash
python3 scripts/run_gates.py --mode standard
python3 -m unittest discover -s tests -v
python3 scripts/sync_skills.py --check
```

## No projeto gerado

Substitua ou complemente `.workflow/gates.json` com comandos **reais** da stack, por exemplo:

- Java/Maven: `./mvnw test` (somente se o wrapper existir).
- Rust: `cargo fmt --check`, `cargo test` (somente se configurados).
- TypeScript: `npm run lint`, `npm test`, `npm run build` (somente se os scripts existirem).
- Python: comandos de testes/lint definidos no projeto.

### Gate `data-fora-do-git` (EduData, SPEC-001 F1-01)

Garante que `data/` e `results/` não entram no Git. Roda em todos os modos via `python3 scripts/run_gates.py --mode <modo>`, com três gates em `.workflow/gates.json`:

```bash
git check-ignore -q data/bronze/probe                # gate data-fora-do-git
git check-ignore -q results/probe                    # gate results-fora-do-git
python3 scripts/check_data_not_versioned.py          # gate data-results-nao-versionados
```

O terceiro gate roda `git ls-files -z -- data/ results/` e reprova se o Git falhar, se qualquer caminho rastreado for diferente do literal `data/README.md` (comparação sem regex) ou se `git check-ignore --no-index -q -- data/README.md` não retornar 1 (README ignorado ou erro do Git). Testes: `python3 -m unittest tests.test_check_data_not_versioned -v`, com repositórios Git temporários.

### Códigos de saída do pipeline (`scripts/run-pipeline.sh`)

| Código | Significado |
|---|---|
| 0 | Sucesso, Gold publicado |
| 1 | Erro inesperado |
| 2 | Falha sem Gold publicado: contrato; limite de 1% de linhas rejeitadas; E/S, inclusive de diretórios (`gold/`, `runs/`); reserva ou colisão de `run_id`; pré-requisito do script (classpath ausente) |
| 3 | Gold publicado, mas houve falha posterior (limpeza ou diagnóstico) |

### Gate `sem-impressao-de-linhas` (EduData, SPEC-001 TX-04, T-006)

```bash
python3 scripts/check_no_row_printing.py    # standard, critical
```

Reprova (código 1) se um arquivo de `src/main/java` contiver um padrão da lista `PATTERNS` do script, hoje só `.show(`. Reprova (código 2) se a busca falhar: diretório ausente, sem arquivos ou ilegível, ou lista vazia. A saída traz só arquivo e número da linha. Testes: `python3 -m unittest tests.test_gate_sem_impressao -v`, com diretórios temporários.

**Limite do gate:** ele só pega os padrões listados, por comparação literal (inclusive em comentários). Não pega, por exemplo, `collectAsList()` seguido de `println`, um logger que registre o valor ou `.show (` com espaço. **A proteção principal é o teste da sentinela** (`SentinelaSubprocessoTest`), que roda o pipeline em subprocesso e falha se o valor sentinela aparecer em log, saída ou artefato.

### Gates `java-build-test` e `java-unit` (EduData, SPEC-001 F1-02, T-003)

```bash
./mvnw -B -ntp verify    # gate java-build-test (standard, critical)
./mvnw -B -ntp test      # gate java-unit (lightweight)
```

- Exigem **JDK 21** (`JAVA_HOME`). O `maven-enforcer-plugin` (`requireJavaVersion [21,22)`, fase `validate`) reprova o build com outro JDK e a mensagem "EduData exige JDK 21".
- O Maven vem do Maven Wrapper (`./mvnw`, Maven 3.9.16 com `distributionSha256Sum`). Não é preciso ter Maven instalado.
- Só usam fixtures sintéticas (`src/test/resources/fixtures/`). Nenhum microdado. Os testes não escrevem em `data/`: usam `@TempDir`.
- O smoke test sobe `SparkSession` `local[2]` com heap de 1 GB (`surefire.argLine` no `pom.xml`). Com o JDK 21.0.13.1 nenhuma flag `--add-opens` foi necessária no Surefire.
- A primeira execução baixa o Maven e as dependências do Spark (rede, várias centenas de MB em `~/.m2`). Por isso `java-build-test` tem tempo limite de 900 s.

Não execute sugestões cegamente. Confira scripts e dependências antes de rodar um repositório desconhecido.

## Relatório de execução

Use `templates/evidence.md`. A saída dos scripts informa códigos de saída, mas **não substitui** revisão de segurança ou revisão humana.
