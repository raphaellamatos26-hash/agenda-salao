package br.com.salao.service;

import br.com.salao.dao.AgendamentoDao;
import br.com.salao.dao.ClienteDao;
import br.com.salao.dao.JpaUtil;
import br.com.salao.dao.ProfissionalDao;
import br.com.salao.exception.RegraNegocioException;
import br.com.salao.model.Agendamento;
import br.com.salao.model.Cliente;
import br.com.salao.model.Profissional;
import br.com.salao.model.Servico;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AgendamentoService {

    public List<Agendamento> listar() {
        return JpaUtil.consultar(em -> new AgendamentoDao(em).listar());
    }

    public List<Agendamento> doDia(LocalDate dia) {
        return JpaUtil.consultar(em -> new AgendamentoDao(em)
                .listarPeriodo(dia.atStartOfDay(), dia.plusDays(1).atStartOfDay()));
    }

    public List<Agendamento> proximos(int limite) {
        return JpaUtil.consultar(em -> new AgendamentoDao(em).proximos(LocalDateTime.now(), limite));
    }

    public List<Agendamento> daCliente(Long clienteId) {
        return JpaUtil.consultar(em -> new AgendamentoDao(em).daCliente(clienteId));
    }

    /** Monta a data e hora e confere se não ficou no passado (só para agendamentos novos). */
    public LocalDateTime montarDataHora(LocalDate data, String hora, boolean novo) {
        if (data == null) throw new RegraNegocioException("Escolha a data do agendamento.");
        LocalTime horario = Validacao.hora(hora);
        LocalDateTime dataHora = data.atTime(horario);
        if (novo && data.isBefore(LocalDate.now()))
            throw new RegraNegocioException("A data do agendamento não pode estar no passado.");
        return dataHora;
    }

    /**
     * Avisos de choque de horário, para mostrar antes de salvar: a profissional já atende outra cliente
     * nesse horário, ou a cliente já está marcada com outra profissional.
     */
    public List<String> conflitos(LocalDateTime dataHora, Long profissionalId, Long clienteId, Long ignorarId) {
        return JpaUtil.consultar(em -> new AgendamentoDao(em)
                .conflitos(dataHora, profissionalId, clienteId, ignorarId).stream()
                .map(a -> a.getProfissional() != null && a.getProfissional().getId().equals(profissionalId)
                        ? a.getNomeProfissional() + " já atende " + a.getCliente().getNome() + " nesse horário."
                        : a.getCliente().getNome() + " já está marcada nesse horário com " + a.getNomeProfissional() + ".")
                .toList());
    }

    /** id nulo registra um agendamento novo; com id, altera o existente. */
    public Agendamento salvar(Long id, Long clienteId, Long profissionalId, LocalDateTime dataHora,
                              Collection<Long> servicoIds, String observacao) {
        String obs = Validacao.observacao(observacao);
        return JpaUtil.transacao(em -> {
            if (clienteId == null) throw new RegraNegocioException("Escolha a cliente.");
            Cliente cliente = new ClienteDao(em).buscarPorId(clienteId)
                    .orElseThrow(() -> new RegraNegocioException("Cliente não encontrada."));
            if (profissionalId == null) throw new RegraNegocioException("Escolha a profissional que vai atender.");
            Profissional profissional = new ProfissionalDao(em).buscarPorId(profissionalId)
                    .orElseThrow(() -> new RegraNegocioException("Profissional não encontrada."));
            Set<Servico> servicos = carregarServicos(em, servicoIds);
            AgendamentoDao dao = new AgendamentoDao(em);
            if (id == null) return dao.salvar(new Agendamento(cliente, profissional, dataHora, servicos, obs));
            Agendamento agendamento = buscar(dao, id);
            agendamento.setCliente(cliente);
            agendamento.setProfissional(profissional);
            agendamento.setDataHora(dataHora);
            agendamento.substituirServicos(servicos);
            agendamento.setObservacao(obs);
            return agendamento;
        });
    }

    public Agendamento concluir(Long id) {
        return JpaUtil.transacao(em -> {
            Agendamento a = buscar(new AgendamentoDao(em), id);
            a.concluir();
            return a;
        });
    }

    public Agendamento cancelar(Long id) {
        return JpaUtil.transacao(em -> {
            Agendamento a = buscar(new AgendamentoDao(em), id);
            a.cancelar();
            return a;
        });
    }

    public Agendamento reabrir(Long id) {
        return JpaUtil.transacao(em -> {
            Agendamento a = buscar(new AgendamentoDao(em), id);
            a.reabrir();
            return a;
        });
    }

    public void excluir(Long id) {
        JpaUtil.executarTransacao(em -> {
            AgendamentoDao dao = new AgendamentoDao(em);
            dao.remover(buscar(dao, id));
        });
    }

    private Agendamento buscar(AgendamentoDao dao, Long id) {
        return dao.buscarPorId(id).orElseThrow(() -> new RegraNegocioException("Agendamento não encontrado."));
    }

    private Set<Servico> carregarServicos(EntityManager em, Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) throw new RegraNegocioException("Escolha pelo menos um serviço.");
        Set<Servico> servicos = new LinkedHashSet<>();
        for (Long id : ids) {
            Servico servico = em.find(Servico.class, id);
            if (servico == null) throw new RegraNegocioException("Serviço não encontrado.");
            servicos.add(servico);
        }
        return servicos;
    }
}
