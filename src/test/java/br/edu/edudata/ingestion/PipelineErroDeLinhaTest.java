package br.edu.edudata.ingestion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** T-006: erro recuperável de linha, balanço físico e limite de 1%. Só fixtures sintéticas. */
class PipelineErroDeLinhaTest {

    private static final Path FIX = Paths.get("src", "test", "resources", "fixtures").toAbsolutePath();
    private static final Clock RELOGIO = Clock.fixed(Instant.parse("2026-12-06T15:30:00Z"), ZoneOffset.UTC);
    private static final String CABECALHO = "id_participante,nota_cn,nota_ch,nota_lc,nota_mt,nota_redacao,treineiro";
    private static final String BOA = "P,500.5,510.0,520.0,530.0,600,0";
    private static final String COLUNAS_BALANCO = "lidos,aceitos,rejeitados_erro_linha,"
            + "rejeitados_encoding_invalido,rejeitados_campos_incorretos,rejeitados_tipo_invalido,leitura_executada\n";

    @TempDir
    Path dataDir;

    private final ByteArrayOutputStream bufOut = new ByteArrayOutputStream();
    private final ByteArrayOutputStream bufErr = new ByteArrayOutputStream();

    private int executar(Path entrada) {
        return Pipeline.execute(new String[] {
                "--input", entrada.toString(),
                "--config", FIX.resolve("contrato.properties").toString(),
                "--data-dir", dataDir.toString(),
                "--master", "local[2]"},
                new PrintStream(bufOut, true, StandardCharsets.UTF_8),
                new PrintStream(bufErr, true, StandardCharsets.UTF_8), RELOGIO);
    }

    private String saida() {
        return bufOut.toString(StandardCharsets.UTF_8);
    }

    private String erro() {
        return bufErr.toString(StandardCharsets.UTF_8);
    }

    private List<String> rejeicoesLogadas() {
        return saida().lines().filter(l -> l.startsWith("linha=")).toList();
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

    private Path goldPromovido() throws IOException {
        List<Path> g = entradasDeGold();
        assertEquals(1, g.size(), "esperado só o Gold promovido: " + g);
        return g.get(0);
    }

    private String balancoCsv() throws IOException {
        return Files.readString(goldPromovido().resolve("balanco_fisico.csv"));
    }

    private static byte[] bytes(String texto) {
        return texto.getBytes(StandardCharsets.UTF_8);
    }

    /** Linha com um byte 0xFF (inválido em UTF-8) entre o prefixo e o sufixo. */
    private static byte[] comByteInvalido(String antes, String depois) {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.writeBytes(bytes(antes));
        b.write(0xFF);
        b.writeBytes(bytes(depois));
        return b.toByteArray();
    }

    /** Cabeçalho + {@code dados} linhas boas; as posições (linha física) em {@code ruins} são substituídas. */
    private Path arquivo(String nome, int dados, java.util.Map<Integer, byte[]> ruins) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.writeBytes(bytes(CABECALHO + "\n"));
        for (int linha = 2; linha <= dados + 1; linha++) {
            b.writeBytes(ruins.getOrDefault(linha, bytes(BOA)));
            b.write('\n');
        }
        return Files.write(dataDir.resolve(nome), b.toByteArray());
    }

    @Test
    void linhaMalformadaERejeitadaComMotivoEAExecucaoContinua() throws Exception {
        assertEquals(0, executar(FIX.resolve("linha-malformada.csv")), erro());

        assertEquals(List.of("linha=38 motivo=CAMPOS_INCORRETOS"), rejeicoesLogadas(), saida());
        assertEquals(COLUNAS_BALANCO + "100,99,1,0,1,0,true\n", balancoCsv());
        String meta = Files.readString(goldPromovido().resolve("metadados.json"));
        assertTrue(meta.contains("\"balanco_fisico\"") && meta.contains("\"rejeitados_erro_linha\" : 1"), meta);
    }

