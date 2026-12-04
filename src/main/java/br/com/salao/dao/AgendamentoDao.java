package br.com.salao.dao;

import br.com.salao.model.Agendamento;
import br.com.salao.model.StatusAgendamento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.util.List;

public class AgendamentoDao extends AbstractDao<Agendamento> {
    private static final String BASE =
            "select distinct a from Agendamento a join fetch a.cliente left join fetch a.profissional left join fetch a.servicos ";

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

    /**
     * Horários em aberto no mesmo dia e hora que batem com o novo: a mesma profissional já está ocupada
     * ou a mesma cliente já está marcada com outra pessoa.
     */
    public List<Agendamento> conflitos(LocalDateTime dataHora, Long profissionalId, Long clienteId, Long ignorarId) {
        String jpql = BASE + "where a.dataHora = :dh and a.status = :status"
                + " and (a.profissional.id = :prof or a.cliente.id = :cli)"
                + (ignorarId != null ? " and a.id <> :id" : "");
        TypedQuery<Agendamento> q = em.createQuery(jpql, Agendamento.class)
                .setParameter("dh", dataHora)
                .setParameter("status", StatusAgendamento.AGENDADO)
                .setParameter("prof", profissionalId)
                .setParameter("cli", clienteId);
        if (ignorarId != null) q.setParameter("id", ignorarId);
        return q.getResultList();
    }
}
