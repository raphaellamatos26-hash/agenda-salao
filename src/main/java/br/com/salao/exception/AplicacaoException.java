package br.com.salao.exception;

/** Erro cuja mensagem já é clara o suficiente para ser mostrada ao usuário. */
public class AplicacaoException extends RuntimeException {
    public AplicacaoException(String mensagem) { super(mensagem); }
    public AplicacaoException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
