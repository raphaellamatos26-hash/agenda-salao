package br.com.salao.dao;

import br.com.salao.model.StatusAgendamento;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;

/** Consultas JPQL que geram os resumos e relatórios mostrados ao salão. */
public class RelatorioDao {
    private final EntityManager em;

    public RelatorioDao(EntityManager em) { this.em = em; }

    /**
     * Relatório 1 (tela Histórico): serviços que a cliente já realizou, quantas vezes e quando foi a última.
     * Linhas: [nome do serviço, quantidade, data/hora da última vez].
     */
    public List<Object[]> servicosRealizadosPelaCliente(Long clienteId) {
        return em.createQuery(
                "select s.nome, count(a), max(a.dataHora) from Agendamento a join a.servicos s "
                        + "where a.cliente.id = :id and a.status = :concluido "
                        + "group by s.nome order by count(a) desc, s.nome", Object[].class)
                .setParameter("id", clienteId)
                .setParameter("concluido", StatusAgendamento.CONCLUIDO)
                .getResultList();
    }

    /**
     * Relatório 2 (tela Início): quantos agendamentos há no período por situação.
     * Linhas: [status, quantidade].
     */
    public List<Object[]> resumoPorStatus(LocalDateTime inicio, LocalDateTime fim) {
        return em.createQuery(
                "select a.status, count(a) from Agendamento a "
                        + "where a.dataHora >= :ini and a.dataHora < :fim group by a.status", Object[].class)
                .setParameter("ini", inicio).setParameter("fim", fim).getResultList();
    }
}
