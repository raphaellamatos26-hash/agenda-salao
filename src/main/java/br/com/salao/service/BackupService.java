package br.com.salao.service;

import br.com.salao.dao.JpaUtil;
import br.com.salao.exception.ErroPersistenciaException;
import br.com.salao.util.Pastas;
import org.hibernate.Session;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;

/**
 * Cópia de segurança do banco: o comando BACKUP do H2 gera um .zip na pasta "backups",
 * com o sistema aberto. Mantém as 20 cópias mais recentes.
 */
public final class BackupService {
    private static final int MAXIMO_DE_COPIAS = 20;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private BackupService() { }

    public static Path fazerBackup() {
        Path pasta = Pastas.backups();
        try {
            Files.createDirectories(pasta);
            Path arquivo = pasta.resolve("backup-" + FORMATO.format(LocalDateTime.now()) + ".zip");
            String caminho = arquivo.toString().replace('\\', '/').replace("'", "''");
            JpaUtil.consultar(em -> {
                em.unwrap(Session.class).doWork(conexao -> {
                    try (Statement comando = conexao.createStatement()) {
                        comando.execute("BACKUP TO '" + caminho + "'");
                    }
                });
                return null;
            });
            removerCopiasAntigas(pasta);
            return arquivo;
        } catch (IOException e) {
            throw new ErroPersistenciaException("Não foi possível criar a cópia de segurança: " + e.getMessage(), e);
        }
    }

    private static void removerCopiasAntigas(Path pasta) throws IOException {
        List<Path> copias;
        try (Stream<Path> arquivos = Files.list(pasta)) {
            copias = arquivos.filter(p -> p.getFileName().toString().startsWith("backup-"))
                    .sorted().toList();
        }
        for (int i = 0; i < copias.size() - MAXIMO_DE_COPIAS; i++) Files.deleteIfExists(copias.get(i));
    }
}
