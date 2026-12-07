package br.edu.edudata.ingestion;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.Assumptions;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** T-005: run_id, contrato do arquivo e Gold promovido só no sucesso. Só fixtures sintéticas; nada é gravado no repositório. */
class PipelineContratoTest {

    private static final Path FIX = Paths.get("src", "test", "resources", "fixtures").toAbsolutePath();
    private static final Clock RELOGIO = Clock.fixed(Instant.parse("2026-12-06T15:30:00Z"), ZoneOffset.UTC);
    private static final Pattern RUN_ID_NA_SAIDA = Pattern.compile("run_id=(\\S+)");

    @TempDir
    Path dataDir;

    private final ByteArrayOutputStream bufOut = new ByteArrayOutputStream();
    private final ByteArrayOutputStream bufErr = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(bufOut, true, StandardCharsets.UTF_8);
    private final PrintStream err = new PrintStream(bufErr, true, StandardCharsets.UTF_8);

    private int executar(Path entrada) {
        return Pipeline.execute(new String[] {
                "--input", entrada.toString(),
                "--config", FIX.resolve("contrato.properties").toString(),
                "--data-dir", dataDir.toString(),
                "--master", "local[2]"}, out, err, RELOGIO);
    }

    private String saida() {
        return bufOut.toString(StandardCharsets.UTF_8);
    }

    private String erro() {
        return bufErr.toString(StandardCharsets.UTF_8);
    }

    private String runIdLogado() {
        Matcher m = RUN_ID_NA_SAIDA.matcher(saida());
        assertTrue(m.find(), "a saída deve registrar run_id=...: " + saida());
        return m.group(1);
    }

    private List<Path> entradasDeGold() throws IOException {
        Path gold = dataDir.resolve("gold");
        if (!Files.isDirectory(gold)) {
            return List.of();
        }
        try (Stream<Path> s = Files.list(gold)) {
            return s.toList();
        }
    }

