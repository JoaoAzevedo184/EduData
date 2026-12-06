package br.edu.edudata.ingestion;

import com.univocity.parsers.csv.CsvParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * F1-04 / F1-05: passada sequencial sobre as linhas físicas do arquivo (cabeçalho = linha 1), que classifica cada linha
 * de dados e fecha o balanço físico. Não usa o leitor CSV do Spark, que completa ou corta campos em silêncio, troca byte
 * inválido por U+FFFD e não informa o número da linha. Registra só número da linha e motivo, nunca o conteúdo nem a
 * mensagem do parser.
 */
final class LeituraFisica {
    /** A ordem é a precedência: cada linha rejeitada recebe um único motivo. */
    enum Motivo { ENCODING_INVALIDO, CAMPOS_INCORRETOS, TIPO_INVALIDO }

    /** Decimal com ponto, sem expoente; provisório até o F0. Vazio e fora da faixa não são erro de linha. */
    private static final Pattern NUMERO = Pattern.compile("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)");

    /** Acima disto o log traz só os totais por motivo (decisão de 06/12/2026). */
    static final int LIMITE_LOG = 100;

    record Balanco(long lidos, Map<Motivo, Long> porMotivo) {
        long rejeitados() {
            return porMotivo.values().stream().mapToLong(Long::longValue).sum();
        }

        /** Decisão P-06: falha de contrato só com MAIS de 1% das linhas lidas rejeitadas. */
        boolean excedeLimite() {
            return rejeitados() * 100 > lidos;
        }

        /** Colunas de {@code balanco_fisico}, na ordem de exportação. */
        Map<String, Long> colunas() {
            Map<String, Long> c = new LinkedHashMap<>();
            c.put("lidos", lidos);
            c.put("aceitos", lidos - rejeitados());
            c.put("rejeitados_erro_linha", rejeitados());
            for (Motivo m : Motivo.values()) {
                c.put("rejeitados_" + m.name().toLowerCase(Locale.ROOT), porMotivo.getOrDefault(m, 0L));
            }
            return c;
        }
    }

    private final CharsetDecoder decoder;
    private final String separador;
    private final int campos;
    private final int[] notas;
    private CsvParser parser;

    private LeituraFisica(ColumnMapping cfg, List<String> cabecalho) {
        decoder = ContractValidator.decoderEstrito(cfg.encoding());
        separador = cfg.separador();
        campos = cabecalho.size();
        notas = cfg.colunas().entrySet().stream().filter(e -> e.getKey().startsWith("NOTA_"))
                .mapToInt(e -> cabecalho.indexOf(e.getValue())).toArray();
        parser = ContractValidator.parser(separador);
    }

    /** {@code cabecalho} é o que o contrato já validou. */
    static Balanco ler(Path entrada, ColumnMapping cfg, List<String> cabecalho, PrintStream out) throws IOException {
        LeituraFisica leitura = new LeituraFisica(cfg, cabecalho);
        Map<Motivo, Long> porMotivo = new EnumMap<>(Motivo.class);
        long numero = 0;
        long rejeitadas = 0;
        byte[] bloco = new byte[1 << 16];
        byte[] linha = new byte[ContractValidator.LIMITE_LINHA + 1]; // folga para o CR de um CRLF
        int tamanho = 0;
        boolean longa = false;
        boolean pendente = false; // há bytes depois do último LF
        try (InputStream in = Files.newInputStream(entrada)) {
            for (int n = in.read(bloco); n != -1 || pendente; n = in.read(bloco)) {
                boolean fim = n == -1;
                for (int i = 0; i < (fim ? 1 : n); i++) {
                    if (!fim && bloco[i] != '\n') {
                        pendente = true;
                        if (tamanho < linha.length) {
                            linha[tamanho++] = bloco[i];
                        } else {
                            longa = true;
                        }
                        continue;
                    }
                    if (++numero > 1) {
                        int registro = ContractValidator.semCr(linha, tamanho);
                        Motivo m = longa || registro > ContractValidator.LIMITE_LINHA
                                ? Motivo.CAMPOS_INCORRETOS : leitura.classificar(linha, registro);
                        if (m != null) {
                            porMotivo.merge(m, 1L, Long::sum);
                            if (++rejeitadas <= LIMITE_LOG) {
                                out.println("linha=" + numero + " motivo=" + m);
                            }
                        }
                    }
                    tamanho = 0;
                    longa = false;
                    pendente = false;
                }
            }
        }
        if (rejeitadas > LIMITE_LOG) {
            out.println("log de rejeições truncado: " + LIMITE_LOG + " de " + rejeitadas
                    + " linhas registradas; totais por motivo em balanco_fisico");
        }
        return new Balanco(Math.max(0, numero - 1), porMotivo);
    }

    /** Motivo da rejeição, ou {@code null} se a linha é aceita. */
    private Motivo classificar(byte[] linha, int tamanho) {
        String texto;
        try {
            texto = decoder.decode(ByteBuffer.wrap(linha, 0, tamanho)).toString();
        } catch (CharacterCodingException e) {
            return Motivo.ENCODING_INVALIDO;
        }
        if (texto.isEmpty()) {
            return Motivo.CAMPOS_INCORRETOS;
        }
        String[] registro;
        try {
            registro = parser.parseLine(texto + "\n");
        } catch (RuntimeException e) { // a mensagem do parser traz trechos da linha: não propagar
            registro = null;
        }
        // O "\n" acrescentado só aparece dentro de um valor se uma aspa ficou aberta.
        if (registro == null || Arrays.stream(registro).anyMatch(v -> v != null && v.indexOf('\n') >= 0)) {
            parser = ContractValidator.parser(separador); // descarta o estado deixado pela linha ruim
            return Motivo.CAMPOS_INCORRETOS;
        }
        if (registro.length != campos) {
            return Motivo.CAMPOS_INCORRETOS;
        }
        for (int i : notas) {
            String v = registro[i];
            if (v != null && !v.isBlank() && !NUMERO.matcher(v.strip()).matches()) {
                return Motivo.TIPO_INVALIDO;
            }
        }
        return null;
    }
}
