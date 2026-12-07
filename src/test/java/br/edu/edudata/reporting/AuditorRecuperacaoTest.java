package br.edu.edudata.reporting;

import static br.edu.edudata.reporting.Supressao.Celula.contagem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.edudata.reporting.Supressao.Celula;
import br.edu.edudata.reporting.Supressao.Publicada;
import br.edu.edudata.reporting.Supressao.Soma;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Só tabelas sintéticas. */
class AuditorRecuperacaoTest {

    /** Células publicadas com valor 1, exceto as {@code ocultas}: o auditor só olha o que está suprimido. */
    private static List<Publicada> mascara(String ids, String... ocultas) {
        List<String> suprimidas = List.of(ocultas);
        return Arrays.stream(ids.split(" ")).map(id -> new Publicada(id, suprimidas.contains(id) ? null : 1L)).toList();
    }

    private record Tabela(List<Celula> celulas, List<Soma> somas) {}

    /** Matriz com totais de linha (L1..), de coluna (A..) e as somas de todas as margens, inclusive o total geral. */
    private static Tabela comMargens(long[][] n) {
        int linhas = n.length;
        int colunas = n[0].length;
        List<Celula> celulas = new ArrayList<>();
        List<Soma> somas = new ArrayList<>();
        List<String> totaisDeLinha = new ArrayList<>();
        List<String> totaisDeColuna = new ArrayList<>();
        long[] porColuna = new long[colunas];
        long geral = 0;
        for (int i = 0; i < linhas; i++) {
            String linha = "L" + (i + 1);
            List<String> parcelas = new ArrayList<>();
            long total = 0;
            for (int j = 0; j < colunas; j++) {
                String id = linha + (char) ('A' + j);
                celulas.add(contagem(id, n[i][j]));
                parcelas.add(id);
                total += n[i][j];
                porColuna[j] += n[i][j];
            }
            celulas.add(contagem(linha, total));
            somas.add(new Soma(linha, parcelas));
            totaisDeLinha.add(linha);
            geral += total;
        }
        for (int j = 0; j < colunas; j++) {
            String coluna = String.valueOf((char) ('A' + j));
            celulas.add(contagem(coluna, porColuna[j]));
            List<String> parcelas = new ArrayList<>();
            for (int i = 0; i < linhas; i++) {
                parcelas.add("L" + (i + 1) + coluna);
            }
            somas.add(new Soma(coluna, parcelas));
            totaisDeColuna.add(coluna);
        }
        celulas.add(contagem("geral", geral));
        somas.add(new Soma("geral", totaisDeLinha));
        somas.add(new Soma("geral", totaisDeColuna));
        return new Tabela(celulas, somas);
    }

    /** Contraexemplo do T-007: cada soma cumpre a regra local e mesmo assim L2C (22) sai por combinação. */
    private static final long[][] CONTRAEXEMPLO = {
        {374, 507, 341, 19}, {5, 198, 22, 37}, {365, 309, 26, 0}, {204, 76, 76, 342}};

    @Test
    void contraexemploDoT007TemL2CRecuperavel() {
        Tabela t = comMargens(CONTRAEXEMPLO);
        List<Publicada> publicadas = Supressao.aplicar(t.celulas(), t.somas()).celulas();
        // o padrão do ticket; se a supressão mudar, o teste quebra em vez de deixar de exercitar o auditor
        assertEquals(List.of("L1C", "L1D", "L2A", "L2B", "L2C", "L2", "L3C", "L3D", "L4A", "L4B", "L4", "C", "D"),
                publicadas.stream().filter(p -> p.valor() == null).map(Publicada::id).toList());
        assertEquals(List.of("L2C"), AuditorRecuperacao.recuperaveis(publicadas, t.somas()));
        List<Soma> invertidas = new ArrayList<>(t.somas());
        Collections.reverse(invertidas);
        assertEquals(List.of("L2C"), AuditorRecuperacao.recuperaveis(publicadas, invertidas));
    }

