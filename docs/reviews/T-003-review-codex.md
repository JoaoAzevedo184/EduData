Acrescentei ao `[Unreleased]` do `CHANGELOG.md` as entradas do T-002 e do T-003. Só esse arquivo foi editado, e o `git diff --check` não deu saída. Não houve commit nem push.

* Added, T-002: o JDK 21 como requisito, com o OpenJDK 21.0.13.1 instalado pelo responsável e a evidência no `T-002.md`.
* Added, T-003:
   * Maven Wrapper 3.3.4 apontando para o Maven 3.9.16, com `distributionSha256Sum` e a nota de que a assinatura GPG não foi verificada.
   * Spark 4.3.0 e `junit-jupiter` 6.1.3, no lugar do JUnit 5 do ticket.
   * O enforcer exigindo JDK 21.
   * O smoke test com fixture sintética em `local[2]`, isolado por `@TempDir` e sem `SPARK_LOCAL_DIRS` no ambiente.
   * Nenhuma flag `--add-opens` necessária no Surefire.
   * Os gates `java-build-test` (standard e critical) e `java-unit` (lightweight).
* Added, revisão: a revisão do Codex, com cinco achados tratados, apontando para `docs/reviews/T-003-review-codex.md`.
* Changed: acrescentei uma seção `### Changed` com três itens que você não listou: as seções do README atualizadas, os dois critérios novos do T-005 e o critério do XChart no T-023. Se preferir, tiro essa seção.
* Versão 0.2.0: mantive a frase "Estas mudanças entram na versão 0.2.0" ao fim do bloco.

O `docs/reviews/T-003-review-codex.md` ainda não existe na pasta, então o link do CHANGELOG fica quebrado até você adicionar o arquivo.