    @Test
    void balancoFechaComContagensExatasPorMotivoEUmMotivoPorLinha() throws Exception {
        var ruins = new java.util.HashMap<Integer, byte[]>();
        ruins.put(3, bytes("P,500.5,510.0,520.0,530.0,600"));            // campo a menos
        ruins.put(4, bytes(""));                                         // linha em branco
        ruins.put(5, bytes("P,abc,510.0,520.0,530.0,600,0"));            // tipo
        ruins.put(6, bytes("P,NaN,510.0,520.0,530.0,600,0"));            // NaN não é nota
        ruins.put(7, comByteInvalido("P", ",abc,510.0"));                // encoding + campos + tipo: só encoding
        ruins.put(8, bytes("P,abc,510.0"));                              // campos + tipo: só campos
        // Aceitas: nota vazia, nota fora da faixa e TREINEIRO não numérico (não é nota nem presença).
        ruins.put(9, bytes("P,,,,,,0"));
        ruins.put(10, bytes("P,-1,99999,520.0,530.0,600,sim"));

        assertEquals(0, executar(arquivo("motivos.csv", 600, ruins)), erro()); // 6 em 600 = 1% exato

        assertEquals(List.of("linha=3 motivo=CAMPOS_INCORRETOS", "linha=4 motivo=CAMPOS_INCORRETOS",
                "linha=5 motivo=TIPO_INVALIDO", "linha=6 motivo=TIPO_INVALIDO",
                "linha=7 motivo=ENCODING_INVALIDO", "linha=8 motivo=CAMPOS_INCORRETOS"), rejeicoesLogadas(), saida());
        assertEquals(COLUNAS_BALANCO + "600,594,6,1,3,2,true\n", balancoCsv());

        SparkSession spark = SparkSession.builder().master("local[2]").appName("leitura-do-teste")
                .config("spark.ui.enabled", "false")
                .config("spark.local.dir", dataDir.resolve("tmp-teste").toString()).getOrCreate();
        try {
            Row r = spark.read().parquet(goldPromovido().resolve("balanco_fisico").toString()).first();
            assertEquals(600L, (long) r.getAs("lidos"));
            assertEquals(594L, (long) r.getAs("aceitos"));
            assertEquals(6L, (long) r.getAs("rejeitados_erro_linha"));
        } finally {
            spark.stop();
        }
    }

    @Test
    void doisPorCentoDeRejeitadasEFalhaDeContratoSemGold() throws Exception {
        Path arq = arquivo("dois.csv", 100, java.util.Map.of(10, bytes("curta"), 20, bytes("P,x,1,1,1,1,0")));

        assertEquals(2, executar(arq), erro());

        assertTrue(erro().contains("mais de 1%") && erro().contains("2 de 100"), erro());
        assertEquals(List.of(), entradasDeGold(), "falha de contrato não deixa Gold, temporário nem reserva");
        assertEquals(List.of("linha=10 motivo=CAMPOS_INCORRETOS", "linha=20 motivo=TIPO_INVALIDO"),
                rejeicoesLogadas(), saida());
        assertTrue(saida().contains("balanco_fisico lidos=100 aceitos=98 rejeitados_erro_linha=2"), saida());
    }

    @Test
    void logoAcimaDoLimiteUmaEmNoventaENoveFalha() throws Exception {
        assertEquals(2, executar(arquivo("99.csv", 99, java.util.Map.of(50, bytes("curta")))), erro());
        assertEquals(List.of(), entradasDeGold());
    }

    @Test
    void byteInvalidoEmLinhaDeDadosEErroDeLinhaRegistrado() throws Exception {
        // O byte fica na coluna sem tipo: o leitor CSV do Spark aceitaria a linha com U+FFFD.
        Path arq = arquivo("byte.csv", 100, java.util.Map.of(42, comByteInvalido("P", ",500.5,510.0,520.0,530.0,600,0")));

        assertEquals(0, executar(arq), erro());

        assertEquals(List.of("linha=42 motivo=ENCODING_INVALIDO"), rejeicoesLogadas(), saida());
        assertEquals(COLUNAS_BALANCO + "100,99,1,1,0,0,true\n", balancoCsv());
    }

