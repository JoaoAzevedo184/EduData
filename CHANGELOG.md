# Changelog

Formato baseado em [Keep a Changelog 1.1.0](https://keepachangelog.com/pt-BR/1.1.0/). Versionamento segue [Semantic Versioning 2.0.0](https://semver.org/lang/pt-BR/).

## Política de versões (aprovada em 06/12/2026)

- **A versão do software não é a versão do PRD.** O PRD está na v1.1 e tem histórico próprio em `docs/project/PRD.md`. A versão do software começa em 0.1.0.
- Enquanto o MVP P0 não estiver concluído, as versões são `0.y.z`: a API e as saídas podem mudar sem aviso.
- Aumenta-se o *minor* (`0.y`) ao concluir um marco. Cada marco é definido pelo **resultado**; os tickets são só referência:
  - 0.1.0: planejamento e proteção de dados (T-001). **Feito.**
  - 0.2.0: base técnica pronta (T-002 a T-008). **Feito.**
  - 0.3.0: dados inspecionados e Silver (T-009 a T-014).
  - 0.4.0: mineração protocolada (T-015 a T-021).
  - 0.5.0: saídas — CSV, gráficos e relatório (T-022 a T-024).
  - 0.6.0: baseline e README final (T-025 a T-027).
- Aumenta-se o *patch* (`0.y.z`) para correções.
- A versão **1.0.0** sai quando o T-028 (revisão conjunta, teste de compreensão e checklists) estiver concluído. A publicação de resultados exige autorização separada e não é implícita na versão.
- Depois de 1.0.0, valem as regras normais do SemVer.

## [Unreleased]

### Changed

- T-029 (aprovado em 07/12/2026): `docs/ARCHITECTURE.md` e ADRs 0002 a 0008; `SECURITY.md` e `AGENTS.md` adaptados ao EduData, com a regra de agentes e microdados; documentos de processo marcados como herdados do template; bloqueio pelo auditor marcado como pendente no glossário e no contexto; versão do `pom.xml` em `0.3.0-SNAPSHOT`.

## [0.2.0] - 2026-12-07

Base técnica pronta (T-002 a T-008).

### Added

- `README.md` reescrito para o EduData: pergunta norteadora, status, limites do projeto, stack planejada, dados, estrutura e verificação. Substitui o README do template.
- `CHANGELOG.md`, com a política de versões.
- `LICENSE` (MIT) para o código e a documentação do repositório.
- T-002: JDK 21 como requisito do projeto. O responsável instalou o OpenJDK 21.0.13.1 (`openjdk-21-jdk`, Ubuntu noble) e a evidência está em `docs/tickets/001-edudata-mvp/T-002.md`.
- T-003: esqueleto Maven (`pom.xml`, pacote base `br.edu.edudata`), sem Spring Boot.
  - Maven Wrapper 3.3.4 (`mvnw`, `.mvn/wrapper/maven-wrapper.properties`) apontando para o Maven 3.9.16, com `distributionSha256Sum`. A origem e os hashes estão no `T-003.md`. A assinatura GPG não foi verificada.
  - Apache Spark 4.3.0 (`spark-sql_2.13` e `spark-mllib_2.13`) e JUnit `junit-jupiter` 6.1.3 no lugar do JUnit 5 do ticket original (decisão de 06/12/2026).
  - `maven-enforcer-plugin` exigindo JDK 21 (`requireJavaVersion [21,22)`); com outro JDK o build falha com a mensagem "EduData exige JDK 21".
  - Smoke test `SparkSmokeTest`: sobe uma `SparkSession` `local[2]` e processa uma fixture sintética (`src/test/resources/fixtures/escolas_sinteticas.csv`), sem microdados e sem imprimir linhas. O Surefire isola o teste com `@TempDir` e exclui `SPARK_LOCAL_DIRS` e `SPARK_EXECUTOR_DIRS` do ambiente. Nenhuma flag `--add-opens` foi necessária no Surefire; a checagem com `java` direto fica para o T-005.
  - Gates `java-build-test` (`./mvnw -B -ntp verify`; standard e critical) e `java-unit` (`./mvnw -B -ntp test`; lightweight) em `.workflow/gates.json`, documentados em `docs/VERIFICATION.md`.
- T-004 (aprovado pelo responsável em 06/12/2026): `docs/PROJECT_CONTEXT.md` e `docs/GLOSSARY.md` preenchidos a partir do PRD v1.1 e da SPEC-001, cada termo com a origem. As definições de "inscritos" (provisória) e "treineiro" e a relação elegíveis ⊆ presentes vêm do responsável e estão marcadas como tal. Pendências: PRD §11 ainda diz JUnit 5 (corrigir na próxima revisão do PRD); condição "não eliminado" fica para o F0; pasta de publicados para T-022 e T-028.
- T-005: `Pipeline` com `run_id` (UTC + 8 caracteres do SHA-256 da configuração), contrato do arquivo validado com o parser CSV do Spark (`univocity-parsers` 2.9.1: coluna ausente, cabeçalho ilegível, aspas não fechadas, arquivo vazio), Gold gravado em temporário exclusivo e promovido por rename só no sucesso, com reserva exclusiva por `run_id` (colisão ou reserva existente falha sem sobrescrever), Spark encerrado antes da promoção e falha de limpeza reportada sem perder a causa. `metadados.json` com versão da aplicação e master, logs por etapa sem conteúdo de linha, teste do sentinela em subprocesso com controle positivo. `scripts/run-pipeline.sh` (`EDUDATA_XMX`, padrão 10g) lê `target/classpath.txt` (`dependency:build-classpath`, decisão de 06/12/2026); `jackson-databind` 2.21.2 e `univocity-parsers` 2.9.1 declarados; `log4j-api` não é declarado (uso só em teste, vem do Spark). Códigos de saída: 0 sucesso; 1 erro inesperado; 2 falha sem Gold publicado; 3 Gold publicado com falha de limpeza. `spark.local.dir` respeitado em modo local e nenhum `--add-opens` necessário. Concluído (done) após três rodadas de revisão independente do Codex (6 e 5 achados tratados; verificação final sem achados médios ou altos); evidência em `T-005.md`.
- T-006: erro recuperável de linha e balanço físico. Passada sequencial em Java (`LeituraFisica`) classifica cada linha física (`ENCODING_INVALIDO`, `CAMPOS_INCORRETOS`, `TIPO_INVALIDO`) e registra só número da linha e motivo. `balanco_fisico.csv` e `balanco_fisico/` (Parquet) no Gold, substituindo `resumo_leitura`, e o balanço em `metadados.json`. Mais de 1% de linhas rejeitadas é falha de contrato (saída 2, sem Gold). Toda execução com `run_id` grava balanço e metadados em `data/runs/<run_id>/`; o log de rejeições para em 100 linhas; o código 3 passa a significar "Gold publicado, mas houve falha posterior (limpeza ou diagnóstico)"; `balanco_fisico.csv` tem a coluna `leitura_executada`. Após a revisão independente: o limite de 1 MiB exclui o terminador; cabeçalho acima do limite é falha de contrato (defeito vindo do T-005); `metadados.json` do diagnóstico registra `gold_publicado` e todas as falhas posteriores. Gate `sem-impressao-de-linhas` (`scripts/check_no_row_printing.py`; standard e critical). Limitação restante: falha na escrita do próprio `metadados.json` aparece só no stderr. Concluído (done) após revisão independente do Codex (4 achados tratados; verificação final sem achados novos médios ou altos), registrada em `docs/reviews/T-006-review-codex.md`; evidência em `T-006.md`.
- T-007: módulo de divulgação `br.edu.edudata.reporting.Supressao` (Java puro, ainda não ligado ao pipeline): regra dos 30, marcador `suprimido` com legenda e total de células suprimidas, supressão complementar em somas (linhas, colunas e subtotais) e utilitário de teste `AssercoesDivulgacao`. Mais rígido que a spec em três pontos aprovados. `AuditorRecuperacao` acha células recuperáveis pela combinação de várias somas (T-016 e T-022 devem bloquear a publicação); Concluído (done) após revisão independente do Codex (3 achados tratados; verificação final sem achados novos médios ou altos), registrada em `docs/reviews/T-007-review-codex.md`; evidência em `T-007.md`.
- Revisão independente do T-003 pelo Codex, com cinco achados tratados, registrada em `docs/reviews/T-003-review-codex.md`.
- T-008 (adiantado, a pedido, porque o PR #3 ficou vermelho): o CI instala o JDK 21 (`actions/setup-java@v6.3.0`, Temurin, `cache: maven`) antes de rodar os gates, e o gate `java-build-test` passa no runner. Gates, modos e `scripts/run_gates.py` não mudaram. Risco conhecido: o cache não cobre `~/.m2/wrapper`, então uma falha de download do Maven derruba o gate (melhoria futura).

### Changed

- `README.md`: seções "Status", "Stack planejada" e "Como verificar hoje" atualizadas para o JDK 21, o wrapper e o Spark 4.3.0 já configurados. Acrescentam a fonte oficial da compatibilidade Spark 4.3.0/JDK 21, conferida em 06/12/2026.
- T-005 ganhou dois critérios: verificar `spark.local.dir` em `local[*]` sem `SPARK_LOCAL_DIRS` e repetir a checagem de `--add-opens` com `java` direto.
- T-023 ganhou o critério de fixar a versão do XChart no `pom.xml`. O XChart não está no `pom.xml` do T-003.

## [0.1.0] - 2026-12-06

Planejamento do MVP e primeira proteção de dados (PR #1). A tag `v0.1.0` aponta para `b2db57c` (merge do PR #1).

### Added

- PRD v1.1 (`docs/project/PRD.md`) e cópias arquivadas do v1.0 e do v1.1 anterior às correções da auditoria (`docs/project/archive/`).
- Revisões independentes A (Claude) e B (Codex) do PRD v1.0, síntese das decisões e auditoria do PRD v1.1 (`docs/reviews/`).
- SPEC-001, EduData MVP P0, com status `approved` (`docs/specs/001-edudata-mvp.md`).
- 28 tickets locais (T-001 a T-028) com índice, ordem de execução, dependências e cobertura dos requisitos (`docs/tickets/001-edudata-mvp/`).
- T-001: `data/README.md`, com as camadas de dados e as regras de uso.
- T-001: gates `data-fora-do-git`, `results-fora-do-git` e `data-results-nao-versionados` em `.workflow/gates.json`, documentados em `docs/VERIFICATION.md`.
- T-001: `scripts/check_data_not_versioned.py` e `tests/test_check_data_not_versioned.py`.

### Changed

- `.gitignore` passa a ignorar `data/*` (exceto `data/README.md`) e `results/`.

### Security

- Microdados e resultados locais ficam fora do Git.

[Unreleased]: https://github.com/JoaoAzevedo184/EduData/compare/v0.2.0...HEAD
[0.2.0]: https://github.com/JoaoAzevedo184/EduData/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/JoaoAzevedo184/EduData/releases/tag/v0.1.0
