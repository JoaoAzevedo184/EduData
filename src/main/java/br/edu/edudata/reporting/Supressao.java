package br.edu.edudata.reporting;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Regras de divulgação (SPEC-001 TX-01 e TX-02; PRD §9.4) para uma tabela de agregados. Módulo único de toda saída
 * publicada.
 *
 * <p>A tabela é uma lista de células, na ordem de exibição, e uma lista de somas "total = soma das parcelas". Linhas,
 * colunas e subtotais são somas. <b>Quem chama declara toda soma que o leitor possa fazer</b>: o que não for declarado
 * não é protegido.
 *
 * <p><b>Quem chama passa células e somas em ordem fixa.</b> A ordem das células desempata a complementar e a ordem das
 * somas decide qual soma é tratada primeiro. Não use a ordem de um {@code groupBy} do Spark sem {@code orderBy}, nem de
 * iteração de hash: duas execuções poderiam suprimir células diferentes (F3-11).
 *
 * <p>Mais rígido que a spec (T-007): soma zero das suprimidas pede mais uma supressão; a proporção exige também
 * {@code denominador - numerador >= 30}; e um total suprimido não pode ficar com todas as parcelas publicadas.
 */
public final class Supressao {
    public static final int MINIMO = 30;
    public static final String MARCADOR = "suprimido";
    public static final String LEGENDA = "suprimido: grupo com menos de " + MINIMO
            + " registros ou célula ocultada para impedir a reconstrução por diferença.";

    private Supressao() {}

    /** Interno (testes e auditoria): publicar o motivo por célula revelaria quais grupos têm menos de 30. */
    enum Motivo { GRUPO_PEQUENO, COMPLEMENTAR }

    public enum Tipo { CONTAGEM, MEDIA, PROPORCAO }

    /**
     * {@code n}: a própria contagem, o número de registros da média ou o numerador da proporção. {@code bases}: ids das
     * contagens de que uma média ou proporção depende; se uma delas for suprimida, a célula também é.
     *
     * <p>As regras olham {@code n} e a saída publica {@code valor}, então o construtor recusa divergência entre os dois.
     * Só aceita {@code Long} e {@code Double}, que não mudam depois de validados.
     */
    public record Celula(String id, Tipo tipo, long n, long denominador, Number valor, List<String> bases) {
        public Celula {
            bases = List.copyOf(bases);
            boolean coerente = tipo != null && n >= 0 && switch (tipo) {
                case CONTAGEM -> valor instanceof Long v && v == n && denominador == 0 && bases.isEmpty();
                case MEDIA -> valor instanceof Double && denominador == 0;
                case PROPORCAO -> n <= denominador && valor instanceof Double v
                        && v.equals((double) n / denominador);
            };
            if (!coerente) {
                throw new IllegalArgumentException("célula incoerente: " + id);
            }
        }

        public static Celula contagem(String id, long n) {
            return new Celula(id, Tipo.CONTAGEM, n, 0, n, List.of());
        }

        public static Celula media(String id, double valor, long n, String... bases) {
            return new Celula(id, Tipo.MEDIA, n, 0, valor, List.of(bases));
        }

        public static Celula proporcao(String id, long numerador, long denominador, String... bases) {
            return new Celula(id, Tipo.PROPORCAO, numerador, denominador, (double) numerador / denominador,
                    List.of(bases));
        }

        private boolean grupoPequeno() {
            return n < MINIMO // numerador >= 30 e complemento >= 30 já implicam denominador >= 30
                    || tipo == Tipo.PROPORCAO && denominador - n < MINIMO;
        }
    }

    public record Soma(String total, List<String> parcelas) {
        public static Soma de(String total, String... parcelas) {
            return new Soma(total, List.of(parcelas));
        }
    }

    /** O que pode ser publicado: {@code valor} é nulo quando a célula é suprimida. */
    public record Publicada(String id, Number valor) {
        public String texto() {
            return valor == null ? MARCADOR : valor.toString();
        }
    }

    public static final class Resultado {
        private final List<Publicada> celulas;
        private final Map<String, Motivo> motivos;

        private Resultado(List<Publicada> celulas, Map<String, Motivo> motivos) {
            this.celulas = celulas;
            this.motivos = motivos;
        }

