# ADR 0002 — Spark 4.3.0, JDK 21 e JUnit 6.1.3

- Status: aceita
- Data: 02/12/2026 (Spark e JDK); 06/12/2026 (JUnit)

## Contexto e problema

O MVP é um pipeline local em Java e Apache Spark. O RNF-01 do PRD pede versões fixadas e compatibilidade conferida na documentação oficial. A máquina tinha JDK 17 e não tinha Maven.

**Origem:** SPEC-001, P-T1 e decisão P-02; `T-002.md`; `T-003.md` (aprovação do JUnit 6.1.3).

## Alternativas consideradas

- **JDK 17** (já instalado; o Spark 4.3.0 também o aceita): não adotado.
- **Spark 3.5.x:** o suporte a Java não foi verificado; a spec não afirma nada sobre ele.
- **JUnit 5** (texto original do T-003 e do PRD §11): substituído pelo 6.1.3.
- **JUnit 6.2.0-M1:** não adotado por ser milestone.

## Decisão e justificativa

- Apache Spark 4.3.0 (Scala 2.13) e JDK 21 LTS. O `maven-enforcer-plugin` recusa outro JDK (`[21,22)`).
- Build pelo Maven Wrapper (`./mvnw`) versionado.
- JUnit `junit-jupiter` 6.1.3.

O PRD prefere JDK 21, que é LTS e consta da lista oficial do Spark 4.3.0. O JUnit 6.x foi escolhido porque o Spark 4.3.0 usa a linha 6.x e o JDK 21 atende o mínimo.

## Impactos, riscos e revisão futura

- Quem for compilar precisa de JDK 21 em `JAVA_HOME`.
- Nenhuma flag `--add-opens` foi necessária no que foi testado (T-003, T-005). Etapas com MLlib podem exigir.
- O PRD §11 ainda diz "JUnit 5": correção pendente para a próxima revisão do PRD.