    @Test
    void crlfSemQuebraFinalEAspasContamCadaLinhaFisica() throws Exception {
        StringBuilder s = new StringBuilder(CABECALHO + "\r\n");
        for (int i = 0; i < 199; i++) {
            s.append("\"P,1\",500.5,510.0,520.0,530.0,600,0\r\n"); // separador entre aspas
        }
        s.append("P,\"500.5,510.0,520.0,530.0,600,0"); // linha 201: aspa sem fechamento, sem LF final
        Path arq = Files.writeString(dataDir.resolve("crlf.csv"), s.toString());

        assertEquals(0, executar(arq), erro());

        assertEquals(List.of("linha=201 motivo=CAMPOS_INCORRETOS"), rejeicoesLogadas(), saida());
        assertEquals(COLUNAS_BALANCO + "200,199,1,0,1,0,true\n", balancoCsv());
    }

    @Test
    void linhaMaiorQueOLimiteERejeitadaSemDerrubarAExecucao() throws Exception {
        byte[] enorme = bytes("x".repeat((1 << 20) + 10));
        assertEquals(0, executar(arquivo("enorme.csv", 100, java.util.Map.of(2, enorme))), erro());
        assertEquals(List.of("linha=2 motivo=CAMPOS_INCORRETOS"), rejeicoesLogadas());
        assertEquals(COLUNAS_BALANCO + "100,99,1,0,1,0,true\n", balancoCsv());
    }

    @Test
    void arquivoSoComCabecalhoFechaOBalancoComZero() throws Exception {
        assertEquals(0, executar(arquivo("so-cabecalho.csv", 0, java.util.Map.of())), erro());
        assertEquals(COLUNAS_BALANCO + "0,0,0,0,0,0,true\n", balancoCsv());
        assertEquals(List.of(), rejeicoesLogadas(), saida());
    }

    // --- Diagnóstico em data/runs/<run_id>/, em toda execução (decisão de 06/12/2026) ---

    private Path diagnostico(String sufixo) {
        String runId = saida().lines().filter(l -> l.startsWith("run_id=")).findFirst().orElseThrow().substring(7);
        return dataDir.resolve("runs").resolve(runId + sufixo);
    }

    private static String ler(Path arquivo) throws IOException {
        assertTrue(Files.isRegularFile(arquivo), "ausente: " + arquivo);
        return Files.readString(arquivo);
    }

    @Test
    void falhaPeloLimiteGravaBalancoEMetadadosForaDoGold() throws Exception {
        Path arq = arquivo("dois.csv", 100, java.util.Map.of(10, bytes("curta"), 20, bytes("P,x,1,1,1,1,0")));

        assertEquals(2, executar(arq), erro());

        assertEquals(List.of(), entradasDeGold());
        assertEquals(COLUNAS_BALANCO + "100,98,2,0,1,1,true\n", ler(diagnostico("").resolve("balanco_fisico.csv")));
        String meta = ler(diagnostico("").resolve("metadados.json"));
        assertTrue(meta.contains("\"resultado\" : \"falha\"") && meta.contains("\"etapa_falha\" : \"leitura\"")
                && meta.contains("mais de 1%") && meta.contains("\"rejeitados_erro_linha\" : 2"), meta);
    }

    @Test
    void sucessoTambemGravaODiagnostico() throws Exception {
        assertEquals(0, executar(FIX.resolve("linha-malformada.csv")), erro());

        assertEquals(balancoCsv(), ler(diagnostico("").resolve("balanco_fisico.csv")));
        String meta = ler(diagnostico("").resolve("metadados.json"));
        assertTrue(meta.contains("\"resultado\" : \"sucesso\"") && meta.contains("\"gold_publicado\" : true"), meta);
    }

    @Test
    void falhaDeContratoAntesDaLeituraRegistraBalancoZerado() throws Exception {
        assertEquals(2, executar(FIX.resolve("contrato-coluna-ausente.csv")), erro());

        assertEquals(COLUNAS_BALANCO + "0,0,0,0,0,0,false\n", ler(diagnostico("").resolve("balanco_fisico.csv")));
        String meta = ler(diagnostico("").resolve("metadados.json"));
        assertTrue(meta.contains("\"etapa_falha\" : \"contrato\"") && meta.contains("nota_mt"), meta);
    }

