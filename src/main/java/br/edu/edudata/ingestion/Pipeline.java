package br.edu.edudata.ingestion;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.stream.Stream;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

/**
 * T-005: valida o contrato, grava Gold em diretório temporário e só então promove (rename) para
 * {@code <dataDir>/gold/<run_id>/}. Logs por etapa sem conteúdo de linha.
 */
public final class Pipeline {
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    /** Códigos de saída: 0 sucesso; 1 erro inesperado; 2 falha sem Gold publicado; 3 Gold publicado com falha de limpeza. */
    static final int SAIDA_OK = 0;
    static final int SAIDA_INESPERADA = 1;
    static final int SAIDA_FALHA = 2;
    static final int SAIDA_GOLD_PUBLICADO_COM_FALHA_DE_LIMPEZA = 3;

    private Pipeline() {}

    /** Ponto de injeção de falha entre a gravação temporária e a promoção (só para testes). */
    @FunctionalInterface
    interface AntesDePromover {
        void executar(Path temporario) throws IOException;
    }

    public record Resultado(String runId, Path goldDir) {}

    static Resultado run(Path entrada, byte[] config, Path dataDir, String master, Clock clock,
            PrintStream out, AntesDePromover antesDePromover) throws PipelineException {
        Instant inicio = clock.instant();
        String shaConfig = sha256(config);
        String runId = TS.format(inicio) + "_" + shaConfig.substring(0, 8);
        out.println("run_id=" + runId);

        ColumnMapping cfg = ColumnMapping.carregar(config);
        Path gold = dataDir.resolve("gold");
        Path destino = gold.resolve(runId);
        Path reserva = gold.resolve(".reserva-" + runId);
        boolean reservou = false; // só apagamos o que esta execução criou
        Path temporario = null;
        Throwable falha = null;
        String etapa = "contrato";
        try {
            long t = etapaInicio(out, "contrato");
            ContractValidator.validar(entrada, cfg);
            long contratoNanos = etapaFim(out, "contrato", t);

            // Reserva exclusiva por run_id (criação atômica): protege a checagem do destino e o rename.
            etapa = "reserva";
            Files.createDirectories(gold);
            try {
                Files.createDirectory(reserva);
                reservou = true;
            } catch (FileAlreadyExistsException e) {
                throw new PipelineException("outra execução com o run_id " + runId + " está em andamento "
                        + "ou deixou a reserva " + reserva + "; nada foi alterado. Se for uma reserva órfã, "
                        + "remova-a só depois de confirmar que nenhuma execução a usa");
            }
            if (Files.exists(destino)) {
                throw new PipelineException("data/gold/" + runId + " já existe; a execução não sobrescreve Gold promovido");
            }

            etapa = "gravacao_gold";
            temporario = Files.createTempDirectory(gold, ".tmp-" + runId + "-"); // exclusivo desta execução
            t = etapaInicio(out, "gravacao_gold");
            RunMetadata meta;
            SparkSession spark = abrirSpark(master, dataDir);
            try {
                meta = new RunMetadata(runId, inicio, cfg, shaConfig, spark.version(), spark.sparkContext().master());
                Dataset<Row> df = spark.read().option("header", "true").option("sep", cfg.separador())
                        .option("encoding", cfg.encoding()).csv(entrada.toString());
                df.selectExpr("count(*) as linhas_lidas").coalesce(1).write()
                        .parquet(temporario.resolve("resumo_leitura").toString());
            } finally {
                spark.stop(); // o Spark termina antes de qualquer promoção
            }
            meta.etapa("contrato", contratoNanos);
            meta.etapa("gravacao_gold", etapaFim(out, "gravacao_gold", t));
            meta.gravar(temporario.resolve("metadados.json"), clock.instant());

            etapa = "promocao";
            t = etapaInicio(out, "promocao");
            if (antesDePromover != null) {
                antesDePromover.executar(temporario);
            }
            if (Files.exists(destino)) {
                throw new PipelineException("data/gold/" + runId + " já existe; a execução não sobrescreve Gold promovido");
            }
            Files.move(temporario, destino, StandardCopyOption.ATOMIC_MOVE); // ponto de publicação
            etapaFim(out, "promocao", t);
        } catch (IOException e) {
            falha = new PipelineException("falha de E/S na etapa " + etapa + " (" + e.getClass().getSimpleName() + ")", e);
            throw (PipelineException) falha;
        } catch (PipelineException | RuntimeException | Error e) {
            falha = e;
            throw e;
        } finally {
            IOException limpeza = null;
            Path meu = temporario;
            if (meu != null && Files.exists(meu)) {
                limpeza = tentar(() -> apagar(meu), limpeza);
            }
            if (reservou) {
                limpeza = tentar(() -> Files.deleteIfExists(reserva), limpeza);
            }
            if (limpeza != null) {
                if (falha != null) {
                    falha.addSuppressed(limpeza); // nunca descartar a causa original
                } else {
                    throw new PipelineException.GoldPublicadoComFalhaDeLimpeza(destino, limpeza);
                }
            }
        }
        return new Resultado(runId, destino);
    }

