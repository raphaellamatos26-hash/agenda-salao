package br.com.salao.dao;

import br.com.salao.model.Servico;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class ServicoDao extends AbstractDao<Servico> {
    public ServicoDao(EntityManager em) { super(em, Servico.class); }

    public List<Servico> listar() {
        return em.createQuery("select s from Servico s order by s.nome", Servico.class).getResultList();
    }

    public long contar() {
        return em.createQuery("select count(s) from Servico s", Long.class).getSingleResult();
    }

    public boolean existeNome(String nome, Long ignorarId) {
        String jpql = "select count(s) from Servico s where lower(s.nome) = :nome"
                + (ignorarId != null ? " and s.id <> :id" : "");
        TypedQuery<Long> q = em.createQuery(jpql, Long.class).setParameter("nome", nome.toLowerCase());
        if (ignorarId != null) q.setParameter("id", ignorarId);
        return q.getSingleResult() > 0;
    }

    /** Em quantos agendamentos este serviço já foi usado. */
    public long contarUsos(Long servicoId) {
        return em.createQuery(
                "select count(a) from Agendamento a join a.servicos s where s.id = :id", Long.class)
                .setParameter("id", servicoId).getSingleResult();
    }
}
