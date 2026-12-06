package br.edu.edudata;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Smoke test: SparkSession local, fixture sintética mínima, resultado validado sem imprimir linhas. */
class SparkSmokeTest {

    // O teste não escreve em data/: spill e saídas vão para um diretório temporário do JUnit.
    // data/tmp/spark é o padrão do pipeline real (SPEC-001 P-T3), não dos testes.
    @TempDir
    Path localDir;

    @Test
    void sobeSparkLocalEProcessaFixtureSintetica() throws Exception {
        Path fixture = Paths.get("src", "test", "resources", "fixtures", "escolas_sinteticas.csv").toAbsolutePath();

        try (SparkSession spark = SparkSession.builder()
                .appName("edudata-smoke")
                .master("local[2]")
                .config("spark.sql.shuffle.partitions", "4")
                .config("spark.local.dir", localDir.toString())
                .config("spark.ui.enabled", "false")
                .getOrCreate()) {

            Dataset<Row> df = spark.read()
                    .option("header", "true")
                    .option("inferSchema", "true")
                    .csv(fixture.toString());

            assertEquals(6L, df.count());

            List<Row> porUf = df.groupBy("uf").count().collectAsList();
            Map<String, Long> contagem = new HashMap<>();
            for (Row r : porUf) {
                contagem.put(r.getString(0), r.getLong(1));
            }
            assertEquals(Map.of("SP", 2L, "MG", 3L, "BA", 1L), contagem);
        }
    }
}
