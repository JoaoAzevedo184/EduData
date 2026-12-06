package br.edu.edudata.ingestion;

import org.apache.logging.log4j.LogManager;

/** Controle positivo do teste do sentinela: registra o valor via Log4j, como um vazamento real faria. */
public final class SentinelaControle {
    private SentinelaControle() {}

    public static void main(String[] args) {
        LogManager.getLogger("controle").error("valor=" + args[0]);
    }
}
