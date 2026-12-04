package br.com.salao.dao;

import br.com.salao.model.MovimentoFidelidade;
import jakarta.persistence.EntityManager;

public class MovimentoFidelidadeDao extends AbstractDao<MovimentoFidelidade> {
    public MovimentoFidelidadeDao(EntityManager em) { super(em, MovimentoFidelidade.class); }
}
