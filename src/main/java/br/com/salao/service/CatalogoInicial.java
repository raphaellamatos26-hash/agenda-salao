package br.com.salao.service;

import br.com.salao.dao.JpaUtil;
import br.com.salao.dao.ServicoDao;
import br.com.salao.model.Servico;

import java.math.BigDecimal;

/**
 * Cadastra uma lista inicial de serviços na primeira execução (não são dados pessoais).
 * Os nomes e preços podem ser alterados na tela Serviços.
 */
public final class CatalogoInicial {
    private CatalogoInicial() { }

    public static void semearSeVazio() {
        JpaUtil.executarTransacao(em -> {
            ServicoDao dao = new ServicoDao(em);
            if (dao.contar() > 0) return;
            dao.salvar(new Servico("Corte", preco("50")));
            dao.salvar(new Servico("Escova", preco("40")));
            dao.salvar(new Servico("Manicure", preco("30")));
            dao.salvar(new Servico("Pedicure", preco("35")));
            dao.salvar(new Servico("Hidratação", preco("60")));
            dao.salvar(new Servico("Coloração", preco("120")));
            dao.salvar(new Servico("Design de sobrancelha", preco("30")));
        });
    }

    private static BigDecimal preco(String valor) { return new BigDecimal(valor).setScale(2); }
}
