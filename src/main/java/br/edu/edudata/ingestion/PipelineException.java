package br.edu.edudata.ingestion;

/** Falha que encerra a execução com diagnóstico e sem publicar Gold (falha de contrato, colisão de run_id etc.). */
public class PipelineException extends Exception {
    public PipelineException(String message) {
        super(message);
    }

    public PipelineException(String message, Throwable cause) {
        super(message, cause);
    }

    /** O Gold já foi publicado (rename feito), mas a limpeza posterior falhou. Saída 3. */
    public static final class GoldPublicadoComFalhaDeLimpeza extends PipelineException {
        private final java.nio.file.Path destino;

        public GoldPublicadoComFalhaDeLimpeza(java.nio.file.Path destino, Throwable limpeza) {
            super("falha de limpeza depois de publicar o Gold (" + limpeza.getClass().getSimpleName() + ")", limpeza);
            this.destino = destino;
        }

        public java.nio.file.Path destino() {
            return destino;
        }
    }
}
