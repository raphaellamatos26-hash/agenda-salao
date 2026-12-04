package br.com.salao.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/** Superclasse de todas as entidades: identificador e igualdade por id. */
@MappedSuperclass
public abstract class EntidadeBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() { return id; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EntidadeBase outra)) return false;
        return id != null && id.equals(outra.id) && getClass().equals(outra.getClass());
    }

    @Override
    public int hashCode() { return getClass().hashCode(); }
}
