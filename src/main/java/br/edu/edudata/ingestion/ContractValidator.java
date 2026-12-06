package br.edu.edudata.ingestion;

import com.univocity.parsers.common.TextParsingException;
import com.univocity.parsers.csv.CsvParser;
import com.univocity.parsers.csv.CsvParserSettings;
import com.univocity.parsers.csv.UnescapedQuoteHandling;
import java.io.IOException;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.io.StringReader;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * F1-03: valida o contrato lendo só o cabeçalho, com o mesmo parser CSV que o Spark usa (univocity),
 * no encoding e separador declarados. O cabeçalho precisa caber em uma linha, como na leitura do Spark
 * (sem {@code multiLine}). Nunca inclui conteúdo de linha de dados nas mensagens nem anexa a causa do parser,
 * cuja mensagem pode trazer trechos do arquivo.
 */
final class ContractValidator {
    static final int LIMITE_LINHA = 1 << 20;

    private ContractValidator() {}

    /** Devolve o cabeçalho, uma posição por coluna ({@code null} para nome vazio). */
    static List<String> validar(Path entrada, ColumnMapping cfg) throws PipelineException {
        if (!Files.isRegularFile(entrada)) {
            throw new PipelineException("arquivo de entrada inexistente: " + entrada.getFileName());
        }
        try {
            if (Files.size(entrada) == 0) {
                throw new PipelineException("arquivo vazio: " + entrada.getFileName());
            }
        } catch (IOException e) {
            throw new PipelineException("falha ao ler o arquivo de entrada: " + e.getClass().getSimpleName(), e);
        }

        List<String> cabecalho = lerCabecalho(entrada, cfg);
        Set<String> presentes = cabecalho.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableSet());
        List<String> ausentes = new ArrayList<>();
        cfg.colunas().forEach((papel, nome) -> {
            if (!presentes.contains(nome)) {
                ausentes.add(nome + " (papel " + papel + ")");
            }
        });
        if (!ausentes.isEmpty()) {
            throw new PipelineException("coluna obrigatória ausente: " + String.join("; ", ausentes.stream().sorted().toList()));
        }
        return cabecalho;
    }

    private static List<String> lerCabecalho(Path entrada, ColumnMapping cfg) throws PipelineException {
        Charset cs = Charset.forName(cfg.encoding());
        if (!java.util.Arrays.equals("\n".getBytes(cs), new byte[] {'\n'})) {
            throw new PipelineException("encoding sem suporte para ler o cabeçalho (exige LF de um byte): " + cfg.encoding());
        }
        // Só a primeira linha física é decodificada: byte inválido em linha de dados não é falha de contrato.
        byte[] bytes;
        try {
            bytes = primeiraLinha(entrada);
        } catch (IOException e) {
            throw new PipelineException("falha ao ler o cabeçalho: " + e.getClass().getSimpleName(), e);
        }
        String texto;
        try {
            texto = decoderEstrito(cfg.encoding()).decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            throw new PipelineException("cabeçalho ilegível com o encoding declarado " + cfg.encoding());
        }
        if (texto.startsWith("\uFEFF")) {
            texto = texto.substring(1);
        }

        CsvParser parser = parser(cfg.separador());
        try {
            // O "\n" final fecha o registro; se houver aspa aberta (inclusive no EOF), ele fica dentro da aspa,
            // o registro termina na linha 2 e o cabeçalho é rejeitado.
            parser.beginParsing(new StringReader(texto + "\n"));
            String[] registro;
            try {
                registro = parser.parseNext();
            } finally {
                parser.stopParsing();
            }
            if (registro == null || java.util.Arrays.stream(registro).allMatch(v -> v == null || v.isBlank())) {
                throw new PipelineException("cabeçalho ilegível: linha de cabeçalho em branco");
            }
            if (parser.getContext().currentLine() > 1) {
                throw new PipelineException("cabeçalho ilegível: aspas não fechadas ou cabeçalho em mais de uma linha");
            }
            return java.util.Arrays.asList(registro);
        } catch (TextParsingException e) {
            throw new PipelineException("cabeçalho ilegível: aspas não fechadas ou sintaxe CSV inválida");
        }
    }

    /** Decoder e parser são os mesmos para o cabeçalho e para as linhas de dados ({@link LeituraFisica}). */
    static CharsetDecoder decoderEstrito(String encoding) {
        return Charset.forName(encoding).newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
    }

    static CsvParser parser(String separador) {
        CsvParserSettings s = new CsvParserSettings();
        s.getFormat().setDelimiter(separador);
        s.setUnescapedQuoteHandling(UnescapedQuoteHandling.RAISE_ERROR);
        s.setSkipEmptyLines(false);
        s.setMaxCharsPerColumn(LIMITE_LINHA);
        s.setMaxColumns(20480); // padrão do Spark; o do univocity é 512
        s.setReadInputOnSeparateThread(false);
        return new CsvParser(s);
    }

    /** Tamanho do registro sem o CR de um CRLF. */
    static int semCr(byte[] linha, int tamanho) {
        return tamanho > 0 && linha[tamanho - 1] == '\r' ? tamanho - 1 : tamanho;
    }

    private static byte[] primeiraLinha(Path entrada) throws IOException, PipelineException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try (InputStream in = new BufferedInputStream(Files.newInputStream(entrada))) {
            int b;
            // Lê no máximo um byte além do limite mais o CR: o bastante para saber se o cabeçalho acabou.
            while ((b = in.read()) != -1 && b != '\n' && buf.size() <= LIMITE_LINHA + 1) {
                buf.write(b);
            }
        }
        byte[] linha = buf.toByteArray(); // o CR de um CRLF fica: o parser o trata como parte do fim de linha
        if (semCr(linha, linha.length) > LIMITE_LINHA) {
            throw new PipelineException("cabeçalho ilegível: cabeçalho acima do limite de " + LIMITE_LINHA + " bytes");
        }
        return linha;
    }
}
