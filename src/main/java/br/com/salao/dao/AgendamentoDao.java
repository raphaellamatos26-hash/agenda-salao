package br.com.salao.dao;

import br.com.salao.model.Agendamento;
import br.com.salao.model.StatusAgendamento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.util.List;

public class AgendamentoDao extends AbstractDao<Agendamento> {
    private static final String BASE =
            "select distinct a from Agendamento a join fetch a.cliente left join fetch a.servicos ";

    public AgendamentoDao(EntityManager em) { super(em, Agendamento.class); }

    /** Todos os agendamentos, do mais recente para o mais antigo. */
    public List<Agendamento> listar() {
        return em.createQuery(BASE + "order by a.dataHora desc", Agendamento.class).getResultList();
    }

    /** Agendamentos entre dois instantes (ex.: o dia de hoje), em ordem de horário. */
    public List<Agendamento> listarPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return em.createQuery(BASE + "where a.dataHora >= :ini and a.dataHora < :fim order by a.dataHora",
                        Agendamento.class)
                .setParameter("ini", inicio).setParameter("fim", fim).getResultList();
    }

    /** Próximos horários ainda em aberto, a partir de agora. */
    public List<Agendamento> proximos(LocalDateTime aPartirDe, int limite) {
        return em.createQuery(BASE + "where a.dataHora >= :agora and a.status = :status order by a.dataHora",
                        Agendamento.class)
                .setParameter("agora", aPartirDe)
                .setParameter("status", StatusAgendamento.AGENDADO)
                .getResultList().stream().limit(limite).toList();
    }

    /** Histórico completo de uma cliente. */
    public List<Agendamento> daCliente(Long clienteId) {
        return em.createQuery(BASE + "where a.cliente.id = :id order by a.dataHora desc", Agendamento.class)
                .setParameter("id", clienteId).getResultList();
    }

    /** Nomes das clientes que já têm horário em aberto neste mesmo dia e hora. */
    public List<String> clientesNoHorario(LocalDateTime dataHora, Long ignorarId) {
        String jpql = "select a.cliente.nome from Agendamento a where a.dataHora = :dh and a.status = :status"
                + (ignorarId != null ? " and a.id <> :id" : "");
        TypedQuery<String> q = em.createQuery(jpql, String.class)
                .setParameter("dh", dataHora)
                .setParameter("status", StatusAgendamento.AGENDADO);
        if (ignorarId != null) q.setParameter("id", ignorarId);
        return q.getResultList();
    }
}