    @FunctionalInterface
    private interface Acao {
        void executar() throws IOException;
    }

    /** Executa a ação e acumula a falha (a primeira vira principal, as demais suprimidas). */
    private static IOException tentar(Acao acao, IOException acumulada) {
        try {
            acao.executar();
            return acumulada;
        } catch (IOException e) {
            if (acumulada == null) {
                return e;
            }
            acumulada.addSuppressed(e);
            return acumulada;
        }
    }

    static int execute(String[] args, PrintStream out, PrintStream err, Clock clock) {
        return execute(args, out, err, clock, null);
    }

    static int execute(String[] args, PrintStream out, PrintStream err, Clock clock, AntesDePromover antes) {
        try {
            String entrada = null;
            String config = null;
            String dataDir = env("EDUDATA_DATA_DIR", "data");
            String master = env("EDUDATA_MASTER", "local[8]");
            for (int i = 0; i + 1 < args.length; i += 2) {
                switch (args[i]) {
                    case "--input" -> entrada = args[i + 1];
                    case "--config" -> config = args[i + 1];
                    case "--data-dir" -> dataDir = args[i + 1];
                    case "--master" -> master = args[i + 1];
                    default -> throw new PipelineException("argumento desconhecido: " + args[i]);
                }
            }
            if (entrada == null) {
                throw new PipelineException("uso: --input <arquivo> [--config <arquivo>] [--data-dir <dir>] [--master <master>]");
            }
            Resultado r = run(Paths.get(entrada), lerConfig(config), Paths.get(dataDir), master, clock, out, antes);
            out.println("gold=" + r.goldDir());
            return SAIDA_OK;
        } catch (PipelineException.GoldPublicadoComFalhaDeLimpeza e) {
            err.println("GOLD PUBLICADO: " + e.destino());
            err.println("FALHA DE LIMPEZA: " + e.getMessage() + "; remova à mão os restos em "
                    + e.destino().getParent() + " (.tmp-* e .reserva-*) depois de confirmar que nenhuma execução os usa");
            return SAIDA_GOLD_PUBLICADO_COM_FALHA_DE_LIMPEZA;
        } catch (PipelineException e) {
            err.println("ERRO: " + e.getMessage());
            for (Throwable s : e.getSuppressed()) {
                err.println("ERRO adicional: " + s.getMessage());
            }
            return SAIDA_FALHA;
        } catch (RuntimeException | IOException e) {
            err.println("ERRO inesperado: " + e.getClass().getName());
            return SAIDA_INESPERADA;
        }
    }

    public static void main(String[] args) {
        System.exit(execute(args, System.out, System.err, Clock.systemUTC()));
    }

    private static byte[] lerConfig(String caminho) throws IOException, PipelineException {
        if (caminho != null) {
            return Files.readAllBytes(Paths.get(caminho));
        }
        try (InputStream in = Pipeline.class.getResourceAsStream("/edudata.properties")) {
            if (in == null) {
                throw new PipelineException("configuração padrão /edudata.properties não encontrada");
            }
            return in.readAllBytes();
        }
    }

    private static SparkSession abrirSpark(String master, Path dataDir) {
        SparkSession spark = SparkSession.builder()
                .appName("edudata")
                .master(master)
                .config("spark.sql.shuffle.partitions", "64")
                .config("spark.local.dir", dataDir.resolve("tmp").resolve("spark").toString())
                .config("spark.ui.enabled", "false")
                .getOrCreate();
        spark.sparkContext().setLogLevel("WARN");
        return spark;
    }

    private static long etapaInicio(PrintStream out, String nome) {
        out.println("[etapa] " + nome + " inicio");
        return System.nanoTime();
    }

    private static long etapaFim(PrintStream out, String nome, long t0) {
        long nanos = System.nanoTime() - t0;
        out.println("[etapa] " + nome + " fim duracao_ms=" + nanos / 1_000_000);
        return nanos;
    }

    private static String env(String nome, String padrao) {
        String v = System.getenv(nome);
        return v == null || v.isBlank() ? padrao : v;
    }

    private static String sha256(byte[] dados) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(dados));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Apaga a árvore tentando tudo; se algo falhar, lança a primeira falha com as demais suprimidas. */
    private static void apagar(Path dir) throws IOException {
        IOException primeira = null;
        try (Stream<Path> s = Files.walk(dir)) {
            for (Path p : s.sorted(Comparator.reverseOrder()).toList()) {
                primeira = tentar(() -> Files.deleteIfExists(p), primeira);
            }
        }
        if (primeira != null) {
            throw primeira;
        }
    }
}