    private static String hash8DaConfig() throws Exception {
        byte[] h = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(FIX.resolve("contrato.properties")));
        return HexFormat.of().formatHex(h).substring(0, 8);
    }

    @Test
    void runIdGeradoERegistradoEmCadaExecucao() throws Exception {
        assertEquals(0, executar(FIX.resolve("contrato-valido.csv")), erro());

        String runId = runIdLogado();
        assertEquals("20261206T153000Z_" + hash8DaConfig(), runId);
        assertTrue(Files.isDirectory(dataDir.resolve("gold").resolve(runId)));
        String meta = Files.readString(dataDir.resolve("gold").resolve(runId).resolve("metadados.json"));
        assertTrue(meta.contains("\"run_id\" : \"" + runId + "\""), meta);
        for (String campo : List.of("inicio", "fim", "etapas", "configuracao", "versoes", "commit")) {
            assertTrue(meta.contains("\"" + campo + "\""), "metadados sem o campo " + campo);
        }
    }

    @Test
    void colunaObrigatoriaAusenteEncerraComDiagnosticoESemGold() throws Exception {
        int codigo = executar(FIX.resolve("contrato-coluna-ausente.csv"));

        assertNotEquals(0, codigo);
        assertTrue(erro().contains("nota_mt"), "a mensagem deve nomear a coluna: " + erro());
        runIdLogado(); // o run_id também é registrado em execução que falha
        assertEquals(List.of(), entradasDeGold(), "falha de contrato não pode deixar nada em data/gold");
    }

    @Test
    void arquivoVazioEncerraComDiagnostico() throws Exception {
        Path vazio = Files.createFile(dataDir.resolve("vazio.csv"));
        assertNotEquals(0, executar(vazio));
        assertTrue(erro().contains("vazio"), erro());
        assertEquals(List.of(), entradasDeGold());
    }

    @Test
    void cabecalhoIlegivelNoEncodingDeclaradoEncerraComDiagnostico() throws Exception {
        Path ruim = dataDir.resolve("ilegivel.csv");
        Files.write(ruim, new byte[] {(byte) 0xFF, (byte) 0xC0, ',', (byte) 0xFE, '\n', 'x', '\n'});
        assertNotEquals(0, executar(ruim));
        assertTrue(erro().contains("ilegível"), erro());
        assertEquals(List.of(), entradasDeGold());
    }

    @Test
    void execucaoValidaGravaEmTemporarioEPromoveSemSobras() throws Exception {
        assertEquals(0, executar(FIX.resolve("contrato-valido.csv")), erro());

        String runId = runIdLogado();
        Path gold = dataDir.resolve("gold").resolve(runId);
        try (Stream<Path> s = Files.walk(gold)) {
            assertTrue(s.anyMatch(p -> p.getFileName().toString().endsWith(".parquet")), "Gold sem Parquet");
        }
        assertEquals(List.of(gold), entradasDeGold(), "só o Gold promovido; nenhum diretório temporário sobra");
    }

    @Test
    void falhaNoMeioDaPromocaoNaoPublicaENaoDeixaTemporario() throws Exception {
        PipelineException e = assertThrows(PipelineException.class, () -> Pipeline.run(
                FIX.resolve("contrato-valido.csv"), Files.readAllBytes(FIX.resolve("contrato.properties")),
                dataDir, "local[2]", RELOGIO, out, temp -> {
                    assertTrue(Files.isDirectory(temp), "o Gold deve estar no temporário antes de promover");
                    throw new IOException("falha simulada");
                }));

        assertTrue(e.getMessage().contains("promo"), e.getMessage());
        assertTrue(e.getCause() instanceof IOException && e.getCause().getMessage().equals("falha simulada"),
                "a causa original deve ser preservada");
        assertEquals(List.of(), entradasDeGold());
    }

    // --- Achado 1: temporário exclusivo, reserva por run_id, destino existente ---

    private String runIdEsperado() throws Exception {
        return "20261206T153000Z_" + hash8DaConfig();
    }

    @Test
    void temporarioPreExistenteDeOutraExecucaoEPreservado() throws Exception {
        Path alheio = Files.createDirectories(dataDir.resolve("gold").resolve(".tmp-" + runIdEsperado()));
        Path marca = Files.writeString(alheio.resolve("outra.txt"), "da outra execução");

        assertEquals(0, executar(FIX.resolve("contrato-valido.csv")), erro());

        assertEquals("da outra execução", Files.readString(marca), "temporário alheio foi apagado ou alterado");
        assertTrue(Files.isDirectory(dataDir.resolve("gold").resolve(runIdEsperado())));
    }

    @Test
    void reservaExistenteImpedeAExecucaoEFicaIntacta() throws Exception {
        Path reserva = Files.createDirectories(dataDir.resolve("gold").resolve(".reserva-" + runIdEsperado()));

        assertNotEquals(0, executar(FIX.resolve("contrato-valido.csv")));

        assertTrue(erro().contains(runIdEsperado()) && erro().contains("em andamento"), erro());
        assertTrue(erro().contains(reserva.toString()), "a mensagem deve mostrar o caminho efetivo: " + erro());
        assertTrue(erro().contains("só depois de confirmar que nenhuma execução"), erro());
        assertTrue(Files.isDirectory(reserva), "a reserva de outra execução não pode ser removida");
        assertFalse(Files.exists(dataDir.resolve("gold").resolve(runIdEsperado())));
    }

    @Test
    void destinoVazioPreExistenteNaoESubstituido() throws Exception {
        Path destino = Files.createDirectories(dataDir.resolve("gold").resolve(runIdEsperado()));

        assertNotEquals(0, executar(FIX.resolve("contrato-valido.csv")));

        assertTrue(erro().contains("já existe"), erro());
        try (Stream<Path> s = Files.list(destino)) {
            assertEquals(0, s.count(), "o destino pré-existente foi substituído");
        }
        assertEquals(List.of(destino), entradasDeGold(), "nenhuma reserva ou temporário pode sobrar");
    }

    // --- Achado 2: sintaxe do cabeçalho ---

    @Test
    void cabecalhoComAspaNaoFechadaEncerraComDiagnosticoESemGold() throws Exception {
        Path ruim = dataDir.resolve("aspa.csv");
        Files.writeString(ruim, "id_participante,\"nota_cn,nota_ch,nota_lc,nota_mt,nota_redacao,treineiro\nP1,1,2,3,4,5,0\n");

        assertNotEquals(0, executar(ruim));

        assertTrue(erro().contains("aspas"), erro());
        assertEquals(List.of(), entradasDeGold());
    }

    @Test
    void validadorAceitaBomCrlfEAspasERejeitaCabecalhoEmVariasLinhas() throws Exception {
        ColumnMapping cfg = ColumnMapping.carregar(Files.readAllBytes(FIX.resolve("contrato.properties")));
        String cab = "id,nota_cn,nota_ch,nota_lc,nota_mt,nota_redacao,treineiro";
        Path bomCrlf = Files.writeString(dataDir.resolve("bom.csv"), "\uFEFF" + cab + "\r\nP1,1,2,3,4,5,0\r\n");
        ContractValidator.validar(bomCrlf, cfg);
        Path entreAspas = Files.writeString(dataDir.resolve("q.csv"), "\"id\",\"nota_cn\"" + cab.substring(10) + "\n");
        ContractValidator.validar(entreAspas, cfg);
        Path solta = Files.writeString(dataDir.resolve("solta.csv"), "id,\"nota_cn\ncontinua\",nota_ch\n");
        assertTrue(assertThrows(PipelineException.class, () -> ContractValidator.validar(solta, cfg))
                .getMessage().contains("aspas"));
    }

    // --- Achado 3: Spark encerrado antes de promover; falha de limpeza preserva a causa ---

    @Test
    void sparkEEncerradoAntesDePromover() throws Exception {
        Pipeline.run(FIX.resolve("contrato-valido.csv"), Files.readAllBytes(FIX.resolve("contrato.properties")),
                dataDir, "local[2]", RELOGIO, out, temp -> {
                    assertTrue(SparkSession.getDefaultSession().isEmpty(), "Spark ainda ativo na promoção");
                    assertTrue(SparkSession.getActiveSession().isEmpty(), "Spark ainda ativo na promoção");
                });
        assertTrue(Files.isDirectory(dataDir.resolve("gold").resolve(runIdEsperado())));
    }

    @Test
    void falhaDeLimpezaNaoDescartaACausaOriginal() throws Exception {
        Assumptions.assumeFalse("root".equals(System.getProperty("user.name")), "root ignora permissões");
        try {
            PipelineException e = assertThrows(PipelineException.class, () -> Pipeline.run(
                    FIX.resolve("contrato-valido.csv"), Files.readAllBytes(FIX.resolve("contrato.properties")),
                    dataDir, "local[2]", RELOGIO, out, temp -> {
                        Path bloqueado = Files.createDirectory(temp.resolve("bloqueado"));
                        Files.writeString(bloqueado.resolve("a.txt"), "x");
                        bloqueado.toFile().setWritable(false);
                        throw new IOException("falha simulada");
                    }));

            assertTrue(e.getCause() instanceof IOException && "falha simulada".equals(e.getCause().getMessage()),
                    "causa original perdida: " + e.getCause());
            assertTrue(e.getSuppressed().length >= 1, "falha de limpeza foi descartada");
        } finally {
            try (Stream<Path> s = Files.walk(dataDir)) {
                s.filter(Files::isDirectory).forEach(d -> d.toFile().setWritable(true));
            }
        }
    }

    // --- Achado 5: metadados ---

    @Test
    void metadadosTemVersaoDaAplicacaoMasterEfetivoEExplicamOFim() throws Exception {
        assertEquals(0, executar(FIX.resolve("contrato-valido.csv")), erro());
        String meta = Files.readString(dataDir.resolve("gold").resolve(runIdEsperado()).resolve("metadados.json"));
        Properties build = new Properties();
        try (InputStream in = RunMetadata.class.getResourceAsStream("/edudata-build.properties")) {
            build.load(in);
        }
        String versao = build.getProperty("aplicacao");
        assertFalse(versao.contains("${"), "recurso não filtrado pelo Maven: " + versao);
        assertTrue(meta.contains("\"aplicacao\" : \"" + versao + "\""), meta);
        assertTrue(meta.contains("\"master\" : \"local[2]\""), meta);
        assertTrue(meta.contains("\"fim_mede\""), meta);
        assertTrue(meta.contains("\"promocao\""), meta);
    }

    @Test
    void runIdJaExistenteFalhaSemSobrescrever() throws Exception {
        assertEquals(0, executar(FIX.resolve("contrato-valido.csv")), erro());
        String runId = runIdLogado();
        Path meta = dataDir.resolve("gold").resolve(runId).resolve("metadados.json");
        byte[] antes = Files.readAllBytes(meta);
        bufOut.reset();

        assertNotEquals(0, executar(FIX.resolve("contrato-valido.csv")));
        assertTrue(erro().contains(runId) && erro().contains("já existe"), erro());
        assertArrayEquals(antes, Files.readAllBytes(meta), "o Gold anterior não pode ser alterado");
        assertEquals(List.of(dataDir.resolve("gold").resolve(runId)), entradasDeGold());
    }

    // --- 2ª rodada, achado 1: aspa sem fechamento no fim do arquivo ---

    @Test
    void aspaSemFechamentoNoFimDoArquivoSemQuebraDeLinhaEncerraSemGold() throws Exception {
        Path ruim = dataDir.resolve("aspa-eof.csv");
        Files.writeString(ruim, "id_participante,nota_cn,nota_ch,nota_lc,nota_mt,nota_redacao,\"treineiro");

        assertNotEquals(0, executar(ruim));

        assertTrue(erro().contains("aspas"), erro());
        assertEquals(List.of(), entradasDeGold());
    }

    @Test
    void cabecalhoValidoSemQuebraDeLinhaFinalEAceito() throws Exception {
        ColumnMapping cfg = ColumnMapping.carregar(Files.readAllBytes(FIX.resolve("contrato.properties")));
        Path ok = Files.writeString(dataDir.resolve("sem-lf.csv"),
                "id,nota_cn,nota_ch,nota_lc,nota_mt,nota_redacao,\"treineiro\"");
        ContractValidator.validar(ok, cfg);
    }

    // --- 2ª rodada, achado 2: o contrato lê só o cabeçalho ---

    @Test
    void byteInvalidoSoNaLinhaDeDadosNaoEFalhaDeContrato() throws Exception {
        ColumnMapping cfg = ColumnMapping.carregar(Files.readAllBytes(FIX.resolve("contrato.properties")));
        Path arq = dataDir.resolve("byte-linha2.csv");
        byte[] cab = "id,nota_cn,nota_ch,nota_lc,nota_mt,nota_redacao,treineiro\n".getBytes(StandardCharsets.UTF_8);
        byte[] dados = {'P', '1', ',', (byte) 0xFF, ',', '2', '\n'};
        byte[] tudo = new byte[cab.length + dados.length];
        System.arraycopy(cab, 0, tudo, 0, cab.length);
        System.arraycopy(dados, 0, tudo, cab.length, dados.length);
        Files.write(arq, tudo);

        ContractValidator.validar(arq, cfg); // erro de linha é assunto do T-006, não do contrato
    }

    // --- 2ª rodada, achado 3: código de saída 3 = Gold publicado com falha de limpeza ---

    @Test
    void falhaDeLimpezaDaReservaDepoisDePublicarTemCodigoDeSaida3() throws Exception {
        String runId = runIdEsperado();
        int codigo = Pipeline.execute(new String[] {
                "--input", FIX.resolve("contrato-valido.csv").toString(),
                "--config", FIX.resolve("contrato.properties").toString(),
                "--data-dir", dataDir.toString(),
                "--master", "local[2]"}, out, err, RELOGIO,
                // torna a reserva não vazia: o deleteIfExists depois do rename falha
                temp -> Files.writeString(Files.createDirectories(temp.getParent().resolve(".reserva-" + runId))
                        .resolve("trava.txt"), "x"));

        assertEquals(3, codigo, erro());
        Path destino = dataDir.resolve("gold").resolve(runId);
        assertTrue(Files.isRegularFile(destino.resolve("metadados.json")), "o Gold foi publicado e deve permanecer");
        assertTrue(erro().contains(destino.toString()) && erro().contains("PUBLICADO"), erro());
        assertTrue(erro().contains("FALHA DE LIMPEZA"), "a falha de limpeza deve ser informada à parte: " + erro());
    }

    // --- Revisão do T-006: o limite de 1 MiB vale para os bytes do cabeçalho, sem o terminador ---

    private static final String CABECALHO = "id,nota_cn,nota_ch,nota_lc,nota_mt,nota_redacao,treineiro,";

    private Path cabecalhoDe(int bytes, String terminador) throws IOException {
        String cab = CABECALHO + "x".repeat(bytes - CABECALHO.length());
        return Files.writeString(dataDir.resolve("cab-" + bytes + terminador.length() + ".csv"), cab + terminador);
    }

    @Test
    void cabecalhoTruncadoPeloLimiteNaoEAceitoNemPublicaGold() throws Exception {
        Path ruim = Files.writeString(dataDir.resolve("longo.csv"),
                CABECALHO + "x".repeat(1 << 20) + ",\"sem fechamento\n");

        assertEquals(2, executar(ruim), erro());

        assertTrue(erro().contains("cabeçalho acima do limite"), erro());
        assertEquals(List.of(), entradasDeGold());
    }

    @Test
    void cabecalhoNaFronteiraDoLimiteComLfECrlf() throws Exception {
        ColumnMapping cfg = ColumnMapping.carregar(Files.readAllBytes(FIX.resolve("contrato.properties")));
        for (String fim : List.of("\n", "\r\n", "")) {
            ContractValidator.validar(cabecalhoDe(1 << 20, fim), cfg);
            Path acima = cabecalhoDe((1 << 20) + 1, fim);
            PipelineException e = assertThrows(PipelineException.class, () -> ContractValidator.validar(acima, cfg),
                    "terminador de " + fim.length() + " bytes");
            assertTrue(e.getMessage().contains("acima do limite"), e.getMessage());
        }
    }
}
