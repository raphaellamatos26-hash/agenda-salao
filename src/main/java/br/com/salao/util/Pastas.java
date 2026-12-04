package br.com.salao.util;

import java.nio.file.Path;

/**
 * Onde o sistema guarda os dados: na pasta AgendaSalao dentro da pasta do usuário do Windows
 * (ex.: C:\Users\Maria\AgendaSalao). Assim os dados não se perdem se o programa for
 * reinstalado ou ficar numa pasta sem permissão de escrita.
 * Para testes, dá para trocar com -Dsalao.pasta=C:\outra\pasta.
 */
public final class Pastas {
    private Pastas() { }

    public static Path base() {
        String outra = System.getProperty("salao.pasta");
        if (outra != null && !outra.isBlank()) return Path.of(outra).toAbsolutePath();
        return Path.of(System.getProperty("user.home"), "AgendaSalao");
    }

    public static Path dados() { return base().resolve("dados"); }

    public static Path backups() { return base().resolve("backups"); }
}
