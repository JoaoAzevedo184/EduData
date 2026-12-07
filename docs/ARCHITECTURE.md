# Arquitetura do EduData

Descreve o código como está depois do release 0.2.0 e antes do F0 (T-029, 07/12/2026). A seção "Implementado" corresponde ao que existe em `src/main`. A seção "Planejado" **não existe no código**. Termos: `docs/GLOSSARY.md`. Decisões: `docs/adr/`.

## Visão geral

```mermaid
flowchart TD
    subgraph impl["Implementado"]
        args["Argumentos e leitura da configuração"] --> runid["run_id"]
        runid --> diag["Reserva de data/runs/(run_id)/"]
        diag --> cfg["ColumnMapping"]
        cfg --> contrato["ContractValidator: só o cabeçalho"]
        contrato --> reserva["Reserva data/gold/.reserva-(run_id)"]
        reserva --> leitura["LeituraFisica: Java, linha a linha"]
        leitura --> limite{"Mais de 1% rejeitadas?"}
        limite -- "não" --> tmp["Gold temporário: Spark grava só o Parquet do balanço, Java grava CSV e metadados"]
        tmp --> promo["Promoção atômica para data/gold/(run_id)/"]
        promo --> fim["finally: limpeza e diagnóstico"]
        limite -- "sim: saída 2" --> fim
        rep["reporting: Supressao e AuditorRecuperacao (testado, sem chamador)"]
    end
    subgraph plan["Planejado (não existe)"]
        bronze["Bronze com SHA-256"] -.-> silver["Silver"]
        silver -.-> mining["Mineração"]
        mining -.-> saidas["CSV suprimidos, gráficos, relatório, manifest.json"]
    end
    rep -. "ligação planejada: T-016 e T-022" .-> saidas
```

Falhas em qualquer etapa depois da reserva de `data/runs/` também passam pelo `finally`.

## Implementado

> **O Spark ainda não lê o arquivo de entrada.** Quem lê o arquivo é código Java (`ContractValidator` e `LeituraFisica`). O Spark só grava o Parquet de uma linha com o balanço físico, gerado a partir das contagens (`spark.range(1)`).

### Lançamento

`scripts/run-pipeline.sh` chama `br.edu.edudata.ingestion.Pipeline` com `java` direto, heap `EDUDATA_XMX` (padrão `10g`) e o classpath de `target/classpath.txt` (ADR 0005). Sem `target/classes` ou `target/classpath.txt`, o script sai com 2.

Argumentos: `--input` (obrigatório), `--config`, `--data-dir` (padrão `EDUDATA_DATA_DIR` ou `data`) e `--master` (padrão `EDUDATA_MASTER` ou `local[8]`). Sem `--config`, vale `src/main/resources/edudata.properties`, que ainda usa nomes `‹PROVISÓRIO:…›`: um arquivo real falha o contrato até o T-012.

### Ordem das etapas (`Pipeline.run`)

1. **Antes do `run_id`:** leitura dos argumentos e dos bytes da configuração. Uma falha aqui não gera diagnóstico (argumento inválido: saída 2; arquivo de configuração inexistente: saída 1).
2. **`run_id`:** data e hora UTC mais os 8 primeiros caracteres do SHA-256 da configuração.
3. **Diagnóstico:** cria `data/runs/<run_id>/`. Se já existir, usa `<run_id>.2`, `.3` etc. Se não puder criar, termina com saída 2.
4. **Configuração:** `ColumnMapping` exige `coluna.*`, `separador` e `encoding`.
5. **Contrato:** `ContractValidator` lê só a primeira linha física, com o parser CSV `univocity`. Falha com arquivo inexistente ou vazio, cabeçalho ilegível ou acima de 1 MiB, ou coluna obrigatória ausente.
6. **Reserva:** cria `data/gold/.reserva-<run_id>` (criação atômica) e recusa `data/gold/<run_id>/` já existente.
7. **Leitura física:** `LeituraFisica` classifica cada linha de dados (`ENCODING_INVALIDO`, `CAMPOS_INCORRETOS`, `TIPO_INVALIDO`) e fecha o balanço `lidos = aceitos + rejeitados` (ADR 0003). O log traz só número da linha e motivo, no máximo 100 linhas.
8. **Limite:** mais de 1% de linhas rejeitadas é falha de contrato.
9. **Gold temporário:** diretório exclusivo `data/gold/.tmp-<run_id>-*`. O Spark sobe (`spark.local.dir` em `data/tmp/spark`), grava `balanco_fisico/` (Parquet) e é encerrado. Depois o Java grava `balanco_fisico.csv` e `metadados.json`.
10. **Promoção:** confere de novo o destino e renomeia o temporário para `data/gold/<run_id>/` com `ATOMIC_MOVE` (ADR 0004). Este é o ponto de publicação do Gold local.
11. **`finally`:** apaga o temporário que sobrar e a reserva criada pela execução; grava `balanco_fisico.csv` e `metadados.json` em `data/runs/<run_id>/`. Se a leitura foi interrompida no meio, não há balanço fechado e só o `metadados.json` é gravado.

