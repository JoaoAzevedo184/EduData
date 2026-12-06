package br.edu.edudata.ingestion;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/** Configuração: papel do campo → nome da coluna no arquivo, mais separador e encoding declarados (F0-06, F0-12). */
public record ColumnMapping(Map<String, String> colunas, String separador, String encoding) {

    private static final String PREFIXO = "coluna.";

    public static ColumnMapping carregar(byte[] config) throws PipelineException {
        Properties p = new Properties();
        try {
            p.load(new StringReader(new String(config, StandardCharsets.UTF_8)));
        } catch (IOException e) {
            throw new PipelineException("configuração ilegível", e);
        }
        Map<String, String> colunas = new TreeMap<>();
        for (String chave : p.stringPropertyNames()) {
            if (chave.startsWith(PREFIXO)) {
                colunas.put(chave.substring(PREFIXO.length()), p.getProperty(chave).trim());
            }
        }
        String sep = p.getProperty("separador");
        String enc = p.getProperty("encoding");
        if (colunas.isEmpty() || sep == null || sep.isEmpty() || enc == null) {
            throw new PipelineException("configuração incompleta: exige coluna.*, separador e encoding");
        }
        return new ColumnMapping(Map.copyOf(colunas), sep, enc.trim());
    }
}
