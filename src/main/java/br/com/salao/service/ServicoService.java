package br.com.salao.service;

import br.com.salao.dao.JpaUtil;
import br.com.salao.dao.ServicoDao;
import br.com.salao.exception.RegraNegocioException;
import br.com.salao.model.Servico;

import java.math.BigDecimal;
import java.util.List;

public class ServicoService {

    public List<Servico> listar() {
        return JpaUtil.consultar(em -> new ServicoDao(em).listar());
    }

    /** id nulo cria um serviço novo; com id, altera nome e preço. */
    public Servico salvar(Long id, String nome, String preco) {
        String nomeValido = Validacao.nome(nome, "nome do serviço");
        BigDecimal precoValido = Validacao.preco(preco);
        return JpaUtil.transacao(em -> {
            ServicoDao dao = new ServicoDao(em);
            if (dao.existeNome(nomeValido, id))
                throw new RegraNegocioException("Já existe um serviço com esse nome.");
            if (id == null) return dao.salvar(new Servico(nomeValido, precoValido));
            Servico servico = dao.buscarPorId(id)
                    .orElseThrow(() -> new RegraNegocioException("Serviço não encontrado."));
            servico.setNome(nomeValido);
            servico.setPreco(precoValido);
            return servico;
        });
    }

    public void excluir(Long id) {
        JpaUtil.executarTransacao(em -> {
            ServicoDao dao = new ServicoDao(em);
            Servico servico = dao.buscarPorId(id)
                    .orElseThrow(() -> new RegraNegocioException("Serviço não encontrado."));
            long usos = dao.contarUsos(id);
            if (usos > 0)
                throw new RegraNegocioException("Este serviço já está em " + usos
                        + " agendamento(s) e não pode ser excluído. Se precisar, altere o nome ou o preço.");
            dao.remover(servico);
        });
    }
}
