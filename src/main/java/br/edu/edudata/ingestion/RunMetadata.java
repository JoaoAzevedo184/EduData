package br.edu.edudata.ingestion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/** Metadados mínimos desta fase (SPEC-001 "Metadados mínimos por execução"): sem conteúdo de linha. */
final class RunMetadata {
    private final Map<String, Object> campos = new LinkedHashMap<>();
    private final Map<String, Long> etapasMs = new LinkedHashMap<>();

    RunMetadata(String runId, Instant inicio, ColumnMapping cfg, String sha256Config, String sparkVersion, String master) {
        campos.put("run_id", runId);
        campos.put("inicio", inicio.toString());
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("sha256", sha256Config);
        c.put("colunas", cfg.colunas());
        c.put("separador", cfg.separador());
        c.put("encoding", cfg.encoding());
        campos.put("configuracao", c);
        campos.put("versoes", Map.of("aplicacao", versaoDaAplicacao(), "jdk", System.getProperty("java.version"),
                "spark", sparkVersion));
        campos.put("master", master);
        campos.put("commit", GitInfo.commit());
        campos.put("arvore_suja", GitInfo.arvoreSuja());
    }

    void etapa(String nome, long nanos) {
        etapasMs.put(nome, TimeUnit.NANOSECONDS.toMillis(nanos));
    }

    void gravar(Path arquivo, Instant fim) throws IOException {
        campos.put("fim", fim.toString());
        campos.put("fim_mede", "término da gravação do Gold temporário e do Spark, imediatamente antes da promoção");
        campos.put("promocao", "o rename atômico para data/gold/<run_id>/ é o ponto de publicação e acontece depois deste "
                + "arquivo; sua duração só consta no log da execução");
        campos.put("etapas", etapasMs);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(arquivo.toFile(), campos);
    }

    private static String versaoDaAplicacao() {
        try (InputStream in = RunMetadata.class.getResourceAsStream("/edudata-build.properties")) {
            if (in != null) {
                Properties p = new Properties();
                p.load(in);
                String v = p.getProperty("aplicacao");
                if (v != null && !v.contains("${")) {
                    return v.trim();
                }
            }
        } catch (IOException ignorado) {
            // cai em "indisponivel"
        }
        return GitInfo.INDISPONIVEL;
    }
}