    @Test
    void assercoesDeDivulgacaoFalhamNoContraexemplo() {
        Tabela t = comMargens(CONTRAEXEMPLO);
        List<Publicada> publicadas = Supressao.aplicar(t.celulas(), t.somas()).celulas();
        AssertionError erro = assertThrows(AssertionError.class,
                () -> AssercoesDivulgacao.conferir(t.celulas(), t.somas(), publicadas));
        assertTrue(erro.getMessage().contains("L2C"), erro.getMessage());
    }

    @Test
    void recuperavelSoAcimaDe30NaoReprovaAsAssercoes() {
        // L3D (34) sai pela combinação, mas nenhuma suprimida com menos de 30 sai
        Tabela t = comMargens(new long[][] {
            {22, 440, 266, 125}, {17, 413, 279, 122}, {108, 171, 250, 34}, {70, 10, 18, 266}});
        List<Publicada> publicadas = Supressao.aplicar(t.celulas(), t.somas()).celulas();
        assertEquals(List.of("L1A", "L1D", "L2A", "L2D", "L3B", "L3C", "L3D", "L3", "L4B", "L4C", "L4", "A", "D"),
                publicadas.stream().filter(p -> p.valor() == null).map(Publicada::id).toList());
        assertEquals(List.of("L3D"), AuditorRecuperacao.recuperaveis(publicadas, t.somas()));
        AssercoesDivulgacao.conferir(t.celulas(), t.somas(), publicadas);
    }

    @Test
    void retanguloSuprimidoComTodasAsMargensESeguro() {
        Tabela t = comMargens(new long[][] {{10, 40, 100}, {50, 20, 100}, {100, 100, 100}});
        List<Publicada> publicadas = mascara(
                t.celulas().stream().map(Celula::id).reduce((a, b) -> a + " " + b).orElseThrow(),
                "L1A", "L1B", "L2A", "L2B");
        assertEquals(List.of(), AuditorRecuperacao.recuperaveis(publicadas, t.somas()));
    }

    @Test
    void umaIncognitaNumaSomaERecuperavel() {
        assertEquals(List.of("a"),
                AuditorRecuperacao.recuperaveis(mascara("a b t", "a"), List.of(Soma.de("t", "a", "b"))));
    }

    @Test
    void subtotalComParcelasPublicadasEntregaOGrupoPequeno() {
        // o vazamento que a decisão A fechou: sub = uf1 + uf2 e, com ele, peq
        List<Soma> somas = List.of(Soma.de("sub", "uf1", "uf2"), Soma.de("nac", "sub", "peq", "r2"));
        assertEquals(List.of("sub", "peq"),
                AuditorRecuperacao.recuperaveis(mascara("uf1 uf2 sub peq r2 nac", "sub", "peq"), somas));
    }

    /** Limite conhecido: duas parcelas com soma 0 são deduzidas por não negatividade, que o auditor não usa. */
    @Test
    void naoDetectaDeducaoPorLimite() {
        assertEquals(List.of(),
                AuditorRecuperacao.recuperaveis(mascara("a b c t", "a", "b"), List.of(Soma.de("t", "a", "b", "c"))));
    }

    /** Duas somas de uma incógnita cada: "a" (29) e "c" (30) são recuperáveis. */
    private static final List<Celula> FRONTEIRA = List.of(contagem("a", 29), contagem("b", 40), contagem("t", 69),
            contagem("c", 30), contagem("d", 40), contagem("u", 70));
    private static final List<Soma> SOMAS_FRONTEIRA = List.of(Soma.de("t", "a", "b"), Soma.de("u", "c", "d"));

    @Test
    void pequenasRecuperaveisDevolveSoIdsAbaixoDe30() {
        List<Publicada> publicadas = mascara("a b t c d u", "a", "c");
        assertEquals(List.of("a", "c"), AuditorRecuperacao.recuperaveis(publicadas, SOMAS_FRONTEIRA));
        assertEquals(List.of("a"),
                AuditorRecuperacao.pequenasRecuperaveis(FRONTEIRA, publicadas, SOMAS_FRONTEIRA));
    }

