package br.edu.edudata.reporting;

import br.edu.edudata.reporting.Supressao.Celula;
import br.edu.edudata.reporting.Supressao.Publicada;
import br.edu.edudata.reporting.Supressao.Soma;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Acha as células suprimidas cujo valor exato sai da combinação das somas declaradas com os valores publicados. Não
 * suprime nada: quem chama decide bloquear a publicação.
 *
 * <p>Método: cada soma é uma equação linear em que as suprimidas são as incógnitas. Uma incógnita está determinada se,
 * e só se, a forma escalonada reduzida do sistema tem uma linha apenas com ela. A conta é exata (inteiros).
 *
 * <p>Não detecta: deduções por limite (valores não negativos ou inteiros, "menos de 30"), intervalos estreitos, somas
 * não declaradas, relações com médias e proporções, arredondamento nem combinações entre tabelas.
 *
 * <p>Devolve só ids, nunca valores, para a lista poder ir a mensagens de erro e logs.
 */
public final class AuditorRecuperacao {

    private AuditorRecuperacao() {}

    /**
     * O critério de bloqueio da publicação: ids das recuperáveis com menos de {@value Supressao#MINIMO} registros.
     * {@code celulas} são as originais, com as contagens; só os ids saem.
     */
    public static List<String> pequenasRecuperaveis(List<Celula> celulas, List<Publicada> publicadas,
            List<Soma> somas) {
        return pequenasRecuperaveis(celulas, publicadas, somas, Supressao.MINIMO);
    }

    public static List<String> pequenasRecuperaveis(List<Celula> celulas, List<Publicada> publicadas,
            List<Soma> somas, int limiar) {
        Map<String, Long> contagens = new HashMap<>();
        for (Celula c : celulas) {
            if (contagens.put(c.id(), c.n()) != null) {
                throw new IllegalArgumentException("célula repetida: " + c.id());
            }
        }
        return recuperaveis(publicadas, somas).stream().filter(id -> {
            Long n = contagens.get(id);
            if (n == null) {
                throw new IllegalArgumentException("célula sem contagem: " + id);
            }
            return n < limiar;
        }).toList();
    }

    /** Ids das suprimidas recuperáveis, de qualquer tamanho, na ordem de {@code publicadas}. */
    public static List<String> recuperaveis(List<Publicada> publicadas, List<Soma> somas) {
        Map<String, Integer> incognita = new HashMap<>(); // id suprimido -> coluna
        Map<String, Boolean> suprimida = new HashMap<>();
        List<String> ocultas = new ArrayList<>();
        for (Publicada p : publicadas) {
            if (suprimida.put(p.id(), p.valor() == null) != null) {
                throw new IllegalArgumentException("célula repetida: " + p.id());
            }
            if (p.valor() == null) {
                incognita.put(p.id(), ocultas.size());
                ocultas.add(p.id());
            }
        }
        List<BigInteger[]> m = new ArrayList<>();
        for (Soma s : somas) {
            BigInteger[] equacao = new BigInteger[ocultas.size()];
            Arrays.fill(equacao, BigInteger.ZERO);
            List<String> termos = new ArrayList<>(s.parcelas());
            termos.add(s.total());
            if (new HashSet<>(termos).size() != termos.size()) {
                throw new IllegalArgumentException("célula repetida na soma de " + s.total());
            }
            for (int t = 0; t < termos.size(); t++) {
                String id = termos.get(t);
                if (!suprimida.containsKey(id)) {
                    throw new IllegalArgumentException("soma cita célula desconhecida: " + id);
                }
                if (suprimida.get(id)) {
                    BigInteger sinal = t == termos.size() - 1 ? BigInteger.ONE.negate() : BigInteger.ONE;
                    equacao[incognita.get(id)] = equacao[incognita.get(id)].add(sinal);
                }
            }
            m.add(equacao);
        }
        escalonar(m, ocultas.size());

        boolean[] determinada = new boolean[ocultas.size()];
        for (BigInteger[] linha : m) {
            int unica = -1;
            int naoNulos = 0;
            for (int c = 0; c < linha.length; c++) {
                if (linha[c].signum() != 0) {
                    unica = c;
                    naoNulos++;
                }
            }
            if (naoNulos == 1) {
                determinada[unica] = true;
            }
        }
        return ocultas.stream().filter(id -> determinada[incognita.get(id)]).toList();
    }

    /** Gauss-Jordan sem frações: {@code linha_i * pivo - linha_r * fator}, reduzida pelo mdc. */
    private static void escalonar(List<BigInteger[]> m, int colunas) {
        int r = 0;
        for (int c = 0; c < colunas && r < m.size(); c++) {
            int p = r;
            while (p < m.size() && m.get(p)[c].signum() == 0) {
                p++;
            }
            if (p == m.size()) {
                continue;
            }
            Collections.swap(m, r, p);
            BigInteger[] pivo = m.get(r);
            for (int i = 0; i < m.size(); i++) {
                BigInteger[] linha = m.get(i);
                BigInteger fator = linha[c];
                if (i == r || fator.signum() == 0) {
                    continue;
                }
                BigInteger mdc = BigInteger.ZERO;
                for (int k = 0; k < colunas; k++) {
                    linha[k] = linha[k].multiply(pivo[c]).subtract(pivo[k].multiply(fator));
                    mdc = mdc.gcd(linha[k]);
                }
                if (mdc.compareTo(BigInteger.ONE) > 0) {
                    for (int k = 0; k < colunas; k++) {
                        linha[k] = linha[k].divide(mdc);
                    }
                }
            }
            r++;
        }
    }
}
