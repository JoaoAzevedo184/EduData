package br.edu.edudata.reporting;

import static br.edu.edudata.reporting.Supressao.Celula.contagem;
import static br.edu.edudata.reporting.Supressao.Celula.media;
import static br.edu.edudata.reporting.Supressao.Celula.proporcao;
import static br.edu.edudata.reporting.Supressao.Motivo.COMPLEMENTAR;
import static br.edu.edudata.reporting.Supressao.Motivo.GRUPO_PEQUENO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.edudata.reporting.Supressao.Celula;
import br.edu.edudata.reporting.Supressao.Publicada;
import br.edu.edudata.reporting.Supressao.Resultado;
import br.edu.edudata.reporting.Supressao.Soma;
import br.edu.edudata.reporting.Supressao.Tipo;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Só tabelas sintéticas. */
class SupressaoTest {

    private static List<String> suprimidas(Resultado r) {
        return r.celulas().stream().filter(p -> p.valor() == null).map(Publicada::id).toList();
    }

    private static Resultado aplicar(List<Celula> celulas, Soma... somas) {
        Resultado r = Supressao.aplicar(celulas, List.of(somas));
        AssercoesDivulgacao.conferir(celulas, List.of(somas), r.celulas());
        return r;
    }

    /** Parcelas p1..pn na ordem dada, seguidas do total "t". */
    private static List<Celula> linha(long... ns) {
        List<Celula> celulas = new ArrayList<>();
        long total = 0;
        for (int i = 0; i < ns.length; i++) {
            celulas.add(contagem("p" + (i + 1), ns[i]));
            total += ns[i];
        }
        celulas.add(contagem("t", total));
        return celulas;
    }

    // --- TX-01 ---

    @Test
    void contagem29SuprimidaE30Publicada() {
        Resultado r = aplicar(List.of(contagem("a", 29), contagem("b", 30)));
        assertEquals(List.of("a"), suprimidas(r));
        assertEquals("30", r.celulas().get(1).texto());
    }

    @Test
    void mediaUsaONumeroDeRegistrosDoGrupo() {
        Resultado r = aplicar(List.of(media("a", 500.5, 29), media("b", 500.5, 30)));
        assertEquals(List.of("a"), suprimidas(r));
    }

    @Test
    void proporcaoComNumerador29EDenominadorGrandeSuprimida() {
        Resultado r = aplicar(List.of(proporcao("n29", 29, 1000), proporcao("n30", 30, 1000)));
        assertEquals(List.of("n29"), suprimidas(r));
    }

    @Test
    void proporcaoComDenominador29SuprimidaECom60Publicada() {
        Resultado r = aplicar(List.of(proporcao("d29", 29, 29), proporcao("d59", 30, 59), proporcao("d60", 30, 60)));
        assertEquals(List.of("d29", "d59"), suprimidas(r));
    }

    @Test
    void proporcaoExigeComplementoDePeloMenos30() {
        Resultado r = aplicar(List.of(proporcao("c29", 971, 1000), proporcao("c30", 970, 1000),
                proporcao("c0", 1000, 1000)));
        assertEquals(List.of("c29", "c0"), suprimidas(r));
    }

    @Test
    void mediaEProporcaoSeguemAContagemDeBaseSuprimida() {
        // p2 (40) é escondida só como complementar; o que deriva dela some junto.
        List<Celula> celulas = new ArrayList<>(linha(10, 40, 50, 60));
        celulas.add(media("media_p2", 600.0, 40, "p2"));
        celulas.add(proporcao("prop_p2", 40, 160, "p2", "t"));
        celulas.add(media("media_p3", 600.0, 50, "p3"));
        Resultado r = aplicar(celulas, Soma.de("t", "p1", "p2", "p3", "p4"));
        assertEquals(List.of("p1", "p2", "media_p2", "prop_p2"), suprimidas(r));
        assertEquals(COMPLEMENTAR, r.motivos().get("media_p2"));
    }

    // --- TX-02 ---

    @Test
    void umaSupressaoNaLinhaComTotalSuprimeAMenorContagemRestante() {
        Resultado r = aplicar(linha(50, 10, 40, 60), Soma.de("t", "p1", "p2", "p3", "p4"));
        assertEquals(List.of("p2", "p3"), suprimidas(r));
    }

