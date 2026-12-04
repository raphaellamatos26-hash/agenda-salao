package br.com.salao.exception;

/** Violação de uma regra de negócio ou de validação (ex.: nome curto, telefone inválido). */
public class RegraNegocioException extends AplicacaoException {
    public RegraNegocioException(String mensagem) { super(mensagem); }
}
