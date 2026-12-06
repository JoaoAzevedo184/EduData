package br.edu.edudata.ingestion;

/** Falha que encerra a execução com diagnóstico e sem publicar Gold (falha de contrato, colisão de run_id etc.). */
public class PipelineException extends Exception {
    public PipelineException(String message) {
        super(message);
    }

    public PipelineException(String message, Throwable cause) {
        super(message, cause);
    }

    /** Uma falha de limpeza ou de diagnóstico ocorrida depois do resultado da execução. */
    public record FalhaPosterior(String tipo, String alvo, java.io.IOException causa) {
        /** Para stderr e metadados: só o alvo e a classe da exceção. */
        public String descricao() {
            return tipo.toLowerCase(java.util.Locale.ROOT) + ": " + alvo + " (" + causa.getClass().getSimpleName() + ")";
        }
    }

    /** O Gold já foi publicado (rename feito), mas houve falha posterior (limpeza ou diagnóstico). Saída 3. */
    public static final class GoldPublicadoComFalhaPosterior extends PipelineException {
        private final java.nio.file.Path destino;
        private final java.util.List<FalhaPosterior> falhas;

        public GoldPublicadoComFalhaPosterior(java.nio.file.Path destino, java.util.List<FalhaPosterior> falhas) {
            super("falha depois de publicar o Gold", falhas.get(0).causa());
            this.destino = destino;
            this.falhas = java.util.List.copyOf(falhas);
        }

        public java.nio.file.Path destino() {
            return destino;
        }

        public java.util.List<FalhaPosterior> falhas() {
            return falhas;
        }
    }
}
