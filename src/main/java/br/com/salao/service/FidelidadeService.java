package br.com.salao.service;

import br.com.salao.dao.ClienteDao;
import br.com.salao.dao.JpaUtil;
import br.com.salao.dao.MovimentoFidelidadeDao;
import br.com.salao.exception.RegraNegocioException;
import br.com.salao.model.Cliente;
import br.com.salao.model.MovimentoFidelidade;
import br.com.salao.model.PontoFidelidade;
import br.com.salao.model.ResgateRecompensa;

/** Programa de fidelidade: a responsável registra os pontos e o uso das recompensas à mão. */
public class FidelidadeService {

    /** Registra 1 ponto para a cliente. A descrição diz qual serviço foi feito (opcional). */
    public Cliente registrarPonto(Long clienteId, String descricao) {
        return JpaUtil.transacao(em -> {
            Cliente cliente = buscarCliente(em, clienteId);
            PontoFidelidade ponto = new PontoFidelidade(cliente, limpar(descricao, "Serviço realizado"));
            cliente.adicionarMovimento(ponto);
            em.persist(ponto);
            return cliente;
        });
    }

    /** Registra que a cliente usou a recompensa: só é permitido com 10 pontos ou mais. */
    public Cliente usarRecompensa(Long clienteId, String descricao) {
        return JpaUtil.transacao(em -> {
            Cliente cliente = buscarCliente(em, clienteId);
            if (!cliente.temRecompensaDisponivel())
                throw new RegraNegocioException(cliente.getNome() + " ainda não tem recompensa liberada. "
                        + cliente.getSituacaoFidelidade() + ".");
            ResgateRecompensa resgate = new ResgateRecompensa(cliente, limpar(descricao, "Serviço grátis"));
            cliente.adicionarMovimento(resgate);
            em.persist(resgate);
            return cliente;
        });
    }

    /** Apaga um registro lançado por engano. */
    public void excluirRegistro(Long movimentoId) {
        JpaUtil.executarTransacao(em -> {
            MovimentoFidelidadeDao dao = new MovimentoFidelidadeDao(em);
            MovimentoFidelidade m = dao.buscarPorId(movimentoId)
                    .orElseThrow(() -> new RegraNegocioException("Registro não encontrado."));
            Cliente cliente = m.getCliente();
            // Não deixa o saldo ficar negativo ao apagar um ponto que já foi usado numa recompensa.
            if (m.getValorPontos() > 0 && cliente.getPontos() - m.getValorPontos() < 0)
                throw new RegraNegocioException("Este ponto já foi usado numa recompensa. "
                        + "Apague primeiro o registro da recompensa usada.");
            cliente.removerMovimento(m);
        });
    }

    private Cliente buscarCliente(jakarta.persistence.EntityManager em, Long id) {
        if (id == null) throw new RegraNegocioException("Escolha a cliente.");
        return new ClienteDao(em).buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrada."));
    }

    private String limpar(String texto, String padrao) {
        String t = texto == null ? "" : texto.trim();
        if (t.length() > 120) t = t.substring(0, 120);
        return t.isEmpty() ? padrao : t;
    }
}