        public List<Publicada> celulas() {
            return celulas;
        }

        /** Para a legenda do relatório. */
        public int totalSuprimidas() {
            return motivos.size();
        }

        Map<String, Motivo> motivos() {
            return motivos;
        }
    }

    public static Resultado aplicar(List<Celula> celulas, List<Soma> somas) {
        Map<String, Celula> porId = validar(celulas, somas);
        Map<String, Motivo> motivos = new LinkedHashMap<>();
        for (Celula c : celulas) {
            if (c.grupoPequeno()) {
                motivos.put(c.id(), Motivo.GRUPO_PEQUENO);
            }
        }
        // Passos 2 a 4 da spec até estabilizar. Só há acréscimo de supressões, então termina.
        do {
            while (complementar(celulas, porId, somas, motivos)) {
                // repete o passo 2
            }
        } while (suprimirUmTotal(somas, motivos)); // um por vez: o passo 2 age antes do próximo total
        for (Celula c : celulas) {
            if (c.bases().stream().anyMatch(motivos::containsKey)) {
                motivos.putIfAbsent(c.id(), Motivo.COMPLEMENTAR);
            }
        }
        return new Resultado(celulas.stream()
                .map(c -> new Publicada(c.id(), motivos.containsKey(c.id()) ? null : c.valor())).toList(), motivos);
    }

    /**
     * Passo 2: suprime no máximo uma parcela, a de menor contagem (empate: ordem de exibição). Vale também para o total
     * suprimido sem parcela suprimida, que seria recalculado somando as parcelas.
     */
    private static boolean complementar(List<Celula> celulas, Map<String, Celula> porId, List<Soma> somas,
            Map<String, Motivo> motivos) {
        for (Soma s : somas) {
            List<String> ocultas = s.parcelas().stream().filter(motivos::containsKey).toList();
            boolean revela = motivos.containsKey(s.total())
                    ? ocultas.isEmpty()
                    : ocultas.size() == 1
                            || !ocultas.isEmpty() && ocultas.stream().allMatch(id -> porId.get(id).n() == 0);
            if (!revela) {
                continue;
            }
            Celula menor = null;
            for (Celula c : celulas) {
                if (s.parcelas().contains(c.id()) && !motivos.containsKey(c.id())
                        && (menor == null || c.n() < menor.n())) {
                    menor = c;
                }
            }
            if (menor != null) {
                motivos.put(menor.id(), Motivo.COMPLEMENTAR);
                return true;
            }
        }
        return false;
    }

    /** Passo 4: total com supressões e uma só parcela publicada, ou uma só suprimida sem par possível. */
    private static boolean suprimirUmTotal(List<Soma> somas, Map<String, Motivo> motivos) {
        for (Soma s : somas) {
            long ocultas = s.parcelas().stream().filter(motivos::containsKey).count();
            if (!motivos.containsKey(s.total()) && ocultas > 0
                    && (ocultas == 1 || s.parcelas().size() - ocultas == 1)) {
                motivos.put(s.total(), Motivo.COMPLEMENTAR);
                return true;
            }
        }
        return false;
    }

    private static Map<String, Celula> validar(List<Celula> celulas, List<Soma> somas) {
        Map<String, Celula> porId = new LinkedHashMap<>();
        for (Celula c : celulas) {
            if (porId.put(c.id(), c) != null) {
                throw new IllegalArgumentException("célula repetida: " + c.id());
            }
        }
        for (Celula c : celulas) {
            c.bases().forEach(id -> contagemDe(porId, id));
        }
        for (Soma s : somas) {
            if (new HashSet<>(s.parcelas()).size() != s.parcelas().size()) {
                throw new IllegalArgumentException("parcela repetida na soma de " + s.total());
            }
            long soma = s.parcelas().stream().mapToLong(id -> contagemDe(porId, id).n()).sum();
            if (soma != contagemDe(porId, s.total()).n()) {
                throw new IllegalArgumentException("parcelas não fecham o total " + s.total());
            }
        }
        return porId;
    }

    private static Celula contagemDe(Map<String, Celula> porId, String id) {
        Celula c = porId.get(id);
        if (c == null || c.tipo() != Tipo.CONTAGEM) {
            throw new IllegalArgumentException("esperada uma célula de contagem: " + id);
        }
        return c;
    }
}
