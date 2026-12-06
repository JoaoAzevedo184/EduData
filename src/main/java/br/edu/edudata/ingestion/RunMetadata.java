package br.edu.edudata.ingestion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/** Metadados mínimos desta fase (SPEC-001 "Metadados mínimos por execução"): sem conteúdo de linha. */
final class RunMetadata {
    private final Map<String, Object> campos = new LinkedHashMap<>();
    private final Map<String, Long> etapasMs = new LinkedHashMap<>();

    private final Map<String, Object> configuracao = new LinkedHashMap<>();

    RunMetadata(String runId, Instant inicio, String sha256Config, String master) {
        campos.put("run_id", runId);
        campos.put("inicio", inicio.toString());
        configuracao.put("sha256", sha256Config);
        campos.put("configuracao", configuracao);
        campos.put("versoes", Map.of("aplicacao", versaoDaAplicacao(), "jdk", System.getProperty("java.version"),
                "spark", org.apache.spark.package$.MODULE$.SPARK_VERSION()));
        campos.put("master", master);
        campos.put("commit", GitInfo.commit());
        campos.put("arvore_suja", GitInfo.arvoreSuja());
    }

    void configuracao(ColumnMapping cfg) {
        configuracao.put("colunas", cfg.colunas());
        configuracao.put("separador", cfg.separador());
        configuracao.put("encoding", cfg.encoding());
    }

    /** O master efetivo, quando o Spark chega a subir. */
    void master(String efetivo) {
        campos.put("master", efetivo);
    }

    void etapa(String nome, long nanos) {
        etapasMs.put(nome, TimeUnit.NANOSECONDS.toMillis(nanos));
    }

    void balancoFisico(Map<String, Long> colunas) {
        campos.put("balanco_fisico", colunas);
    }

    /** {@code metadados.json} do Gold, gravado antes da promoção. */
    void gravarGold(Path arquivo, Instant fim) throws IOException {
        Map<String, Object> m = comFim(fim);
        m.put("fim_mede", "término da gravação do Gold temporário e do Spark, imediatamente antes da promoção");
        m.put("promocao", "o rename atômico para data/gold/<run_id>/ é o ponto de publicação e acontece depois deste "
                + "arquivo; sua duração só consta no log e no diagnóstico da execução");
        escrever(arquivo, m);
    }

    /**
     * {@code metadados.json} de {@code data/runs/}. {@code etapaFalha} nula significa que o Gold foi publicado;
     * {@code falhasPosteriores} são as de limpeza e diagnóstico ocorridas até aqui.
     */
    void gravarDiagnostico(Path arquivo, Instant fim, String etapaFalha, String falha, List<String> falhasPosteriores)
            throws IOException {
        Map<String, Object> m = comFim(fim);
        m.put("gold_publicado", etapaFalha == null);
        m.put("resultado", etapaFalha != null ? "falha"
                : falhasPosteriores.isEmpty() ? "sucesso" : "publicado_com_falha_posterior");
        if (!falhasPosteriores.isEmpty()) {
            m.put("falhas_posteriores", falhasPosteriores);
        }
        if (etapaFalha != null) {
            m.put("etapa_falha", etapaFalha);
            m.put("falha", falha);
        }
        escrever(arquivo, m);
    }

    private Map<String, Object> comFim(Instant fim) {
        Map<String, Object> m = new LinkedHashMap<>(campos);
        m.put("fim", fim.toString());
        m.put("etapas", etapasMs);
        return m;
    }

    private static void escrever(Path arquivo, Map<String, Object> m) throws IOException {
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(arquivo.toFile(), m);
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
