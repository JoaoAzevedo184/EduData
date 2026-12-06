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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import br.edu.edudata.ingestion.PipelineException.FalhaPosterior;
import org.apache.spark.sql.SparkSession;

/**
 * T-005/T-006: valida o contrato, classifica as linhas e fecha o balanço físico, grava Gold em diretório temporário e só
 * então promove (rename) para {@code <dataDir>/gold/<run_id>/}. Toda execução com {@code run_id}, com ou sem sucesso,
 * registra balanço e metadados em {@code <dataDir>/runs/<run_id>/}. Logs por etapa sem conteúdo de linha.
 */
public final class Pipeline {
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    /** Códigos de saída: 0 sucesso; 1 erro inesperado; 2 falha sem Gold publicado; 3 Gold publicado com falha de limpeza ou de diagnóstico. */
    static final int SAIDA_OK = 0;
    static final int SAIDA_INESPERADA = 1;
    static final int SAIDA_FALHA = 2;
    static final int SAIDA_GOLD_PUBLICADO_COM_FALHA_POSTERIOR = 3;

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

        Path diagnostico = reservarDiagnostico(dataDir.resolve("runs"), runId);
        out.println("diagnostico=" + diagnostico);
        RunMetadata meta = new RunMetadata(runId, inicio, shaConfig, master);
        Map<String, Long> colunas = null; // balanço físico; só existe se a leitura terminou
        boolean leuLinhas = false;
        Path gold = dataDir.resolve("gold");
        Path destino = gold.resolve(runId);
        Path reserva = gold.resolve(".reserva-" + runId);
        boolean reservou = false; // só apagamos o que esta execução criou
        Path temporario = null;
        Throwable falha = null;
        String etapa = "configuracao";
        try {
            ColumnMapping cfg = ColumnMapping.carregar(config);
            meta.configuracao(cfg);
            etapa = "contrato";
            long t = etapaInicio(out, "contrato");
            List<String> cabecalho = ContractValidator.validar(entrada, cfg);
            meta.etapa("contrato", etapaFim(out, "contrato", t));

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

            etapa = "leitura";
            t = etapaInicio(out, "leitura");
            leuLinhas = true;
            LeituraFisica.Balanco balanco = LeituraFisica.ler(entrada, cfg, cabecalho, out);
            meta.etapa("leitura", etapaFim(out, "leitura", t));
            colunas = balanco.colunas();
            meta.balancoFisico(colunas);
            out.println("balanco_fisico " + colunas.entrySet().stream().map(Map.Entry::toString)
                    .collect(Collectors.joining(" ")));
            if (balanco.excedeLimite()) {
                throw new PipelineException("falha de contrato: mais de 1% das linhas rejeitadas ("
                        + balanco.rejeitados() + " de " + balanco.lidos() + ")");
            }

            etapa = "gravacao_gold";
            temporario = Files.createTempDirectory(gold, ".tmp-" + runId + "-"); // exclusivo desta execução
            t = etapaInicio(out, "gravacao_gold");
            SparkSession spark = abrirSpark(master, dataDir);
            try {
                meta.master(spark.sparkContext().master());
                spark.range(1).selectExpr(balanco.colunas().entrySet().stream()
                                .map(c -> c.getValue() + "L as " + c.getKey()).toArray(String[]::new))
                        .coalesce(1).write().parquet(temporario.resolve("balanco_fisico").toString());
            } finally {
                spark.stop(); // o Spark termina antes de qualquer promoção
            }
            Files.writeString(temporario.resolve("balanco_fisico.csv"), csv(colunas, true));
            meta.etapa("gravacao_gold", etapaFim(out, "gravacao_gold", t));
            meta.gravarGold(temporario.resolve("metadados.json"), clock.instant());

            etapa = "promocao";
            t = etapaInicio(out, "promocao");
            if (antesDePromover != null) {
                antesDePromover.executar(temporario);
            }
            if (Files.exists(destino)) {
                throw new PipelineException("data/gold/" + runId + " já existe; a execução não sobrescreve Gold promovido");
            }
            Files.move(temporario, destino, StandardCopyOption.ATOMIC_MOVE); // ponto de publicação
            meta.etapa("promocao", etapaFim(out, "promocao", t));
        } catch (IOException e) {
            falha = new PipelineException("falha de E/S na etapa " + etapa + " (" + e.getClass().getSimpleName() + ")", e);
            throw (PipelineException) falha;
        } catch (PipelineException | RuntimeException | Error e) {
            falha = e;
            throw e;
        } finally {
            List<FalhaPosterior> posteriores = new ArrayList<>();
            Path meu = temporario;
            if (meu != null && Files.exists(meu)) {
                registrar(posteriores, "LIMPEZA", "temporário", () -> apagar(meu));
            }
            if (reservou) {
                registrar(posteriores, "LIMPEZA", "reserva", () -> Files.deleteIfExists(reserva));
            }
            // Diagnóstico: sem leitura, o balanço é zero; leitura interrompida não tem balanço fechado.
            Map<String, Long> registro = colunas != null || leuLinhas ? colunas
                    : new LeituraFisica.Balanco(0, Map.of()).colunas();
            // Só mensagens de PipelineException: outras podem trazer conteúdo do arquivo.
            String motivo = falha == null ? null
                    : falha instanceof PipelineException ? falha.getMessage() : falha.getClass().getSimpleName();
            String ondeFalhou = falha == null ? null : etapa;
            boolean leituraExecutada = leuLinhas;
            // Tentativas separadas: a falha do CSV não impede os metadados, que registram as falhas anteriores.
            if (registro != null) {
                meta.balancoFisico(registro);
                registrar(posteriores, "DIAGNÓSTICO", "balanco_fisico.csv", () -> Files.writeString(
                        diagnostico.resolve("balanco_fisico.csv"), csv(registro, leituraExecutada)));
            }
            registrar(posteriores, "DIAGNÓSTICO", "metadados.json", () -> meta.gravarDiagnostico(
                    diagnostico.resolve("metadados.json"), clock.instant(), ondeFalhou, motivo,
                    posteriores.stream().map(FalhaPosterior::descricao).toList()));

            if (falha != null) { // nunca descartar a causa original
                for (FalhaPosterior f : posteriores) {
                    falha.addSuppressed(f.causa());
                }
            } else if (!posteriores.isEmpty()) {
                throw new PipelineException.GoldPublicadoComFalhaPosterior(destino, posteriores);
            }
        }
        return new Resultado(runId, destino);
    }

    /** Cria uma pasta nova por execução: colisão de {@code run_id} nunca sobrescreve o diagnóstico de outra. */
    private static Path reservarDiagnostico(Path runs, String runId) throws PipelineException {
        try {
            Files.createDirectories(runs);
            for (int n = 1; ; n++) {
                try {
                    return Files.createDirectory(runs.resolve(n == 1 ? runId : runId + "." + n));
                } catch (FileAlreadyExistsException e) {
                    // próximo sufixo
                }
            }
        } catch (IOException e) {
            throw new PipelineException("não foi possível criar a pasta de diagnóstico em " + runs + " ("
                    + e.getClass().getSimpleName() + ")", e);
        }
    }

    /** {@code leitura_executada=false} distingue os zeros de quem falhou antes de ler dos de um arquivo sem dados. */
    private static String csv(Map<String, Long> colunas, boolean leituraExecutada) {
        return String.join(",", colunas.keySet()) + ",leitura_executada\n"
                + colunas.values().stream().map(String::valueOf).collect(Collectors.joining(","))
                + "," + leituraExecutada + "\n";
    }

    @FunctionalInterface
    private interface Acao {
        void executar() throws IOException;
    }

    private static void registrar(List<FalhaPosterior> falhas, String tipo, String alvo, Acao acao) {
        try {
            acao.executar();
        } catch (IOException e) {
            falhas.add(new FalhaPosterior(tipo, alvo, e));
        }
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
        } catch (PipelineException.GoldPublicadoComFalhaPosterior e) {
            err.println("GOLD PUBLICADO: " + e.destino());
            for (FalhaPosterior f : e.falhas()) {
                err.println("FALHA DE " + f.tipo() + ": " + f.alvo() + " (" + f.causa().getClass().getSimpleName() + ")");
            }
            if (e.falhas().stream().anyMatch(f -> f.tipo().equals("LIMPEZA"))) {
                err.println("remova à mão os restos em " + e.destino().getParent()
                        + " (.tmp-* e .reserva-*) depois de confirmar que nenhuma execução os usa");
            }
            return SAIDA_GOLD_PUBLICADO_COM_FALHA_POSTERIOR;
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
