package br.edu.edudata.ingestion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Commit e indicação de árvore suja, só leitura; "indisponivel" se o git não responder. */
final class GitInfo {
    static final String INDISPONIVEL = "indisponivel";

    private GitInfo() {}

    static String commit() {
        String s = git("rev-parse", "HEAD");
        return s == null ? INDISPONIVEL : s.strip();
    }

    static Object arvoreSuja() {
        String s = git("status", "--porcelain");
        return s == null ? INDISPONIVEL : !s.isBlank();
    }

    private static String git(String... args) {
        String[] cmd = new String[args.length + 1];
        cmd[0] = "git";
        System.arraycopy(args, 0, cmd, 1, args.length);
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            byte[] saida = p.getInputStream().readAllBytes();
            if (!p.waitFor(10, TimeUnit.SECONDS) || p.exitValue() != 0) {
                p.destroyForcibly();
                return null;
            }
            return new String(saida, StandardCharsets.UTF_8);
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return null;
        }
    }
}
