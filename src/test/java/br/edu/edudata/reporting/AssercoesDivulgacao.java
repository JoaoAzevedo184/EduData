package br.edu.edudata.reporting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.edudata.reporting.Supressao.Celula;
import br.edu.edudata.reporting.Supressao.Publicada;
import br.edu.edudata.reporting.Supressao.Soma;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * TX-03: confere TX-01 e TX-02 sobre uma saída publicada, nos caminhos G e N. Para o que <b>deve</b> estar oculto,
 * reescreve as regras em vez de chamar {@link Supressao}, para servir de oráculo; a recuperação por várias somas vem do
 * {@link AuditorRecuperacao}. Para o que <b>pode</b> estar oculto, exige um motivo dado por {@link Supressao} para a
 * mesma entrada: a escolha da complementar depende da ordem, e reescrevê-la só repetiria o módulo.
 * Usado também pelas saídas de T-016, T-018, T-019 e T-022.
 */
public final class AssercoesDivulgacao {

    private AssercoesDivulgacao() {}

    public static void conferir(List<Celula> entrada, List<Soma> somas, List<Publicada> publicadas) {
        assertEquals(entrada.stream().map(Celula::id).toList(), publicadas.stream().map(Publicada::id).toList(),
                "mesmas células, na ordem de exibição");
        Map<String, Celula> in = entrada.stream().collect(Collectors.toMap(Celula::id, Function.identity()));
        Map<String, Publicada> out = publicadas.stream().collect(Collectors.toMap(Publicada::id, Function.identity()));

        for (Celula c : entrada) {
            Publicada p = out.get(c.id());
            boolean pequeno = c.n() < 30
                    || c.tipo() == Supressao.Tipo.PROPORCAO && (c.denominador() < 30 || c.denominador() - c.n() < 30);
            boolean baseOculta = c.bases().stream().anyMatch(b -> out.get(b).valor() == null);
            if (pequeno || baseOculta) {
                assertEquals(Supressao.MARCADOR, p.texto(), "deveria estar suprimida: " + c.id());
            }
            if (p.valor() != null) {
                assertEquals(c.valor(), p.valor(), "valor publicado alterado: " + c.id());
            }
        }

        for (Soma s : somas) {
            List<String> ocultas = s.parcelas().stream().filter(id -> out.get(id).valor() == null).toList();
            if (out.get(s.total()).valor() == null) {
                assertTrue(!ocultas.isEmpty(), "total suprimido recalculável pelas parcelas: " + s.total());
                continue;
            }
            if (ocultas.isEmpty()) {
                continue;
            }
            assertNotEquals(1, ocultas.size(), "uma só supressão na soma de " + s.total());
            assertTrue(ocultas.stream().mapToLong(id -> in.get(id).n()).sum() > 0,
                    "diferença zero revela as suprimidas de " + s.total());
            assertNotEquals(1, s.parcelas().size() - ocultas.size(),
                    "total publicado com uma só parcela publicada: " + s.total());
        }

        assertEquals(List.of(), AuditorRecuperacao.pequenasRecuperaveis(entrada, publicadas, somas),
                "grupo com menos de 30 recuperável pela combinação das somas");

        Map<String, Supressao.Motivo> motivos = Supressao.aplicar(entrada, somas).motivos();
        assertEquals(List.of(), publicadas.stream().filter(p -> p.valor() == null).map(Publicada::id)
                .filter(id -> !motivos.containsKey(id)).toList(), "supressão sem motivo (grupo pequeno ou complementar)");
    }
}