    @Test
    void colunaComTotalTambemRecebeComplementar() {
        // 4x4 com totais de linha e de coluna. Só (a,w) é pequena.
        long[][] n = {{10, 100, 200, 300}, {40, 50, 500, 600}, {700, 800, 900, 1000}, {1100, 1200, 1300, 1400}};
        String[] linhas = {"a", "b", "c", "d"};
        String[] colunas = {"w", "x", "y", "z"};
        List<Celula> celulas = new ArrayList<>();
        List<Soma> somas = new ArrayList<>();
        long[] porColuna = new long[4];
        for (int i = 0; i < 4; i++) {
            long total = 0;
            for (int j = 0; j < 4; j++) {
                celulas.add(contagem(linhas[i] + colunas[j], n[i][j]));
                total += n[i][j];
                porColuna[j] += n[i][j];
            }
            celulas.add(contagem(linhas[i], total));
            somas.add(Soma.de(linhas[i], linhas[i] + "w", linhas[i] + "x", linhas[i] + "y", linhas[i] + "z"));
        }
        for (int j = 0; j < 4; j++) {
            celulas.add(contagem(colunas[j], porColuna[j]));
            somas.add(Soma.de(colunas[j], "a" + colunas[j], "b" + colunas[j], "c" + colunas[j], "d" + colunas[j]));
        }
        Resultado r = aplicar(celulas, somas.toArray(Soma[]::new));
        // linha a: ax (100); coluna w: bw (40); coluna x: bx (50). Toda linha/coluna fica com 0 ou 2.
        assertEquals(List.of("aw", "ax", "bw", "bx"), suprimidas(r));
    }

    @Test
    void subtotalComUmaUnicaCelulaSuprimidaGanhaSegunda() {
        // O total nacional (sub + outra região) não tem supressão: só a soma do subtotal dispara a regra.
        List<Celula> celulas = List.of(contagem("uf1", 10), contagem("uf2", 40), contagem("uf3", 50),
                contagem("uf4", 60), contagem("sub", 160), contagem("outra", 500), contagem("nacional", 660));
        Resultado r = aplicar(celulas,
                Soma.de("sub", "uf1", "uf2", "uf3", "uf4"), Soma.de("nacional", "sub", "outra"));
        assertEquals(List.of("uf1", "uf2"), suprimidas(r));
        assertEquals(GRUPO_PEQUENO, r.motivos().get("uf1"));
        assertEquals(COMPLEMENTAR, r.motivos().get("uf2"));
    }

    @Test
    void subtotalUsadoComoComplementarNaoPodeSerRecalculado() {
        // "sub" (90) é a menor contagem da soma nacional; se uf1 e uf2 ficassem, sub = 40 + 50 e peq = 10 voltaria
        List<Celula> celulas = List.of(contagem("uf1", 40), contagem("uf2", 50), contagem("sub", 90),
                contagem("peq", 10), contagem("r2", 500), contagem("r3", 600), contagem("nacional", 1200));
        Resultado r = aplicar(celulas,
                Soma.de("sub", "uf1", "uf2"), Soma.de("nacional", "sub", "peq", "r2", "r3"));
        assertEquals(List.of("uf1", "sub", "peq"), suprimidas(r));
    }

    @Test
    void totalComUmaSoParcelaPublicadaESuprimido() {
        Resultado r = aplicar(linha(10, 40, 50), Soma.de("t", "p1", "p2", "p3"));
        assertEquals(List.of("p1", "p2", "t"), suprimidas(r));
    }

    @Test
    void totalComUmaUnicaParcelaSuprimidaPorOutraSomaTambemESuprimido() {
        // x é complementar na linha l; sozinha na soma "u = x", o total u a revelaria.
        List<Celula> celulas = List.of(contagem("peq", 10), contagem("x", 40), contagem("y", 50),
                contagem("z", 60), contagem("l", 160), contagem("u", 40));
        Resultado r = aplicar(celulas, Soma.de("l", "peq", "x", "y", "z"), Soma.de("u", "x"));
        assertEquals(List.of("peq", "x", "u"), suprimidas(r));
    }