### Saídas

| Local | Quando | Conteúdo |
|---|---|---|
| `data/gold/<run_id>/` | só no sucesso | `balanco_fisico/`, `balanco_fisico.csv`, `metadados.json` |
| `data/runs/<run_id>/` | toda execução com `run_id` e pasta criada | `balanco_fisico.csv` (coluna `leitura_executada`), `metadados.json` |

Nenhuma saída contém conteúdo de linha. `data/` fica fora do Git (`data/README.md`).

### Códigos de saída

| Código | Significado |
|---|---|
| 0 | Sucesso, Gold publicado |
| 1 | Erro inesperado |
| 2 | Falha sem Gold publicado |
| 3 | Gold publicado, mas houve falha posterior (limpeza ou diagnóstico) |

Detalhes e limitações: ADR 0008.

### Módulo `reporting` (não ligado ao pipeline)

- `Supressao`: regra dos 30, supressão complementar e marcador `suprimido`.
- `AuditorRecuperacao`: aponta células suprimidas recuperáveis pelas somas declaradas. Não suprime nada.

Os dois são Java puro, cobertos por testes, e **nenhuma execução os chama**. Hoje não há saída publicável nem bloqueio de publicação (ADR 0007).

## Planejado

Nada desta seção existe no código. Referência: SPEC-001 e tickets.

| Item | Ticket(s) |
|---|---|
| Registro do F0 (`docs/project/DADOS-E-LIMITACOES.md`) e mapeamento real de colunas | T-009, T-010, T-012 |
| Bronze em `data/bronze/enem/2024/`, com verificação de SHA-256 | T-012 |
| Motivo de rejeição `CODIGO_DESCONHECIDO` | T-012 |
| Elegibilidade e balanço de elegibilidade | T-013 |
| Silver em Parquet (inclui como entregar ao Spark só as linhas aceitas) | T-013, T-014 |
| Duplicatas, caminho G/N, estatísticas e tabela de elegibilidade | T-015, T-016 |
| Mineração: K-Means, Silhouette, perfis, H1/H2/H3, reprodutibilidade | T-017 a T-020 |
| Protocolo declarado (`docs/project/METODOLOGIA.md`) e guarda por SHA-256 | T-021 |
| CSV suprimidos em `results/<run_id>/`, `manifest.json`, bloqueio pelo auditor | T-016, T-022 |
| Gráficos com XChart | T-023 |
| Relatório estático | T-024 |

Também faltam nos metadados: edição, SHA-256 da entrada e do protocolo, semente, caminho G/N e balanço de elegibilidade.

## Diferenças em relação ao PRD §11

O PRD não é editado aqui. As diferenças ficam registradas:

- O PRD mostra Java e Apache Spark fazendo ingestão e validação. Hoje a leitura da entrada é só Java.
- O PRD diz "JUnit 5". O projeto usa JUnit 6.1.3 (ADR 0002).
- Dos pacotes sugeridos, existem só `ingestion` e `reporting`.
