package br.com.salao.dao;

import br.com.salao.model.EntidadeBase;
import jakarta.persistence.EntityManager;

import java.util.Optional;

/** Operações de persistência comuns a todas as entidades. */
public abstract class AbstractDao<T extends EntidadeBase> {
    protected final EntityManager em;
    private final Class<T> classe;

    protected AbstractDao(EntityManager em, Class<T> classe) {
        this.em = em;
        this.classe = classe;
    }

    public T salvar(T entidade) {
        if (entidade.getId() == null) {
            em.persist(entidade);
            return entidade;
        }
        return em.merge(entidade);
    }

    public Optional<T> buscarPorId(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(em.find(classe, id));
    }

    public void remover(T entidade) {
        em.remove(em.contains(entidade) ? entidade : em.merge(entidade));
    }
}
