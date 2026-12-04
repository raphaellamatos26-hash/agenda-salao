package br.com.salao.dao;

import br.com.salao.exception.AplicacaoException;
import br.com.salao.exception.ErroPersistenciaException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/** Cria o EntityManagerFactory (banco H2 embarcado) e executa operações com ou sem transação. */
public final class JpaUtil {
    private static EntityManagerFactory emf;

    private JpaUtil() { }

    public static synchronized void iniciar(Path pastaDados) {
        if (emf != null) return;
        try {
            Files.createDirectories(pastaDados);
        } catch (IOException e) {
            throw new ErroPersistenciaException("Não foi possível criar a pasta de dados: " + pastaDados, e);
        }
        String arquivo = pastaDados.resolve("salao").toAbsolutePath().toString().replace('\\', '/');
        try {
            emf = Persistence.createEntityManagerFactory("salao",
                    Map.of("jakarta.persistence.jdbc.url", "jdbc:h2:file:" + arquivo));
        } catch (PersistenceException e) {
            throw new ErroPersistenciaException(
                    "Não foi possível abrir o banco de dados. Verifique se o sistema já não está aberto em outra janela.", e);
        }
    }

    public static synchronized void fechar() {
        if (emf != null && emf.isOpen()) emf.close();
        emf = null;
    }

    /** Consulta sem transação. */
    public static <R> R consultar(Function<EntityManager, R> operacao) {
        EntityManager em = emf.createEntityManager();
        try {
            return operacao.apply(em);
        } catch (PersistenceException e) {
            throw new ErroPersistenciaException("Não foi possível ler os dados do banco.", e);
        } finally {
            em.close();
        }
    }

    /** Operação dentro de uma transação: confirma no fim ou desfaz se houver erro. */
    public static <R> R transacao(Function<EntityManager, R> operacao) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R resultado = operacao.apply(em);
            tx.commit();
            return resultado;
        } catch (AplicacaoException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (PersistenceException e) {
            if (tx.isActive()) tx.rollback();
            throw new ErroPersistenciaException(
                    "Não foi possível salvar os dados. Confira as informações e tente novamente.", e);
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void executarTransacao(Consumer<EntityManager> operacao) {
        transacao(em -> {
            operacao.accept(em);
            return null;
        });
    }
}