    @Test
    void execucaoComOMesmoRunIdNaoSobrescreveODiagnosticoAnterior() throws Exception {
        assertEquals(0, executar(FIX.resolve("contrato-valido.csv")), erro());
        String antes = ler(diagnostico("").resolve("metadados.json"));

        assertEquals(2, executar(FIX.resolve("contrato-valido.csv"))); // Gold do run_id já existe

        assertEquals(antes, ler(diagnostico("").resolve("metadados.json")));
        assertTrue(ler(diagnostico(".2").resolve("metadados.json")).contains("já existe"));
    }

    @Test
    void semPastaDeDiagnosticoAExecucaoFalhaSemPublicarGold() throws Exception {
        Files.writeString(dataDir.resolve("runs"), "não é um diretório");

        assertEquals(2, executar(FIX.resolve("contrato-valido.csv")), erro());

        assertTrue(erro().contains("diagnóstico"), erro());
        assertEquals(List.of(), entradasDeGold());
    }

    @Test
    void falhaAoGravarODiagnosticoDepoisDePublicarTemCodigoDeSaida3() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeFalse("root".equals(System.getProperty("user.name")));
        Path[] pasta = new Path[1];
        try {
            int codigo = Pipeline.execute(new String[] {
                    "--input", FIX.resolve("contrato-valido.csv").toString(),
                    "--config", FIX.resolve("contrato.properties").toString(),
                    "--data-dir", dataDir.toString(), "--master", "local[2]"},
                    new PrintStream(bufOut, true, StandardCharsets.UTF_8),
                    new PrintStream(bufErr, true, StandardCharsets.UTF_8), RELOGIO, temp -> {
                        pasta[0] = diagnostico("");
                        Files.createDirectories(pasta[0]);
                        pasta[0].toFile().setWritable(false);
                    });

            assertEquals(3, codigo, erro());
            assertTrue(erro().contains("PUBLICADO") && erro().contains("FALHA DE DIAGNÓSTICO: balanco_fisico.csv")
                    && erro().contains("FALHA DE DIAGNÓSTICO: metadados.json"), erro());
            goldPromovido();
        } finally {
            if (pasta[0] != null) {
                pasta[0].toFile().setWritable(true);
            }
        }
    }

    // --- Log de rejeições limitado a 100 linhas ---

    private Path todasRuins(int quantas) throws IOException {
        var ruins = new java.util.HashMap<Integer, byte[]>();
        for (int linha = 2; linha <= quantas + 1; linha++) {
            ruins.put(linha, bytes(linha % 2 == 0 ? "curta" : "P,x,1,1,1,1,0"));
        }
        return arquivo("ruins-" + quantas + ".csv", quantas, ruins);
    }

    @Test
    void logDeRejeicoesETruncadoEm100ComAvisoETotaisPorMotivo() throws Exception {
        assertEquals(2, executar(todasRuins(150)), erro());

        assertEquals(100, rejeicoesLogadas().size());
        assertEquals("linha=101 motivo=TIPO_INVALIDO", rejeicoesLogadas().get(99));
        assertEquals(1, saida().lines().filter(l -> l.startsWith("log de rejeições truncado: 100 de 150")).count(),
                saida());
        assertTrue(saida().contains("rejeitados_campos_incorretos=75 rejeitados_tipo_invalido=75"), saida());
        assertEquals(COLUNAS_BALANCO + "150,0,150,0,75,75,true\n", ler(diagnostico("").resolve("balanco_fisico.csv")));
    }

    @Test
    void comExatamente100RejeicoesNaoHaTruncamento() throws Exception {
        assertEquals(2, executar(todasRuins(100)), erro());

        assertEquals(100, rejeicoesLogadas().size());
        assertTrue(saida().lines().noneMatch(l -> l.contains("truncado")), saida());
    }

    // --- Revisão do T-006 ---

    /** 100 linhas de dados; a linha 2 tem exatamente {@code tamanho} bytes, sem contar o terminador. */
    private Path comRegistroDe(int tamanho, String fim) throws IOException {
        String resto = BOA.substring(1);
        StringBuilder s = new StringBuilder(CABECALHO).append(fim)
                .append("P".repeat(tamanho - resto.length())).append(resto).append(fim);
        for (int i = 0; i < 99; i++) {
            s.append(BOA).append(fim);
        }
        return Files.writeString(dataDir.resolve("fronteira.csv"), s.toString());
    }

    private void conferirFronteira(int tamanho, String fim, List<String> esperado) throws IOException {
        assertEquals(0, executar(comRegistroDe(tamanho, fim)), erro());
        assertEquals(esperado, rejeicoesLogadas(), saida());
    }

    @Test
    void registroDeExatamente1MiBEAceitoComLf() throws Exception {
        conferirFronteira(1 << 20, "\n", List.of());
    }

    @Test
    void registroDeExatamente1MiBEAceitoComCrlf() throws Exception {
        conferirFronteira(1 << 20, "\r\n", List.of());
    }

    @Test
    void registroDe1MiBMaisUmByteERejeitadoComLf() throws Exception {
        conferirFronteira((1 << 20) + 1, "\n", List.of("linha=2 motivo=CAMPOS_INCORRETOS"));
    }

    @Test
    void registroDe1MiBMaisUmByteERejeitadoComCrlf() throws Exception {
        conferirFronteira((1 << 20) + 1, "\r\n", List.of("linha=2 motivo=CAMPOS_INCORRETOS"));
    }

    // Falhas depois de publicar: cada uma aparece no stderr e no metadados.json do diagnóstico.

    private int publicarComFalhas(boolean noCsv, boolean naLimpeza) {
        return Pipeline.execute(new String[] {
                "--input", FIX.resolve("contrato-valido.csv").toString(),
                "--config", FIX.resolve("contrato.properties").toString(),
                "--data-dir", dataDir.toString(), "--master", "local[2]"},
                new PrintStream(bufOut, true, StandardCharsets.UTF_8),
                new PrintStream(bufErr, true, StandardCharsets.UTF_8), RELOGIO, temp -> {
                    if (noCsv) { // um diretório no lugar do CSV: só essa gravação falha
                        Files.createDirectory(diagnostico("").resolve("balanco_fisico.csv"));
                    }
                    if (naLimpeza) { // reserva não vazia: o deleteIfExists depois do rename falha
                        String runId = diagnostico("").getFileName().toString();
                        Files.writeString(temp.getParent().resolve(".reserva-" + runId).resolve("trava"), "x");
                    }
                });
    }

    private String metadadosComFalhaPosterior() throws IOException {
        String meta = ler(diagnostico("").resolve("metadados.json"));
        assertTrue(meta.contains("\"resultado\" : \"publicado_com_falha_posterior\"")
                && meta.contains("\"gold_publicado\" : true"), meta);
        return meta;
    }

    @Test
    void falhaSoNoCsvDoDiagnosticoNaoImpedeOsMetadados() throws Exception {
        assertEquals(3, publicarComFalhas(true, false), erro());

        String meta = metadadosComFalhaPosterior();
        assertTrue(meta.contains("diagnóstico: balanco_fisico.csv") && !meta.contains("limpeza:"), meta);
        assertTrue(erro().contains("FALHA DE DIAGNÓSTICO: balanco_fisico.csv") && !erro().contains("LIMPEZA"), erro());
    }

    @Test
    void falhaSoNaLimpezaApareceNosMetadados() throws Exception {
        assertEquals(3, publicarComFalhas(false, true), erro());

        String meta = metadadosComFalhaPosterior();
        assertTrue(meta.contains("limpeza: reserva") && !meta.contains("diagnóstico:"), meta);
        assertTrue(erro().contains("FALHA DE LIMPEZA: reserva") && !erro().contains("DIAGNÓSTICO"), erro());
        ler(diagnostico("").resolve("balanco_fisico.csv"));
    }

    @Test
    void falhasDeLimpezaEDeDiagnosticoSaoTodasListadas() throws Exception {
        assertEquals(3, publicarComFalhas(true, true), erro());

        String meta = metadadosComFalhaPosterior();
        assertTrue(meta.contains("limpeza: reserva") && meta.contains("diagnóstico: balanco_fisico.csv"), meta);
        assertTrue(erro().contains("FALHA DE LIMPEZA: reserva")
                && erro().contains("FALHA DE DIAGNÓSTICO: balanco_fisico.csv"), erro());
    }
}
