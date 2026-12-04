package br.com.salao.dao;

import br.com.salao.model.Profissional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class ProfissionalDao extends AbstractDao<Profissional> {
    public ProfissionalDao(EntityManager em) { super(em, Profissional.class); }

    public List<Profissional> listar() {
        return em.createQuery("select p from Profissional p order by p.nome", Profissional.class).getResultList();
    }

    public long contar() {
        return em.createQuery("select count(p) from Profissional p", Long.class).getSingleResult();
    }

    public boolean existeNome(String nome, Long ignorarId) {
        String jpql = "select count(p) from Profissional p where lower(p.nome) = :nome"
                + (ignorarId != null ? " and p.id <> :id" : "");
        TypedQuery<Long> q = em.createQuery(jpql, Long.class).setParameter("nome", nome.toLowerCase());
        if (ignorarId != null) q.setParameter("id", ignorarId);
        return q.getSingleResult() > 0;
    }

    /** Em quantos agendamentos esta profissional aparece. */
    public long contarAgendamentos(Long profissionalId) {
        return em.createQuery("select count(a) from Agendamento a where a.profissional.id = :id", Long.class)
                .setParameter("id", profissionalId).getSingleResult();
    }
}