    @Test
    void pequenasRecuperaveisAceitaOutroLimiar() {
        List<Publicada> publicadas = mascara("a b t c d u", "a", "c");
        assertEquals(List.of("a", "c"),
                AuditorRecuperacao.pequenasRecuperaveis(FRONTEIRA, publicadas, SOMAS_FRONTEIRA, 31));
        assertEquals(List.of(),
                AuditorRecuperacao.pequenasRecuperaveis(FRONTEIRA, publicadas, SOMAS_FRONTEIRA, 29));
    }

    /** Sem a contagem não dá para saber o tamanho: falha em vez de liberar a publicação. */
    @Test
    void pequenasRecuperaveisRecusaCelulaSemContagem() {
        List<Publicada> publicadas = mascara("a b t c d u", "a", "c");
        List<Celula> semA = FRONTEIRA.subList(1, FRONTEIRA.size());
        assertThrows(IllegalArgumentException.class,
                () -> AuditorRecuperacao.pequenasRecuperaveis(semA, publicadas, SOMAS_FRONTEIRA));
    }

    /** Achado 3: o segundo "a" (30) sobrescrevia o primeiro (29) e liberava a publicação. */
    @Test
    void contagemComIdRepetidoERecusada() {
        List<Publicada> publicadas = mascara("a b t", "a");
        List<Soma> somas = List.of(Soma.de("t", "a", "b"));
        List<Celula> repetidas =
                List.of(contagem("a", 29), contagem("b", 40), contagem("t", 69), contagem("a", 30));
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> AuditorRecuperacao.pequenasRecuperaveis(repetidas, publicadas, somas));
        assertEquals("célula repetida: a", erro.getMessage());
    }

    @Test
    void publicadaComIdRepetidoERecusada() {
        List<Publicada> publicadas = List.of(new Publicada("a", null), new Publicada("b", 40L),
                new Publicada("t", 69L), new Publicada("a", 29L));
        assertThrows(IllegalArgumentException.class,
                () -> AuditorRecuperacao.recuperaveis(publicadas, List.of(Soma.de("t", "a", "b"))));
    }

    /** Id repetido dentro da soma muda o coeficiente (o total entre as parcelas até se cancela). */
    @Test
    void somaComIdRepetidoERecusada() {
        List<Publicada> publicadas = mascara("a t", "a", "t");
        for (Soma ruim : List.of(Soma.de("t", "a", "a"), Soma.de("t", "t", "a"))) {
            assertThrows(IllegalArgumentException.class,
                    () -> AuditorRecuperacao.recuperaveis(publicadas, List.of(ruim)));
        }
    }

    /** Limite reproduzido na revisão: x + y + z + w = 30 e z + w = 30 dão x = y = 0 por não negatividade. */
    @Test
    void naoDetectaDoisZerosPorCombinacaoDeSomas() {
        List<Celula> celulas = List.of(contagem("x", 0), contagem("y", 0), contagem("z", 10), contagem("w", 20),
                contagem("e", 40), contagem("f", 50), contagem("t1", 120),
                contagem("g", 60), contagem("h", 70), contagem("t2", 160));
        List<Soma> somas = List.of(Soma.de("t1", "x", "y", "z", "w", "e", "f"), Soma.de("t2", "z", "w", "g", "h"));
        List<Publicada> publicadas = Supressao.aplicar(celulas, somas).celulas();
        assertEquals(List.of("x", "y", "z", "w"),
                publicadas.stream().filter(p -> p.valor() == null).map(Publicada::id).toList());
        assertEquals(List.of(), AuditorRecuperacao.recuperaveis(publicadas, somas));
    }

    @Test
    void somaComCelulaDesconhecidaERecusada() {
        List<Soma> somas = List.of(Soma.de("t", "a", "naoExiste"));
        assertThrows(IllegalArgumentException.class,
                () -> AuditorRecuperacao.recuperaveis(mascara("a t", "a"), somas));
    }
}
