package br.com.salao.dao;

import br.com.salao.model.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class ClienteDao extends AbstractDao<Cliente> {
    public ClienteDao(EntityManager em) { super(em, Cliente.class); }

    /** Todas as clientes em ordem alfabética, já com os registros de fidelidade. */
    public List<Cliente> listar() {
        return em.createQuery(
                "select distinct c from Cliente c left join fetch c.movimentos order by c.nome",
                Cliente.class).getResultList();
    }

    public long contar() {
        return em.createQuery("select count(c) from Cliente c", Long.class).getSingleResult();
    }

    /** Já existe outra cliente com este telefone? */
    public boolean existeTelefone(String telefone, Long ignorarId) {
        String jpql = "select count(c) from Cliente c where c.telefone = :tel"
                + (ignorarId != null ? " and c.id <> :id" : "");
        TypedQuery<Long> q = em.createQuery(jpql, Long.class).setParameter("tel", telefone);
        if (ignorarId != null) q.setParameter("id", ignorarId);
        return q.getSingleResult() > 0;
    }
}