    @Test
    void totalSuprimidoReaplicaAComplementarNaSomaDeCima() {
        List<Celula> celulas = new ArrayList<>(linha(10, 40, 50));
        celulas.add(contagem("t2", 200));
        celulas.add(contagem("t3", 300));
        celulas.add(contagem("t4", 400));
        celulas.add(contagem("geral", 1000));
        Soma deCima = Soma.de("geral", "t", "t2", "t3", "t4");
        Soma deBaixo = Soma.de("t", "p1", "p2", "p3");
        // nas duas ordens de declaração a soma de cima ganha complementar, e "geral" continua publicado
        for (Resultado r : List.of(aplicar(celulas, deCima, deBaixo), aplicar(celulas, deBaixo, deCima))) {
            assertEquals(List.of("p1", "p2", "t", "t2"), suprimidas(r));
        }
    }

    @Test
    void somaZeroDasSuprimidasPedeMaisUma() {
        Resultado r = aplicar(linha(0, 0, 40, 50, 60), Soma.de("t", "p1", "p2", "p3", "p4", "p5"));
        assertEquals(List.of("p1", "p2", "p3"), suprimidas(r));
    }

    // --- determinismo ---

    @Test
    void empateEscolheAPrimeiraNaOrdemDeExibicaoERepeteIgual() {
        List<Celula> celulas = linha(10, 90, 40, 40);
        // parcelas declaradas fora de ordem: vale a ordem das células, não a da soma
        Soma soma = Soma.de("t", "p4", "p3", "p2", "p1");
        Resultado r = aplicar(celulas, soma);
        assertEquals(List.of("p1", "p3"), suprimidas(r));
        Resultado outra = aplicar(celulas, soma);
        assertEquals(r.celulas(), outra.celulas());
        assertEquals(r.motivos(), outra.motivos());
    }

    // --- motivo interno, legenda e contagem ---

    @Test
    void motivoFicaInternoEAPublicacaoTrazSoMarcadorLegendaETotal() {
        Resultado r = aplicar(linha(10, 40, 50, 60), Soma.de("t", "p1", "p2", "p3", "p4"));
        assertEquals(GRUPO_PEQUENO, r.motivos().get("p1"));
        assertEquals(COMPLEMENTAR, r.motivos().get("p2"));
        assertEquals(2, r.totalSuprimidas());
        assertEquals(List.of("suprimido", "suprimido", "50", "60", "160"),
                r.celulas().stream().map(Publicada::texto).toList());
        assertTrue(Supressao.LEGENDA.contains("menos de 30 registros"), Supressao.LEGENDA);
        assertTrue(Supressao.LEGENDA.contains("reconstrução por diferença"), Supressao.LEGENDA);
    }

    // --- entrada inválida ---

