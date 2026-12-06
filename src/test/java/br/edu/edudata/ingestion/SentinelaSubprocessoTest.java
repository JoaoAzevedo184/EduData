package br.edu.edudata.ingestion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * F1-08 / TX-04: cada fixture roda em subprocesso próprio (JVM nova, heap pequena, diretório próprio), com stdout e
 * stderr capturados desde o lançamento, inclusive o que o Spark/Log4j escrevem. Um controle positivo prova que o
 * detector enxerga um valor registrado via Log4j. Os subprocessos rodam um de cada vez (RAM apertada).
 */
class SentinelaSubprocessoTest {

    private static final Path FIX = Paths.get("src", "test", "resources", "fixtures").toAbsolutePath();
    private static final String SENTINELA = "SENTINELA-7f3a9c";

    @TempDir
    Path base;

    private record Execucao(int codigo, Path dir, String stdout, String stderr) {
        boolean encontra(String valor) throws IOException {
            if (stdout.contains(valor) || stderr.contains(valor)) {
                return true;
            }
            try (Stream<Path> s = Files.walk(dir)) {
                for (Path p : s.filter(Files::isRegularFile).toList()) {
                    if (new String(Files.readAllBytes(p), StandardCharsets.ISO_8859_1).contains(valor)) {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    private Execucao lancar(String nome, String classePrincipal, String... args) throws Exception {
        Path dir = Files.createDirectory(base.resolve(nome));
        Path out = dir.resolve("..stdout.txt");
        Path err = dir.resolve("..stderr.txt");
        List<String> cmd = new ArrayList<>(List.of(
                Paths.get(System.getProperty("java.home"), "bin", "java").toString(),
                "-Xmx512m", "-cp", System.getProperty("java.class.path"), classePrincipal));
        cmd.addAll(List.of(args));
        ProcessBuilder pb = new ProcessBuilder(cmd).redirectOutput(out.toFile()).redirectError(err.toFile());
        pb.environment().keySet().removeIf(k -> k.startsWith("SPARK_"));
        Process p = pb.start();
        if (!p.waitFor(240, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            fail("subprocesso excedeu o tempo: " + nome);
        }
        return new Execucao(p.exitValue(), dir, Files.readString(out, StandardCharsets.ISO_8859_1),
                Files.readString(err, StandardCharsets.ISO_8859_1));
    }

    private Execucao pipeline(String nome, String fixture) throws Exception {
        return lancar(nome, Pipeline.class.getName(),
                "--input", FIX.resolve(fixture).toString(),
                "--config", FIX.resolve("contrato.properties").toString(),
                "--data-dir", base.resolve(nome).resolve("data").toString(),
                "--master", "local[2]");
    }

    @Test
    void controlePositivoODetectorEnxergaValorRegistradoViaLog4j() throws Exception {
        Execucao e = lancar("controle", SentinelaControle.class.getName(), SENTINELA);
        assertEquals(0, e.codigo(), e.stderr());
        assertTrue(e.encontra(SENTINELA), "o detector não achou o sentinela registrado via Log4j");
    }

    @Test
    void fixtureValidaNaoVazaOSentinelaEmSubprocesso() throws Exception {
        Execucao e = pipeline("valida", "contrato-valido.csv");
        assertEquals(0, e.codigo(), e.stderr());
        assertTrue(e.stdout().contains("run_id="), e.stdout());
        assertFalse(e.encontra(SENTINELA), "valor de linha vazou para log/saída/artefatos");
    }

    @Test
    void fixtureComColunaAusenteFalhaComDiagnosticoSemVazarOSentinela() throws Exception {
        Execucao e = pipeline("ausente", "contrato-coluna-ausente.csv");
        assertEquals(2, e.codigo(), e.stderr());
        assertTrue(e.stderr().contains("nota_mt"), e.stderr());
        assertFalse(e.encontra(SENTINELA), "valor de linha vazou para log/saída/artefatos");
        Path gold = e.dir().resolve("data").resolve("gold");
        if (Files.isDirectory(gold)) {
            try (Stream<Path> s = Files.list(gold)) {
                assertEquals(0, s.count(), "falha de contrato não pode deixar nada em gold");
            }
        }
    }
}
