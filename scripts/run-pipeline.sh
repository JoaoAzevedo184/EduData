#!/usr/bin/env bash
# Lança o pipeline com `java` direto (SPEC-001 P-T3). Pré-requisito: ./mvnw -B -ntp package
# (gera target/classes e target/classpath.txt).
# Variáveis: EDUDATA_XMX (heap, padrão 10g), EDUDATA_MASTER (padrão local[8]),
#            EDUDATA_DATA_DIR (padrão data), EDUDATA_JAVA_OPTS (flags extras, ex.: --add-opens=...).
# Códigos de saída:
#   0  sucesso, Gold publicado
#   1  erro inesperado
#   2  falha sem Gold publicado: contrato; limite de 1% de linhas rejeitadas; E/S, inclusive de diretórios
#      (gold/, runs/); reserva ou colisão de run_id; pré-requisito do script (classpath ausente)
#   3  Gold publicado, mas houve falha posterior (limpeza ou diagnóstico). Na limpeza, remover à mão os .tmp-*
#      e .reserva-* indicados em stderr, só depois de confirmar que nenhuma execução os usa.
# Toda execução com run_id grava balanco_fisico.csv e metadados.json em <data-dir>/runs/<run_id>/.
# Argumentos: --input <arquivo> [--config <arquivo>] [--data-dir <dir>] [--master <master>]
set -euo pipefail
cd "$(dirname "$0")/.."

if [ ! -f target/classpath.txt ] || [ ! -d target/classes ]; then
  echo "erro: target/classpath.txt ou target/classes ausente; rode ./mvnw -B -ntp package" >&2
  exit 2
fi

# shellcheck disable=SC2086  # EDUDATA_JAVA_OPTS é uma lista de flags separadas por espaço
exec java "-Xmx${EDUDATA_XMX:-10g}" ${EDUDATA_JAVA_OPTS:-} \
  -cp "target/classes:$(cat target/classpath.txt)" \
  br.edu.edudata.ingestion.Pipeline "$@"