    @Test
    void entradaInconsistenteERecusada() {
        List<Celula> celulas = List.of(contagem("a", 40), contagem("t", 41), media("m", 1.0, 40));
        for (Soma ruim : List.of(Soma.de("t", "a"), Soma.de("t", "naoExiste"), Soma.de("t", "m"))) {
            assertThrows(IllegalArgumentException.class, () -> Supressao.aplicar(celulas, List.of(ruim)));
        }
        assertThrows(IllegalArgumentException.class,
                () -> Supressao.aplicar(List.of(contagem("a", 40), contagem("a", 40)), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> Supressao.aplicar(List.of(media("m", 1.0, 40, "naoExiste")), List.of()));
        assertThrows(IllegalArgumentException.class, () -> contagem("a", -1));
        assertThrows(IllegalArgumentException.class, () -> proporcao("p", 31, 30));
    }

    // --- achados da revisão independente ---

    /** Achado 1: pelo construtor público, n = 30 com valor = 29 publicava o 29. */
    @Test
    void construtorRecusaCelulaIncoerente() {
        List<String> semBases = List.of();
        for (Executable incoerente : List.<Executable>of(
                () -> new Celula("a", Tipo.CONTAGEM, 30, 0, 29L, semBases),
                () -> new Celula("a", Tipo.CONTAGEM, 30, 0, 30.5, semBases),
                () -> new Celula("a", Tipo.CONTAGEM, 30, 0, new AtomicLong(30), semBases), // mudaria depois
                () -> new Celula("a", Tipo.CONTAGEM, 30, 0, null, semBases),
                () -> new Celula("a", Tipo.CONTAGEM, 30, 1000, 30L, semBases),
                () -> new Celula("a", Tipo.CONTAGEM, 30, 0, 30L, List.of("b")),
                () -> new Celula("a", Tipo.MEDIA, 30, 1000, 500.0, semBases),
                () -> new Celula("a", Tipo.PROPORCAO, 500, 1000, 0.029, semBases),
                () -> new Celula("a", null, 30, 0, 30L, semBases))) {
            assertThrows(IllegalArgumentException.class, incoerente);
        }
    }

    @Test
    void celulaNaoMudaComAListaDeBasesDoChamador() {
        List<String> bases = new ArrayList<>(List.of("p"));
        Celula c = new Celula("m", Tipo.MEDIA, 30, 0, 500.0, bases);
        bases.clear();
        assertEquals(List.of("p"), c.bases());
    }

    /** Achado 2: ocultar o 30 sem motivo passava pelas asserções. */
    @Test
    void assercoesReprovamSupressaoSemMotivo() {
        List<Celula> soltas = List.of(contagem("a", 29), contagem("b", 30));
        AssertionError erro = assertThrows(AssertionError.class, () -> AssercoesDivulgacao.conferir(soltas, List.of(),
                List.of(new Publicada("a", null), new Publicada("b", null))));
        assertTrue(erro.getMessage().contains("supressão sem motivo"), erro.getMessage());
    }

    @Test
    void assercoesReprovamSupressaoAMaisNaMesmaSoma() {
        List<Celula> celulas = linha(29, 30, 40, 50, 60);
        List<Soma> somas = List.of(Soma.de("t", "p1", "p2", "p3", "p4", "p5"));
        // legítimas: p1 (grupo pequeno) e p2 (complementar); p3 não tem motivo
        List<Publicada> aMais = List.of(new Publicada("p1", null), new Publicada("p2", null),
                new Publicada("p3", null), new Publicada("p4", 50L), new Publicada("p5", 60L),
                new Publicada("t", 209L));
        AssertionError erro = assertThrows(AssertionError.class,
                () -> AssercoesDivulgacao.conferir(celulas, somas, aMais));
        assertTrue(erro.getMessage().contains("supressão sem motivo"), erro.getMessage());
    }

    // --- TX-03: formas dos caminhos G e N ---

    static Stream<Arguments> caminhos() {
        return Stream.of(
                // G: RF-13 por UF (linhas) × elegíveis/excluídos (colunas), com totais
                Arguments.of("G", List.of(
                        contagem("PE_eleg", 29), contagem("PE_excl", 70), contagem("PE", 99),
                        contagem("BA_eleg", 30), contagem("BA_excl", 80), contagem("BA", 110),
                        contagem("CE_eleg", 90), contagem("CE_excl", 95), contagem("CE", 185),
                        contagem("eleg", 149), contagem("excl", 245), contagem("total", 394)),
                        List.of(Soma.de("PE", "PE_eleg", "PE_excl"), Soma.de("BA", "BA_eleg", "BA_excl"),
                                Soma.de("CE", "CE_eleg", "CE_excl"),
                                Soma.de("eleg", "PE_eleg", "BA_eleg", "CE_eleg"),
                                Soma.de("excl", "PE_excl", "BA_excl", "CE_excl"),
                                Soma.de("total", "PE", "BA", "CE"), Soma.de("total", "eleg", "excl"))),
                // N: visualização nacional de exclusões (um motivo por registro nesta tabela sintética)
                Arguments.of("N", linha(29, 30, 500, 1000), List.of(Soma.de("t", "p1", "p2", "p3", "p4"))));
    }

    @ParameterizedTest(name = "caminho {0}")
    @MethodSource("caminhos")
    void regrasValemNosDoisCaminhos(String caminho, List<Celula> celulas, List<Soma> somas) {
        Resultado r = aplicar(celulas, somas.toArray(Soma[]::new));
        assertTrue(r.totalSuprimidas() >= 2, "29 mais ao menos uma complementar");
        assertEquals(suprimidas(r).size(), r.totalSuprimidas());
    }
}
