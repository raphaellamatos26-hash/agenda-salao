package br.com.salao.service;

import br.com.salao.dao.ClienteDao;
import br.com.salao.dao.JpaUtil;
import br.com.salao.exception.RegraNegocioException;
import br.com.salao.model.Cliente;

import java.util.List;

public class ClienteService {

    public List<Cliente> listar() {
        return JpaUtil.consultar(em -> new ClienteDao(em).listar());
    }

    public long contar() {
        return JpaUtil.consultar(em -> new ClienteDao(em).contar());
    }

    public Cliente buscar(Long id) {
        return JpaUtil.consultar(em -> new ClienteDao(em).buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrada.")));
    }

    /** id nulo cadastra uma cliente nova; com id, altera os dados. */
    public Cliente salvar(Long id, String nome, String telefone) {
        String nomeValido = Validacao.nome(nome, "nome");
        String telefoneValido = Validacao.telefone(telefone);
        return JpaUtil.transacao(em -> {
            ClienteDao dao = new ClienteDao(em);
            if (dao.existeTelefone(telefoneValido, id))
                throw new RegraNegocioException("Já existe uma cliente cadastrada com o telefone " + telefoneValido + ".");
            if (id == null) return dao.salvar(new Cliente(nomeValido, telefoneValido));
            Cliente cliente = dao.buscarPorId(id)
                    .orElseThrow(() -> new RegraNegocioException("Cliente não encontrada."));
            cliente.setNome(nomeValido);
            cliente.setTelefone(telefoneValido);
            return cliente;
        });
    }

    /** Exclui a cliente com todos os agendamentos e pontos dela. */
    public void excluir(Long id) {
        JpaUtil.executarTransacao(em -> {
            ClienteDao dao = new ClienteDao(em);
            dao.remover(dao.buscarPorId(id)
                    .orElseThrow(() -> new RegraNegocioException("Cliente não encontrada.")));
        });
    }
}
