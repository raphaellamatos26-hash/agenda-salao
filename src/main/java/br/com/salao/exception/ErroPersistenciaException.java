package br.com.salao.exception;

/** Falha ao ler ou gravar no banco de dados. */
public class ErroPersistenciaException extends AplicacaoException {
    public ErroPersistenciaException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
